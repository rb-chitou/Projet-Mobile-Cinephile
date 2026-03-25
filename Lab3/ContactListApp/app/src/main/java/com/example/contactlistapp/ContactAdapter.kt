package com.example.contactlistapp

import android.app.AlertDialog
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView

class ContactAdapter(private val contactList: MutableList<Contact>) :
    RecyclerView.Adapter<ContactViewHolder>() {

    private var selectedPosition = -1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContactViewHolder {

        val inflater = LayoutInflater.from(parent.context)
        val view = inflater.inflate(R.layout.contact_item, parent, false)

        return ContactViewHolder(view)
    }

    override fun onBindViewHolder(holder: ContactViewHolder, position: Int) {

        val contact = contactList[position]

        holder.name_tv.text = contact.name
        holder.address_tv.text = contact.address
        holder.phone_tv.text = contact.phone
        holder.email_tv.text = contact.email
        holder.image_iv.setImageResource(contact.image)

        // Couleur de fond selon sélection
        if (position == selectedPosition) {
            holder.itemView.setBackgroundColor(Color.LTGRAY)
        } else {
            holder.itemView.setBackgroundColor(Color.WHITE)
        }

        // CLICK
        holder.itemView.setOnClickListener {
            val currentPosition = holder.bindingAdapterPosition
            if (currentPosition == RecyclerView.NO_ID.toInt()) return@setOnClickListener
            selectedPosition = currentPosition
            notifyDataSetChanged()
        }

        // LONG CLICK
        holder.itemView.setOnLongClickListener {
            val currentPosition = holder.bindingAdapterPosition
            if (currentPosition == RecyclerView.NO_ID.toInt()) return@setOnLongClickListener true

            AlertDialog.Builder(holder.itemView.context)
                .setTitle("Delete contact")
                .setMessage("Do you want to delete ${contactList[currentPosition].name}?")
                .setPositiveButton("Yes") { _, _ ->
                    contactList.removeAt(currentPosition)
                    notifyDataSetChanged()
                }
                .setNegativeButton("No", null)
                .show()

            true
        }
    }

    override fun getItemCount(): Int {
        return contactList.size
    }
}