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
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.switchmaterial.SwitchMaterial
import com.procedure.mobile.adapter.AccountAdapter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream

class LogInActivity : AppCompatActivity() {
    private var modeCount = 0
    private var testCount = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_login)
        supportActionBar?.hide()
        supportActionBar.let {
            it?.elevation = 0F
        }

        val version = packageManager.getPackageInfo(packageName, 0).versionName
        val tvVersion = findViewById<TextView>(R.id.version)
        tvVersion.text = "ver. $version"

        tvVersion.setOnClickListener {
            modeCount++
            if (modeCount == 3) {
                if (baseUrl == "http://10.53.0.21:8200/") {
                    onlyCheckMode = false
                    tvVersion.setTextColor(resources.getColor(R.color.daon_red, null))
                    baseUrl = "http://10.53.0.21:7200/"
                    Toast.makeText(applicationContext, "개발 서버 접속", Toast.LENGTH_SHORT).show()
                } else {
                    onlyCheckMode = true
                    tvVersion.setTextColor(resources.getColor(R.color.black, null))
                    baseUrl = "http://10.53.0.21:8200/"
                    Toast.makeText(applicationContext, "운영 서버 접속", Toast.LENGTH_SHORT).show()
                }
            } else if (modeCount == 6) {
                modeCount = 0
                onlyCheckMode = false
                baseUrl = "http://10.53.0.21:8200/"

                tvVersion.setTextColor(resources.getColor(R.color.daon_blue, null))
                Toast.makeText(applicationContext, "운영 서버, 전체 기능 활성화", Toast.LENGTH_SHORT).show()
            }
        }

        val screenSizeType =
            this.resources.configuration.screenLayout and Configuration.SCREENLAYOUT_SIZE_MASK

        if (!(screenSizeType == Configuration.SCREENLAYOUT_SIZE_LARGE || screenSizeType == Configuration.SCREENLAYOUT_SIZE_XLARGE)) {
            isPhone = true
        }

        // phone, tablet 모드 설정
//        isPhone = true;
        val sabun = findViewById<EditText>(R.id.sabun)
        val login_button = findViewById<Button>(R.id.login_button)

        login_button.setOnClickListener {
            val sabunText = sabun.text.toString()

            if (sabunText.isEmpty() || sabunText.length < 5) {
                Toast.makeText(applicationContext, "사번을 입력해주세요.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val service = createLogInRetrofitService()

//            val intent = Intent(this, MasterActivity::class.java)
//
//            lifecycleScope.launch {
//                try {
//                    val xmlData = service.getLogIn(sabunText)
//
//                    parseJsonUser(xmlData)
//
//                    if (UserInfo.USER_ID.isNullOrEmpty()) {
//                        Toast.makeText(applicationContext, "등록되지 않은 사용자 입니다.", Toast.LENGTH_SHORT)
//                            .show()
//                        return@launch
//                    }
//
//                    saveAccount(this@LogInActivity, sabunText)
//
//                    startActivity(intent)
//                    finish()
//                } catch (e: Exception) {
//                    showMessageDialog(this@LogInActivity, "로그인","네트워크 확인이 필요합니다.")
//                }
//            }
        }

        val recentLoginButton = findViewById<ImageButton>(R.id.recent_login_button)
        recentLoginButton.setOnClickListener {
            val accounts = getSavedAccounts(this)

            showCustomAccountSelectionDialog(this, accounts) { selectedAccount ->
                sabun.setText(selectedAccount)
            }
        }


        val disconnectLoginButton = findViewById<TextView>(R.id.disconnect_login_button)
        disconnectLoginButton.setOnClickListener {
            disconnectMode = true
            UserInfo.USER_ID = "12290490"
            UserInfo.USER_NAME = "홍길동"
            UserInfo.DEPT_NM = "비연결상태 팀"
            //val intent = Intent(this, MasterActivity::class.java)
            //startActivity(intent)
            //finish()
        }

        val sabun2 = findViewById<TextView>(R.id.sabun2)
        val sabun3 = findViewById<TextView>(R.id.sabun3)
        val sabun4 = findViewById<TextView>(R.id.sabun4)
        val sabun5 = findViewById<TextView>(R.id.sabun5)
        val sabun6 = findViewById<TextView>(R.id.sabun6)

        sabun2.setOnClickListener {
            sabun.setText(sabun2.text)
        }
        sabun3.setOnClickListener {
            sabun.setText(sabun3.text)
        }
        sabun4.setOnClickListener {
            sabun.setText(sabun4.text)
        }
        sabun5.setOnClickListener {
            sabun.setText(sabun5.text)
        }
        sabun6.setOnClickListener {
            sabun.setText(sabun6.text)
        }

        val testToggle = findViewById<View>(R.id.test_toggle)
        testToggle.setOnClickListener {
            testCount++
            if (testCount == 3) {
                testCount = 0
                if (disconnectLoginButton.visibility == View.VISIBLE) {
                    disconnectLoginButton.visibility = View.GONE
                    sabun2.visibility = View.GONE
                    sabun3.visibility = View.GONE
                    sabun4.visibility = View.GONE
                    sabun5.visibility = View.GONE
                    sabun6.visibility = View.GONE
                } else {
                    disconnectLoginButton.visibility = View.VISIBLE
                    sabun2.visibility = View.VISIBLE
                    sabun3.visibility = View.VISIBLE
                    sabun4.visibility = View.VISIBLE
                    sabun5.visibility = View.VISIBLE
                    sabun6.visibility = View.VISIBLE
                }
            }
        }

        grantExternalStoragePermission(this)
        checkExternalFiles()
    }


    fun saveAccount(context: Context, account: String) {
        val sharedPreferences = context.getSharedPreferences("UserAccounts", Context.MODE_PRIVATE)
        val editor = sharedPreferences.edit()

        val accounts = sharedPreferences.getString("accounts_list", "")?.split(",")?.toMutableList()
            ?: mutableListOf()

        accounts.remove(account)
        accounts.add(0, account)

        if (accounts.size > 10) {
            accounts.removeAt(accounts.size - 1)
        }

        editor.putString("accounts_list", accounts.joinToString(","))
        editor.apply()
    }

    fun getSavedAccounts(context: Context): List<String> {
        val sharedPreferences = context.getSharedPreferences("UserAccounts", Context.MODE_PRIVATE)
        val accounts = sharedPreferences.getString("accounts_list", "") ?: ""

        return if (accounts.isNotEmpty()) {
            accounts.split(",").filter { it.isNotBlank() }
        } else {
            emptyList()
        }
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