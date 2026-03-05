package com.daon.pdf_frame.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import androidx.fragment.app.DialogFragment
import com.daon.pdf_frame.R

class AuditorBoxDialog: DialogFragment() {
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.dialog_auditorbox, container, false)
        val btnWP:Button = view.findViewById(R.id.btnWP)
        val btnHP:Button = view.findViewById(R.id.btnHP)
        val etDate: EditText = view.findViewById(R.id.etDate)
        val etName: EditText = view.findViewById(R.id.etName)
        val btnSatisfaction:Button = view.findViewById(R.id.btnSatisfaction)
        val btnDissatisfaction:Button = view.findViewById(R.id.btnDissatisfaction)

        btnWP.setOnClickListener {
            btnWP.isSelected = true
            btnHP.isSelected = false
        }

        btnHP.setOnClickListener {
            btnWP.isSelected = false
            btnHP.isSelected = true
        }

        etDate.setOnClickListener {

        }

        btnSatisfaction.setOnClickListener {

        }

        btnDissatisfaction.setOnClickListener {

        }

        return view
    }
}