package com.example.contactlistapp

data class Contact(
    val id: Int,
    val name: String,
    val address: String,
    val phone: String,
    val email: String,
    val image: Int  //(R.drawable.xxx)
)