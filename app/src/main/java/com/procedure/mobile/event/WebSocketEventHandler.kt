package com.procedure.mobile.event

interface WebSocketEventHandler {
    fun onMessageReceived(message: String)
}