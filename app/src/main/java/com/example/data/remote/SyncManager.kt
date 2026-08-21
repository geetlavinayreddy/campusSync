package com.example.data.remote

import android.util.Log
import com.example.data.local.AppDatabase
import com.example.data.model.DeadlineEntity
import com.example.data.model.ExamEntity
import com.example.data.model.JobShiftEntity
import com.example.data.model.UserProfileEntity
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

sealed class SyncState {
    object Idle : SyncState()
    object Syncing : SyncState()
    data class Success(val message: String, val timestamp: Long = System.currentTimeMillis()) : SyncState()
    data class Error(val errorMessage: String) : SyncState()
}

class SyncManager(private val database: AppDatabase) {

    private val firestore: FirebaseFirestore? by lazy {
        try {
            FirebaseFirestore.getInstance()
        } catch (e: Exception) {
            Log.w("SyncManager", "Firestore initialization: ${e.message}")
            null
        }
    }

    /**
     * Synchronizes all local Deadlines, Exams, and Job Shifts with Cloud Firestore
     * using the student's unique syncKey.
     */
    suspend fun performCloudSync(syncKey: String): Result<String> = withContext(Dispatchers.IO) {
        val cleanKey = syncKey.trim().uppercase()
        if (cleanKey.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Sync Key cannot be empty"))
        }

        try {
            val db = firestore
            if (db == null) {
                // Offline fallback simulation
                database.userProfileDao().updateLastSync(System.currentTimeMillis())
                return@withContext Result.success("Local offline storage ready. (Cloud offline)")
            }

            val docRef = db.collection("student_workspaces").document(cleanKey)

            // 1. Sync Deadlines
            val localDeadlines = database.deadlineDao().getAllForSync()
            val deadlinesCollection = docRef.collection("deadlines")

            // Push local deadlines
            for (item in localDeadlines) {
                val map = hashMapOf(
                    "id" to item.id,
                    "title" to item.title,
                    "courseCode" to item.courseCode,
                    "courseName" to item.courseName,
                    "dueDateEpochMs" to item.dueDateEpochMs,
                    "priority" to item.priority,
                    "status" to item.status,
                    "type" to item.type,
                    "estimatedHours" to item.estimatedHours,
                    "notes" to item.notes,
                    "checklistItems" to item.checklistItems,
                    "submissionPlatform" to item.submissionPlatform,
                    "updatedAtEpochMs" to item.updatedAtEpochMs,
                    "isDeleted" to item.isDeleted
                )
                deadlinesCollection.document(item.id).set(map, SetOptions.merge()).await()
            }

            // Pull remote deadlines
            val remoteDeadlinesSnapshot = deadlinesCollection.get().await()
            for (doc in remoteDeadlinesSnapshot.documents) {
                val data = doc.data ?: continue
                val remoteId = data["id"] as? String ?: doc.id
                val remoteUpdatedAt = (data["updatedAtEpochMs"] as? Number)?.toLong() ?: 0L
                val localItem = database.deadlineDao().getDeadlineById(remoteId)

                if (localItem == null || remoteUpdatedAt > localItem.updatedAtEpochMs) {
                    val entity = DeadlineEntity(
                        id = remoteId,
                        title = data["title"] as? String ?: "Untitled Task",
                        courseCode = data["courseCode"] as? String ?: "",
                        courseName = data["courseName"] as? String ?: "",
                        dueDateEpochMs = (data["dueDateEpochMs"] as? Number)?.toLong() ?: System.currentTimeMillis(),
                        priority = data["priority"] as? String ?: "MEDIUM",
                        status = data["status"] as? String ?: "PENDING",
                        type = data["type"] as? String ?: "ASSIGNMENT",
                        estimatedHours = (data["estimatedHours"] as? Number)?.toDouble() ?: 2.0,
                        notes = data["notes"] as? String ?: "",
                        checklistItems = data["checklistItems"] as? String ?: "",
                        submissionPlatform = data["submissionPlatform"] as? String ?: "Canvas",
                        updatedAtEpochMs = remoteUpdatedAt,
                        isDeleted = data["isDeleted"] as? Boolean ?: false
                    )
                    database.deadlineDao().insertDeadline(entity)
                }
            }

            // 2. Sync Exams
            val localExams = database.examDao().getAllForSync()
            val examsCollection = docRef.collection("exams")

            for (item in localExams) {
                val map = hashMapOf(
                    "id" to item.id,
                    "courseCode" to item.courseCode,
                    "courseName" to item.courseName,
                    "title" to item.title,
                    "examType" to item.examType,
                    "examDateEpochMs" to item.examDateEpochMs,
                    "startTimeString" to item.startTimeString,
                    "endTimeString" to item.endTimeString,
                    "durationMinutes" to item.durationMinutes,
                    "location" to item.location,
                    "seatNumber" to item.seatNumber,
                    "weightagePercent" to item.weightagePercent,
                    "syllabusTopics" to item.syllabusTopics,
                    "studyStatus" to item.studyStatus,
                    "targetScore" to item.targetScore,
                    "notes" to item.notes,
                    "updatedAtEpochMs" to item.updatedAtEpochMs,
                    "isDeleted" to item.isDeleted
                )
                examsCollection.document(item.id).set(map, SetOptions.merge()).await()
            }

            val remoteExamsSnapshot = examsCollection.get().await()
            for (doc in remoteExamsSnapshot.documents) {
                val data = doc.data ?: continue
                val remoteId = data["id"] as? String ?: doc.id
                val remoteUpdatedAt = (data["updatedAtEpochMs"] as? Number)?.toLong() ?: 0L
                val localItem = database.examDao().getExamById(remoteId)

                if (localItem == null || remoteUpdatedAt > localItem.updatedAtEpochMs) {
                    val entity = ExamEntity(
                        id = remoteId,
                        courseCode = data["courseCode"] as? String ?: "",
                        courseName = data["courseName"] as? String ?: "",
                        title = data["title"] as? String ?: "Exam",
                        examType = data["examType"] as? String ?: "MIDTERM",
                        examDateEpochMs = (data["examDateEpochMs"] as? Number)?.toLong() ?: System.currentTimeMillis(),
                        startTimeString = data["startTimeString"] as? String ?: "09:00 AM",
                        endTimeString = data["endTimeString"] as? String ?: "11:00 AM",
                        durationMinutes = (data["durationMinutes"] as? Number)?.toInt() ?: 120,
                        location = data["location"] as? String ?: "",
                        seatNumber = data["seatNumber"] as? String ?: "",
                        weightagePercent = (data["weightagePercent"] as? Number)?.toInt() ?: 20,
                        syllabusTopics = data["syllabusTopics"] as? String ?: "",
                        studyStatus = data["studyStatus"] as? String ?: "NOT_STARTED",
                        targetScore = data["targetScore"] as? String ?: "A",
                        notes = data["notes"] as? String ?: "",
                        updatedAtEpochMs = remoteUpdatedAt,
                        isDeleted = data["isDeleted"] as? Boolean ?: false
                    )
                    database.examDao().insertExam(entity)
                }
            }

            // 3. Sync Shifts
            val localShifts = database.jobShiftDao().getAllForSync()
            val shiftsCollection = docRef.collection("shifts")

            for (item in localShifts) {
                val map = hashMapOf(
                    "id" to item.id,
                    "workplaceName" to item.workplaceName,
                    "roleTitle" to item.roleTitle,
                    "shiftDateEpochMs" to item.shiftDateEpochMs,
                    "startTime" to item.startTime,
                    "endTime" to item.endTime,
                    "durationHours" to item.durationHours,
                    "hourlyWage" to item.hourlyWage,
                    "unpaidBreakMinutes" to item.unpaidBreakMinutes,
                    "status" to item.status,
                    "location" to item.location,
                    "supervisorOrContact" to item.supervisorOrContact,
                    "notes" to item.notes,
                    "updatedAtEpochMs" to item.updatedAtEpochMs,
                    "isDeleted" to item.isDeleted
                )
                shiftsCollection.document(item.id).set(map, SetOptions.merge()).await()
            }

            val remoteShiftsSnapshot = shiftsCollection.get().await()
            for (doc in remoteShiftsSnapshot.documents) {
                val data = doc.data ?: continue
                val remoteId = data["id"] as? String ?: doc.id
                val remoteUpdatedAt = (data["updatedAtEpochMs"] as? Number)?.toLong() ?: 0L
                val localItem = database.jobShiftDao().getShiftById(remoteId)

                if (localItem == null || remoteUpdatedAt > localItem.updatedAtEpochMs) {
                    val entity = JobShiftEntity(
                        id = remoteId,
                        workplaceName = data["workplaceName"] as? String ?: "Workplace",
                        roleTitle = data["roleTitle"] as? String ?: "Staff",
                        shiftDateEpochMs = (data["shiftDateEpochMs"] as? Number)?.toLong() ?: System.currentTimeMillis(),
                        startTime = data["startTime"] as? String ?: "09:00 AM",
                        endTime = data["endTime"] as? String ?: "01:00 PM",
                        durationHours = (data["durationHours"] as? Number)?.toDouble() ?: 4.0,
                        hourlyWage = (data["hourlyWage"] as? Number)?.toDouble() ?: 15.0,
                        unpaidBreakMinutes = (data["unpaidBreakMinutes"] as? Number)?.toInt() ?: 0,
                        status = data["status"] as? String ?: "SCHEDULED",
                        location = data["location"] as? String ?: "",
                        supervisorOrContact = data["supervisorOrContact"] as? String ?: "",
                        notes = data["notes"] as? String ?: "",
                        updatedAtEpochMs = remoteUpdatedAt,
                        isDeleted = data["isDeleted"] as? Boolean ?: false
                    )
                    database.jobShiftDao().insertShift(entity)
                }
            }

            // Update workspace metadata
            docRef.set(
                hashMapOf(
                    "lastActiveEpochMs" to System.currentTimeMillis(),
                    "syncKey" to cleanKey
                ),
                SetOptions.merge()
            ).await()

            database.userProfileDao().updateLastSync(System.currentTimeMillis())

            Result.success("All items successfully synced with cloud ($cleanKey)")
        } catch (e: Exception) {
            Log.e("SyncManager", "Cloud sync exception", e)
            Result.failure(e)
        }
    }

