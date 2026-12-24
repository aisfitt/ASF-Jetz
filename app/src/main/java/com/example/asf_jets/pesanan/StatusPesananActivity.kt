package com.example.asf_jets.pesanan

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.asf_jets.BaseActivity
import com.example.asf_jets.R

class StatusPesananActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val intent = Intent(this, BaseActivity::class.java)
        intent.putExtra(BaseActivity.EXTRA_TAB, R.id.pesanan)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        startActivity(intent)
        finish()
    }
}