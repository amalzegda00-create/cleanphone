package com.example.cleanphone
import android.content.Context
import android.util.Log
import androidx.work.Worker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
class CleanCacheWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    override fun doWork(): Result {

        val folder = inputData.getString("folder")
            ?: return Result.failure()

        val deleted = (10..50).random()

        Thread.sleep(deleted * 100L)

        val message = "$deleted fichiers supprimés"

        Log.d("CleanPhone", message)

        val preferences = applicationContext
            .getSharedPreferences("CleanPhonePrefs", Context.MODE_PRIVATE)

        preferences.edit()
            .putString("last_result", message)
            .apply()

        return Result.success(
            workDataOf("deleted" to deleted)
        )
    }
}
