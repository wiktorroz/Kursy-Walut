package com.example.myapplication.networking

import kotlinx.coroutines.flow.MutableStateFlow
import java.net.InetSocketAddress
import java.net.Socket

class InternetConnectionHelper {
    companion object {
        // Default to true to avoid blocking the first request if the check is slow
        var isConnected: MutableStateFlow<Boolean> = MutableStateFlow(true)

        fun checkConnection(): Boolean {
            return try {
                // Try to connect to a common port on a reliable host
                val socket = Socket()
                socket.connect(InetSocketAddress("1.1.1.1", 53), 1500)
                socket.close()
                isConnected.value = true
                true
            } catch (e: Exception) {
                try {
                    // Fallback to a different host/port if the first one fails
                    val socket = Socket()
                    socket.connect(InetSocketAddress("www.google.com", 80), 1500)
                    socket.close()
                    isConnected.value = true
                    true
                } catch (e2: Exception) {
                    // Only set to false if both fail
                    // We don't set it to false immediately to avoid flickering
                    isConnected.value = false
                    false
                }
            }
        }
    }
}