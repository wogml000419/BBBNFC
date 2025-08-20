package com.badboybunnies.bbbnfc

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.preference.PreferenceFragmentCompat

class CheckNfcActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.check_nfc_activity)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

}