package com.example.app1_lab2

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var etName: EditText
    private lateinit var etFirstName: EditText
    private lateinit var etPhone: EditText
    private lateinit var etEmail: EditText

    companion object {
        const val EXTRA_NAME = "EXTRA_NAME"
        const val EXTRA_FIRSTNAME = "EXTRA_FIRSTNAME"
        const val EXTRA_PHONE = "EXTRA_PHONE"
        const val EXTRA_EMAIL = "EXTRA_EMAIL"
        private const val PREFS_NAME = "FormPrefs"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialiser les vues
        etName = findViewById(R.id.etName)
        etFirstName = findViewById(R.id.etFirstName)
        etPhone = findViewById(R.id.etPhone)
        etEmail = findViewById(R.id.etEmail)

        // Restaurer les données
        restoreFields()

        // Bouton Clear
        findViewById<Button>(R.id.btnClear).setOnClickListener {
            clearFields()
        }

        // Bouton Send
        findViewById<Button>(R.id.btnSend).setOnClickListener {
            if (validateFields()) {
                sendData()
            }
        }
    }

    private fun validateFields(): Boolean {
        val name = etName.text.toString().trim()
        val firstName = etFirstName.text.toString().trim()
        val phone = etPhone.text.toString().trim()
        val email = etEmail.text.toString().trim()

        if (name.isEmpty()) {
            Toast.makeText(this, "Please enter name", Toast.LENGTH_SHORT).show()
            return false
        }
        if (firstName.isEmpty()) {
            Toast.makeText(this, "Please enter first name", Toast.LENGTH_SHORT).show()
            return false
        }
        if (phone.isEmpty()) {
            Toast.makeText(this, "Please enter phone", Toast.LENGTH_SHORT).show()
            return false
        }
        if (email.isEmpty() || !email.contains("@")) {
            Toast.makeText(this, "Please enter valid email", Toast.LENGTH_SHORT).show()
            return false
        }
        return true
    }

    private fun sendData() {
        val intent = Intent(this, SecondActivity::class.java).apply {
            putExtra(EXTRA_NAME, etName.text.toString())
            putExtra(EXTRA_FIRSTNAME, etFirstName.text.toString())
            putExtra(EXTRA_PHONE, etPhone.text.toString())
            putExtra(EXTRA_EMAIL, etEmail.text.toString())
        }
        startActivity(intent)
    }

    private fun clearFields() {
        etName.text.clear()
        etFirstName.text.clear()
        etPhone.text.clear()
        etEmail.text.clear()
    }

    private fun saveFields() {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().apply {
            putString("name", etName.text.toString())
            putString("firstName", etFirstName.text.toString())
            putString("phone", etPhone.text.toString())
            putString("email", etEmail.text.toString())
            apply()
        }
    }

    private fun restoreFields() {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        etName.setText(prefs.getString("name", ""))
        etFirstName.setText(prefs.getString("firstName", ""))
        etPhone.setText(prefs.getString("phone", ""))
        etEmail.setText(prefs.getString("email", ""))
    }

    override fun onPause() {
        super.onPause()
        saveFields()
    }
}