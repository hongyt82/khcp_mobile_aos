package com.daon.pdf_frame.common

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.daon.pdf_frame.data.ChatItem
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ChattingViewModel : ViewModel() {

    // 입력 텍스트
    val editText = MutableLiveData("")

    // 채팅 리스트
    private val _chatItems = MutableLiveData<List<ChatItem>>(emptyList())
    val chatItems: LiveData<List<ChatItem>> = _chatItems

    // 닫기 이벤트 (Single Event)
    private val _closeEvent = MutableLiveData<Unit>()
    val closeEvent: LiveData<Unit> = _closeEvent

    private val _sendEvent = MutableLiveData<ChatItem>()
    val sendEvent: LiveData<ChatItem> = _sendEvent

    fun onClickedClose() {
        _closeEvent.value = Unit
    }

    fun onClickedSend() {
        val text = editText.value.orEmpty()
        if (text.isBlank()) return

        val newItem = ChatItem.Message(
            id = "",
            name = "Me",
            message = text,
            time = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                .format(Date())
        )


        _sendEvent.postValue(newItem)

        editText.value = ""
    }

    fun addChatMessage(newItem: ChatItem.Message){
        _chatItems.value = _chatItems.value.orEmpty() + newItem
    }

    fun addMemberEvent(newItem: ChatItem.MemberEvent) {
        _chatItems.value = _chatItems.value.orEmpty() + newItem
    }
}

