package com.example.app1_lab2

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class SecondActivity : AppCompatActivity() {

    private var name = ""
    private var firstName = ""
    private var phone = ""
    private var email = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_second)

        // Récupérer les données
        name = intent.getStringExtra(MainActivity.EXTRA_NAME) ?: ""
        firstName = intent.getStringExtra(MainActivity.EXTRA_FIRSTNAME) ?: ""
        phone = intent.getStringExtra(MainActivity.EXTRA_PHONE) ?: ""
        email = intent.getStringExtra(MainActivity.EXTRA_EMAIL) ?: ""

        // Afficher les données
        val tvData = findViewById<TextView>(R.id.tvData)
        tvData.text = """
            Name: $name
            First Name: $firstName
            Phone: $phone
            Email: $email
        """.trimIndent()

        // Bouton Email
        findViewById<Button>(R.id.btnEmail).setOnClickListener {
            shareViaEmail()
        }

        // Bouton SMS
        findViewById<Button>(R.id.btnSMS).setOnClickListener {
            shareViaSMS()
        }
    }

    private fun shareViaEmail() {
        val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:$email")
            putExtra(Intent.EXTRA_SUBJECT, "Contact Information")
            putExtra(Intent.EXTRA_TEXT, "Name: $name\nFirst Name: $firstName\nPhone: $phone")
        }
        startActivity(Intent.createChooser(emailIntent, "Send Email"))
    }

    private fun shareViaSMS() {
        val smsIntent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("smsto:$phone")
            putExtra("sms_body", "Hello $firstName $name!")
        }
        startActivity(smsIntent)
    }
}