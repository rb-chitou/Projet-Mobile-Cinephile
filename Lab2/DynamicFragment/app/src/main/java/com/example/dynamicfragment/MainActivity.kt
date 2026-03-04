package com.example.dynamicfragment

import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var fragment1: Fragment1
    private lateinit var fragment2: Fragment2

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Créer les instances des fragments
        fragment1 = Fragment1()
        fragment2 = Fragment2()

        // Configurer les boutons
        findViewById<Button>(R.id.button1).setOnClickListener {
            showFragment1()
        }

        findViewById<Button>(R.id.button2).setOnClickListener {
            showFragment2()
        }

        // Afficher fragment1 par défaut si c'est la première création
        if (savedInstanceState == null) {
            showFragment1()
        }
    }

    private fun showFragment1() {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment1)
            .addToBackStack(null)
            .commit()
    }

    private fun showFragment2() {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment2)
            .addToBackStack(null)
            .commit()
    }
}