    /**
     * Exports entire workspace to portable JSON string for instant sharing or backup.
     */
    suspend fun exportWorkspaceToJson(): String = withContext(Dispatchers.IO) {
        val root = JSONObject()
        val deadlines = database.deadlineDao().getAllForSync().filter { !it.isDeleted }
        val exams = database.examDao().getAllForSync().filter { !it.isDeleted }
        val shifts = database.jobShiftDao().getAllForSync().filter { !it.isDeleted }
        val profile = database.userProfileDao().getUserProfile()

        root.put("version", 1)
        root.put("exportedAtEpochMs", System.currentTimeMillis())
        root.put("syncKey", profile?.syncKey ?: "CAMPUS-SYNC")

        val deadlinesArray = JSONArray()
        for (d in deadlines) {
            val obj = JSONObject()
            obj.put("id", d.id)
            obj.put("title", d.title)
            obj.put("courseCode", d.courseCode)
            obj.put("courseName", d.courseName)
            obj.put("dueDateEpochMs", d.dueDateEpochMs)
            obj.put("priority", d.priority)
            obj.put("status", d.status)
            obj.put("type", d.type)
            obj.put("estimatedHours", d.estimatedHours)
            obj.put("notes", d.notes)
            obj.put("checklistItems", d.checklistItems)
            obj.put("submissionPlatform", d.submissionPlatform)
            deadlinesArray.put(obj)
        }
        root.put("deadlines", deadlinesArray)

        val examsArray = JSONArray()
        for (e in exams) {
            val obj = JSONObject()
            obj.put("id", e.id)
            obj.put("courseCode", e.courseCode)
            obj.put("courseName", e.courseName)
            obj.put("title", e.title)
            obj.put("examType", e.examType)
            obj.put("examDateEpochMs", e.examDateEpochMs)
            obj.put("startTimeString", e.startTimeString)
            obj.put("endTimeString", e.endTimeString)
            obj.put("durationMinutes", e.durationMinutes)
            obj.put("location", e.location)
            obj.put("seatNumber", e.seatNumber)
            obj.put("weightagePercent", e.weightagePercent)
            obj.put("syllabusTopics", e.syllabusTopics)
            obj.put("studyStatus", e.studyStatus)
            obj.put("targetScore", e.targetScore)
            obj.put("notes", e.notes)
            examsArray.put(obj)
        }
        root.put("exams", examsArray)

        val shiftsArray = JSONArray()
        for (s in shifts) {
            val obj = JSONObject()
            obj.put("id", s.id)
            obj.put("workplaceName", s.workplaceName)
            obj.put("roleTitle", s.roleTitle)
            obj.put("shiftDateEpochMs", s.shiftDateEpochMs)
            obj.put("startTime", s.startTime)
            obj.put("endTime", s.endTime)
            obj.put("durationHours", s.durationHours)
            obj.put("hourlyWage", s.hourlyWage)
            obj.put("unpaidBreakMinutes", s.unpaidBreakMinutes)
            obj.put("status", s.status)
            obj.put("location", s.location)
            obj.put("supervisorOrContact", s.supervisorOrContact)
            obj.put("notes", s.notes)
            shiftsArray.put(obj)
        }
        root.put("shifts", shiftsArray)

        root.toString(2)
    }

