package com.example.cleanphone

import android.os.Bundle
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.ExistingPeriodicWorkPolicy
import java.util.UUID
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.util.concurrent.TimeUnit
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    val btnClean = findViewById<Button>(R.id.btnClean)
    btnClean.setOnClickListener {
        val constraints = Constraints.Builder()
            .setRequiresCharging(true)
            .setRequiresBatteryNotLow(true)
            .build()
        val request = OneTimeWorkRequestBuilder<CleanCacheWorker>()
            .setInputData(workDataOf("folder" to "images"))
            .setConstraints(constraints)
            .setInitialDelay(5, TimeUnit.SECONDS)
            .build()
        WorkManager.getInstance(this).enqueue(request)
        cleanWorkId = request.id
        WorkManager.getInstance(this)
            .getWorkInfoByIdLiveData(request.id)
            .observe(this) { info ->
                if (info == null) return@observe
                if (info.state == androidx.work.WorkInfo.State.SUCCEEDED) {
                    val deleted = info.outputData.getInt("deleted", 0)
                    val tvResult = findViewById<TextView>(R.id.tvResult)
                    tvResult.text = "$deleted fichiers supprimés"
                }
            }
    }
        val btnCancel = findViewById<Button>(R.id.btnCancel)
        btnCancel.setOnClickListener {
            cleanWorkId?.let { id ->
                WorkManager.getInstance(this)
                    .cancelWorkById(id)
            }
        }
        val weeklyConstraints = Constraints.Builder()
            .setRequiresCharging(true)
            .setRequiresBatteryNotLow(true)
            .build()
        val weeklyRequest =
            PeriodicWorkRequestBuilder<CleanCacheWorker>(7, TimeUnit.DAYS)
                .setInputData(workDataOf("folder" to "images"))
                .setConstraints(weeklyConstraints)
                .build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "WeeklyClean",
            ExistingPeriodicWorkPolicy.KEEP,
            weeklyRequest
        )
    }
    override fun onResume() {
        super.onResume()
        val preferences = getSharedPreferences("CleanPhonePrefs", MODE_PRIVATE)
        val result = preferences.getString("last_result", "aucun")
        val tvResult = findViewById<TextView>(R.id.tvResult)
        tvResult.text = "Dernier nettoyage : $result"
    }
    private var cleanWorkId: UUID? = null
}