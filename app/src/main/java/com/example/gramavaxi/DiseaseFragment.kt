package com.example.gramavaxi

import android.graphics.Color
import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.ai.client.generativeai.GenerativeModel
import kotlinx.coroutines.launch

class DiseaseFragment : Fragment() {

    // Note: In a production app, consider moving this to a secure BuildConfig or local.properties
    private val apiKey = "AIzaSyCH-MfeWMOF3kUql7MzTCqC_mEejTGqloY"

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_disease, container, false)

        // Explicitly finding views from the inflated 'view' to prevent Unresolved Reference errors
        val symptomsInput = view.findViewById<EditText>(R.id.etSymptoms)
        val adviceButton = view.findViewById<Button>(R.id.btnGetAdvice)
        val tvError = view.findViewById<TextView>(R.id.tvErrorMessage) // If error persists, Clean/Rebuild project

        val layoutSeverity = view.findViewById<LinearLayout>(R.id.layoutSeverity)
        val tvSeverityLabel = view.findViewById<TextView>(R.id.tvSeverityLabel)
        val layoutAnalysis = view.findViewById<LinearLayout>(R.id.layoutAnalysis)
        val tvAnalysis = view.findViewById<TextView>(R.id.tvAnalysisContent)
        val tvPrecaution = view.findViewById<TextView>(R.id.tvPrecautionContent)

        val generativeModel = GenerativeModel(
            modelName = "gemini-3.1-flash-lite",
            apiKey = apiKey
        )

        adviceButton.setOnClickListener {
            val query = symptomsInput.text.toString().trim()

            if (query.isNotEmpty()) {
                adviceButton.isEnabled = false
                adviceButton.text = getString(R.string.btn_get_advice) // Resets text after analyzing
                tvError?.visibility = View.GONE

                lifecycleScope.launch {
                    try {
                        // The prompt now forces the language to match the user's input script (e.g., Kannada)
                        val prompt = "As a veterinary assistant, analyze: '$query'. " +
                                "IMPORTANT: Detect the language of the input and respond ONLY in that language (e.g., if input is Kannada, respond in Kannada). " +
                                "Format your response exactly like this: " +
                                "SEVERITY: [Low/Medium/High] " +
                                "ANALYSIS: [Brief analysis] " +
                                "PRECAUTION: [First aid steps]"

                        val response = generativeModel.generateContent(prompt)
                        val fullText = response.text ?: "No response."

                        // Logic to parse the AI response based on the defined keys
                        if (fullText.contains("SEVERITY:") && fullText.contains("ANALYSIS:") && fullText.contains("PRECAUTION:")) {
                            val severityPart = fullText.substringAfter("SEVERITY:").substringBefore("ANALYSIS:").trim()
                            val analysisPart = fullText.substringAfter("ANALYSIS:").substringBefore("PRECAUTION:").trim()
                            val precautionPart = fullText.substringAfter("PRECAUTION:").trim()

                            updateSeverityUI(layoutSeverity, tvSeverityLabel, severityPart)

                            tvAnalysis.text = analysisPart
                            tvPrecaution.text = precautionPart

                            layoutSeverity.visibility = View.VISIBLE
                            layoutAnalysis.visibility = View.VISIBLE
                        } else {
                            tvAnalysis.text = fullText
                            layoutAnalysis.visibility = View.VISIBLE
                        }

                    } catch (e: Exception) {
                        tvError?.text = "Error: ${e.localizedMessage}"
                        tvError?.visibility = View.VISIBLE
                    } finally {
                        adviceButton.isEnabled = true
                        adviceButton.text = getString(R.string.btn_get_advice)
                    }
                }
            } else {
                // Localized error message if input is empty
                Toast.makeText(requireContext(), getString(R.string.fill_all_fields), Toast.LENGTH_SHORT).show()
            }
        }
        return view
    }

    private fun updateSeverityUI(layout: LinearLayout, label: TextView, level: String) {
        // High priority check for the background color and label icons
        when {
            level.contains("High", ignoreCase = true) -> {
                layout.background?.setTint(Color.parseColor("#FFEBEE"))
                label.text = "⚠️ HIGH SEVERITY THREAT"
                label.setTextColor(Color.parseColor("#B71C1C"))
            }
            level.contains("Medium", ignoreCase = true) -> {
                layout.background?.setTint(Color.parseColor("#FFF3E0"))
                label.text = "⚠️ MEDIUM SEVERITY THREAT"
                label.setTextColor(Color.parseColor("#E65100"))
            }
            else -> {
                layout.background?.setTint(Color.parseColor("#F1F8E9"))
                label.text = "✅ LOW SEVERITY THREAT"
                label.setTextColor(Color.parseColor("#33691E"))
            }
        }
    }
}