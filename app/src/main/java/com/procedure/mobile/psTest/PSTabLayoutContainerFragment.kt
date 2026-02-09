package com.procedure.mobile.psTest

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.View.GONE
import android.view.View.VISIBLE
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.daon.pdf_frame.data.LOG_NETWORK_STATUS
import com.daon.pdf_frame.data.NETWORK_STATUS
import com.daon.pdf_frame.data.USER_PERMISSION
import com.daon.pdf_frame.fragment.PdfViewerFragment
import com.procedure.mobile.R
import com.procedure.mobile.apiTest.DOOpenDocumentInfo
import com.procedure.mobile.apiTest.DOPdfListFragment
import com.procedure.mobile.apiTest.DOTabLayoutContainerFragment
import com.procedure.mobile.apiTest.DOTabLayoutContainerViewModel
import com.procedure.mobile.apiTest.api.data.saveFile
import com.procedure.mobile.apiTest.api.data.toOverlayInfo
import com.procedure.mobile.apiTest.api.repository.DOApiPdfTabLayoutContainerViewModelFactory
import com.procedure.mobile.databinding.FragmentDoTabLayoutContainerBinding
import com.procedure.mobile.databinding.FragmentPsTabLayoutContainerBinding
import com.procedure.mobile.network.NetworkMonitor
import com.procedure.mobile.network.SendQueueManager
import kotlin.getValue

class PSTabLayoutContainerFragment : Fragment(){
    private lateinit var binding: FragmentPsTabLayoutContainerBinding
    private val viewModel = PSTabLayoutContainerViewModel()

    private var userPermission: USER_PERMISSION = USER_PERMISSION.viewer

    companion object {
        fun newInstance(): PSTabLayoutContainerFragment {
            return PSTabLayoutContainerFragment()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentPsTabLayoutContainerBinding.inflate(inflater, container, false)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

        // 초기 로드
        initTabListFragment()
        initObserver()

        return binding.root
    }

    private fun initObserver(){
        viewModel.eventOpenDocument.observe(viewLifecycleOwner) { docinfo ->
            loadPdfViewer(docinfo)
        }

        viewModel.eventUploadedOverlayJson.observe(viewLifecycleOwner) { success ->
            if (success) {
                loadTabListFragment()
            }
        }

        viewModel.eventUploadedOverlayJson.observe(viewLifecycleOwner) { success->
            if (success) loadTabListFragment()
        }

        viewModel.eventErrorMessage.observe(viewLifecycleOwner){ message ->
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
        }

        SendQueueManager.chageSendQueueStatus.observe(viewLifecycleOwner) { status ->
            when (status) {
                SendQueueManager.SEND_QUEUE_STATUS.done ->{
                    viewModel.pdfViewerFragment?.setLogSendStatus(LOG_NETWORK_STATUS.complated)
                }
                SendQueueManager.SEND_QUEUE_STATUS.sending -> {
                    viewModel.pdfViewerFragment?.setLogSendStatus(LOG_NETWORK_STATUS.sending)
                }
                else -> {
                    viewModel.pdfViewerFragment?.setLogSendStatus(LOG_NETWORK_STATUS.faileSend)
                }
            }
        }

        NetworkMonitor.changeNetworkStatus.observe(viewLifecycleOwner) { status ->
            when (status) {
                NetworkMonitor.NETWORK_STATUS.connected -> {
                    viewModel.pdfViewerFragment?.setNetworkStatus(NETWORK_STATUS.connected)
                }
                NetworkMonitor.NETWORK_STATUS.disconnected -> {
                    viewModel.pdfViewerFragment?.setNetworkStatus(NETWORK_STATUS.disconnected)
                }
            }
        }
    }

    private fun initTabListFragment() {
        val fm = childFragmentManager
        val trans = fm.beginTransaction()

        viewModel.pdfListFragment = PSPdfListFragment.newInstance("TabList")
        viewModel.pdfListFragment.setEventOpenDocument(viewModel.eventOpenDocument)

        trans.add(R.id.containerLayout, viewModel.pdfListFragment, "TabList")

        trans.show(viewModel.pdfListFragment)
        trans.commitNowAllowingStateLoss()
    }

    /** ---------------------------
     *  TabListFragment 표시
     *  --------------------------- */
    private fun loadTabListFragment() {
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
    private fun loadPdfViewer(openDocInfo: PSOpenDocumentInfo) {
        viewModel.openDocInfo = openDocInfo
        val fm = childFragmentManager
        val trans = fm.beginTransaction()

        //if (viewModel.pdfViewerFragment == null) {
        viewModel.pdfViewerFragment = PdfViewerFragment() //.newInstance(pdfPath)

        viewModel.pdfViewerFragment?.viewLifecycleOwnerLiveData?.observe(viewLifecycleOwner) { viewLifecycleOwner ->
            if (viewLifecycleOwner != null) {
                //viewModel.downloadOverlay(openDocInfo.pdfInfo)
                viewModel.pdfViewerFragment!!.loadPdfFile(
                    openDocInfo.File,
                    null,
                    openDocInfo.overlayInfo,
                    openDocInfo.constraintsInfo,
                    userPermission
                )
            }
        }

        viewModel.pdfViewerFragment?.ppcEvent?.observe(viewLifecycleOwner) {
            SendQueueManager.getInstance(requireContext()).enqueue(it)
        }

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
                viewModel.uploadOverlay()
            }
            .setNegativeButton("취소"){ _, _ ->
                loadTabListFragment()
            }
            .create()
        dialog.show()

    }
}