package com.procedure.mobile

import android.app.Application
import android.util.Log
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.procedure.mobile.tobe.network.SendQueueManager

class AppX : Application(), DefaultLifecycleObserver {

    var isAppInBackground = false

    private val TAG: String = "Appx"

    override fun onCreate() {
        super<Application>.onCreate()
        // ProcessLifecycleOwner를 통해 Lifecycle 상태 감지
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)

        //SendQueueManager.init(this)
    }

    override fun onStart(owner: LifecycleOwner) {
        // 앱이 Foreground로 전환
        isAppInBackground = false
        Log.w(TAG,"Application onStart")
    }

    override fun onStop(owner: LifecycleOwner) {
        // 앱이 Background로 전환
        isAppInBackground = true
        Log.w(TAG,"Application onStop")
    }
}