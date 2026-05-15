package com.example.gramavaxi

import android.content.Context
import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.fragment.app.Fragment
import java.text.SimpleDateFormat
import java.util.*

class DashboardFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_dashboard, container, false)
        val containerLayout = view.findViewById<LinearLayout>(R.id.dashboardMainContainer)
        val tvNoData = view.findViewById<TextView>(R.id.tvNoData)

        val sharedPref = requireActivity().getSharedPreferences("GramaVaxiPrefs", Context.MODE_PRIVATE)
        val mainAct = activity as? MainActivity
        val currentUser = mainAct?.getCurrentUser() ?: "default_user"

        val userSpecificKey = "animal_list_$currentUser"
        val animalSet = sharedPref.getStringSet(userSpecificKey, null)

        if (!animalSet.isNullOrEmpty()) {
            tvNoData.visibility = View.GONE
            containerLayout.removeAllViews()

            for (data in animalSet) {
                val parts = data.split("|")
                if (parts.size >= 2) {
                    val card = LayoutInflater.from(context).inflate(R.layout.item_animal_card, containerLayout, false)
                    val name = parts[0]
                    val breed = parts[1]

                    card.findViewById<TextView>(R.id.tvAnimalNameDisplay).text = name
                    card.findViewById<TextView>(R.id.tvBreedDisplay).text = breed

                    val tvDate = card.findViewById<TextView>(R.id.tvNextCampDate)
                    if (parts.size >= 3) {
                        val regTime = parts[2].toLongOrNull() ?: System.currentTimeMillis()
                        val campDate = Date(regTime + (10L * 24 * 60 * 60 * 1000))

                        // Locale.getDefault() ensures the month name (e.g., ಮೇ) is in Kannada
                        val formattedDate = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(campDate)

                        // Pull localized "Next Camp: %s" from strings.xml
                        tvDate.text = getString(R.string.next_camp_card, formattedDate)
                    }

                    // CRITICAL: Add the card to the layout container
                    containerLayout.addView(card)
                }
            }
        } else {
            tvNoData.visibility = View.VISIBLE
        }
        return view
    }
}