package com.example.asf_jets.katalog

import android.widget.ImageView
import com.bumptech.glide.Glide
import com.example.asf_jets.R

// Menampilkan foto bibit dari alamat web; kalau kosong tampilkan logo
fun ImageView.muatGambarBibit(bibit: Bibit, paddingDp: Int = 24) {
    if (!bibit.gambar.isNullOrBlank()) {
        setPadding(0, 0, 0, 0)
        scaleType = ImageView.ScaleType.CENTER_CROP
        Glide.with(this).load(bibit.gambar).into(this)
    } else {
        val px = (paddingDp * resources.displayMetrics.density).toInt()
        setPadding(px, px, px, px)
        scaleType = ImageView.ScaleType.FIT_CENTER
        setImageResource(R.drawable.logo_icon_trans)
    }
}