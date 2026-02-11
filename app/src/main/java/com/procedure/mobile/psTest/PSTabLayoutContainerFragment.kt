package com.procedure.mobile.psTest

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.daon.pdf_frame.data.LOG_NETWORK_STATUS
import com.daon.pdf_frame.data.NETWORK_STATUS
import com.daon.pdf_frame.data.USER_PERMISSION
import com.daon.pdf_frame.fragment.PdfViewerFragment
import com.procedure.mobile.R
import com.procedure.mobile.databinding.FragmentPsTabLayoutContainerBinding
import com.procedure.mobile.network.NetworkMonitor
import com.procedure.mobile.network.SendQueueManager
import com.procedure.mobile.psTest.api.PSSendQueueManager
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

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

        PSSendQueueManager.chageSendQueueStatus.observe(viewLifecycleOwner) { status ->
            when (status) {
                PSSendQueueManager.SEND_QUEUE_STATUS.done ->{
                    viewModel.pdfViewerFragment?.setLogSendStatus(LOG_NETWORK_STATUS.complated)
                }
                PSSendQueueManager.SEND_QUEUE_STATUS.sending -> {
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

        viewModel.pdfViewerFragment?.ppcEvent?.observe(viewLifecycleOwner) { ctrlLog ->
            ctrlLog.createTime = nowTimeKorea()
            PSSendQueueManager.getInstance(requireContext()).enqueue(ctrlLog)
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

    private fun nowTimeKorea(): String {
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS")
        return LocalDateTime.now(ZoneId.of("Asia/Seoul")).format(formatter)
    }
}