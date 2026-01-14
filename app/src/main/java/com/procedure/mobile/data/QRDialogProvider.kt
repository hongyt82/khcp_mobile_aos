package com.procedure.mobile.data

import com.procedure.mobile.interface_class.DialogDataProvider

class QRDialogProvider(
    private val qrDialog: QRDialogInComponent
) : DialogDataProvider {

    override fun getDialogs(): List<DialogInComponent> {
        return listOf(qrDialog.toDialogInComponent())
    }

    override fun showSpinner(): Boolean = false
}