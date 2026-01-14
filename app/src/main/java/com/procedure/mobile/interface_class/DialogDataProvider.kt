package com.procedure.mobile.interface_class

import com.procedure.mobile.data.DialogInComponent

interface DialogDataProvider {
    fun getDialogs(): List<DialogInComponent>
    fun showSpinner(): Boolean
}