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
    private lateinit var binding: FragmentDoTabLayoutContainerBinding
    lateinit var viewModel: DOTabLayoutContainerViewModel

    companion object {
        fun newInstance(): DOTabLayoutContainerFragment {
            return DOTabLayoutContainerFragment()
        }
    }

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

        viewModel.eventOpenDocument.observe(viewLifecycleOwner) { docinfo ->
            loadPdfViewer(docinfo)
        }

        viewModel.eventUploadedOverlayJson.observe(viewLifecycleOwner) { success ->
            if (success) {
                loadTabListFragment()
            }
        }

        return binding.root
    }

    fun initTabListFragment() {
        val fm = childFragmentManager
        val trans = fm.beginTransaction()

        viewModel.pdfListFragment = DOPdfListFragment.newInstance("TabList")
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
        viewModel.pdfViewerFragment?.let { fragment ->
            trans.remove(fragment)
        }
        viewModel.pdfViewerFragment = null

        // 리스트 show
        trans.show(viewModel.pdfListFragment)
        trans.commitNowAllowingStateLoss()
    }

    /** ---------------------------
     *  PdfViewerFragment 표시
     *  --------------------------- */
    fun loadPdfViewer(openDocInfo: DOOpenDocumentInfo) {
        val fm = childFragmentManager
        val trans = fm.beginTransaction()

        //if (viewModel.pdfViewerFragment == null) {
            viewModel.pdfViewerFragment = PdfViewerFragment() //.newInstance(pdfPath)

            viewModel.pdfViewerFragment?.viewLifecycleOwnerLiveData?.observe(viewLifecycleOwner) { viewLifecycleOwner ->
                if (viewLifecycleOwner != null) {
                    //val model = SingleMainViewModel()
                    viewModel.pdfViewerFragment?.loadPdfFile(
                        openDocInfo,
                        null,
                        null,
                        null
                    )
                }
            }

        viewModel.pdfViewerFragment?.eventUploadedOverlayJson = viewModel.eventUploadedOverlayJson



        trans.add(R.id.containerLayout, viewModel.pdfViewerFragment!!, "PdfViewer")
        //} else {
        //    viewModel.pdfViewerFragment?.updatePdfFile(file.path) // 이미 존재하면 내용 변경 처리
        //}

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
            showDialogSaveDoc()
            true
        } else {
            false
        }
    }

    fun showDialogSaveDoc(){
        val dialog = AlertDialog.Builder(context)
            .setTitle("알림")
            .setMessage("문서를 저장하시겠습니까?")
            .setPositiveButton("저장") { _, _ ->
                viewModel.pdfViewerFragment?.uploadOverlayJson()
            }
            .setNegativeButton("취소"){ _, _ ->
                loadTabListFragment()
            }
            .create()
        dialog.show()

    }

    fun updateGridColumns(screenWidth: Int){
        if (::viewModel.isInitialized) {
            //viewModel.pdfListFragment.updateGridColumns(screenWidth)
        }
    }
}