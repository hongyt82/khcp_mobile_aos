package com.procedure.mobile1

import android.content.res.Configuration
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.MenuInflater
import android.view.MenuItem
import android.view.MotionEvent
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.commit
import com.google.android.material.button.MaterialButton
import com.google.android.material.tabs.TabLayout
import com.procedure.mobile1.databinding.ActivityMasterBinding
import com.procedure.mobile1.event.MasterButtonListener
import com.procedure.mobile1.layout.MenuMode
import com.procedure.mobile1.layout.SizableGridView
import com.procedure.mobile1.layout.TabListFragment
import com.procedure.mobile1.layout.TabStatusManager
import com.procedure.mobile1.list.ListCheckFormTypeFragment
import com.procedure.mobile1.list.ListCheckFragment
import com.procedure.mobile1.list.ListFormNoteFragment
import com.procedure.mobile1.list.ListOutcomeFragment
import com.procedure.mobile1.viewer.CheckViewerFragment
import com.procedure.mobile1.viewer.FmeViewerFragment
import com.procedure.mobile1.viewer.NoteViewerFragment
import com.procedure.mobile1.viewer.OutcomeViewerFragment
import com.procedure.mobile1.viewer.PeriodViewerFragment
import com.procedure.mobile1.viewer.PjbViewerFragment
import com.procedure.mobile1.viewer.SignViewerFragment
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MasterActivity : AppCompatActivity() {
    var leftGridColumns = 1
    var rightGridColumns = 1

    private lateinit var progressOverlay: FrameLayout
    private lateinit var l_tabLayout: TabLayout
    private lateinit var r_tabLayout: TabLayout

    private val l_fragmentList = mutableListOf<String>()
    private val r_fragmentList = mutableListOf<String>()
    private val l_fragmentTitleList = mutableListOf<String>()
    private val r_fragmentTitleList = mutableListOf<String>()
    private var l_currentFragmentTag: String? = null
    private var r_currentFragmentTag: String? = null
    private var l_tabCounter = 0
    private var r_tabCounter = 0

    private lateinit var l_btnDissatisfaction: MaterialButton
    private lateinit var l_btnSave: MaterialButton

    private lateinit var l_btnApproval: MaterialButton

    private lateinit var l_btnFme1: MaterialButton
    private lateinit var l_btnFme2: MaterialButton
    private lateinit var l_btnOutcome1: MaterialButton
    private lateinit var l_btnOriginView: MaterialButton
    private lateinit var l_btnECap: MaterialButton
    private lateinit var l_btnNewNote: MaterialButton
    private lateinit var l_btnNewCheckForm: MaterialButton

    private lateinit var menuButton: ImageButton

    private lateinit var r_btnDissatisfaction: MaterialButton
    private lateinit var r_btnSave: MaterialButton

    private lateinit var r_btnApproval: MaterialButton

    private lateinit var r_btnFme1: MaterialButton
    private lateinit var r_btnFme2: MaterialButton
    private lateinit var r_btnOutcome1: MaterialButton
    private lateinit var r_btnOriginView: MaterialButton
    private lateinit var r_btnECap: MaterialButton
    private lateinit var r_btnNewNote: MaterialButton
    private lateinit var r_btnNewCheckForm: MaterialButton

    val menuMap = mutableMapOf<String, Boolean>(
        "btnDissatisfaction" to false,
        "btnSave" to false,
//        "btnComplete" to false,
        "btnApproval" to false,
//        "btnCheckComplete" to false,
        "btnFme1" to false,
        "btnFme2" to false,
        "btnOriginView" to false,
        "btnNewNote" to false,
        "btnNewCheckForm" to false,
        "btnECap" to false,
    )

    private val TstUnqKyValList = mutableListOf<Int>()

    private var masterButtonListener: MasterButtonListener? = null

    private lateinit var binding: ActivityMasterBinding

    private var leftPanelWidth = 0

    private var isSplitView = false

    val fragmentStatus: MutableMap<String, Any?> = mutableMapOf()

    companion object {
        init {
            try {
                System.loadLibrary("skia_android")
                System.loadLibrary("ozrv")
            } catch (e: Throwable) {
                Log.e("DAON oz-lib", e.localizedMessage, e)
            }
        }
    }

    fun isTstUnqKyValListContains(tstUnqKyVal: Int): Boolean {
        return TstUnqKyValList.contains(tstUnqKyVal)
    }

    fun addTstUnqKyValList(tstUnqKyVal: Int) {
        TstUnqKyValList.add(tstUnqKyVal)
    }

    fun removeTstUnqKyValList(tstUnqKyVal: Int) {
        TstUnqKyValList.remove(tstUnqKyVal)
    }

    fun setMasterButtonListener(listener: MasterButtonListener) {
        masterButtonListener = listener
    }

    fun showLoading() {
        runOnUiThread {
            progressOverlay.visibility = View.VISIBLE
        }
    }

    fun hideLoading() {
        runOnUiThread {
            progressOverlay.visibility = View.GONE
        }
    }

    fun onMenuItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.btnDissatisfaction -> {
                val parentFragment = supportFragmentManager.findFragmentByTag(l_currentFragmentTag)

                if (parentFragment != null) {
                    (parentFragment as MasterButtonListener).onDissatisfactionHandler(true)
                }
                return true
            }

            R.id.btnSave -> {
                val parentFragment = supportFragmentManager.findFragmentByTag(l_currentFragmentTag)

                if (parentFragment != null) {
                    (parentFragment as MasterButtonListener).onSaveClickHandler(true)
                }

                return true
            }

//            R.id.btnComplete -> {
//                val parentFragment = supportFragmentManager.findFragmentByTag(l_currentFragmentTag)
//
//                if (parentFragment != null) {
//                    (parentFragment as MasterButtonListener).onCompleteClickHandler(true)
//                }
//                return true
//            }

            R.id.btnApproval -> {
                val parentFragment = supportFragmentManager.findFragmentByTag(l_currentFragmentTag)

                if (parentFragment != null) {
                    (parentFragment as MasterButtonListener).onApprovalClickHandler(true)
                }
                return true
            }

//            R.id.btnCheckComplete -> {
//                val parentFragment = supportFragmentManager.findFragmentByTag(l_currentFragmentTag)
//
//                if (parentFragment != null) {
//                    (parentFragment as MasterButtonListener).onCheckCompleteClickHandler(true)
//                }
//                return true
//            }

            R.id.btnFme1 -> {
                val parentFragment = supportFragmentManager.findFragmentByTag(l_currentFragmentTag)

                if (parentFragment != null) {
                    (parentFragment as MasterButtonListener).onFme1ClickHandler(true)
                }
                return true
            }

            R.id.btnFme2 -> {
                val parentFragment = supportFragmentManager.findFragmentByTag(l_currentFragmentTag)

                if (parentFragment != null) {
                    (parentFragment as MasterButtonListener).onFme2ClickHandler(true)
                }
                return true
            }

            R.id.btnOutcome1 -> {
                val parentFragment = supportFragmentManager.findFragmentByTag(l_currentFragmentTag)

                if (parentFragment != null) {
                    (parentFragment as MasterButtonListener).onOutcome1ClickHandler(true)
                }
                return true
            }

            R.id.btnECap -> {
                val parentFragment = supportFragmentManager.findFragmentByTag(l_currentFragmentTag)

                if (parentFragment != null) {
                    (parentFragment as MasterButtonListener).onECapHandler(true)
                }
                return true
            }

            R.id.btnOriginView -> {
                val parentFragment = supportFragmentManager.findFragmentByTag(l_currentFragmentTag)

                if (parentFragment != null) {
                    (parentFragment as MasterButtonListener).onOriginViewHandler(true)
                }
                return true
            }

            R.id.btnNewNote -> {
                val parentFragment = supportFragmentManager.findFragmentByTag(l_currentFragmentTag)

                if (parentFragment != null) {
                    ((parentFragment as TabListFragment).activeFragment as MasterButtonListener).onNewNoteHandler(
                        true
                    )
                }
                return true
            }

            R.id.btnNewCheckForm -> {
                val parentFragment = supportFragmentManager.findFragmentByTag(l_currentFragmentTag)

                if (parentFragment != null) {
                    ((parentFragment as TabListFragment).activeFragment as MasterButtonListener).onNewCheckHandler(
                        true
                    )
                }
                return true
            }

            else -> {
                return false
            }
        }
    }

    fun setFragmentStatus(tag: String, status: Any?) {
        fragmentStatus[tag] = status
    }

    fun getFragmentStatus(tag: String): Any? {
        return fragmentStatus[tag]
    }

    fun clearFragmentStatus() {
        fragmentStatus.clear()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMasterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.splitter.setOnTouchListener(SplitterTouchListener())

        supportActionBar?.hide()

        menuButton = findViewById(R.id.popup_menu)
        menuButton.setOnClickListener { view ->
            val popupMenu = PopupMenu(this, view)
            val inflater: MenuInflater = popupMenu.menuInflater
            inflater.inflate(R.menu.master_menu, popupMenu.menu)

            menuMap.forEach { (key, value) ->
                popupMenu.menu.findItem(
                    resources.getIdentifier(
                        key,
                        "id",
                        packageName
                    )
                )?.isVisible = value
            }

            popupMenu.setOnMenuItemClickListener { menuItem ->
                onMenuItemSelected(menuItem)
            }
            popupMenu.show()
        }

        progressOverlay = findViewById(R.id.progressOverlay)

        l_tabLayout = findViewById(R.id.l_tabLayout)
        r_tabLayout = findViewById(R.id.r_tabLayout)

        l_tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                if (tab.position < l_fragmentList.size) {
                    showFragment(true, l_fragmentList[tab.position])
                    updateTabCloseButtons(true, tab.position)
                } else {
                    addNewTab(true)
                }
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {}

            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        r_tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                if (tab.position < r_fragmentList.size) {
                    showFragment(false, r_fragmentList[tab.position])
                    updateTabCloseButtons(false, tab.position)
                } else {
                    addNewTab(false)
                }
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {}

            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        l_btnDissatisfaction = findViewById(R.id.l_btnDissatisfaction)
        l_btnSave = findViewById(R.id.l_btnSave)
//        l_btnComplete = findViewById(R.id.l_btnComplete)
        l_btnApproval = findViewById(R.id.l_btnApproval)
//        l_btnCheckComplete = findViewById(R.id.l_btnCheckComplete)
        l_btnFme1 = findViewById(R.id.l_btnFme1)
        l_btnFme2 = findViewById(R.id.l_btnFme2)
        l_btnOutcome1 = findViewById(R.id.l_btnOutcome1)
        l_btnOriginView = findViewById(R.id.l_btnOriginView)
        l_btnECap = findViewById(R.id.l_btnECap)
        l_btnNewNote = findViewById(R.id.l_btnNewNote)
        l_btnNewCheckForm = findViewById(R.id.l_btnNewCheckForm)

        r_btnDissatisfaction = findViewById(R.id.r_btnDissatisfaction)
        r_btnSave = findViewById(R.id.r_btnSave)
//        r_btnComplete = findViewById(R.id.r_btnComplete)
        r_btnApproval = findViewById(R.id.r_btnApproval)
//        r_btnCheckComplete = findViewById(R.id.r_btnCheckComplete)
        r_btnFme1 = findViewById(R.id.r_btnFme1)
        r_btnFme2 = findViewById(R.id.r_btnFme2)
        r_btnOutcome1 = findViewById(R.id.r_btnOutcome1)
        r_btnOriginView = findViewById(R.id.r_btnOriginView)
        r_btnECap = findViewById(R.id.r_btnECap)
        r_btnNewNote = findViewById(R.id.r_btnNewNote)
        r_btnNewCheckForm = findViewById(R.id.r_btnNewCheckForm)

        l_btnDissatisfaction.setOnClickListener {
            val parentFragment = supportFragmentManager.findFragmentByTag(l_currentFragmentTag)

            if (parentFragment != null) {
                (parentFragment as MasterButtonListener).onDissatisfactionHandler(true)
            }
        }
        r_btnDissatisfaction.setOnClickListener {
            val parentFragment = supportFragmentManager.findFragmentByTag(r_currentFragmentTag)

            if (parentFragment != null) {
                (parentFragment as MasterButtonListener).onDissatisfactionHandler(false)
            }
        }

        l_btnSave.setOnClickListener {
            val parentFragment = supportFragmentManager.findFragmentByTag(l_currentFragmentTag)

            if (parentFragment != null) {
                (parentFragment as MasterButtonListener).onSaveClickHandler(true)
            }
        }
        r_btnSave.setOnClickListener {
            val parentFragment = supportFragmentManager.findFragmentByTag(r_currentFragmentTag)

            if (parentFragment != null) {
                (parentFragment as MasterButtonListener).onSaveClickHandler(false)
            }
        }

//        l_btnComplete.setOnClickListener {
//            val parentFragment = supportFragmentManager.findFragmentByTag(l_currentFragmentTag)
//
//            if (parentFragment != null) {
//                (parentFragment as MasterButtonListener).onCompleteClickHandler(true)
//            }
//        }
//        r_btnComplete.setOnClickListener {
//            val parentFragment = supportFragmentManager.findFragmentByTag(r_currentFragmentTag)
//
//            if (parentFragment != null) {
//                (parentFragment as MasterButtonListener).onCompleteClickHandler(false)
//            }
//        }

        l_btnApproval.setOnClickListener {
            val parentFragment = supportFragmentManager.findFragmentByTag(l_currentFragmentTag)

            if (parentFragment != null) {
                (parentFragment as MasterButtonListener).onApprovalClickHandler(true)
            }
        }
        r_btnApproval.setOnClickListener {
            val parentFragment = supportFragmentManager.findFragmentByTag(r_currentFragmentTag)

            if (parentFragment != null) {
                (parentFragment as MasterButtonListener).onApprovalClickHandler(false)
            }
        }

//        l_btnCheckComplete.setOnClickListener {
//            val builder = AlertDialog.Builder(this)
//            val inflater = layoutInflater
//            val dialogView = inflater.inflate(R.layout.dialog_alert, null)
//            builder.setView(dialogView)
//
//            builder.setPositiveButton("계속 진행") { dialog, which ->
//                val parentFragment =
//                    supportFragmentManager.findFragmentByTag(l_currentFragmentTag)
//
//                if (parentFragment != null) {
//                    (parentFragment as MasterButtonListener).onCheckCompleteClickHandler(
//                        true
//                    )
//                }
//
//            }
//            builder.setNegativeButton("취소", null)
//
//            val alertDialog = builder.create()
//            alertDialog.show()
//
//        }
//        r_btnCheckComplete.setOnClickListener {
//            val parentFragment = supportFragmentManager.findFragmentByTag(r_currentFragmentTag)
//
//            if (parentFragment != null) {
//                (parentFragment as MasterButtonListener).onCheckCompleteClickHandler(false)
//            }
//        }

        l_btnFme1.setOnClickListener {
            val parentFragment = supportFragmentManager.findFragmentByTag(l_currentFragmentTag)

            if (parentFragment != null) {
                (parentFragment as MasterButtonListener).onFme1ClickHandler(true)
            }
        }
        r_btnFme1.setOnClickListener {
            val parentFragment = supportFragmentManager.findFragmentByTag(r_currentFragmentTag)

            if (parentFragment != null) {
                (parentFragment as MasterButtonListener).onFme1ClickHandler(false)
            }
        }

        l_btnFme2.setOnClickListener {
            val parentFragment = supportFragmentManager.findFragmentByTag(l_currentFragmentTag)

            if (parentFragment != null) {
                (parentFragment as MasterButtonListener).onFme2ClickHandler(true)
            }
        }
        r_btnFme2.setOnClickListener {
            val parentFragment = supportFragmentManager.findFragmentByTag(r_currentFragmentTag)

            if (parentFragment != null) {
                (parentFragment as MasterButtonListener).onFme2ClickHandler(false)
            }
        }

        l_btnOutcome1.setOnClickListener {
            val parentFragment = supportFragmentManager.findFragmentByTag(l_currentFragmentTag)

            if (parentFragment != null) {
                (parentFragment as MasterButtonListener).onOutcome1ClickHandler(true)
            }
        }
        r_btnOutcome1.setOnClickListener {
            val parentFragment = supportFragmentManager.findFragmentByTag(r_currentFragmentTag)

            if (parentFragment != null) {
                (parentFragment as MasterButtonListener).onOutcome1ClickHandler(false)
            }
        }

        l_btnECap.setOnClickListener {
            val parentFragment = supportFragmentManager.findFragmentByTag(l_currentFragmentTag)

            if (parentFragment != null) {
                (parentFragment as MasterButtonListener).onECapHandler(true)
            }
        }
        r_btnECap.setOnClickListener {
            val parentFragment = supportFragmentManager.findFragmentByTag(r_currentFragmentTag)

            if (parentFragment != null) {
                (parentFragment as MasterButtonListener).onECapHandler(false)
            }
        }

        l_btnOriginView.setOnClickListener {
            val parentFragment = supportFragmentManager.findFragmentByTag(l_currentFragmentTag)

            if (parentFragment != null) {
                (parentFragment as MasterButtonListener).onOriginViewHandler(true)
            }
        }
        r_btnOriginView.setOnClickListener {
            val parentFragment = supportFragmentManager.findFragmentByTag(r_currentFragmentTag)

            if (parentFragment != null) {
                (parentFragment as MasterButtonListener).onOriginViewHandler(false)
            }
        }

        l_btnNewNote.setOnClickListener {
            val parentFragment = supportFragmentManager.findFragmentByTag(l_currentFragmentTag)

            if (parentFragment != null) {
                ((parentFragment as TabListFragment).activeFragment as MasterButtonListener).onNewNoteHandler(
                    true
                )
            }
        }
        r_btnNewNote.setOnClickListener {
            val parentFragment = supportFragmentManager.findFragmentByTag(r_currentFragmentTag)

            if (parentFragment != null) {
                ((parentFragment as TabListFragment).activeFragment as MasterButtonListener).onNewNoteHandler(
                    false
                )
            }
        }

        l_btnNewCheckForm.setOnClickListener {
            val parentFragment = supportFragmentManager.findFragmentByTag(l_currentFragmentTag)

            if (parentFragment != null) {
                ((parentFragment as TabListFragment).activeFragment as MasterButtonListener).onNewCheckHandler(
                    true
                )
            }
        }
        r_btnNewCheckForm.setOnClickListener {
            val parentFragment = supportFragmentManager.findFragmentByTag(r_currentFragmentTag)

            if (parentFragment != null) {
                ((parentFragment as TabListFragment).activeFragment as MasterButtonListener).onNewCheckHandler(
                    false
                )
            }
        }

        val splitView = findViewById<ImageView>(R.id.split_view)
        splitView.setOnClickListener {
            isSplitView = !isSplitView

            val divider = findViewById<View>(R.id.splitter)
            val rPanel = findViewById<LinearLayout>(R.id.r_panel)

            if (isSplitView) {
                divider.visibility = View.VISIBLE
                rPanel.visibility = View.VISIBLE

                leftPanelWidth = binding.root.width / 2
                adjustPanelWidths()

                splitView.setColorFilter(resources.getColor(R.color.daon_red, theme))
            } else {
                divider.visibility = View.GONE
                rPanel.visibility = View.GONE

                leftPanelWidth = binding.root.width
                adjustPanelWidths()

                splitView.setColorFilter(resources.getColor(R.color.black, theme))
            }
        }

        if (isPhone) {
            splitView.visibility = View.GONE
        }

        if (savedInstanceState == null) {
            val initWidth = resources.displayMetrics.widthPixels

            leftGridColumns = if (isPhone) {
                1
            } else if (initWidth > 1800) {
                3
            } else if (initWidth > 1200) {
                2
            } else {
                1
            }

            addInitialTab(true)
            addInitialTab(false)
        }

        if (savedInstanceState != null) {
            leftPanelWidth = savedInstanceState.getInt("lPanelWidth")
            adjustPanelWidths()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("lPanelWidth", binding.lPanel.width)
    }

    private inner class SplitterTouchListener : View.OnTouchListener {
        private var initialX = 0f
        private var initialLeftPanelWidth = 0

        override fun onTouch(v: View?, event: MotionEvent?): Boolean {
            when (event?.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = event.rawX
                    initialLeftPanelWidth = binding.lPanel.width
                }

                MotionEvent.ACTION_MOVE -> {
                    val offsetX = event.rawX - initialX
                    leftPanelWidth = initialLeftPanelWidth + offsetX.toInt()

                    if (leftPanelWidth < binding.root.width * 0.4) {
                        leftPanelWidth = (binding.root.width * 0.4).toInt()
                    }

                    if (leftPanelWidth > binding.root.width * 0.6) {
                        leftPanelWidth = (binding.root.width * 0.6).toInt()
                    }

                    if (leftPanelWidth > 0) {
                        adjustPanelWidths()
                    }
                }
            }
            return true
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)

        val screenWidth = resources.displayMetrics.widthPixels

        if (!isSplitView) {
            leftPanelWidth = screenWidth
            adjustPanelWidths()
            return
        }

        if (leftPanelWidth < screenWidth * 0.4) {
            leftPanelWidth = (screenWidth * 0.4).toInt()
        }

        if (leftPanelWidth > screenWidth * 0.6) {
            leftPanelWidth = (screenWidth * 0.6).toInt()
        }

        if (leftPanelWidth > 0) {
            adjustPanelWidths()
        }
    }

    fun adjustPanelWidths() {
        val leftPanelParams = binding.lPanel.layoutParams as LinearLayout.LayoutParams
        val rightPanelParams = binding.rPanel.layoutParams as LinearLayout.LayoutParams

        leftPanelParams.weight = 0f
        rightPanelParams.weight = 1f
        leftPanelParams.width = leftPanelWidth

        binding.lPanel.layoutParams = leftPanelParams
        binding.rPanel.layoutParams = rightPanelParams

        val lFragment = supportFragmentManager.findFragmentByTag(l_currentFragmentTag)
        val rFragment = supportFragmentManager.findFragmentByTag(r_currentFragmentTag)

        if (lFragment is TabListFragment) {
            if (lFragment.activeFragment is SizableGridView) {
                if (isPhone) {
                    leftGridColumns = 1
                    (lFragment.activeFragment as SizableGridView).setGridViewColumns(1)
                } else if (leftPanelWidth > 1800) {
                    leftGridColumns = 3
                    (lFragment.activeFragment as SizableGridView).setGridViewColumns(3)
                } else if (leftPanelWidth > 1200) {
                    leftGridColumns = 2
                    (lFragment.activeFragment as SizableGridView).setGridViewColumns(2)
                } else {
                    leftGridColumns = 1
                    (lFragment.activeFragment as SizableGridView).setGridViewColumns(1)
                }
            }
        }

        if (rFragment is TabListFragment) {
            val rightPanelWidth = resources.displayMetrics.widthPixels - leftPanelWidth
            if (rFragment.activeFragment is SizableGridView) {
                if (rightPanelWidth > 1800) {
                    rightGridColumns = 3
                    (rFragment.activeFragment as SizableGridView).setGridViewColumns(3)
                } else if (rightPanelWidth > 1200) {
                    rightGridColumns = 2
                    (rFragment.activeFragment as SizableGridView).setGridViewColumns(2)
                } else {
                    rightGridColumns = 1
                    (rFragment.activeFragment as SizableGridView).setGridViewColumns(1)
                }
            }
        }

    }

    private fun createCustomTabView(isLeft: Boolean, position: Int, readOnly: Boolean): View {
        val tabView = LayoutInflater.from(this).inflate(R.layout.tab_custom, null)
        val tabTitle = tabView.findViewById<TextView>(R.id.tab_title)
        val closeButton = tabView.findViewById<ImageView>(R.id.tab_close_button)
        val read_only = tabView.findViewById<ImageView>(R.id.read_only)

        if (readOnly) {
            read_only.visibility = View.VISIBLE
        }

        tabTitle.text = (if (isLeft) l_fragmentTitleList else r_fragmentTitleList)[position]
        closeButton.visibility = View.GONE
        closeButton.setOnClickListener {
            showRemoveTabConfirmation(isLeft, position)
        }

        return tabView
    }

    private fun updateTabCloseButtons(isLeft: Boolean, activePosition: Int) {
        if (isLeft) {
            for (i in 0 until l_tabLayout.tabCount) {
                val tabView = l_tabLayout.getTabAt(i)?.customView
                val closeButton = tabView?.findViewById<ImageView>(R.id.tab_close_button)
                val tabTitle = tabView?.findViewById<TextView>(R.id.tab_title)
                val tabLayoutView = l_tabLayout.getTabAt(i)?.view

                if (l_tabLayout.tabCount > 2 && i == activePosition) {
                    closeButton?.visibility = View.VISIBLE
                    tabLayoutView?.setBackgroundResource(R.drawable.tab_background_selected)
                    tabTitle?.setTextColor(resources.getColor(R.color.black, theme))
                } else {
                    closeButton?.visibility = View.GONE
                    tabLayoutView?.setBackgroundResource(R.drawable.tab_background)
                    tabTitle?.setTextColor(resources.getColor(R.color.daon_dark_gray, theme))
                }

                if (i == l_fragmentList.size) {
                    tabLayoutView?.setBackgroundResource(android.R.color.transparent)
                }
            }
        } else {
            for (i in 0 until r_tabLayout.tabCount) {
                val tabView = r_tabLayout.getTabAt(i)?.customView
                val closeButton = tabView?.findViewById<ImageView>(R.id.tab_close_button)
                val tabTitle = tabView?.findViewById<TextView>(R.id.tab_title)
                val tabLayoutView = r_tabLayout.getTabAt(i)?.view

                if (r_tabLayout.tabCount > 2 && i == activePosition) {
                    closeButton?.visibility = View.VISIBLE
                    tabLayoutView?.setBackgroundResource(R.drawable.tab_background_selected)
                    tabTitle?.setTextColor(resources.getColor(R.color.black, theme))
                } else {
                    closeButton?.visibility = View.GONE
                    tabLayoutView?.setBackgroundResource(R.drawable.tab_background)
                    tabTitle?.setTextColor(resources.getColor(R.color.daon_dark_gray, theme))
                }

                if (i == r_fragmentList.size) {
                    tabLayoutView?.setBackgroundResource(android.R.color.transparent)
                }
            }
        }
    }

    private fun createPlusButton(isLeft: Boolean): View {
        val tabView = LayoutInflater.from(this).inflate(R.layout.tab_plus, null)
        val addButton = tabView.findViewById<ImageView>(R.id.tab_add_button)

        addButton.setOnClickListener {
            addNewTab(isLeft)
        }

        return tabView
    }

    private fun addPlusTab(isLeft: Boolean) {
        if (isLeft) {
            val plusTab = l_tabLayout.newTab().apply {
                customView = createPlusButton(true)
            }
            l_tabLayout.addTab(plusTab, false)

            plusTab.view.post {
                val layoutParams = plusTab.view.layoutParams
                layoutParams.width = resources.getDimensionPixelSize(R.dimen.plus_button_width)
                plusTab.view.layoutParams = layoutParams
            }
        } else {
            val plusTab = r_tabLayout.newTab().apply {
                customView = createPlusButton(false)
            }
            r_tabLayout.addTab(plusTab, false)

            plusTab.view.post {
                val layoutParams = plusTab.view.layoutParams
                layoutParams.width = resources.getDimensionPixelSize(R.dimen.plus_button_width)
                plusTab.view.layoutParams = layoutParams
            }
        }
    }

    private fun addNewTab(isLeft: Boolean) {
        val title = "새 탭"

        if (isLeft) {
            val fragmentTag = "l_fragment_${l_tabCounter++}"
            l_fragmentList.add(fragmentTag)
            l_fragmentTitleList.add(title)
            updateTabs(true, l_fragmentList.size - 1)
            showFragment(true, fragmentTag)
        } else {
            val fragmentTag = "r_fragment_${r_tabCounter++}"
            r_fragmentList.add(fragmentTag)
            r_fragmentTitleList.add(title)
            updateTabs(false, r_fragmentList.size - 1)
            showFragment(false, fragmentTag)
        }
    }

    private fun removeTab(isLeft: Boolean, position: Int) {
        if (isLeft) {
            if (l_fragmentList.size > 1) {
                val fragmentTag = l_fragmentList[position]
                l_fragmentList.removeAt(position)
                l_fragmentTitleList.removeAt(position)
                supportFragmentManager.commit {
                    supportFragmentManager.findFragmentByTag(fragmentTag)?.let {
                        if (it is PeriodViewerFragment) {
                            removeTstUnqKyValList(it.TST_UNQ_KY_VAL)
                        }
                        remove(it)
                    }
                }
                val newPosition =
                    if (position == l_fragmentList.size) l_fragmentList.size - 1 else position
                updateTabs(true, newPosition)
                if (l_fragmentList.isNotEmpty()) {
                    showFragment(true, l_fragmentList[newPosition])
                }
            }
        } else {
            if (r_fragmentList.size > 1) {
                val fragmentTag = r_fragmentList[position]
                r_fragmentList.removeAt(position)
                r_fragmentTitleList.removeAt(position)
                supportFragmentManager.commit {
                    supportFragmentManager.findFragmentByTag(fragmentTag)?.let {
                        if (it is PeriodViewerFragment) {
                            removeTstUnqKyValList(it.TST_UNQ_KY_VAL)
                        }
                        remove(it)
                    }
                }
                val newPosition =
                    if (position == r_fragmentList.size) r_fragmentList.size - 1 else position
                updateTabs(false, newPosition)
                if (r_fragmentList.isNotEmpty()) {
                    showFragment(false, r_fragmentList[newPosition])
                }
            }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        val currentFragment = supportFragmentManager.findFragmentByTag(l_currentFragmentTag)

        if (currentFragment is TabListFragment) {
            if (currentFragment.activeFragment is ListCheckFragment) {
                val tag = (currentFragment.activeFragment as ListCheckFragment).parentTag ?: ""

                TabStatusManager.getElementByParentTag(tag)?.let { tabStatus ->
                    TabStatusManager.setElement(
                        tag,
                        true,
                        formType = null
                    )
                }

                currentFragment.setFragment(ListCheckFormTypeFragment.newInstance(true, tag))
            } else {
                AlertDialog.Builder(this)
                    .setTitle("종료")
                    .setMessage("정말로 종료하시겠습니까?")
                    .setPositiveButton("종료") { _, _ -> finish() }
                    .setNegativeButton("취소", null)
                    .show()
            }
        } else if (currentFragment is OutcomeViewerFragment) {
            if (currentFragment.didChange) {
                AlertDialog.Builder(this)
                    .setTitle("뒤로가기")
                    .setMessage("변경된 내용이 있습니다. 저장하지 않고 목록으로 돌아가시겠습니까?")
                    .setPositiveButton("확인") { _, _ ->
                        replaceFragment(
                            true,
                            TabListFragment.newInstance(
                                true,
                                l_currentFragmentTag!!
                            ), l_currentFragmentTag!!
                        )
                    }
                    .setNegativeButton("취소", null)
                    .show()
            } else {
                replaceFragment(
                    true,
                    TabListFragment.newInstance(
                        true,
                        l_currentFragmentTag!!
                    ), l_currentFragmentTag!!
                )
            }
        } else if (currentFragment is ListOutcomeFragment) {
            TabStatusManager.getElementByParentTag(l_currentFragmentTag!!)?.let { tabStatus ->
                TabStatusManager.setElement(
                    l_currentFragmentTag!!,
                    true,
                    tabStatus.tabPosition,
                    tabStatus.formType,
                    null
                )
            }

            replaceFragment(
                true,
                TabListFragment.newInstance(
                    true,
                    l_currentFragmentTag!!
                ), l_currentFragmentTag!!
            )
        } else if (currentFragment is CheckViewerFragment) {
            if (currentFragment.didChange) {
                AlertDialog.Builder(this)
                    .setTitle("뒤로가기")
                    .setMessage("변경된 내용이 있습니다. 저장하지 않고 목록으로 돌아가시겠습니까?")
                    .setPositiveButton("확인") { _, _ ->
                        replaceFragment(
                            true,
                            TabListFragment.newInstance(
                                true,
                                l_currentFragmentTag!!
                            ), l_currentFragmentTag!!
                        )
                    }
                    .setNegativeButton("취소", null)
                    .show()
            } else {
                replaceFragment(
                    true,
                    TabListFragment.newInstance(
                        true,
                        l_currentFragmentTag!!
                    ), l_currentFragmentTag!!
                )
            }
        } else if (currentFragment is PeriodViewerFragment) {
            if (currentFragment.didChange) {
                AlertDialog.Builder(this)
                    .setTitle("뒤로가기")
                    .setMessage("변경된 내용이 있습니다. 저장하지 않고 목록으로 돌아가시겠습니까?")
                    .setPositiveButton("확인") { _, _ ->
                        removeTstUnqKyValList(currentFragment.TST_UNQ_KY_VAL)

                        replaceFragment(
                            true,
                            TabListFragment.newInstance(
                                true,
                                l_currentFragmentTag!!
                            ), l_currentFragmentTag!!
                        )
                    }
                    .setNegativeButton("취소", null)
                    .show()
            } else {
                removeTstUnqKyValList(currentFragment.TST_UNQ_KY_VAL)

                replaceFragment(
                    true,
                    TabListFragment.newInstance(
                        true,
                        l_currentFragmentTag!!
                    ), l_currentFragmentTag!!
                )
            }
        } else if (currentFragment is FmeViewerFragment) {
            if (currentFragment.didChange) {
                AlertDialog.Builder(this)
                    .setTitle("뒤로가기")
                    .setMessage("변경된 내용이 있습니다. 저장하지 않고 목록으로 돌아가시겠습니까?")
                    .setPositiveButton("확인") { _, _ ->
                        replaceFragment(
                            true,
                            TabListFragment.newInstance(
                                true,
                                l_currentFragmentTag!!
                            ), l_currentFragmentTag!!
                        )
                    }
                    .setNegativeButton("취소", null)
                    .show()
            } else {
                replaceFragment(
                    true,
                    TabListFragment.newInstance(
                        true,
                        l_currentFragmentTag!!
                    ), l_currentFragmentTag!!
                )
            }
        } else if (currentFragment is PjbViewerFragment) {
            if (currentFragment.didChange) {
                AlertDialog.Builder(this)
                    .setTitle("뒤로가기")
                    .setMessage("변경된 내용이 있습니다. 저장하지 않고 목록으로 돌아가시겠습니까?")
                    .setPositiveButton("확인") { _, _ ->
                        replaceFragment(
                            true,
                            TabListFragment.newInstance(
                                true,
                                l_currentFragmentTag!!
                            ), l_currentFragmentTag!!
                        )
                    }
                    .setNegativeButton("취소", null)
                    .show()
            } else {
                replaceFragment(
                    true,
                    TabListFragment.newInstance(
                        true,
                        l_currentFragmentTag!!
                    ), l_currentFragmentTag!!
                )
            }
        } else {
            AlertDialog.Builder(this)
                .setTitle("뒤로가기")
                .setMessage("목록으로 돌아가시겠습니까?")
                .setPositiveButton("확인") { _, _ ->
                    replaceFragment(
                        true,
                        TabListFragment.newInstance(
                            true,
                            l_currentFragmentTag!!
                        ), l_currentFragmentTag!!
                    )
                }
                .setNegativeButton("취소", null)
                .show()
        }
    }

    private fun showRemoveTabConfirmation(isLeft: Boolean, position: Int) {
        AlertDialog.Builder(this)
            .setTitle("탭 닫기")
            .setMessage("정말로 이 탭을 닫으시겠습니까?")
            .setPositiveButton("닫기") { _, _ -> removeTab(isLeft, position) }
            .setNegativeButton("취소", null)
            .show()
    }

    private fun addInitialTab(isLeft: Boolean) {
        val title = "새 탭"

        if (isLeft) {
            val fragmentTag = "l_fragment_${l_tabCounter++}"
            l_fragmentList.add(fragmentTag)
            l_fragmentTitleList.add(title)
            updateTabs(true, l_fragmentList.size - 1)
            showFragment(true, fragmentTag)
        } else {
            val fragmentTag = "r_fragment_${r_tabCounter++}"
            r_fragmentList.add(fragmentTag)
            r_fragmentTitleList.add(title)
            updateTabs(false, r_fragmentList.size - 1)
            showFragment(false, fragmentTag)
        }
    }

    private fun updateTabs(isLeft: Boolean, activePosition: Int) {
        CoroutineScope(Dispatchers.Main).launch {
            if (isLeft) {
                l_tabLayout.removeAllTabs()
                for (i in 0 until l_fragmentList.size) {
                    val readOnly =
                        supportFragmentManager.findFragmentByTag(l_fragmentList[i])?.arguments?.getBoolean(
                            "readOnly"
                        ) ?: false
                    l_tabLayout.addTab(
                        l_tabLayout.newTab().setCustomView(createCustomTabView(true, i, readOnly)),
                        i == activePosition
                    )
                }

                addPlusTab(true)
                updateTabCloseButtons(true, activePosition)
            } else {
                r_tabLayout.removeAllTabs()
                for (i in 0 until r_fragmentList.size) {
                    val readOnly =
                        supportFragmentManager.findFragmentByTag(r_fragmentList[i])?.arguments?.getBoolean(
                            "readOnly"
                        ) ?: false
                    r_tabLayout.addTab(
                        r_tabLayout.newTab().setCustomView(createCustomTabView(false, i, readOnly)),
                        i == activePosition
                    )
                }

                addPlusTab(false)
                updateTabCloseButtons(false, activePosition)
            }
        }
    }

    fun showFragment(isLeft: Boolean, tag: String) {
        if (isLeft) {
            val fragmentTransaction = supportFragmentManager.beginTransaction()

            l_currentFragmentTag?.let {
                val currentFragment = supportFragmentManager.findFragmentByTag(it)
                if (currentFragment != null) {
                    fragmentTransaction.hide(currentFragment)
                }
            }

            var fragment = supportFragmentManager.findFragmentByTag(tag)
            if (fragment == null) {
                fragment = TabListFragment.newInstance(true, tag)
                fragmentTransaction.add(R.id.l_fragment_container, fragment, tag)
            } else {
                fragmentTransaction.show(fragment)
            }

            fragmentTransaction.commitNowAllowingStateLoss()

            setMenuMode(true, fragment)

            l_currentFragmentTag = tag
        } else {
            val fragmentTransaction = supportFragmentManager.beginTransaction()

            r_currentFragmentTag?.let {
                val currentFragment = supportFragmentManager.findFragmentByTag(it)
                if (currentFragment != null) {
                    fragmentTransaction.hide(currentFragment)
                }
            }

            var fragment = supportFragmentManager.findFragmentByTag(tag)
            if (fragment == null) {
                fragment = TabListFragment.newInstance(false, tag)
                fragmentTransaction.add(R.id.r_fragment_container, fragment, tag)
            } else {
                fragmentTransaction.show(fragment)
            }

            fragmentTransaction.commitNowAllowingStateLoss()

            setMenuMode(false, fragment)

            r_currentFragmentTag = tag
        }
    }

//    fun setMenuNoteList(isLeft: Boolean, isActive: Boolean) {
//        Log.d("DAON", "setMenuNoteList --- deprecated")
//
////        if (isPhone) {
////            menuMap["btnNewNote"] = isActive
////
////            val count = menuMap.filter { it.value }.count()
////            menuButton.visibility = if (count > 0) View.VISIBLE else View.GONE
////        } else {
////            if (isLeft) {
////                l_btnNewNote.visibility = if (isActive) View.VISIBLE else View.GONE
////            } else {
////                r_btnNewNote.visibility = if (isActive) View.VISIBLE else View.GONE
////            }
////        }
//    }

//    fun setNewCheckFormList(isLeft: Boolean, isActive: Boolean) {
//        Log.d("DAON xmas", "setNewCheckFormList isActive: ${isActive}")
////
////        if (isPhone) {
////            menuMap["btnNewCheckForm"] = isActive
////
////            if (isLeft) {
////                l_btnSave.visibility = View.GONE
////            } else {
////                r_btnSave.visibility = View.GONE
////            }
////
////            val count = menuMap.filter { it.value }.count()
////            menuButton.visibility = if (count > 0) View.VISIBLE else View.GONE
////        } else {
////            if (isLeft) {
////                l_btnNewCheckForm.visibility = if (isActive) View.VISIBLE else View.GONE
////            } else {
////                r_btnNewCheckForm.visibility = if (isActive) View.VISIBLE else View.GONE
////            }
////        }
//    }

//    fun setSignViewer(isLeft: Boolean, isActive: Boolean) {
//        Log.d("DAON", "setSignViewer isActive: ${isActive}")
//
//        if (isPhone) {
//            menuMap["btnSave"] = isActive
//
//            if (isLeft) {
//                l_btnSave.visibility = View.VISIBLE
//            } else {
//                r_btnSave.visibility = View.VISIBLE
//            }
//
//            val count = menuMap.filter { it.value }.count()
//            menuButton.visibility = if (count > 0) View.VISIBLE else View.GONE
//        } else {
//            if (isLeft) {
//                l_btnSave.visibility = if (isActive) View.VISIBLE else View.GONE
//            } else {
//                l_btnSave.visibility = if (isActive) View.VISIBLE else View.GONE
//            }
//        }
//    }

    fun setMenuOff(isLeft: Boolean) {
        menuButton.visibility = View.GONE

        if (isPhone) {
            menuMap["btnSave"] = false
//            menuMap["btnComplete"] = false
            menuMap["btnApproval"] = false
//            menuMap["btnCheckComplete"] = false
            menuMap["btnFme1"] = false
            menuMap["btnFme2"] = false
            menuMap["btnOutcome1"] = false
            menuMap["btnOriginView"] = false
            menuMap["btnNewNote"] = false
            menuMap["btnNewCheckForm"] = false
            menuMap["btnECap"] = false
            menuMap["btnDissatisfaction"] = false

            // 스마트폰 전용 버튼은 무조건 숨김(뭐가 있는지 헷갈려서 다 숨김)
            l_btnDissatisfaction.visibility = View.GONE
            l_btnSave.visibility = View.GONE
//            l_btnComplete.visibility = View.GONE
            l_btnApproval.visibility = View.GONE
//            l_btnCheckComplete.visibility = View.GONE
            l_btnFme1.visibility = View.GONE
            l_btnFme2.visibility = View.GONE
            l_btnOutcome1.visibility = View.GONE
            l_btnECap.visibility = View.GONE
            l_btnOriginView.visibility = View.GONE
            l_btnNewNote.visibility = View.GONE
            l_btnNewCheckForm.visibility = View.GONE

        } else {
            if (isLeft) {
                l_btnDissatisfaction.visibility = View.GONE
                l_btnSave.visibility = View.GONE
//                l_btnComplete.visibility = View.GONE
                l_btnApproval.visibility = View.GONE
//                l_btnCheckComplete.visibility = View.GONE
                l_btnFme1.visibility = View.GONE
                l_btnFme2.visibility = View.GONE
                l_btnOutcome1.visibility = View.GONE
                l_btnECap.visibility = View.GONE
                l_btnOriginView.visibility = View.GONE
                l_btnNewNote.visibility = View.GONE
                l_btnNewCheckForm.visibility = View.GONE
            } else {
                r_btnDissatisfaction.visibility = View.GONE
                r_btnSave.visibility = View.GONE
//                r_btnComplete.visibility = View.GONE
                r_btnApproval.visibility = View.GONE
//                r_btnCheckComplete.visibility = View.GONE
                r_btnFme1.visibility = View.GONE
                r_btnFme2.visibility = View.GONE
                r_btnOutcome1.visibility = View.GONE
                r_btnECap.visibility = View.GONE
                r_btnOriginView.visibility = View.GONE
                r_btnNewNote.visibility = View.GONE
                r_btnNewCheckForm.visibility = View.GONE
            }
        }
    }

    fun setMenuMode(isLeft: Boolean, fragment: Fragment) {
        setMenuOff(isLeft)

        var modeFragment: Fragment? = fragment

        if (fragment is TabListFragment) {
            modeFragment = fragment.activeFragment
        }

        if (modeFragment is MasterButtonListener) {
            masterButtonListener = modeFragment

            val mode = when (modeFragment) {
                is PeriodViewerFragment -> {
                    when (modeFragment.readOnly) {
                        true -> MenuMode.OFF
                        false -> when (modeFragment.PRSTS_CFY) {
                            "C" -> MenuMode.ONLY_ORIGIN_VIEW
                            else -> MenuMode.PERIOD
                        }
                    }
                }

                is PjbViewerFragment -> {
                    MenuMode.PJB
                }

                is FmeViewerFragment -> {
                    when (modeFragment.PRSTS_CFY) {
                        "C" -> MenuMode.OFF
                        else -> MenuMode.CHECK1
                    }
                }

                is CheckViewerFragment -> {
                    when {
                        modeFragment.PRSTS_CFY == "C" -> MenuMode.ONLY_ORIGIN_VIEW
                        modeFragment.PRCDOC_NO == "표준운영-9039" -> MenuMode.CHECK9039
                        modeFragment.PRCDOC_NO == "안전보건-1304" && (
                                modeFragment.ATCT_NM.contains("누설점검표") ||
                                        modeFragment.ATCT_NM.contains("안전점검표") ||
                                        modeFragment.ATCT_NM.contains("외관점검표")
                                ) -> MenuMode.CHECK1304

                        modeFragment.PRCDOC_NO == "안전보건-1313" -> MenuMode.CHECK1313
                        modeFragment.PRCDOC_NO == "안전보건-1315" -> MenuMode.CHECK1315
                        modeFragment.PRCDOC_NO == "안전보건-1102" -> MenuMode.OUTCOME
                        else -> MenuMode.CHECK2
                    }
                }

                is NoteViewerFragment -> {
                    MenuMode.NOTE
                }

                is OutcomeViewerFragment -> {
                    MenuMode.OUTCOME
                }

                is ListCheckFragment -> {
                    MenuMode.FORM_TYPE
                }

                is ListFormNoteFragment -> {
                    MenuMode.NEW_NOTE
                }

                is SignViewerFragment -> {
                    MenuMode.SIGN
                }

                else -> {
                    MenuMode.OFF
                }
            }

            val btnDissatisfaction = (if (isLeft) l_btnDissatisfaction else r_btnDissatisfaction)
            val btnSave = (if (isLeft) l_btnSave else r_btnSave)
//            val btnComplete = (if (isLeft) l_btnComplete else r_btnComplete)
            val btnApproval = (if (isLeft) l_btnApproval else r_btnApproval)
//            val btnCheckComplete = (if (isLeft) l_btnCheckComplete else r_btnCheckComplete)
            val btnFme1 = (if (isLeft) l_btnFme1 else r_btnFme1)
            val btnFme2 = (if (isLeft) l_btnFme2 else r_btnFme2)
            val btnOutcome1 = (if (isLeft) l_btnOutcome1 else r_btnOutcome1)
            val btnECap = (if (isLeft) l_btnECap else r_btnECap)
            val btnOriginView = (if (isLeft) l_btnOriginView else r_btnOriginView)
            val btnNewCheckForm = (if (isLeft) l_btnNewCheckForm else r_btnNewCheckForm)

            when (mode) {
                MenuMode.OFF -> {
                }

                MenuMode.ONLY_ORIGIN_VIEW -> {
                    if (isPhone) {
                        menuMap["btnOriginView"] = true
                    } else {
                        btnOriginView.visibility = View.VISIBLE
                    }
                }

                MenuMode.PJB -> {
                    if (isPhone) {
                        menuMap["btnSave"] = true
                        menuMap["btnApproval"] = true
                        btnSave.visibility = View.VISIBLE
                    } else {
                        btnSave.visibility = View.VISIBLE
                        btnApproval.visibility = View.VISIBLE
                    }
                }

                MenuMode.PERIOD -> {
                    if (isPhone) {
                        menuMap["btnDissatisfaction"] = true
                        menuMap["btnSave"] = true
//                        menuMap["btnComplete"] = true
                        menuMap["btnOriginView"] = true
                        btnSave.visibility = View.VISIBLE
                    } else {
                        btnDissatisfaction.visibility = View.VISIBLE
                        btnSave.visibility = View.VISIBLE
//                        btnComplete.visibility = View.VISIBLE
                        btnOriginView.visibility = View.VISIBLE
                    }
                }

                MenuMode.CHECK1 -> {
                    if (isPhone) {
                        menuMap["btnSave"] = true
//                        menuMap["btnCheckComplete"] = true
                        menuMap["btnOriginView"] = true
                        menuMap["btnFme1"] = true
                        menuMap["btnFme2"] = true
                        menuMap["btnECap"] = true
                        btnSave.visibility = View.VISIBLE
                    } else {
                        btnSave.visibility = View.VISIBLE
//                        btnCheckComplete.visibility = View.VISIBLE
                        btnECap.visibility = View.VISIBLE
                        btnOriginView.visibility = View.VISIBLE
                        btnFme1.visibility = View.VISIBLE
                        btnFme2.visibility = View.VISIBLE

                    }
                }

                MenuMode.FORM_TYPE -> {
                    if (isPhone) {
//                        menuMap["btnNewCheckForm"] = true
                        // 폰도 신규 버튼은 오픈!
                        btnNewCheckForm.visibility = View.VISIBLE
                    } else {
                        btnNewCheckForm.visibility = View.VISIBLE
                    }
                }

                MenuMode.CHECK2 -> {
                    if (isPhone) {
                        menuMap["btnSave"] = true
                        menuMap["btnOriginView"] = true
                        menuMap["btnECap"] = true
                        btnSave.visibility = View.VISIBLE
                    } else {
                        btnSave.visibility = View.VISIBLE
                        btnOriginView.visibility = View.VISIBLE
                        btnECap.visibility = View.VISIBLE
                    }
                }

                MenuMode.CHECK1304 -> {
                    if (isPhone) {
                        menuMap["btnSave"] = true
                        menuMap["btnOutcome1"] = true
                        menuMap["btnOriginView"] = true
                        menuMap["btnECap"] = true
                        btnSave.visibility = View.VISIBLE
                    } else {
                        btnSave.visibility = View.VISIBLE
                        btnOutcome1.visibility = View.VISIBLE
                        btnOriginView.visibility = View.VISIBLE
                        btnECap.visibility = View.VISIBLE
                    }
                }

                MenuMode.CHECK1313 -> {
                    if (isPhone) {
                        menuMap["btnSave"] = true
                        menuMap["btnOutcome1"] = true
                        menuMap["btnOriginView"] = true
                        menuMap["btnECap"] = true
                        btnSave.visibility = View.VISIBLE
                    } else {
                        btnSave.visibility = View.VISIBLE
                        btnOutcome1.visibility = View.VISIBLE
                        btnOriginView.visibility = View.VISIBLE
                        btnECap.visibility = View.VISIBLE
                    }
                }

                MenuMode.CHECK1315 -> {
                    if (isPhone) {
                        menuMap["btnSave"] = true
                        menuMap["btnOutcome1"] = true
                        menuMap["btnOriginView"] = true
                        menuMap["btnECap"] = true
                        btnSave.visibility = View.VISIBLE
                    } else {
                        btnSave.visibility = View.VISIBLE
                        btnOutcome1.visibility = View.VISIBLE
                        btnOriginView.visibility = View.VISIBLE
                        btnECap.visibility = View.VISIBLE
                    }
                }

                MenuMode.CHECK9039 -> {
                    if (isPhone) {
                        menuMap["btnFme1"] = true
                        menuMap["btnSave"] = true
//                        menuMap["btnCheckComplete"] = true
                        menuMap["btnOriginView"] = true
                        menuMap["btnECap"] = true
                        btnSave.visibility = View.VISIBLE
                    } else {
                        btnFme1.visibility = View.VISIBLE
                        btnSave.visibility = View.VISIBLE
//                        btnCheckComplete.visibility = View.VISIBLE
                        btnOriginView.visibility = View.VISIBLE
                        btnECap.visibility = View.VISIBLE
                    }
                }

                MenuMode.NOTE -> {
                    if (isPhone) {
                        menuMap["btnSave"] = true
                        btnSave.visibility = View.VISIBLE
                    } else {
                        btnSave.visibility = View.VISIBLE
                    }
                }

                MenuMode.OUTCOME -> {
                    if (isPhone) {
                        menuMap["btnSave"] = true
                        menuMap["btnOutcome1"] = true
                        menuMap["btnECap"] = true
                        btnSave.visibility = View.VISIBLE
                    } else {
                        btnSave.visibility = View.VISIBLE
                        btnOutcome1.visibility = View.VISIBLE
                        btnECap.visibility = View.VISIBLE
                    }
                }

                MenuMode.NEW_NOTE -> {
                    if (isPhone) {
                        menuMap["btnNewNote"] = true
                    } else {
                        l_btnNewNote.visibility = View.VISIBLE
                    }
                }

                MenuMode.SIGN -> {
                    if (isPhone) {
                        menuMap["btnSave"] = true
                        btnSave.visibility = View.VISIBLE
                    } else {
                        btnSave.visibility = View.VISIBLE
                    }
                }
            }

            if (fragment is PjbViewerFragment) {
                if (fragment.PRSTS_CFY != "A") {
                    if (isPhone) {
                        menuMap["btnSave"] = false
                        menuMap["btnApproval"] = false
                    } else {
                        btnSave.visibility = View.GONE
                        btnApproval.visibility = View.GONE
                    }
                }
            }

//            if (fragment is SignViewerFragment) {
//                if (isPhone) {
//                    menuMap["btnSave"] = true
//                } else {
//                    btnSave.visibility = View.VISIBLE
//                }
//            }

            val count = menuMap.filter { it.value }.count()

            menuButton.visibility = if (count > 0) View.VISIBLE else View.GONE
        } else {
            Log.d("DAON", "is not MasterButtonListener")
        }
    }

    fun replaceFragment(
        isLeft: Boolean,
        fragment: Fragment,
        tag: String,
        isCallByTabList: Boolean = false
    ) {
        val fragmentTransaction = supportFragmentManager.beginTransaction()

        val parentFragment = supportFragmentManager.findFragmentByTag(tag)

        if (parentFragment != null) {
            fragmentTransaction.remove(parentFragment)
        }

        fragmentTransaction.add(
            if (isLeft) R.id.l_fragment_container else R.id.r_fragment_container,
            fragment,
            tag
        )

        // savedInstanceState 해제
        if (isCallByTabList) {
            fragmentTransaction.commitAllowingStateLoss()
        } else {
            fragmentTransaction.commitNowAllowingStateLoss()
        }

        setMenuMode(isLeft, fragment)

        if (isLeft) {
            l_currentFragmentTag = tag
        } else {
            r_currentFragmentTag = tag
        }

        // 탭 타이틀을 title로 변경
        var title = fragment.arguments?.getString("title") ?: "새 탭"

        if (isCallByTabList && title == "") {
            title = "새로운 필기"
        }

        val tabIndex = (if (isLeft) l_fragmentList else r_fragmentList).indexOf(tag)

        if (tabIndex == -1) {
            return
        }
        (if (isLeft) l_fragmentTitleList else r_fragmentTitleList)[tabIndex] = title

        updateTabs(isLeft, tabIndex)
    }
}
