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
import androidx.fragment.app.viewModels
import com.procedure.mobile.data.FormNoteItem
import com.procedure.mobile.adapter.FormNoteListItemAdapter
import com.procedure.mobile.interface_class.OnReloadInterface
import com.procedure.mobile.R
import com.procedure.mobile.activity.ListFormNoteNewActivity
import com.procedure.mobile.fragment.tab_list_form.ListFormNoteViewModel
import com.procedure.mobile.fragment.tab_list_form.ListFormNoteViewModelFactory
import com.procedure.mobile.fragment.NoteViewerFragment
import com.procedure.mobile.interface_class.MasterButtonListener
import com.procedure.mobile.interface_class.SizableGridView
import com.procedure.mobile.network.baseUrl
import com.procedure.mobile.network.repository.FormNoteRepository
import com.procedure.mobile.showMessageDialog

class ListFormNoteFragment : Fragment(),
    OnReloadInterface, SizableGridView, MasterButtonListener {

    private val viewModel: ListFormNoteViewModel by viewModels {
        ListFormNoteViewModelFactory(FormNoteRepository())
    }

    private var items: List<FormNoteItem> = emptyList()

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
        viewModel.loadItems()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        activityResultLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result: ActivityResult ->
            if (result.resultCode == Activity.RESULT_OK) {
                // 기존 코드 그대로 유지
                val data = result.data ?: return@registerForActivityResult

                val fragment = NoteViewerFragment()
                fragment.arguments = Bundle().apply {
                    putBoolean("isLeft", isLeft)
                    putInt("TST_UNQ_KY_VAL", data.getIntExtra("TST_UNQ_KY_VAL", -1))
                    putString("title", "")
                    putStringArrayList("fileNames", data.getStringArrayListExtra("fileNames"))
                    putInt("originFileSize", data.getIntExtra("originFileSize", -1))
                    putInt("UNQ_KY_VAL", -99)
                    putString("PDF", data.getStringExtra("PDF"))
                }
            }
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {

        parentTag = arguments?.getString("tag") ?: ""
        isLeft = arguments?.getBoolean("isLeft") ?: true

        return inflater.inflate(R.layout.fragment_list_form, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupObservers()

        viewModel.loadItems()
    }

    private fun setupObservers() {
        val gridView: GridView = requireView().findViewById(R.id.gridView)
        val noList: TextView = requireView().findViewById(R.id.no_data)

        viewModel.items.observe(viewLifecycleOwner) { list ->
            items = list

            if (items.isEmpty()) {
                noList.visibility = View.VISIBLE
                gridView.visibility = View.GONE
            } else {
                noList.visibility = View.GONE
                gridView.visibility = View.VISIBLE

                val adapter = FormNoteListItemAdapter(requireContext(), items)
                gridView.adapter = adapter

                setupGridItemClick(gridView)
            }
        }

        viewModel.error.observe(viewLifecycleOwner) { msg ->
            msg?.let {
                showMessageDialog(requireActivity(), "오류", it)
            }
        }
    }

    private fun setupGridItemClick(gridView: GridView) {
        gridView.setOnItemClickListener { _, _, position, _ ->
            val item = items[position]

            var fileNames = listOfNotNull(
                item.OZD_FNAME1,
                item.PDF_FNAME1
            ).filter { it.isNotEmpty() }
                .map { it.replace(".ozr", ".ozd") }
                .map { baseUrl + "upload/" + it }

            val fragment = NoteViewerFragment()
            fragment.arguments = Bundle().apply {
                putBoolean("isLeft", isLeft)
                putInt("TST_UNQ_KY_VAL", item.FRM_UNQ_KY_VAL)
                putString("title", item.TITL_NM)
                putStringArrayList("fileNames", ArrayList(fileNames))
                putInt("originFileSize", -1)
                putInt("UNQ_KY_VAL", item.UNQ_KY_VAL)
                putString("PDF", item.PDF_FNAME1)
            }
        }
    }

    override fun onNewNoteHandler(isLeft: Boolean) {
        if (isLeft != this.isLeft) return
        val intent = Intent(requireContext(), ListFormNoteNewActivity::class.java)
        activityResultLauncher.launch(intent)
    }
}