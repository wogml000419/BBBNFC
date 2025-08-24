package com.badboybunnies.bbbnfc

import android.app.PendingIntent
import android.content.Intent
import android.content.IntentFilter
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.tech.NfcF
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class CheckNfcActivity : AppCompatActivity() {

    private lateinit var nfcAdapter: NfcAdapter
    private lateinit var pendingIntent: PendingIntent
    private lateinit var intentFiltersArray: Array<IntentFilter>
//    private lateinit var techListArray: Array<Array<String>>
    private lateinit var titleText: TextView
    private lateinit var nfcCheckRunButton: Button
    private lateinit var nfcCheckCancelButton: Button
    private lateinit var nfcCheckingText: TextView
    private lateinit var changeModeButton: Button

    enum class Mode {
        CHECK,
        SET,
    }
    private var currentMode = Mode.CHECK

    enum class NfcCheckState {
        NOT_ENABLED,
        ENABLED,
    }
    private var nfcCheckState = NfcCheckState.NOT_ENABLED

    public override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.check_nfc_activity)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        nfcAdapter = NfcAdapter.getDefaultAdapter(this)
        if (nfcAdapter == null) {
            Log.e("BBBNFC", "NFC is not available on this device.")
            // Disable NFC related UI, show a message
            Toast.makeText(this, "NFC not available", Toast.LENGTH_LONG).show()
            // Potentially finish() or disable NFC features
        }
        Log.d("BBBNFC", "NFC Adapter obtained.")

        val intent = Intent(this, javaClass).apply {
            addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        pendingIntent = PendingIntent.getActivity(this, 0, intent,
            PendingIntent.FLAG_MUTABLE)
//        val ndef = IntentFilter(NfcAdapter.ACTION_NDEF_DISCOVERED).apply {
//            try {
//                addDataType("*/*")    /* Handles all MIME based dispatches.
//                                 You should specify only the ones that you need. */
//            } catch (e: IntentFilter.MalformedMimeTypeException) {
//                throw RuntimeException("fail", e)
//            }
//        }
//        intentFiltersArray = arrayOf(ndef)
        val anyTagFilter = IntentFilter(NfcAdapter.ACTION_TAG_DISCOVERED)
        intentFiltersArray = arrayOf(anyTagFilter)

        titleText = findViewById(R.id.title_nfc_state)
        nfcCheckRunButton = findViewById(R.id.button_run_nfc_check)
        nfcCheckCancelButton = findViewById(R.id.button_cancel_nfc_check)
        nfcCheckingText = findViewById(R.id.text_nfc_checking)
        changeModeButton = findViewById(R.id.button_change_mode)

        changeModeButton.setOnClickListener {
            if (currentMode == Mode.CHECK) {
                currentMode = Mode.SET
                titleText.text = getString(R.string.title_set_nfc)
                changeModeButton.text = getString(R.string.button_to_check)
            }
            else if (currentMode == Mode.SET) {
                currentMode = Mode.CHECK
                titleText.text = getString(R.string.title_check_nfc)
                changeModeButton.text = getString(R.string.button_to_set)
            }
        }

        nfcCheckRunButton.setOnClickListener {
            onNfcEnableChanged(true)
        }

        nfcCheckCancelButton.setOnClickListener {
            onNfcEnableChanged(false)
        }

        onNfcEnableChanged(false)
    }

    public override fun onPause() {
        super.onPause()
        nfcAdapter.disableForegroundDispatch(this)
    }

    public override fun onResume() {
        super.onResume()
        Log.d("BBBNFC", "onResume called. nfcCheckState: $nfcCheckState")
        if (nfcCheckState == NfcCheckState.ENABLED) {
            Log.d("BBBNFC", "Attempting to enable foreground dispatch.")
            nfcAdapter.enableForegroundDispatch(this, pendingIntent, intentFiltersArray, null)
        } else {
            Log.d("BBBNFC", "Foreground dispatch not enabled because nfcCheckState is not ENABLED.")
        }
    }

    public override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val tagFromIntent: Tag? = intent.getParcelableExtra(NfcAdapter.EXTRA_TAG)
        if (tagFromIntent != null) {
            Log.d("BBBNFC", tagFromIntent.toString())
        }
    }

    fun onNfcEnableChanged(enabled: Boolean) {
        Log.d("BBBNFC", "onNfcEnableChanged called with enabled: $enabled") // Add this log
        val boolToVisibility = { b: Boolean ->
            if (b) View.VISIBLE else View.INVISIBLE
        }
        nfcCheckRunButton.visibility = boolToVisibility(!enabled)
        nfcCheckCancelButton.visibility = boolToVisibility(enabled)
        nfcCheckingText.visibility = boolToVisibility(enabled)
        nfcCheckState = if (enabled) NfcCheckState.ENABLED else NfcCheckState.NOT_ENABLED
        if (enabled) {
            Log.d("BBBNFC", "Actually calling nfcAdapter.enableForegroundDispatch from onNfcEnableChanged")
            nfcAdapter.enableForegroundDispatch(this, pendingIntent, intentFiltersArray, null)
        }
        else {
            nfcAdapter.disableForegroundDispatch(this)
        }
    }

}