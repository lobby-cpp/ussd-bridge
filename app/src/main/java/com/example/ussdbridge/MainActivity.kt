package com.example.ussdbridge

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.telephony.TelephonyManager
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*

class MainActivity : Activity() {
    private lateinit var codeInput: EditText
    private lateinit var sendButton: Button
    private lateinit var statusText: TextView
    private lateinit var responseText: TextView
    private val permissionRequestCode = 1001
    private var pendingCode: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
    }

    private fun buildScreen() {
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 32, 24, 24)
            setBackgroundColor(0xFFF7F8FA.toInt())
        }
        page.addView(TextView(this).apply {
            text = "USSD Bridge"; textSize = 28f
            setTextColor(0xFF17212B.toInt())
        })
        page.addView(TextView(this).apply {
            text = "Send a USSD request using the SIM selected by Android."
            textSize = 15f; setTextColor(0xFF59636E.toInt())
            setPadding(0, 8, 0, 24)
        })
        codeInput = EditText(this).apply {
            hint = "Enter USSD code, e.g. *170#"; textSize = 18f
            setSingleLine(true); setText("*170#")
        }
        page.addView(codeInput)
        sendButton = Button(this).apply {
            text = "Send USSD"; isAllCaps = false
            setOnClickListener { onSendClicked() }
        }
        page.addView(sendButton, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = 16 })
        statusText = TextView(this).apply {
            text = "Ready"; textSize = 14f
            setTextColor(0xFF087F5B.toInt()); setPadding(0, 24, 0, 8)
        }
        page.addView(statusText)
        page.addView(TextView(this).apply {
            text = "Network response"; textSize = 18f
            setTextColor(0xFF17212B.toInt()); setPadding(0, 12, 0, 8)
        })
        responseText = TextView(this).apply {
            text = "Your USSD response will appear here."
            textSize = 16f; setTextColor(0xFF263238.toInt())
            setPadding(16, 16, 16, 16); setBackgroundColor(0xFFFFFFFF.toInt())
            gravity = Gravity.TOP
        }
        page.addView(responseText, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        page.addView(TextView(this).apply {
            text = "Interactive USSD menu automation is not included in this first version."
            textSize = 12f; setTextColor(0xFF69737D.toInt())
            setPadding(0, 16, 0, 0)
        })
        setContentView(ScrollView(this).apply { addView(page) })
    }

    private fun onSendClicked() {
        val code = codeInput.text.toString().trim()
        if (!code.matches(Regex("^\\*[0-9*]+#$"))) {
            codeInput.error = "Enter a valid code, e.g. *170#"; return
        }
        if (checkSelfPermission(Manifest.permission.CALL_PHONE) !=
            PackageManager.PERMISSION_GRANTED) {
            pendingCode = code
            requestPermissions(arrayOf(Manifest.permission.CALL_PHONE), permissionRequestCode)
            return
        }
        sendUssd(code)
    }

    @Suppress("MissingPermission")
    private fun sendUssd(code: String) {
        val tm = getSystemService(TELEPHONY_SERVICE) as TelephonyManager
        sendButton.isEnabled = false
        statusText.text = "Sending request…"
        responseText.text = "Waiting for the mobile network…"
        try {
            tm.sendUssdRequest(code, object : TelephonyManager.UssdResponseCallback() {
                override fun onReceiveUssdResponse(
                    telephonyManager: TelephonyManager, request: String, response: CharSequence
                ) {
                    statusText.text = "Response received"
                    responseText.text = response.toString()
                    sendButton.isEnabled = true
                }
                override fun onReceiveUssdResponseFailed(
                    telephonyManager: TelephonyManager, request: String, failureCode: Int
                ) {
                    statusText.text = "Request failed (code $failureCode)"
                    responseText.text = "The device or network could not complete the request. Check SIM, signal and code."
                    sendButton.isEnabled = true
                }
            }, Handler(Looper.getMainLooper()))
        } catch (e: Exception) {
            statusText.text = "Could not send request"
            responseText.text = e.localizedMessage ?: "Unexpected error."
            sendButton.isEnabled = true
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == permissionRequestCode) {
            val code = pendingCode; pendingCode = null
            if (grantResults.isNotEmpty() &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED && code != null) {
                sendUssd(code)
            } else {
                statusText.text = "Permission not granted"
                responseText.text = "Phone permission is needed to send USSD requests."
                Toast.makeText(this, "Phone permission is required", Toast.LENGTH_LONG).show()
            }
        }
    }
}
