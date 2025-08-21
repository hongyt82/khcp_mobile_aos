package com.procedure.mobile.event

import com.procedure.mobile.DocItem
import com.procedure.mobile.model.DocItemData

interface PeriodListItemListener {
    fun onPJBButtonClick(item: DocItem, data: DocItemData)
    fun onTestButtonClick(item: DocItem, data: DocItemData)
}