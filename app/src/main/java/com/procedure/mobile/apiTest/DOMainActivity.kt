package com.procedure.mobile.apiTest

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import com.google.android.material.tabs.TabLayout
import com.procedure.mobile.R
import com.procedure.mobile.apiTest.api.data.DOLoginResult
import com.procedure.mobile.data.GlobalData
import com.procedure.mobile.data.NetworkMonitor
import com.procedure.mobile.data.TokenManager
import com.procedure.mobile.databinding.ActivityDoMainBinding

class DOMainActivity : AppCompatActivity() {
    private lateinit var binding : ActivityDoMainBinding
    private lateinit var networkMonitor: NetworkMonitor
    private val viewModel = DOMainViewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel.loginInfo =  if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra("result_info", DOLoginResult::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra("result_info")
        }

        binding = DataBindingUtil.setContentView(this, R.layout.activity_do_main)
        binding.viewModel = viewModel
        binding.lifecycleOwner = this

        networkMonitor = NetworkMonitor(this) { isConnected ->
            updateNetworkStatusIcon(isConnected)
        }

        TokenManager.init(this)
        TokenManager.saveTokens(viewModel.loginInfo?.accessToken ?: "", viewModel.loginInfo?.refreshToken ?: "")

        setupObservers()
        setupAddTabButton()

        viewModel.addTab()
    }

    private fun setupObservers() {
        viewModel.tabs.observe(this) { tabs ->
            binding.tabLayout.removeAllTabs()
            tabs.forEachIndexed { index, tabItem ->
                val tab = binding.tabLayout.newTab()
                tab.customView = createTabView(tabItem, index)
                binding.tabLayout.addTab(tab)
            }
        }

        viewModel.selectedTabIndex.observe(this) { index ->
            showSelectedTabFragment(index)
        }

        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                val tabView = tab.customView
                tabView?.findViewById<TextView>(R.id.tab_title)?.setTextColor(Color.BLACK)
                viewModel.selectedTabIndex.postValue(tab.position)
            }

            override fun onTabUnselected(tab: TabLayout.Tab) {
                val tabView = tab.customView
                tabView?.findViewById<TextView>(R.id.tab_title)?.setTextColor(Color.GRAY)
            }

            override fun onTabReselected(tab: TabLayout.Tab) {}
        })
    }

    private fun setupAddTabButton() {
        binding.btnAddTab.setOnClickListener {
            val newIndex = viewModel.addTab()
            binding.tabLayout.getTabAt(newIndex)?.select()
        }
    }

    private fun createTabView(tabItem: TabItem, index: Int): View {
        val tabView = layoutInflater.inflate(R.layout.daon_tab, null)
        val titleView = tabView.findViewById<TextView>(R.id.tab_title)
        val btnClose = tabView.findViewById<ImageButton>(R.id.btn_close_tab)

        if  (index == 0){
            btnClose.visibility = View.GONE
        }

        titleView.text = tabItem.title

        btnClose.setOnClickListener {
            viewModel.removeTab(index)
        }

        return tabView
    }

    fun showSelectedTabFragment(tabIndex: Int) {
        val tab = viewModel.tabs.value!![tabIndex]
        val fragment = viewModel.getFragment(tab.id) ?: tab.fragment

        // replace 대신 show/hide 방식으로 기존 Fragment 재사용
        val transaction = supportFragmentManager.beginTransaction()

        // 이미 추가된 Fragment는 hide
        viewModel.tabs.value!!.forEach {
            val frag = viewModel.getFragment(it.id)
            if (frag != null && frag.isAdded) transaction.hide(frag)
        }

        if (fragment.isAdded) {
            transaction.show(fragment)
        } else {
            transaction.add(R.id.fragmentContainer, fragment, tab.id)
        }

        transaction.commitAllowingStateLoss()
    }

    private fun updateNetworkStatusIcon(isConnected: Boolean) {
        if (isConnected) {
            // 네트워크 연결됨 아이콘
            GlobalData.networkStatusResource.value = 0
        } else {
            // 네트워크 끊김 아이콘
            GlobalData.networkStatusResource.value = R.drawable.ic_disconnect
        }
    }
}