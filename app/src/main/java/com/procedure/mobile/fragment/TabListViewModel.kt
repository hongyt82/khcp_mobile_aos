package com.procedure.mobile.fragment

import android.content.Context
import androidx.fragment.app.Fragment
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.procedure.mobile.list.ListFormNoteFragment
import com.procedure.mobile.list.PeriodListCompleteFragment

class TabListViewModel : ViewModel() {
    val tabNames = MutableLiveData<List<String>>()
    val selectedTab = MutableLiveData<Int>()

    // 화면 전환 요청 (Fragment 전환 용)
    val changeFragmentEvent = MutableLiveData<Fragment>()

    fun loadTabs(onlyCheckMode: Boolean) {
        if (onlyCheckMode) {
            tabNames.value = listOf("대시보드", "점검지A(DB화)", "점검지B(필기)")
        } else {
            tabNames.value = listOf("대시보드", "시험진행", "시험결과", "점검지A(DB화)", "점검지B(필기)")
        }
    }

    fun onTabSelected(position: Int, parentTag: String?) {
        selectedTab.value = position
        changeFragmentEvent.value = getFragmentForPosition(position, parentTag)
    }

    private fun getFragmentForPosition(position: Int, tag: String?): Fragment {
        return when (tabNames.value?.size) {
            3 -> when (position) {
                0 -> DashboardFragment.newInstance(tag ?: "")
                1 -> ListCheckFormTypeFragment.newInstance(tag ?: "")
                2 -> ListFormNoteFragment.newInstance(tag ?: "")
                else -> throw IllegalStateException()
            }
            5 -> when (position) {
                0 -> DashboardFragment.newInstance(tag ?: "")
                1 -> PeriodListFragment.newInstance(tag ?: "")
                2 -> PeriodListCompleteFragment.newInstance(tag ?: "")
                3 -> ListCheckFormTypeFragment.newInstance(tag ?: "")
                4 -> ListFormNoteFragment.newInstance(tag ?: "")
                else -> throw IllegalStateException()
            }
            else -> throw IllegalStateException()
        }
    }
}