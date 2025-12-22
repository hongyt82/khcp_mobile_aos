package com.procedure.mobile.apiTest

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.procedure.mobile.apiTest.api.data.DOLoginResult
import java.util.UUID

class DOMainViewModel : ViewModel(){
    val tabs = MutableLiveData<MutableList<TabItem>>(mutableListOf())
    val selectedTabIndex = MutableLiveData(0)
    var loginInfo: DOLoginResult? = null

    // Fragment 캐시
    private val fragmentCache = mutableMapOf<String, DOTabLayoutContainerFragment>()

    private var tabId = 0L

    fun addTab(): Int {
        val newTab = TabItem(
            title = "Tab ${tabs.value!!.size + 1}",
            fragment = createSubFragment()
        )

        tabs.value!!.add(newTab)
        tabs.postValue(tabs.value)
        selectedTabIndex.postValue(tabs.value!!.size - 1)

        // 캐시에 저장
        fragmentCache[newTab.id] = newTab.fragment

        return tabs.value!!.size - 1
    }

    fun getFragment(tabId: String): DOTabLayoutContainerFragment? {
        return fragmentCache[tabId]
    }

    fun removeTab(index: Int) {
        if (tabs.value!!.isEmpty()) return

        val removedTab = tabs.value!!.removeAt(index)
        fragmentCache.remove(removedTab.id)
        tabs.postValue(tabs.value!!)

        val newIndex = if (index > 0) index - 1 else 0
        selectedTabIndex.postValue(newIndex)
    }

    private fun createSubFragment(): DOTabLayoutContainerFragment{
        val fragment = DOTabLayoutContainerFragment()
        fragment.loginInfo = loginInfo!!
        return fragment
    }
}

data class TabItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "탭",
    val fragment: DOTabLayoutContainerFragment
)