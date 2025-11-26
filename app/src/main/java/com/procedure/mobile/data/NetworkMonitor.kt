package com.procedure.mobile.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.lifecycle.MutableLiveData

class NetworkMonitor(
    private val context: Context,
    private val onChanged: (Boolean) -> Unit
) : ConnectivityManager.NetworkCallback() {
    enum class NETWORK_STATUS{
        connected,
        disconnected
    }

    companion object {
        val changeNetworkStatus = MutableLiveData<NETWORK_STATUS>(NETWORK_STATUS.disconnected)
    }

    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    fun register() {
        val request = NetworkRequest.Builder().build()
        connectivityManager.registerNetworkCallback(request, this)
        // 초기 상태 전달
        onChanged(isNetworkAvailable())
        val networkStatus = if (isNetworkAvailable()) NETWORK_STATUS.connected else NETWORK_STATUS.disconnected
        changeNetworkStatus.postValue(networkStatus)
    }

    fun unregister() {
        connectivityManager.unregisterNetworkCallback(this)
    }

    override fun onAvailable(network: Network) {
        onChanged(true)
        changeNetworkStatus.postValue(NETWORK_STATUS.connected)
    }

    override fun onLost(network: Network) {
        onChanged(false)
        changeNetworkStatus.postValue(NETWORK_STATUS.disconnected)
    }

    private fun isNetworkAvailable(): Boolean {
        val network = connectivityManager.activeNetwork ?: return false
        val caps = connectivityManager.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}