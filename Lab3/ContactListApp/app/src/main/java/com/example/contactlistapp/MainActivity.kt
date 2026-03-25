package com.example.contactlistapp

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ContactAdapter
    private lateinit var contactList: MutableList<Contact>

    // Result API
    private val addContactLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->

            if (result.resultCode == Activity.RESULT_OK) {

                val data = result.data

                val name = data?.getStringExtra("name") ?: ""
                val address = data?.getStringExtra("address") ?: ""
                val phone = data?.getStringExtra("phone") ?: ""
                val email = data?.getStringExtra("email") ?: ""

                val newContact = Contact(
                    id = contactList.size + 1,
                    name = name,
                    address = address,
                    phone = phone,
                    email = email,
                    image = R.drawable.avatar
                )

                contactList.add(newContact)
                adapter.notifyItemInserted(contactList.size - 1)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 1. liste contacts (mutable)
        contactList = mutableListOf(
            Contact(1, "John Doe", "1234 Elm Street", "555-123-4567", "john.doe@mail.com", R.drawable.avatar),
            Contact(2, "Alice Smith", "45 Oak Street", "555-222-1111", "alice@mail.com", R.drawable.avatar),
            Contact(3, "Bob Johnson", "78 Pine Street", "555-333-2222", "bob@mail.com", R.drawable.avatar),
            Contact(4, "Emma Brown", "12 Maple Avenue", "555-444-3333", "emma@mail.com", R.drawable.avatar),
            Contact(5, "Lucas Martin", "90 Cedar Road", "555-555-4444", "lucas@mail.com", R.drawable.avatar),
            Contact(6, "Sophie Bernard", "10 Rue des Fleurs", "555-666-5555", "sophie@mail.com", R.drawable.avatar),
            Contact(7, "Thomas Robert", "25 Avenue de Paris", "555-777-6666", "thomas@mail.com", R.drawable.avatar),
            Contact(8, "Julie Petit", "5 Boulevard Victor", "555-888-7777", "julie@mail.com", R.drawable.avatar),
            Contact(9, "Kevin Moreau", "2 Rue Nationale", "555-999-8888", "kevin@mail.com", R.drawable.avatar),
            Contact(10, "Laura Garcia", "15 Avenue Centrale", "555-000-9999", "laura@mail.com", R.drawable.avatar)
        )

        // 2. RecyclerView
        recyclerView = findViewById(R.id.recyclerView)

        // 3. Adapter
        adapter = ContactAdapter(contactList)

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        // 4. FloatingActionButton
        val fab = findViewById<FloatingActionButton>(R.id.fabAddContact)

        fab.setOnClickListener {

            val intent = Intent(this, AddContactActivity::class.java)
            addContactLauncher.launch(intent)
        }
    }
}