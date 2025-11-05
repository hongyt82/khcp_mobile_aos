package com.procedure.mobile.activity

import android.content.Context
import android.content.res.Resources
import android.widget.Toast
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.procedure.mobile.R
import com.procedure.mobile.disconnectMode
import com.procedure.mobile.network.UserInfo
import com.procedure.mobile.network.baseUrl
import com.procedure.mobile.network.createLogInRetrofitService
import com.procedure.mobile.onlyCheckMode

class LoginViewModel: ViewModel() {
    lateinit var resources: Resources
    lateinit var applicationContext: Context
    lateinit var context: Context

    private var modeCount = 0
    var testCount = 0

    var versionText = MutableLiveData<String>()
    var vsrsionTextTextColor = MutableLiveData<Int>()
    var sabunText = MutableLiveData<String>()
    var sabun2Text = MutableLiveData<String>()
    var sabun3Text = MutableLiveData<String>()
    var sabun4Text = MutableLiveData<String>()
    var sabun5Text = MutableLiveData<String>()
    var sabun6Text = MutableLiveData<String>()

    var showCustomAccountSelectionDialogListener = MutableLiveData<List<String>>()
    var testToggleListener = MutableLiveData<Unit>()

    fun init(){
        vsrsionTextTextColor.postValue(resources.getColor(R.color.daon_dark_gray, null))
        sabun2Text.value = "12290489"
        sabun3Text.value = "11193765"
        sabun4Text.value = "22290631"
        sabun5Text.value = "18192322"
        sabun6Text.value = "M1D90005"
    }

    fun onClickedVersionText(){
        modeCount++
        if (modeCount == 3) {
            if (baseUrl == "http://10.53.0.21:8200/") {
                onlyCheckMode = false
                vsrsionTextTextColor.postValue(resources.getColor(R.color.daon_red, null))
                baseUrl = "http://10.53.0.21:7200/"
                Toast.makeText(applicationContext, "개발 서버 접속", Toast.LENGTH_SHORT).show()
            } else {
                onlyCheckMode = true
                vsrsionTextTextColor.postValue(resources.getColor(R.color.black, null))
                baseUrl = "http://10.53.0.21:8200/"
                Toast.makeText(applicationContext, "운영 서버 접속", Toast.LENGTH_SHORT).show()
            }
        } else if (modeCount == 6) {
            modeCount = 0
            onlyCheckMode = false
            baseUrl = "http://10.53.0.21:8200/"

            vsrsionTextTextColor.postValue(resources.getColor(R.color.daon_blue, null))
            Toast.makeText(applicationContext, "운영 서버, 전체 기능 활성화", Toast.LENGTH_SHORT).show()
        }
    }

    fun onClickedLoginButton(){
        val sabunText = this.sabunText.value as String

        if (sabunText.isEmpty() || sabunText.length < 5) {
            Toast.makeText(applicationContext, "사번을 입력해주세요.", Toast.LENGTH_SHORT).show()
            return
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

    fun onClickedRecentLoginButton(){
        val accounts = getSavedAccounts(context)
        showCustomAccountSelectionDialogListener.postValue(accounts)
    }

    fun onClickedDisconnectLoginButton(){
        disconnectMode = true
        UserInfo.USER_ID = "12290490"
        UserInfo.USER_NAME = "홍길동"
        UserInfo.DEPT_NM = "비연결상태 팀"
        //val intent = Intent(this, MasterActivity::class.java)
        //startActivity(intent)
        //finish()
    }

    fun onClickedSabun2Text(){
        sabunText.value = sabun2Text.value
    }

    fun onClickedSabun3Text(){
        sabunText.value = sabun3Text.value
    }

    fun onClickedSabun4Text(){
        sabunText.value = sabun4Text.value
    }

    fun onClickedSabun5Text(){
        sabunText.value = sabun5Text.value
    }

    fun onClickedSabun6Text(){
        sabunText.value = sabun6Text.value
    }

    fun onClickedTestToggle(){
        testToggleListener.postValue(Unit)
    }

    private fun saveAccount(context: Context, account: String) {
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

    private fun getSavedAccounts(context: Context): List<String> {
        val sharedPreferences = context.getSharedPreferences("UserAccounts", Context.MODE_PRIVATE)
        val accounts = sharedPreferences.getString("accounts_list", "") ?: ""

        return if (accounts.isNotEmpty()) {
            accounts.split(",").filter { it.isNotBlank() }
        } else {
            emptyList()
        }
    }
}