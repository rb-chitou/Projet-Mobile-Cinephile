package com.example.cinephile.ui.dialogs

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.DialogFragment
import com.example.cinephile.R
import com.example.cinephile.data.database.entities.WatchlistEntity

/**
 * Dialog pour sélectionner une watchlist avec boutons stylés
 */
class AddToWatchlistDialog(
    private val watchlists: List<WatchlistEntity>,
    private val onWatchlistSelected: (WatchlistEntity) -> Unit
) : DialogFragment() {

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val builder = AlertDialog.Builder(requireContext())
        val inflater = LayoutInflater.from(requireContext())

        // Container pour les boutons
        val container = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 16, 24, 16)
        }

        // Créer un bouton stylé pour chaque watchlist
        watchlists.forEach { watchlist ->
            val button = inflater.inflate(R.layout.item_watchlist_choice, container, false) as TextView
            button.text = watchlist.name
            button.setOnClickListener {
                onWatchlistSelected(watchlist)
                dismiss()
            }
            container.addView(button)
        }

        builder.setTitle("Add to Watchlist")
            .setView(container)
            .setNegativeButton("Cancel", null)

        return builder.create()
    }
}