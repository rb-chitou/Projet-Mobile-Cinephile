package com.example.contactlistapp
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ContactViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

    var image_iv: ImageView = itemView.findViewById(R.id.ivContact)
    var name_tv: TextView = itemView.findViewById(R.id.tvName)
    var phone_tv: TextView = itemView.findViewById(R.id.tvPhone)
    var address_tv: TextView = itemView.findViewById(R.id.tvAddress)
    var email_tv: TextView = itemView.findViewById(R.id.tvEmail)
}