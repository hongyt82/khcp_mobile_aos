package com.procedure.mobile.apiTest

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.addCallback
import androidx.fragment.app.Fragment
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModelProvider
import com.procedure.mobile.R
import com.procedure.mobile.activity.singleTest.SingleMainViewModel
import com.procedure.mobile.apiTest.api.data.DOLoginResult
import com.procedure.mobile.databinding.FragmentDoTabLayoutContainerBinding
import com.procedure.mobile.fragment.PdfViewerFragment
import java.io.File

class DOTabLayoutContainerFragment : Fragment(){
    lateinit var loginInfo: DOLoginResult
    private lateinit var binding: FragmentDoTabLayoutContainerBinding
    lateinit var viewModel: DOTabLayoutContainerViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel = ViewModelProvider(this).get(DOTabLayoutContainerViewModel::class.java)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentDoTabLayoutContainerBinding.inflate(inflater, container, false)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

        // 초기 로드
        initTabListFragment()

        viewModel.eventOpenDocument.observe(viewLifecycleOwner) { file ->
            loadPdfViewer(file)
        }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner) {
            handleBackPressed()
        }

        return binding.root
    }

    fun initTabListFragment() {
        val fm = childFragmentManager
        val trans = fm.beginTransaction()

        viewModel.pdfListFragment = DOPdfListFragment.newInstance("TabList", loginInfo)
        viewModel.pdfListFragment.setEventOpenDocument(viewModel.eventOpenDocument)

        trans.add(R.id.containerLayout, viewModel.pdfListFragment, "TabList")

        trans.show(viewModel.pdfListFragment)
        trans.commitNowAllowingStateLoss()
    }

    /** ---------------------------
     *  TabListFragment 표시
     *  --------------------------- */
    fun loadTabListFragment() {
        val fm = childFragmentManager
        val trans = fm.beginTransaction()

        // PDF가 떠 있다면 hide
        viewModel.pdfViewerFragment?.let { trans.hide(it) }

        // 리스트 show
        trans.show(viewModel.pdfListFragment)
        trans.commitNowAllowingStateLoss()
    }

    /** ---------------------------
     *  PdfViewerFragment 표시
     *  --------------------------- */
    fun loadPdfViewer(file: File) {
        val fm = childFragmentManager
        val trans = fm.beginTransaction()

        if (viewModel.pdfViewerFragment == null) {
            viewModel.pdfViewerFragment = PdfViewerFragment() //.newInstance(pdfPath)

            viewModel.pdfViewerFragment?.viewLifecycleOwnerLiveData?.observe(viewLifecycleOwner) { viewLifecycleOwner ->
                if (viewLifecycleOwner != null) {
                    val model = SingleMainViewModel()
                    viewModel.pdfViewerFragment?.loadPdfFile(
                        model.pdfPath,
                        model.pdfPassword,
                        model.controlsJsonPath,
                        model.constraintsJsonPath)
                }
            }

            trans.add(R.id.containerLayout, viewModel.pdfViewerFragment!!, "PdfViewer")
        } else {
            //viewModel.pdfViewerFragment?.updatePdf(pdfPath) // 이미 존재하면 내용 변경 처리
        }

        // 리스트 숨기기
        viewModel.pdfListFragment.let { trans.hide(it) }

        // PDF show
        trans.show( viewModel.pdfViewerFragment!!)
        trans.commitNowAllowingStateLoss()
    }

    /** ---------------------------
     *  뒤로 가기 처리
     *  PdfViewer → TabList로 전환
     *  --------------------------- */
    fun handleBackPressed(): Boolean {
        val isPdfVisible = viewModel.pdfViewerFragment?.isVisible == true

        return if (isPdfVisible) {
            loadTabListFragment()
            true
       // } else if(viewModel.pdfListFragment.handleBackPressed()){
       //     true
        } else {
            showDialogAskFinish()
            true
        }
    }

    fun updateGridColumns(screenWidth: Int){
        if (::viewModel.isInitialized) {
            //viewModel.pdfListFragment.updateGridColumns(screenWidth)
        }
    }

    fun showDialogAskFinish(){
        val dialog = AlertDialog.Builder(context)
            .setTitle("알림")
            .setMessage("프로그램을 종료하겠습니까?")
            .setPositiveButton("확인") { _, _ ->
                requireActivity().finish()
            }
            .setNegativeButton("취소", null)
            .create()
        dialog.show()
    }
}