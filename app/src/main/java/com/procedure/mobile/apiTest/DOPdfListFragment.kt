package com.procedure.mobile.apiTest

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.MutableLiveData
import com.procedure.mobile.R
import com.procedure.mobile.apiTest.adapter.DOPdfListAdapter
import com.procedure.mobile.apiTest.api.DOApiClient
import com.procedure.mobile.apiTest.api.repository.DOApiPdfListViewModelFactory
import com.procedure.mobile.apiTest.api.repository.DOApiRepository
import com.procedure.mobile.data.TokenManager
import com.procedure.mobile.databinding.FragmentDoPdflistBinding
import java.io.File
import kotlin.getValue

class DOPdfListFragment : Fragment(){
    private var eventOpenDocument:MutableLiveData<File>? = null

    private lateinit var binding: FragmentDoPdflistBinding
    private val viewModel: DOPdfListViewModel by viewModels {
        DOApiPdfListViewModelFactory(
            requireActivity().application,
            DOApiRepository(
                DOApiClient.instance
            )
        )
    }

    private var parentTag: String? = null

    private var downloadDialog: AlertDialog? = null

    companion object {
        fun newInstance(tag: String): DOPdfListFragment {
            val fragment = DOPdfListFragment()
            fragment.arguments = Bundle().apply { putString("tag", tag) }
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        parentTag = arguments?.getString("tag")
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_do_pdflist, container, false)
        binding.lifecycleOwner = viewLifecycleOwner
        binding.viewModel = viewModel



        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        setupObservers()

        viewModel.refresh()
    }

    fun setEventOpenDocument(eventOpenDocument: MutableLiveData<File>){
        this.eventOpenDocument = eventOpenDocument
    }

    private fun setupObservers(){
        viewModel.items.observe(viewLifecycleOwner){ items ->
            binding.listview.adapter = DOPdfListAdapter(requireContext(), items, viewModel.eventSelectedItem)
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { errorMessage ->
            errorMessage?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
            }
        }

        binding.listview.setOnItemClickListener { parent, view, position, id ->
            val pdfInfo = viewModel.items.value?.get(position)
            if (pdfInfo != null) {
                viewModel.showLoading.value = true
                viewModel.downloadPdf(pdfInfo)
            }
        }

        viewModel.downloadedPdfFile.observe(viewLifecycleOwner) { file ->
            viewModel.showLoading.value = false
            eventOpenDocument?.value = file
        }

        viewModel.isDownloading.observe(viewLifecycleOwner) { downloading ->
            if (downloading) showDownloadDialog()
            else hideDownloadDialog()
        }
    }

    private fun showDownloadDialog() {
        val view = layoutInflater.inflate(R.layout.dialog_download, null)
        val progressBar = view.findViewById<ProgressBar>(R.id.progressBar)
        val tvPercent = view.findViewById<TextView>(R.id.tvPercent)

        downloadDialog = AlertDialog.Builder(requireContext())
            .setView(view)
            .setCancelable(false) // ❗ 다운로드 중 터치 방지
            .create()

        viewModel.downloadProgress.observe(viewLifecycleOwner) { progress ->
            progressBar.progress = progress
            tvPercent.text = "$progress%"
        }

        downloadDialog?.show()
    }

    private fun hideDownloadDialog() {
        downloadDialog?.dismiss()
        downloadDialog = null
    }


    //backPressed 작업을 했나?
//    fun handleBackPressed(): Boolean{
//        return if (viewModel.listOutComFrame != null) {
//            viewModel.eventBackFromListOutcomeFragment.postValue(Unit)
//            true
//        } else if (viewModel.listCheckFrame != null) {
//            viewModel.eventBackFromListCheckFragment.postValue(Unit)
//            true
//        } else
//            false
//    }
}