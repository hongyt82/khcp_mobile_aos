package com.procedure.mobile

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.os.Process
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.switchmaterial.SwitchMaterial
import com.procedure.mobile.adapter.AccountAdapter
import com.procedure.mobile.databinding.ActivityLoginBinding
import com.procedure.mobile.databinding.ActivityMainBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import kotlin.inc

class LogInActivity : AppCompatActivity() {
    private lateinit var binding : ActivityLoginBinding
    private lateinit var model: LoginViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        model = ViewModelProvider(this).get(LoginViewModel::class.java)
        model.resources = resources
        model.context = this
        model.applicationContext = applicationContext

        binding = DataBindingUtil.setContentView(this, R.layout.activity_login)
        binding.viewModel = model
        binding.lifecycleOwner = this

        supportActionBar?.hide()
        supportActionBar.let {
            it?.elevation = 0F
        }

        val version = packageManager.getPackageInfo(packageName, 0).versionName
        model.versionText.postValue("ver. $version")

        val screenSizeType =
            this.resources.configuration.screenLayout and Configuration.SCREENLAYOUT_SIZE_MASK

        if (!(screenSizeType == Configuration.SCREENLAYOUT_SIZE_LARGE || screenSizeType == Configuration.SCREENLAYOUT_SIZE_XLARGE)) {
            isPhone = true
        }

        // phone, tablet 모드 설정
//        isPhone = true;

        model.showCustomAccountSelectionDialogListener.observe(this) { accounts ->
            showCustomAccountSelectionDialog(this, accounts) { selectedAccount ->
                model.sabunText.value = selectedAccount
            }
        }

        model.testToggleListener.observe(this) {
            model.testCount++
            if (model.testCount == 3) {
                model.testCount = 0
                if (binding.disconnectLoginButton.visibility == View.VISIBLE) {
                    binding.disconnectLoginButton.visibility = View.GONE
                    binding.sabun2.visibility = View.GONE
                    binding.sabun3.visibility = View.GONE
                    binding.sabun4.visibility = View.GONE
                    binding.sabun5.visibility = View.GONE
                    binding.sabun6.visibility = View.GONE
                } else {
                    binding.disconnectLoginButton.visibility = View.VISIBLE
                    binding.sabun2.visibility = View.VISIBLE
                    binding.sabun3.visibility = View.VISIBLE
                    binding.sabun4.visibility = View.VISIBLE
                    binding.sabun5.visibility = View.VISIBLE
                    binding.sabun6.visibility = View.VISIBLE
                }
            }
        }

        grantExternalStoragePermission(this)
        checkExternalFiles()
    }





    fun showCustomAccountSelectionDialog(
        context: Context,
        accounts: List<String>,
        onAccountSelected: (String) -> Unit
    ) {
        val dialogView =
            LayoutInflater.from(context).inflate(R.layout.dialog_account_selection, null)
        val recyclerView = dialogView.findViewById<RecyclerView>(R.id.account_recycler_view)

        lateinit var dialog: AlertDialog

        val adapter = AccountAdapter(accounts) { selectedAccount ->
            onAccountSelected(selectedAccount)
            dialog.dismiss()
        }
        recyclerView.adapter = adapter
        recyclerView.layoutManager = LinearLayoutManager(context)

        val dividerItemDecoration =
            DividerItemDecoration(recyclerView.context, LinearLayoutManager.VERTICAL)
        recyclerView.addItemDecoration(dividerItemDecoration)

        dialog = AlertDialog.Builder(context)
            .setTitle("계정 선택")
            .setView(dialogView)
            .create()

        dialog.setOnShowListener {
            val window = dialog.window
            window?.setLayout(600, WindowManager.LayoutParams.WRAP_CONTENT)
        }

        dialog.show()
    }

    private fun checkExternalFiles() {
        val externalStorageVolumes = ContextCompat.getExternalFilesDirs(applicationContext, null)
        val primaryExternalStorage = externalStorageVolumes[0]

        val source = "resources/assets/js/gfn.js";

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val file = File(primaryExternalStorage, "gfn.js")

                val client = OkHttpClient()
                val request =
                    Request.Builder().url("$baseUrl$source").build()
                val response = client.newCall(request).execute()
                if (response.isSuccessful) {
                    val fos = FileOutputStream(file)
                    fos.write(response.body?.bytes())
                    fos.close()
                } else {
                    Log.e("DAON download", "gfn.js 파일 다운로드 실패")
                }
            } catch (e: Exception) {
                Log.e("DAON download", e.toString())
            }
        }

        try {
            val files = primaryExternalStorage.listFiles()
            if (files != null) {
                for (file in files) {
                    if (file.name.endsWith(".ozd") || file.name.endsWith(".pdf")) {
                        file.delete()
                    }
                }
            }
        } catch (e: Exception) {
            Toast.makeText(applicationContext, "오래된 파일 삭제 실패", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        onRequestPermissionsResultCustom(requestCode, permissions, grantResults)
    }
}