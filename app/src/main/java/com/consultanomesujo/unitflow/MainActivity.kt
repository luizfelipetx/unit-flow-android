package com.consultanomesujo.unitflow

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds

class MainActivity : AppCompatActivity() {
    private val categories = linkedMapOf(
        "Comprimento" to linkedMapOf("Metro" to 1.0, "Quilômetro" to 1000.0, "Centímetro" to 0.01, "Milha" to 1609.344, "Pé" to 0.3048),
        "Massa" to linkedMapOf("Quilograma" to 1.0, "Grama" to 0.001, "Libra" to 0.45359237, "Onça" to 0.0283495),
        "Volume" to linkedMapOf("Litro" to 1.0, "Mililitro" to 0.001, "Galão (EUA)" to 3.785411784, "Xícara" to 0.2365882365)
    )
    private lateinit var category: Spinner; private lateinit var from: Spinner; private lateinit var to: Spinner; private lateinit var input: EditText; private lateinit var result: TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(16), dp(12), dp(16), dp(4)); setBackgroundColor(Color.parseColor("#F0FDF4")) }
        root.addView(title(getString(R.string.app_name)))
        category = Spinner(this); from = Spinner(this); to = Spinner(this)
        input = EditText(this).apply { inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL or android.text.InputType.TYPE_NUMBER_FLAG_SIGNED; hint = "Valor"; textSize = 24f }
        result = TextView(this).apply { textSize = 28f; setTextColor(Color.parseColor("#166534")); gravity = Gravity.CENTER; setPadding(0, dp(24), 0, dp(24)) }
        root.addView(label("Categoria")); root.addView(category); root.addView(label("De")); root.addView(from); root.addView(label("Para")); root.addView(to); root.addView(input)
        root.addView(Button(this).apply { text = "Converter"; setOnClickListener { convert() } })
        root.addView(result, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        attachAd(root); setContentView(root)
        category.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, categories.keys.toList())
        category.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) { updateUnits() }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        }
    }
    private fun label(value: String) = TextView(this).apply { text = value; textSize = 14f; setTextColor(Color.DKGRAY); setPadding(0, dp(8), 0, dp(2)) }
    private fun updateUnits() { val names = categories.values.elementAt(category.selectedItemPosition).keys.toList(); val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, names); from.adapter = adapter; to.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, names); if (names.size > 1) to.setSelection(1) }
    private fun convert() { val value = input.text.toString().replace(',', '.').toDoubleOrNull(); if (value == null) { input.error = "Digite um número"; return }; val map = categories.values.elementAt(category.selectedItemPosition); val base = value * (map.values.elementAt(from.selectedItemPosition)); val converted = base / map.values.elementAt(to.selectedItemPosition); result.text = "%.6f %s".format(converted, map.keys.elementAt(to.selectedItemPosition)).trimEnd('0').trimEnd('.') }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun title(text: String): TextView = TextView(this).apply {
        this.text = text
        textSize = 24f
        setTextColor(Color.WHITE)
        setPadding(dp(16), dp(16), dp(16), dp(12))
        setBackgroundColor(Color.parseColor(getString(R.string.color_primary)))
    }

    private fun attachAd(root: LinearLayout) {
        val adView = AdView(this).apply {
            setAdSize(AdSize.BANNER)
            adUnitId = getString(R.string.admob_banner_id)
        }
        root.addView(adView, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { gravity = Gravity.CENTER_HORIZONTAL })
        MobileAds.initialize(this) { adView.loadAd(AdRequest.Builder().build()) }
    }

}
