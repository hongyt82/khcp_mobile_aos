package com.procedure.mobile.list

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.GridView
import android.widget.TextView
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.procedure.mobile.data.FormNoteItem
import com.procedure.mobile.adapter.FormNoteListItemAdapter
import com.procedure.mobile.interface_class.OnReloadInterface
import com.procedure.mobile.R
import com.procedure.mobile.activity.ListFormNoteNewActivity
import com.procedure.mobile.data.parseJsonFormNoteList
import com.procedure.mobile.fragment.NoteViewerFragment
import com.procedure.mobile.interface_class.MasterButtonListener
import com.procedure.mobile.interface_class.SizableGridView
import com.procedure.mobile.network.baseUrl
import com.procedure.mobile.network.createRetrofitService
import com.procedure.mobile.showMessageDialog
import kotlinx.coroutines.launch

class ListFormNoteFragment : Fragment(), OnReloadInterface, SizableGridView, MasterButtonListener {
    private var items = listOf<FormNoteItem>()
    lateinit var parentTag: String
    private var isLeft: Boolean = false

    private lateinit var activityResultLauncher: ActivityResultLauncher<Intent>


    companion object {
        fun newInstance(tag: String): ListFormNoteFragment {
            val fragment = ListFormNoteFragment()
            val args = Bundle()
            args.putString("tag", tag)
            args.putBoolean("isLeft", false)
            fragment.arguments = args
            return fragment
        }
    }

    override fun setGridViewColumns(columns: Int) {
        val gridView: GridView = requireView().findViewById(R.id.gridView)
        gridView.numColumns = columns
    }

    override fun reload() {
        activity?.runOnUiThread {
            getData()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        activityResultLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result: ActivityResult ->
            if (result.resultCode == Activity.RESULT_OK) {
                val data: Intent? = result.data

                if (data != null) {
                    val TST_UNQ_KY_VAL = data.getIntExtra("TST_UNQ_KY_VAL", -1)
                    val fileNames = data.getStringArrayListExtra("fileNames")
                    val originFileSize = data.getIntExtra("originFileSize", -1)
                    val PDF = data.getStringExtra("PDF")

                    val fragment = NoteViewerFragment()
                    fragment.arguments = Bundle().apply {
                        putBoolean("isLeft", isLeft!!)
                        putInt("TST_UNQ_KY_VAL", TST_UNQ_KY_VAL)
                        putString("title", "")
                        putStringArrayList("fileNames", fileNames)
                        putInt("originFileSize", originFileSize)
                        putInt("UNQ_KY_VAL", -99)
                        putString("PDF", PDF)
                    }

//                    (activity as? MasterActivity)?.replaceFragment(
//                        isLeft!!,
//                        fragment,
//                        parentTag ?: "",
//                        true
//                    )

                }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        parentTag = arguments?.getString("tag") ?: ""
        isLeft = arguments?.getBoolean("isLeft") ?: true

        return inflater.inflate(R.layout.fragment_list_form, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        getData()
    }

    override fun onNewNoteHandler(isLeft: Boolean) {
        super.onNewNoteHandler(isLeft)

        if (isLeft != this.isLeft)
            return

        val intent = Intent(requireContext(), ListFormNoteNewActivity::class.java)
        activityResultLauncher.launch(intent)
    }

    private fun getData() {
        val service = createRetrofitService()

        lifecycleScope.launch {
            try {
                val xmlData = service.getOutcomeFormPDFList()

                items = parseJsonFormNoteList(xmlData)

                val gridView: GridView = requireView().findViewById(R.id.gridView)
//                gridView.numColumns =
//                    if (isLeft == true) (activity as MasterActivity).leftGridColumns else (activity as MasterActivity).rightGridColumns

                val adapter = FormNoteListItemAdapter(requireContext(), items)
                gridView.adapter = adapter

                if (items.isEmpty()) {
                    val noList: TextView = requireView().findViewById(R.id.no_data)
                    noList.visibility = View.VISIBLE
                    gridView.visibility = View.GONE
                }

                gridView.setOnItemClickListener { _, _, position, _ ->
                    var fileNames = listOfNotNull(
                        items[position].OZD_FNAME1,
                        items[position].PDF_FNAME1
                    )
                    fileNames = fileNames.filter { it.isNotEmpty() }
                    fileNames = fileNames.map { it.replace(".ozr", ".ozd") }
                    fileNames = fileNames.map { baseUrl + "upload/" + it }

                    val externalStorageVolumes = requireActivity().getExternalFilesDirs(null)
                    val primaryExternalStorage = externalStorageVolumes[0]

//                        downloadFiles2(
//                            fileNames,
//                            fileNames.map { "$primaryExternalStorage/${it.substringAfterLast("/")}" },
//                            (activity as? MasterActivity)
//                        ) {
//                            val fragment = NoteViewerFragment()
//                            fragment.arguments = Bundle().apply {
//                                putBoolean("isLeft", isLeft!!)
//                                putInt("TST_UNQ_KY_VAL", items[position].FRM_UNQ_KY_VAL)
//                                putString("title", items[position].TITL_NM)
//                                putStringArrayList(
//                                    "fileNames",
//                                    fileNames.map { it.substringAfterLast("/") }
//                                        .toMutableList() as ArrayList<String>
//                                )
//                                putInt("originFileSize", -1)
//                                putInt("UNQ_KY_VAL", items[position].UNQ_KY_VAL)
//                                putString(
//                                    "PDF",
//                                    items[position].PDF_FNAME1.substringAfterLast("/")
//                                )
//                            }
//
//                            (activity as? MasterActivity)?.replaceFragment(
//                                isLeft,
//                                fragment,
//                                parentTag ?: ""
//                            )
//                        }

                    return@setOnItemClickListener
                }
            } catch (e: Exception) {
                showMessageDialog(
                    requireActivity(),
                    "오류",
                    "데이터를 불러오는데 실패했습니다."
                )
            }
        }
    }
}