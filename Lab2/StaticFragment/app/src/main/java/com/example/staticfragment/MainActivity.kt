package com.example.staticfragment

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
    }

    /**
     * Méthode appelée par le fragment pour afficher du texte
     * dans la TextView de l'activité principale
     */
    fun displayTextFromFragment(text: String) {
        // Trouver la TextView dans le layout de l'activité
        val tvMain = findViewById<TextView>(R.id.tvMainActivity)

        // Afficher le texte reçu du fragment
        tvMain.text = "Message from fragment: $text"

        // Optionnel : afficher aussi un Toast
        Toast.makeText(this, "Received: $text", Toast.LENGTH_SHORT).show()
    }
}