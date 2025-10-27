package com.procedure.mobile1.event

import com.procedure.mobile1.DocItem
import com.procedure.mobile1.model.DocItemData

interface PeriodListItemListener {
    fun onPJBButtonClick(item: DocItem, data: DocItemData)
    fun onTestButtonClick(item: DocItem, data: DocItemData)
}