package com.procedure.mobile.data

import com.procedure.mobile.interface_class.DialogDataProvider

class GroupDialogProvider(
    private val pageConstraints: ConstraintsInPage
) : DialogDataProvider {

    override fun getDialogs(): List<DialogInComponent> {
        return pageConstraints.dialoges ?: emptyList()
    }

    override fun showSpinner(): Boolean = true
}