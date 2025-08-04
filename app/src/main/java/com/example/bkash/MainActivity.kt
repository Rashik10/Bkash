package com.example.bkash

import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.getSystemService
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    private lateinit var etAccountNumber: EditText
    private lateinit var etPin: EditText
    private lateinit var keypadLayout: LinearLayout
    private lateinit var btnNext: TextView
    private var focusedField: EditText? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        etAccountNumber = findViewById(R.id.etAccountNumber)
        etPin = findViewById(R.id.etPin)
        // Prevent system keyboard for PIN field
        etPin.showSoftInputOnFocus = false
        etAccountNumber.showSoftInputOnFocus = false
        keypadLayout = findViewById(R.id.customKeypad)
        btnNext = keypadLayout.findViewById(R.id.btnNext)

        // Hide system keyboard and show custom keypad on focus
        etAccountNumber.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                focusedField = etAccountNumber
                showKeypad()
            }
        }
        etPin.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                focusedField = etPin
                showKeypad()
            }
        }

        // Hide system keyboard if user taps EditText
        etAccountNumber.setOnClickListener {
            focusedField = etAccountNumber
            showKeypad()
        }
        etPin.setOnClickListener {
            focusedField = etPin
            showKeypad()
        }

        // Keypad button listeners
        val btnIds = listOf(
            R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4, R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9
        )
        for (id in btnIds) {
            keypadLayout.findViewById<Button>(id).setOnClickListener {
                val digit = (it as Button).text.toString()
                insertDigit(digit)
            }
        }
        keypadLayout.findViewById<Button>(R.id.btnBack).setOnClickListener {
            deleteDigit()
        }

        // Next button
        btnNext.isEnabled = false
        btnNext.alpha = 0.5f
        // Hardcoded credentials for testing
        val correctMobile = "01712345678" // Replace with your test number
        val correctPin = "12345" // Replace with your test pin
        keypadLayout.findViewById<ImageView>(R.id.btnArrow).setOnClickListener {
            if (btnNext.isEnabled) {
                val enteredMobile = etAccountNumber.text.toString()
                val enteredPin = etPin.text.toString()
                if (enteredMobile == correctMobile && enteredPin == correctPin) {
                    val intent = android.content.Intent(this, HomeActivity::class.java)
                    startActivity(intent)
                } else {
                    android.widget.Toast.makeText(this, "Mobile number or PIN is incorrect", android.widget.Toast.LENGTH_SHORT).show()
                }
            }
        }
        // Right arrow button in keypad grid
        keypadLayout.findViewById<ImageButton>(R.id.btnSubmit).setOnClickListener {
            if (btnNext.isEnabled) {
                keypadLayout.findViewById<ImageView>(R.id.btnArrow).performClick()
            }
        }
    }

    private fun showKeypad() {
        keypadLayout.visibility = View.VISIBLE
        // Hide system keyboard
        val imm = getSystemService<InputMethodManager>()
        imm?.hideSoftInputFromWindow(currentFocus?.windowToken, 0)
    }

    private fun insertDigit(digit: String) {
        focusedField?.let { field ->
            val maxLen = if (field.id == R.id.etPin) 5 else 14
            if (field.text.length < maxLen) {
                field.text.append(digit)
                if (field.id == R.id.etPin) {
                    updateNextButtonState()
                }
            }
        }
    }

    private fun deleteDigit() {
        focusedField?.let { field ->
            val text = field.text
            if (text.isNotEmpty()) {
                text.delete(text.length - 1, text.length)
                if (field.id == R.id.etPin) {
                    updateNextButtonState()
                }
            }
        }
    }

    private fun updateNextButtonState() {
        val pin = etPin.text.toString()
        if (pin.length == 5) {
            btnNext.isEnabled = true
            btnNext.alpha = 1f
        } else {
            btnNext.isEnabled = false
            btnNext.alpha = 0.5f
        }
    }
}