    /**
     * Imports workspace data from a JSON string.
     */
    suspend fun importWorkspaceFromJson(jsonString: String): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val root = JSONObject(jsonString)
            var count = 0

            if (root.has("deadlines")) {
                val array = root.getJSONArray("deadlines")
                val list = mutableListOf<DeadlineEntity>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    list.add(
                        DeadlineEntity(
                            id = obj.optString("id", java.util.UUID.randomUUID().toString()),
                            title = obj.getString("title"),
                            courseCode = obj.optString("courseCode", ""),
                            courseName = obj.optString("courseName", ""),
                            dueDateEpochMs = obj.getLong("dueDateEpochMs"),
                            priority = obj.optString("priority", "MEDIUM"),
                            status = obj.optString("status", "PENDING"),
                            type = obj.optString("type", "ASSIGNMENT"),
                            estimatedHours = obj.optDouble("estimatedHours", 2.0),
                            notes = obj.optString("notes", ""),
                            checklistItems = obj.optString("checklistItems", ""),
                            submissionPlatform = obj.optString("submissionPlatform", "Canvas")
                        )
                    )
                }
                database.deadlineDao().insertDeadlines(list)
                count += list.size
            }

            if (root.has("exams")) {
                val array = root.getJSONArray("exams")
                val list = mutableListOf<ExamEntity>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    list.add(
                        ExamEntity(
                            id = obj.optString("id", java.util.UUID.randomUUID().toString()),
                            courseCode = obj.optString("courseCode", ""),
                            courseName = obj.optString("courseName", ""),
                            title = obj.getString("title"),
                            examType = obj.optString("examType", "MIDTERM"),
                            examDateEpochMs = obj.getLong("examDateEpochMs"),
                            startTimeString = obj.optString("startTimeString", "09:00 AM"),
                            endTimeString = obj.optString("endTimeString", "11:00 AM"),
                            durationMinutes = obj.optInt("durationMinutes", 120),
                            location = obj.optString("location", ""),
                            seatNumber = obj.optString("seatNumber", ""),
                            weightagePercent = obj.optInt("weightagePercent", 20),
                            syllabusTopics = obj.optString("syllabusTopics", ""),
                            studyStatus = obj.optString("studyStatus", "NOT_STARTED"),
                            targetScore = obj.optString("targetScore", "A"),
                            notes = obj.optString("notes", "")
                        )
                    )
                }
                database.examDao().insertExams(list)
                count += list.size
            }

            if (root.has("shifts")) {
                val array = root.getJSONArray("shifts")
                val list = mutableListOf<JobShiftEntity>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    list.add(
                        JobShiftEntity(
                            id = obj.optString("id", java.util.UUID.randomUUID().toString()),
                            workplaceName = obj.getString("workplaceName"),
                            roleTitle = obj.optString("roleTitle", "Staff"),
                            shiftDateEpochMs = obj.getLong("shiftDateEpochMs"),
                            startTime = obj.optString("startTime", "09:00 AM"),
                            endTime = obj.optString("endTime", "01:00 PM"),
                            durationHours = obj.optDouble("durationHours", 4.0),
                            hourlyWage = obj.optDouble("hourlyWage", 15.0),
                            unpaidBreakMinutes = obj.optInt("unpaidBreakMinutes", 0),
                            status = obj.optString("status", "SCHEDULED"),
                            location = obj.optString("location", ""),
                            supervisorOrContact = obj.optString("supervisorOrContact", ""),
                            notes = obj.optString("notes", "")
                        )
                    )
                }
                database.jobShiftDao().insertShifts(list)
                count += list.size
            }

            Result.success(count)
        } catch (e: Exception) {
            Log.e("SyncManager", "Import json error", e)
            Result.failure(e)
        }
    }
}
