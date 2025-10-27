package com.procedure.mobile1.event

interface WebSocketEventHandler {
    fun onMessageReceived(message: String)
}