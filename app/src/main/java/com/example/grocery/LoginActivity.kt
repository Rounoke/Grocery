package com.example.grocery

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)
                                                                  //Checking 10 digit phone number and opening OTP box
        val etMobile = findViewById<EditText>(R.id.etMobileNumber)
        val etOtp = findViewById<EditText>(R.id.etOtp)

        etMobile.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                // Enable OTP field only if mobile number is 10 digits
                if (s?.length == 10) {
                    etOtp.isEnabled = true
                    etOtp.alpha = 1.0f // Make it fully opaque
                } else {
                    etOtp.isEnabled = false
                    etOtp.alpha = 0.5f // Keep it greyed out
                }
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
                                                          //checking OTP 4-digit and loading HomePage
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val eOtp = findViewById<EditText>(R.id.etOtp)

        btnLogin.setOnClickListener {
            // validation logic ( check if OTP is 4 digits)
            if (eOtp.length() == 4) {
                val intent = Intent(this, HomeActivity::class.java)
                startActivity(intent)
                finish()
            }
        }

    }

}