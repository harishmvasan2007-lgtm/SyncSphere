"""
SyncSphere - Backend Unit Test Suite
Tests version-based conflict detection, record synchronization, tombstone deletion, and field diff checking.
"""

import unittest
import os
import json
from app import app, DB_PATH, init_db

class SyncSphereBackendTestCase(unittest.TestCase):

    def setUp(self):
        self.app = app.test_client()
        self.app.testing = True
        # Use a fresh test database for each test
        if os.path.exists(DB_PATH):
            try:
                os.remove(DB_PATH)
            except PermissionError:
                pass
        init_db()

    def test_1_first_time_record_synchronization(self):
        """1. First-time record synchronization."""
        payload = {
            "records": [
                {
                    "id": "TEST-101",
                    "title": "Initial Inspection",
                    "description": "First time survey",
                    "location": "Site Alpha",
                    "category": "Structural",
                    "syncStatus": "PENDING_SYNC",
                    "createdAt": "Nov 16, 2026 • 10:00",
                    "updatedAt": "Nov 16, 2026 • 10:00",
                    "inspectorName": "Alex Vance",
                    "localVersion": 1,
                    "serverVersion": 1
                }
            ]
        }
        res = self.app.post("/api/sync", data=json.dumps(payload), content_type="application/json")
        self.assertEqual(res.status_code, 200)
        data = res.get_json()
        self.assertEqual(len(data["syncedRecords"]), 1)
        self.assertEqual(data["syncedRecords"][0]["id"], "TEST-101")
        self.assertEqual(data["syncedRecords"][0]["serverVersion"], 1)
        self.assertEqual(len(data["conflicts"]), 0)

    def test_2_normal_update_from_latest_client(self):
        """2. Normal update from a client with the latest server version."""
        payload1 = {
            "records": [
                {
                    "id": "TEST-102",
                    "title": "Original Title",
                    "description": "Original Desc",
                    "location": "Site Beta",
                    "category": "Electrical",
                    "createdAt": "Nov 16, 2026 • 10:00",
                    "updatedAt": "Nov 16, 2026 • 10:00",
                    "localVersion": 1,
                    "serverVersion": 1
                }
            ]
        }
        self.app.post("/api/sync", data=json.dumps(payload1), content_type="application/json")

        payload2 = {
            "records": [
                {
                    "id": "TEST-102",
                    "title": "Updated Title",
                    "description": "Updated Desc",
                    "location": "Site Beta",
                    "category": "Electrical",
                    "createdAt": "Nov 16, 2026 • 10:00",
                    "updatedAt": "Nov 16, 2026 • 11:00",
                    "localVersion": 2,
                    "serverVersion": 1
                }
            ]
        }
        res2 = self.app.post("/api/sync", data=json.dumps(payload2), content_type="application/json")
        data2 = res2.get_json()
        self.assertEqual(len(data2["syncedRecords"]), 1)
        self.assertEqual(data2["syncedRecords"][0]["serverVersion"], 2)

    def test_3_two_clients_editing_same_record_concurrently(self):
        """3. Two clients editing the same record from the same original server version."""
        payload_init = {
            "records": [
                {
                    "id": "TEST-103",
                    "title": "Base Title",
                    "description": "Base Description",
                    "location": "Site Gamma",
                    "category": "Safety",
                    "localVersion": 1,
                    "serverVersion": 1
                }
            ]
        }
        self.app.post("/api/sync", data=json.dumps(payload_init), content_type="application/json")

        # Client A updates record
        payload_client_a = {
            "records": [
                {
                    "id": "TEST-103",
                    "title": "Client A Title Edit",
                    "description": "Base Description",
                    "location": "Site Gamma",
                    "category": "Safety",
                    "localVersion": 2,
                    "serverVersion": 1
                }
            ]
        }
        res_a = self.app.post("/api/sync", data=json.dumps(payload_client_a), content_type="application/json")
        self.assertEqual(res_a.get_json()["syncedRecords"][0]["serverVersion"], 2)

        # Client B sends edit with outdated serverVersion=1
        payload_client_b = {
            "records": [
                {
                    "id": "TEST-103",
                    "title": "Client B Conflict Title",
                    "description": "Base Description",
                    "location": "Site Gamma",
                    "category": "Safety",
                    "localVersion": 2,
                    "serverVersion": 1
                }
            ]
        }
        res_b = self.app.post("/api/sync", data=json.dumps(payload_client_b), content_type="application/json")
        data_b = res_b.get_json()

        self.assertEqual(len(data_b["syncedRecords"]), 0)
        self.assertEqual(len(data_b["conflicts"]), 1)
        self.assertEqual(data_b["conflicts"][0]["id"], "TEST-103")
        self.assertEqual(data_b["conflicts"][0]["serverTitle"], "Client A Title Edit")
        self.assertEqual(data_b["conflicts"][0]["serverVersion"], 2)

    def test_4_tombstone_deletion_synchronization(self):
        """4. Remote deletion synchronization using tombstone flag."""
        # Insert record
        self.app.post("/api/sync", data=json.dumps({
            "records": [{"id": "TEST-104", "title": "To Delete", "description": "d", "location": "loc", "category": "Gen", "serverVersion": 1}]
        }), content_type="application/json")

        # Send deletion tombstone
        payload_delete = {
            "records": [
                {
                    "id": "TEST-104",
                    "isDeleted": True,
                    "syncStatus": "PENDING_DELETE",
                    "serverVersion": 1
                }
            ]
        }
        res = self.app.post("/api/sync", data=json.dumps(payload_delete), content_type="application/json")
        data = res.get_json()

        self.assertEqual(len(data["deletedIds"]), 1)
        self.assertIn("TEST-104", data["deletedIds"])

        # Confirm record no longer exists on server
        records_res = self.app.get("/api/records")
        all_recs = records_res.get_json()["records"]
        self.assertFalse(any(r["id"] == "TEST-104" for r in all_recs))

    def test_5_outdated_client_prevented_from_overwriting(self):
        """5. An outdated client attempting to overwrite a newer server record."""
        self.app.post("/api/sync", data=json.dumps({
            "records": [{"id": "TEST-105", "title": "Version 1", "description": "v1", "location": "v1", "category": "General", "serverVersion": 1}]
        }), content_type="application/json")

        self.app.post("/api/sync", data=json.dumps({
            "records": [{"id": "TEST-105", "title": "Version 2 Server", "description": "v2", "location": "v1", "category": "General", "serverVersion": 1}]
        }), content_type="application/json")

        res = self.app.post("/api/sync", data=json.dumps({
            "records": [{"id": "TEST-105", "title": "Outdated Client Title", "description": "v1", "location": "v1", "category": "General", "serverVersion": 1}]
        }), content_type="application/json")

        data = res.get_json()
        self.assertEqual(len(data["syncedRecords"]), 0)
        self.assertEqual(len(data["conflicts"]), 1)
        self.assertEqual(data["conflicts"][0]["serverTitle"], "Version 2 Server")

    def test_6_successful_conflict_resolution_and_resync(self):
        """6. Successful conflict resolution followed by another sync."""
        self.app.post("/api/sync", data=json.dumps({
            "records": [{"id": "TEST-106", "title": "v1", "description": "v1", "location": "loc", "category": "General", "serverVersion": 1}]
        }), content_type="application/json")

        self.app.post("/api/sync", data=json.dumps({
            "records": [{"id": "TEST-106", "title": "Server v2", "description": "v2", "location": "loc", "category": "General", "serverVersion": 1}]
        }), content_type="application/json")

        # Client resolves conflict using serverVersion = 2
        resolved_payload = {
            "records": [
                {
                    "id": "TEST-106",
                    "title": "Client Resolved Keep Local Title",
                    "description": "Resolved desc",
                    "location": "loc",
                    "category": "General",
                    "localVersion": 3,
                    "serverVersion": 2
                }
            ]
        }
        res = self.app.post("/api/sync", data=json.dumps(resolved_payload), content_type="application/json")
        data = res.get_json()

        self.assertEqual(len(data["syncedRecords"]), 1)
        self.assertEqual(data["syncedRecords"][0]["serverVersion"], 3)
        self.assertEqual(len(data["conflicts"]), 0)

if __name__ == "__main__":
    unittest.main()
