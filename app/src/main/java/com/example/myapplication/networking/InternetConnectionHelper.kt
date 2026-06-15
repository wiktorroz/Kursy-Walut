package com.example.myapplication.networking

import kotlinx.coroutines.flow.MutableStateFlow

class InternetConnectionHelper {
    companion object {
        var isConnected: MutableStateFlow<Boolean> = MutableStateFlow(false)
        fun checkConnection(): Boolean{
            try{
                val socket = java.net.Socket()
                socket.connect(java.net.InetSocketAddress("8.8.8.8", 53), 1500)
                socket.close()
            }
            catch (_: Exception) {
                isConnected.value = false
                return false
            }
            isConnected.value = true
            return true
        }
    }
}