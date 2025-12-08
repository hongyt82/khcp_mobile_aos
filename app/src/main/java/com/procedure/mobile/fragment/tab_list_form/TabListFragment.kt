package com.procedure.mobile.fragment.tab_list_form

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.tabs.TabLayout
import com.procedure.mobile.R
import com.procedure.mobile.databinding.FragmentTabListBinding
import com.procedure.mobile.onlyCheckMode

class TabListFragment : Fragment() {

    private lateinit var binding: FragmentTabListBinding
    private lateinit var viewModel: TabListViewModel
    private var parentTag: String? = null

    companion object {
        fun newInstance(tag: String): TabListFragment {
            val fragment = TabListFragment()
            fragment.arguments = Bundle().apply { putString("tag", tag) }
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        parentTag = arguments?.getString("tag")
        viewModel = ViewModelProvider(this)[TabListViewModel::class.java]
        viewModel.loadTabs(onlyCheckMode)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_tab_list, container, false)
        binding.lifecycleOwner = viewLifecycleOwner
        binding.viewModel = viewModel
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        // 1) Tab 목록 적용
        viewModel.tabNames.observe(viewLifecycleOwner) { list ->
            binding.tabs.removeAllTabs()
            list.forEach { name ->
                binding.tabs.addTab(binding.tabs.newTab().setText(name))
            }
        }

        // 2) 탭 선택 → ViewModel에 전달
        binding.tabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                tab?.let { viewModel.onTabSelected(it.position, parentTag) }
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        // 3) ViewModel이 내보낸 화면 전환 이벤트 처리
        viewModel.changeFragmentEvent.observe(viewLifecycleOwner) { fragment ->
            replaceChildFragment(fragment)
        }
    }

    private fun replaceChildFragment(fragment: Fragment) {
        childFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commitAllowingStateLoss()
    }
}