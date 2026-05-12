package com.example.grocery

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.*
import androidx.activity.ComponentActivity


class CheckoutActivity : ComponentActivity() {

    private lateinit var etBuilding: EditText
    private lateinit var etStreet: EditText
    private lateinit var etLocality: EditText
    private lateinit var etPincode: EditText
    private lateinit var rgPayment: RadioGroup
    private lateinit var rgOnlineOptions: RadioGroup
    private lateinit var btnPlaceOrder: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_checkout)

        etBuilding = findViewById(R.id.etBuilding)
        etStreet = findViewById(R.id.etStreet)
        etLocality = findViewById(R.id.etLocality)
        etPincode = findViewById(R.id.etPincode)
        rgPayment = findViewById<RadioGroup>(R.id.rgPayment)
        rgOnlineOptions = findViewById<RadioGroup>(R.id.rgOnlineOptions)
        btnPlaceOrder = findViewById<Button>(R.id.btnFinalPlaceOrder)


        // Add TextWatchers to all inputs
        val inputWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                checkValidation()
            }
            override fun afterTextChanged(s: Editable?) {}
        }

        etBuilding.addTextChangedListener(inputWatcher)
        etStreet.addTextChangedListener(inputWatcher)
        etLocality.addTextChangedListener(inputWatcher)
        etPincode.addTextChangedListener(inputWatcher)


        // Listener for Payment Group
        rgPayment.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId == R.id.rbOnline) {
                rgOnlineOptions.visibility = View.VISIBLE
                rgOnlineOptions.clearCheck()
            } else {
                rgOnlineOptions.visibility = View.GONE
            }
            checkValidation()
        }

        rgOnlineOptions.setOnCheckedChangeListener { _, _ -> checkValidation() }

        btnPlaceOrder.setOnClickListener {
            // Here you would clear the Room DB and go back to Home
            val intent = Intent(this, OrderSuccessActivity::class.java)
            startActivity(intent)
            finish() // Close checkout so they can't go back
        }
    }

    //Checks the opens Place Order button
    private fun checkValidation() {
        val isAddressFilled = etBuilding.text.isNotBlank() &&
                etStreet.text.isNotBlank() &&
                etLocality.text.isNotBlank() &&
                etPincode.text.isNotBlank()

        val isPaymentSelected = if (rgPayment.checkedRadioButtonId == R.id.rbOnline) {
            rgOnlineOptions.checkedRadioButtonId != -1 // Must select PhonePe or GPay
        } else {
            rgPayment.checkedRadioButtonId != -1 // COD is enough
        }

        if (isAddressFilled && isPaymentSelected) {
            btnPlaceOrder.isEnabled = true
            btnPlaceOrder.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#FFD700"))
        } else {
            btnPlaceOrder.isEnabled = false
            btnPlaceOrder.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#555555"))
        }
    }

}