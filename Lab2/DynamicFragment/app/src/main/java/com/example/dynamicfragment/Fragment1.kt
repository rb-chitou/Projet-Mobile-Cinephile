package com.example.dynamicfragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.setFragmentResult
import androidx.fragment.app.setFragmentResultListener

class Fragment1 : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment1, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tvMessage = view.findViewById<TextView>(R.id.tvMessage)
        val etMessage = view.findViewById<EditText>(R.id.etMessage)
        val btnSend = view.findViewById<Button>(R.id.btnSend)

        // Écouter les messages de Fragment2
        setFragmentResultListener("requestKey2") { _, bundle ->
            val message = bundle.getString("messageKey")
            tvMessage.text = message
        }

        // Envoyer un message à Fragment2
        btnSend.setOnClickListener {
            val message = etMessage.text.toString()
            val result = Bundle().apply {
                putString("messageKey", message)
            }
            setFragmentResult("requestKey1", result)
        }
    }
}