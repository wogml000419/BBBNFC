package com.badboybunnies.bbbnfc

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class CheckNfcActivity : AppCompatActivity() {

    lateinit var titleText : TextView
    lateinit var nfcCheckRunButton : Button
    lateinit var nfcCheckCancelButton : Button
    lateinit var nfcCheckingText : TextView
    lateinit var changeModeButton : Button

    enum class Mode {
        CHECK,
        SET,
    }
    var currentMode = Mode.CHECK

    enum class NfcCheckState {
        NOT_ENABLED,
        ENABLED,
    }
    var nfcCheckState = NfcCheckState.NOT_ENABLED

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.check_nfc_activity)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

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

    fun onNfcEnableChanged(enabled: Boolean) {
        val boolToVisibility = { b: Boolean ->
            if (b) View.VISIBLE else View.INVISIBLE
        }
        nfcCheckRunButton.visibility = boolToVisibility(!enabled)
        nfcCheckCancelButton.visibility = boolToVisibility(enabled)
        nfcCheckingText.visibility = boolToVisibility(enabled)
    }

}