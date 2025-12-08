package com.procedure.mobile.activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.ViewModelProvider
import com.procedure.mobile.R
import com.procedure.mobile.data.NetworkMonitor
import com.procedure.mobile.databinding.ActivityMainBinding
import com.procedure.mobile.fragment.tab_layout.TabLayoutFragment
import com.procedure.mobile.network.SendQueueManager

class MainActivity : AppCompatActivity(){
    private lateinit var binding : ActivityMainBinding
    private lateinit var model: MainViewModel
    private lateinit var networkMonitor: NetworkMonitor

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = DataBindingUtil.setContentView(this, R.layout.activity_main)
        model = ViewModelProvider(this).get(MainViewModel::class.java)
        binding.viewModel = model
        binding.lifecycleOwner = this

        SendQueueManager.getInstance(this)

        loadTabList()

        networkMonitor = NetworkMonitor(this) { isConnected ->
            updateNetworkStatusIcon(isConnected)
        }

        networkMonitor.register()
    }

    override fun onDestroy() {
        super.onDestroy()
        networkMonitor.unregister()
    }

    fun loadTabList(){
        val tabList = supportFragmentManager.findFragmentById(R.id.containerFragment) as TabLayoutFragment
    }

    private fun updateNetworkStatusIcon(isConnected: Boolean) {
        if (isConnected) {
            // 네트워크 연결됨 아이콘
            //imgStatus.setImageResource(R.drawable.ic_network_ok)
        } else {
            // 네트워크 끊김 아이콘
            //imgStatus.setImageResource(R.drawable.ic_network_error)
        }
    }
}