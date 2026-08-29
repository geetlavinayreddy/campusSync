package com.example.data.repository

import android.net.Uri
import android.util.Log
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import java.util.UUID

class StorageRepository {
    private val storage: FirebaseStorage? = try {
        FirebaseStorage.getInstance()
    } catch (e: Throwable) {
        Log.w("StorageRepository", "FirebaseStorage not available: ${e.message}")
        null
    }

    suspend fun uploadImage(uri: Uri): String {
        val st = storage
        if (st == null) {
            return uri.toString()
        }
        return try {
            val fileName = UUID.randomUUID().toString()
            val ref = st.reference.child("chat_images/$fileName")
            ref.putFile(uri).await()
            ref.downloadUrl.await().toString()
        } catch (e: Throwable) {
            Log.w("StorageRepository", "Image upload handled with local URI fallback: ${e.message}")
            uri.toString()
        }
    }

    suspend fun uploadVideo(uri: Uri, onProgress: (Float) -> Unit = {}): String {
        val st = storage
        if (st == null) {
            onProgress(1.0f)
            return uri.toString()
        }
        return try {
            val fileName = "reel_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(8)}.mp4"
            val ref = st.reference.child("reels_videos/$fileName")
            val uploadTask = ref.putFile(uri)
            
            uploadTask.addOnProgressListener { taskSnapshot ->
                if (taskSnapshot.totalByteCount > 0) {
                    val progress = (taskSnapshot.bytesTransferred.toDouble() / taskSnapshot.totalByteCount.toDouble()).toFloat()
                    onProgress(progress)
                }
            }
            
            uploadTask.await()
            val downloadUrl = ref.downloadUrl.await().toString()
            onProgress(1.0f)
            downloadUrl
        } catch (e: Throwable) {
            Log.w("StorageRepository", "Video upload handled with local URI fallback: ${e.message}")
            onProgress(1.0f)
            uri.toString()
        }
    }
}
