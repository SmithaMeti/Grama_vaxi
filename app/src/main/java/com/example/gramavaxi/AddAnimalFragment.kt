package com.example.gramavaxi

import android.content.Context
import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.work.*
import java.util.concurrent.TimeUnit
import java.text.SimpleDateFormat
import java.util.*

class AddAnimalFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_add_animal, container, false)

        val nameInput = view.findViewById<EditText>(R.id.etAnimalName)
        val breedInput = view.findViewById<EditText>(R.id.etBreed)
        val saveButton = view.findViewById<Button>(R.id.btnSave)
        val tvSuccessDate = view.findViewById<TextView>(R.id.tvSuccessNextCampDate)
        val tvSuccessSub = view.findViewById<TextView>(R.id.tvSuccessSub)

        saveButton.setOnClickListener {
            val name = nameInput.text.toString().trim()
            val breed = breedInput.text.toString().trim()

            if (name.isNotEmpty() && breed.isNotEmpty()) {
                val sharedPref = requireActivity().getSharedPreferences("GramaVaxiPrefs", Context.MODE_PRIVATE)
                val mainAct = activity as? MainActivity
                val currentUser = mainAct?.getCurrentUser() ?: "default_user"
                val userSpecificKey = "animal_list_$currentUser"

                val existingList = sharedPref.getStringSet(userSpecificKey, mutableSetOf())?.toMutableSet() ?: mutableSetOf()

                // 1. SAVE DATA
                val currentTime = System.currentTimeMillis()
                existingList.add("$name|$breed|$currentTime")
                sharedPref.edit().putStringSet(userSpecificKey, existingList).apply()

                // 2. CALCULATE NEXT CAMP DATE (10 Days)
                val tenDaysInMillis = 10L * 24 * 60 * 60 * 1000
                val futureDate = Date(currentTime + tenDaysInMillis)
                val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                val formattedDate = sdf.format(futureDate).uppercase()

                // 3. SCHEDULE NOTIFICATION (Camp Alert feature)
                val data = Data.Builder().putString("animal_name", name).build()
                val alertRequest = OneTimeWorkRequestBuilder<AlertWorker>()
                    .setInputData(data)
                    .setInitialDelay(10, TimeUnit.SECONDS)
                    .build()
                WorkManager.getInstance(requireContext()).enqueue(alertRequest)

                // 4. TRANSITION TO SUCCESS SCREEN
                view.findViewById<LinearLayout>(R.id.registrationForm).visibility = View.GONE
                view.findViewById<LinearLayout>(R.id.successScreen).visibility = View.VISIBLE

                tvSuccessDate.text = formattedDate
                tvSuccessSub.text = getString(R.string.success_sub, name)
            } else {
                Toast.makeText(requireContext(), getString(R.string.fill_all_fields), Toast.LENGTH_SHORT).show()
            }
        }

        view.findViewById<Button>(R.id.btnAddAnother).setOnClickListener {
            view.findViewById<LinearLayout>(R.id.registrationForm).visibility = View.VISIBLE
            view.findViewById<LinearLayout>(R.id.successScreen).visibility = View.GONE
            nameInput.text.clear()
            breedInput.text.clear()
        }

        return view
    }
}