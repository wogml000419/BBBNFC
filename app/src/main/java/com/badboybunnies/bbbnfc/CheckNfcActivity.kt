package com.badboybunnies.bbbnfc

import android.app.PendingIntent
import android.content.Intent
import android.content.IntentFilter
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.tech.NfcF
import android.os.Bundle
import android.provider.Settings
import android.util.Base64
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
    private lateinit var nfcIdText: TextView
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
    private var nfcCheckState = NfcCheckState.ENABLED

    private lateinit var nfcId: List<Byte>

    public override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.check_nfc_activity)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // TODO: NFC 안 켜져있을 때 유도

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
        nfcIdText = findViewById(R.id.text_current_nfc_id)
        nfcCheckRunButton = findViewById(R.id.button_run_nfc_check)
        nfcCheckCancelButton = findViewById(R.id.button_cancel_nfc_check)
        nfcCheckingText = findViewById(R.id.text_nfc_checking)
        changeModeButton = findViewById(R.id.button_change_mode)

        changeModeButton.setOnClickListener {
            if (currentMode == Mode.CHECK) {
                setCurrentMode(Mode.SET)
            } else if (currentMode == Mode.SET) {
                if (nfcId.isEmpty()) {
                    Toast.makeText(this, getString(R.string.toast_please_set_nfc_id), Toast.LENGTH_LONG).show()
                } else {
                    setCurrentMode(Mode.CHECK)
                }
            }
        }

        nfcCheckRunButton.setOnClickListener {
            onNfcEnableChanged(true)
        }

        nfcCheckCancelButton.setOnClickListener {
            onNfcEnableChanged(false)
        }

        val pref = getSharedPreferences("nfcIdCache", MODE_PRIVATE)
        val cachedNfcId = pref.getString("nfcId", null)
        if (cachedNfcId != null && cachedNfcId.isNotEmpty()) {
            setCurrentNfcId(Base64.decode(cachedNfcId, Base64.DEFAULT).toList())
        } else {
            setCurrentNfcId(emptyList())
        }
        setCurrentMode(if (nfcId.isEmpty()) Mode.SET else Mode.CHECK)
        onNfcEnableChanged(nfcCheckState == NfcCheckState.ENABLED)
    }

    public override fun onPause() {
        super.onPause()
        nfcAdapter.disableForegroundDispatch(this)
    }

    public override fun onResume() {
        super.onResume()
        if (!nfcAdapter.isEnabled) {
            Toast.makeText(this, getString(R.string.toast_please_on_nfc), Toast.LENGTH_LONG).show()
            val nfcSettingsIntent = Intent(Settings.ACTION_NFC_SETTINGS)
            startActivity(nfcSettingsIntent)
        }
        if (nfcCheckState == NfcCheckState.ENABLED) {
            nfcAdapter.enableForegroundDispatch(this, pendingIntent, intentFiltersArray, null)
        }
    }

    public override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val tagFromIntent: Tag? = intent.getParcelableExtra(NfcAdapter.EXTRA_TAG)
        if (tagFromIntent != null) {
            Log.d("BBBNFC", tagFromIntent.id.toString())
            if (currentMode == Mode.CHECK) {
                if (tagFromIntent.id.contentEquals(nfcId.toByteArray())) {
                    Log.d("BBBNFC", "NFC tag is correct!")
                    Toast.makeText(this, getString(R.string.toast_nfc_check_success), Toast.LENGTH_SHORT).show()
                } else {
                    Log.d("BBBNFC", "NFC tag is incorrect!")
                    Toast.makeText(this, getString(R.string.toast_nfc_check_fail), Toast.LENGTH_SHORT).show()
                }
            } else if (currentMode == Mode.SET) {
                setCurrentNfcId(tagFromIntent.id.toList())
                Log.d("BBBNFC", "Set NFC tag to: $nfcId")
                Toast.makeText(this, getString(R.string.toast_nfc_set_success), Toast.LENGTH_LONG).show()
                setCurrentMode(Mode.CHECK)
                // TODO: 로컬에 ID 저장,
            }
        }
    }

    fun onNfcEnableChanged(enabled: Boolean) {
        val boolToVisibility = { b: Boolean ->
            if (b) View.VISIBLE else View.INVISIBLE
        }
        nfcCheckRunButton.visibility = boolToVisibility(!enabled)
        nfcCheckCancelButton.visibility = boolToVisibility(enabled)
        nfcCheckingText.visibility = boolToVisibility(enabled)
        nfcCheckState = if (enabled) NfcCheckState.ENABLED else NfcCheckState.NOT_ENABLED
        if (enabled) {
            nfcAdapter.enableForegroundDispatch(this, pendingIntent, intentFiltersArray, null)
        }
        else {
            nfcAdapter.disableForegroundDispatch(this)
        }
    }

    fun setCurrentMode(mode: Mode) {
        currentMode = mode;
        if (mode == Mode.SET) {
            titleText.text = getString(R.string.title_set_nfc)
            changeModeButton.text = getString(R.string.button_to_check)
            nfcIdText.visibility = View.INVISIBLE
        }
        else if (mode == Mode.CHECK) {
            titleText.text = getString(R.string.title_check_nfc)
            changeModeButton.text = getString(R.string.button_to_set)
            nfcIdText.visibility = View.VISIBLE
        }
    }

    fun setCurrentNfcId(id: List<Byte>) {
        nfcId = id
        nfcIdText.text = getString(R.string.text_current_nfc_id) + id.toString()
        val pref = getSharedPreferences("nfcIdCache", MODE_PRIVATE)
        pref.edit().putString("nfcId", Base64.encodeToString(id.toByteArray(), Base64.DEFAULT)).apply()
    }
}