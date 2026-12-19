"""
SyncSphere - Python Flask REST API Backend
Central Synchronization & Conflict Management Server for SyncSphere Mobile App.
"""

from flask import Flask, request, jsonify
import sqlite3
import os

app = Flask(__name__)
DB_PATH = os.path.join(os.path.dirname(__file__), "syncsphere_server.db")

def get_db():
    conn = sqlite3.connect(DB_PATH)
    conn.row_factory = sqlite3.Row
    return conn

def init_db():
    with get_db() as conn:
        conn.execute("""
            CREATE TABLE IF NOT EXISTS server_records (
                id TEXT PRIMARY KEY,
                title TEXT NOT NULL,
                description TEXT,
                location TEXT,
                category TEXT,
                sync_status TEXT,
                created_at TEXT,
                updated_at TEXT,
                inspector_name TEXT,
                server_version INTEGER DEFAULT 1
            )
        """)
        conn.commit()

@app.route("/api/health", methods=["GET"])
def health():
    return jsonify({
        "status": "healthy",
        "service": "SyncSphere Flask Backend",
        "database": "SQLite Engine Active"
    }), 200

@app.route("/api/records", methods=["GET"])
def get_records():
    with get_db() as conn:
        rows = conn.execute("SELECT * FROM server_records ORDER BY updated_at DESC").fetchall()
        records = [dict(row) for row in rows]
    return jsonify({"records": records}), 200

@app.route("/api/sync", methods=["POST"])
def sync_records():
    data = request.get_json() or {}
    incoming_records = data.get("records", [])

    synced_records = []
    deleted_ids = []
    conflicts = []

    with get_db() as conn:
        for rec in incoming_records:
            rec_id = rec.get("id")
            title = rec.get("title", "")
            description = rec.get("description", "")
            location = rec.get("location", "")
            category = rec.get("category", "")
            created_at = rec.get("createdAt", "")
            updated_at = rec.get("updatedAt", "")
            inspector = rec.get("inspectorName", "Alex Vance")

            # Client's serverVersion represents the last server version the client received/edited from
            client_server_version = rec.get("serverVersion", 1)
            is_deleted = rec.get("isDeleted", False) or rec.get("syncStatus") == "PENDING_DELETE"

            # Query existing server record
            existing = conn.execute("SELECT * FROM server_records WHERE id = ?", (rec_id,)).fetchone()

            if is_deleted:
                # Tombstone deletion request: Remove from server database
                conn.execute("DELETE FROM server_records WHERE id = ?", (rec_id,))
                deleted_ids.append(rec_id)
            elif existing is None:
                # First-time record synchronization: Insert into server database
                initial_server_version = 1
                conn.execute("""
                    INSERT INTO server_records
                    (id, title, description, location, category, sync_status, created_at, updated_at, inspector_name, server_version)
                    VALUES (?, ?, ?, ?, ?, 'SYNCED', ?, ?, ?, ?)
                """, (rec_id, title, description, location, category, created_at, updated_at, inspector, initial_server_version))

                synced_records.append({
                    "id": rec_id,
                    "serverVersion": initial_server_version,
                    "updatedAt": updated_at
                })
            else:
                existing_dict = dict(existing)
                server_version = existing_dict["server_version"]

                # Check for changes in every editable field: title, description, location, category
                is_content_different = (
                    existing_dict["title"] != title or
                    existing_dict["description"] != description or
                    existing_dict["location"] != location or
                    existing_dict["category"] != category
                )

                # Version-based conflict detection:
                # If client edited based on an older server version AND submitted content differs from current server data
                if client_server_version < server_version and is_content_different:
                    # Conflict detected: Server has a newer version with different content
                    conflicts.append({
                        "id": rec_id,
                        "serverTitle": existing_dict["title"],
                        "serverDescription": existing_dict["description"],
                        "serverLocation": existing_dict["location"],
                        "serverCategory": existing_dict["category"],
                        "serverUpdatedAt": existing_dict["updated_at"],
                        "serverVersion": server_version
                    })
                else:
                    # Normal update: Increment server version and save to server database
                    new_server_version = max(server_version, client_server_version) + 1
                    conn.execute("""
                        UPDATE server_records
                        SET title = ?, description = ?, location = ?, category = ?, sync_status = 'SYNCED', updated_at = ?, server_version = ?
                        WHERE id = ?
                    """, (title, description, location, category, updated_at, new_server_version, rec_id))

                    synced_records.append({
                        "id": rec_id,
                        "serverVersion": new_server_version,
                        "updatedAt": updated_at
                    })

        conn.commit()

    return jsonify({
        "status": "success",
        "syncedRecords": synced_records,
        "syncedIds": [r["id"] for r in synced_records],
        "deletedIds": deleted_ids,
        "conflicts": conflicts
    }), 200

if __name__ == "__main__":
    init_db()
    print("Starting SyncSphere Flask Server on http://0.0.0.0:5000")
    app.run(host="0.0.0.0", port=5000, debug=True)
