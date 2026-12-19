package com.syncsphere.app.network

import com.syncsphere.app.data.local.entity.InspectionRecordEntity
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class SyncedRecordPayload(
    val id: String,
    val serverVersion: Int,
    val updatedAt: String
)

data class ConflictPayload(
    val recordId: String,
    val serverTitle: String,
    val serverDescription: String,
    val serverLocation: String,
    val serverCategory: String,
    val serverUpdatedAt: String,
    val serverVersion: Int
)

data class SyncApiResult(
    val isSuccess: Boolean,
    val syncedRecords: List<SyncedRecordPayload> = emptyList(),
    val deletedIds: List<String> = emptyList(),
    val conflicts: List<ConflictPayload> = emptyList(),
    val errorMessage: String? = null
)

class SyncApiService(
    private val baseUrl: String = "http://10.0.2.2:5000/api"
) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(5, TimeUnit.SECONDS)
        .writeTimeout(5, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    fun checkBackendHealth(): Boolean {
        return try {
            val request = Request.Builder()
                .url("$baseUrl/health")
                .get()
                .build()
            val response = client.newCall(request).execute()
            response.isSuccessful
        } catch (e: Exception) {
            false
        }
    }

    fun syncRecords(localPendingRecords: List<InspectionRecordEntity>): SyncApiResult {
        if (localPendingRecords.isEmpty()) {
            return SyncApiResult(isSuccess = true)
        }

        return try {
            val jsonArray = JSONArray()
            localPendingRecords.forEach { rec ->
                val obj = JSONObject().apply {
                    put("id", rec.id)
                    put("title", rec.title)
                    put("description", rec.description)
                    put("location", rec.location)
                    put("category", rec.category)
                    put("syncStatus", rec.syncStatus.name)
                    put("createdAt", rec.createdAt)
                    put("updatedAt", rec.updatedAt)
                    put("inspectorName", rec.inspectorName)
                    put("localVersion", rec.localVersion)
                    put("serverVersion", rec.serverVersion)
                    put("isDeleted", rec.isDeleted || rec.syncStatus.name == "PENDING_DELETE")
                }
                jsonArray.put(obj)
            }

            val requestBody = JSONObject().apply {
                put("records", jsonArray)
            }.toString().toRequestBody(jsonMediaType)

            val request = Request.Builder()
                .url("$baseUrl/sync")
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()

            if (!response.isSuccessful) {
                return SyncApiResult(isSuccess = false, errorMessage = "HTTP ${response.code}: ${response.message}")
            }

            val responseText = response.body?.string() ?: ""
            val jsonResponse = JSONObject(responseText)

            // Parse syncedRecords array from server response
            val syncedArray = jsonResponse.optJSONArray("syncedRecords") ?: JSONArray()
            val syncedRecords = mutableListOf<SyncedRecordPayload>()
            for (i in 0 until syncedArray.length()) {
                val sObj = syncedArray.getJSONObject(i)
                syncedRecords.add(
                    SyncedRecordPayload(
                        id = sObj.getString("id"),
                        serverVersion = sObj.getInt("serverVersion"),
                        updatedAt = sObj.optString("updatedAt", "")
                    )
                )
            }

            // Parse deletedIds array from server response
            val deletedArray = jsonResponse.optJSONArray("deletedIds") ?: JSONArray()
            val deletedIds = mutableListOf<String>()
            for (i in 0 until deletedArray.length()) {
                deletedIds.add(deletedArray.getString(i))
            }

            // Parse conflicts array from server response
            val conflictsArray = jsonResponse.optJSONArray("conflicts") ?: JSONArray()
            val conflicts = mutableListOf<ConflictPayload>()
            for (i in 0 until conflictsArray.length()) {
                val cObj = conflictsArray.getJSONObject(i)
                conflicts.add(
                    ConflictPayload(
                        recordId = cObj.getString("id"),
                        serverTitle = cObj.getString("serverTitle"),
                        serverDescription = cObj.getString("serverDescription"),
                        serverLocation = cObj.getString("serverLocation"),
                        serverCategory = cObj.getString("serverCategory"),
                        serverUpdatedAt = cObj.getString("serverUpdatedAt"),
                        serverVersion = cObj.getInt("serverVersion")
                    )
                )
            }

            SyncApiResult(
                isSuccess = true,
                syncedRecords = syncedRecords,
                deletedIds = deletedIds,
                conflicts = conflicts
            )
        } catch (e: Exception) {
            SyncApiResult(isSuccess = false, errorMessage = e.localizedMessage ?: "Connection error")
        }
    }
}
