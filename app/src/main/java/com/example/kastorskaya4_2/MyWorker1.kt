package com.example.kastorskaya4_2

import android.content.Context
import android.util.Log
import androidx.work.Worker
import androidx.work.WorkerParameters

class MyWorker1(context: Context, params: WorkerParameters) : Worker(context, params) {

    override fun doWork(): Result {
        Log.d("WORKER_TAG", "Задача 1 началась")
        try {
            Thread.sleep(3000)
        } catch (e: InterruptedException) {
            e.printStackTrace()
            return Result.failure()
        }
        Log.d("WORKER_TAG", "Задача 1 завершена")
        return Result.success()
    }
}