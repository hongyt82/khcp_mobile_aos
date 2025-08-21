package com.procedure.mobile.layout

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentTransaction
import com.google.android.material.tabs.TabLayout
import com.procedure.mobile.MasterActivity
import com.procedure.mobile.R
import com.procedure.mobile.list.DashboardFragment
import com.procedure.mobile.list.ListCheckFormTypeFragment
import com.procedure.mobile.list.ListCheckFragment
import com.procedure.mobile.list.ListFormNoteFragment
import com.procedure.mobile.list.PeriodListCompleteFragment
import com.procedure.mobile.list.PeriodListFragment
import com.procedure.mobile.onlyCheckMode

class TabListFragment : Fragment() {
    private lateinit var tabLayout: TabLayout
    var activeFragment: Fragment? = null
    private var parentTag: String? = null
    var isLeft: Boolean? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_tab_list, container, false)
        tabLayout = view.findViewById(R.id.tabs)
        parentTag = arguments?.getString("tag")
        isLeft = arguments?.getBoolean("isLeft") ?: true

        setupTabs()

        TabStatusManager.getElementByParentTag(parentTag ?: "")?.let {
            val tabPosition = it.tabPosition
            if (tabPosition != null) {
                tabLayout.getTabAt(tabPosition)?.select()
            } else {
                tabLayout.getTabAt(0)?.select()
            }
        } ?: run {
            tabLayout.getTabAt(0)?.select()
        }

        return view
    }

    private fun setupTabs() {
        var tabs = listOf("대시보드", "시험진행", "시험결과", "점검지A(DB화)", "점검지B(필기)")
        if (onlyCheckMode) {
            tabs = listOf("대시보드", "점검지A(DB화)", "점검지B(필기)")
        }

        tabs.forEach { tabLayout.addTab(tabLayout.newTab().setText(it)) }

        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                TabStatusManager.getElementByParentTag(parentTag ?: "")?.let {
                    if(it.tabPosition == tab.position) {
                        it.formType?.let { formType ->
                            if (formType.isNotEmpty()) {
                                val fragment = ListCheckFormTypeFragment.newInstance(it.isLeft, it.parentTag)
                                setFragment(fragment)
                            }
                        }
                    }
                    else {
                        TabStatusManager.setElement(
                            parentTag ?: "",
                            isLeft!!,
                            tab.position
                        )

                        val position = tab.position
                        val fragment = getFragmentForPosition(position)
                        setFragment(fragment)
                    }
                } ?: run {
                    TabStatusManager.setElement(
                        parentTag ?: "",
                        isLeft!!,
                        tab.position
                    )

                    val position = tab.position
                    val fragment = getFragmentForPosition(position)
                    setFragment(fragment)
                }
            }

            override fun onTabUnselected(tab: TabLayout.Tab) {

            }

            override fun onTabReselected(tab: TabLayout.Tab) {
                val position = tab.position

                val tabStatus = TabStatusManager.getElementByParentTag(parentTag ?: "")

                if (tabStatus == null) {
                    TabStatusManager.setElement(
                        parentTag ?: "",
                        isLeft!!,
                        tab.position
                    )
                } else {
                    if (tabStatus.parentTag == parentTag && tabStatus.isLeft == isLeft && tabStatus.tabPosition == null) {
                        TabStatusManager.setElement(
                            parentTag ?: "",
                            isLeft!!,
                            tab.position
                        )
                    } else {
                        if (activeFragment is ListCheckFragment || activeFragment is ListCheckFormTypeFragment) {
                            TabStatusManager.setElement(
                                parentTag ?: "",
                                isLeft!!,
                                tab.position
                            )
                        } else {
                            TabStatusManager.printAllElements()
                            TabStatusManager.setElement(
                                parentTag ?: "",
                                isLeft!!,
                                tab.position,
                                formType = tabStatus.formType
                            )
                        }
                    }
                }

                val fragment = getFragmentForPosition(position)
                setFragment(fragment)
            }
        })
    }

    private fun getFragmentForPosition(position: Int): Fragment {
        if (onlyCheckMode) {
            return when (position) {
                0 -> DashboardFragment.newInstance(isLeft!!, parentTag ?: "")
                1 -> ListCheckFormTypeFragment.newInstance(isLeft!!, parentTag ?: "")
                2 -> ListFormNoteFragment.newInstance(isLeft!!, parentTag ?: "")
                else -> throw IllegalStateException("Unexpected position $position")
            }
        } else {
            return when (position) {
                0 -> DashboardFragment.newInstance(isLeft!!, parentTag ?: "")
                1 -> PeriodListFragment.newInstance(isLeft!!, parentTag ?: "")
                2 -> PeriodListCompleteFragment.newInstance(isLeft!!, parentTag ?: "")
                3 -> ListCheckFormTypeFragment.newInstance(isLeft!!, parentTag ?: "")
                4 -> ListFormNoteFragment.newInstance(isLeft!!, parentTag ?: "")
                else -> throw IllegalStateException("Unexpected position $position")
            }
        }
    }

    fun setFragment(fragment: Fragment) {
        val transaction = childFragmentManager.beginTransaction()
        activeFragment?.let { transaction.hide(it) }
        if (!fragment.isAdded) {
            transaction.add(
                R.id.fragment_container,
                fragment
            )
        } else {
            transaction.show(fragment)
        }
        transaction.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_FADE)
        transaction.commit()
        activeFragment = fragment

        (activity as MasterActivity).setMenuMode(isLeft!!, fragment)
    }

    companion object {
        fun newInstance(isLeft: Boolean, tag: String): TabListFragment {
            val fragment = TabListFragment()
            val args = Bundle()
            args.putString("tag", tag)
            args.putBoolean("isLeft", isLeft)
            fragment.arguments = args
            return fragment
        }
    }
}