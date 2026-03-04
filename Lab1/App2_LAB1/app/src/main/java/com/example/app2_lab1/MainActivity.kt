package com.example.app2_lab1

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

import android.widget.Button
import android.widget.EditText
import android.widget.TextView

class MainActivity : AppCompatActivity() {

    // Déclarer les vues
    private lateinit var editTextMessage: EditText
    private lateinit var textViewResult: TextView
    private lateinit var buttonValidate: Button
    private lateinit var buttonClear: Button

    // Clé pour sauvegarder l'état
    companion object {
        private const val KEY_RESULT_TEXT = "result_text"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Initialiser les vues en récupérant leurs références via leur ID
        editTextMessage = findViewById(R.id.editTextMessage)
        textViewResult = findViewById(R.id.textViewResult)
        buttonValidate = findViewById(R.id.buttonValidate)
        buttonClear = findViewById(R.id.buttonClear)

        // Restaurer l'état si l'activité a été recréée (rotation d'écran)
        if (savedInstanceState != null) {
            val savedText = savedInstanceState.getString(KEY_RESULT_TEXT, "")
            textViewResult.text = savedText
        }

        // Configurer le bouton "Validate"
        buttonValidate.setOnClickListener {
            // Récupérer le texte de l'EditText
            val messageText = editTextMessage.text.toString()

            // Mettre à jour le TextView du bas avec le contenu de l'EditText
            textViewResult.text = messageText
        }

        // Configurer le bouton "Clear"
        buttonClear.setOnClickListener {
            // Vider l'EditText
            editTextMessage.text.clear()

            // Vider le TextView du bas
            textViewResult.text = ""
        }
    }

    // Sauvegarder l'état avant la destruction de l'activité
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)

        // Sauvegarder le contenu du TextView du bas
        outState.putString(KEY_RESULT_TEXT, textViewResult.text.toString())
    }
}