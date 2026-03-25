package com.example.contactlistapp

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity

class AddContactActivity : AppCompatActivity() {

    private lateinit var nameEt: EditText
    private lateinit var addressEt: EditText
    private lateinit var phoneEt: EditText
    private lateinit var emailEt: EditText
    private lateinit var saveBtn: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_contact)

        // récupérer les champs
        nameEt = findViewById(R.id.etName)
        addressEt = findViewById(R.id.etAddress)
        phoneEt = findViewById(R.id.etPhone)
        emailEt = findViewById(R.id.etEmail)
        saveBtn = findViewById(R.id.btnSave)

        // bouton save
        saveBtn.setOnClickListener {

            val name = nameEt.text.toString()
            val address = addressEt.text.toString()
            val phone = phoneEt.text.toString()
            val email = emailEt.text.toString()

            // Intent résultat
            val resultIntent = Intent()
            resultIntent.putExtra("name", name)
            resultIntent.putExtra("address", address)
            resultIntent.putExtra("phone", phone)
            resultIntent.putExtra("email", email)

            setResult(Activity.RESULT_OK, resultIntent)
            finish()
        }
    }
}