package com.example.asf_jets.pesanan

import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.asf_jets.R
import com.example.asf_jets.databinding.ItemStatusPesananBinding
import com.example.asf_jets.katalog.Bibit
import com.example.asf_jets.katalog.DataBibit
import com.example.asf_jets.katalog.muatGambarBibit
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class StatusAdapter(
    private val onAksi: (Pesanan) -> Unit,
    private val onHapus: (Pesanan) -> Unit,
    private val onQr: (Pesanan) -> Unit
) : RecyclerView.Adapter<StatusAdapter.StatusViewHolder>() {

    private val daftar = mutableListOf<Pesanan>()
    var sudahDiulas: Set<String> = emptySet()

    class StatusViewHolder(val binding: ItemStatusPesananBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = StatusViewHolder(
        ItemStatusPesananBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: StatusViewHolder, position: Int) {
        val p = daftar[position]
        val ctx = holder.itemView.context
        val format = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))

        with(holder.binding) {
            tvIdPesanan.text = p.id
            tvNamaBibit.text = p.namaBibit
            tvDetail.text = "${p.jumlah} bibit · ${DataBibit.formatRupiah(p.total)}"
            tvWaktu.text = format.format(Date(p.waktu))
            ivFoto.muatGambarBibit(
                DataBibit.cariByNama(p.namaBibit) ?: Bibit(p.namaBibit, "", "", "", 0),
                paddingDp = 10
            )

            tvStatus.text = Pesanan.labelStatus(p.status)
            val warna = when (p.status) {
                Pesanan.DIPROSES -> R.color.warning
                Pesanan.DIKIRIM -> R.color.info
                else -> R.color.success
            }
            (tvStatus.background.mutate() as GradientDrawable)
                .setColor(ContextCompat.getColor(ctx, warna))
            tvStatus.setTextColor(
                ContextCompat.getColor(
                    ctx,
                    if (p.status == Pesanan.DIPROSES) R.color.primary else R.color.white
                )
            )

            val aktif = ContextCompat.getColor(ctx, R.color.primary_shade_2)
            val mati = ContextCompat.getColor(ctx, R.color.disabled)
            vProg1.setBackgroundColor(aktif)
            vProg2.setBackgroundColor(if (p.status >= Pesanan.DIKIRIM) aktif else mati)
            vProg3.setBackgroundColor(if (p.status >= Pesanan.SELESAI) aktif else mati)

            tvKeterangan.text = when (p.status) {
                Pesanan.DIPROSES -> "Pesanan sedang diproses Berkah Palma"
                Pesanan.DIKIRIM -> "Bibit sedang dalam pengiriman"
                else -> "Pesanan selesai. Terima kasih!"
            }
            // Tombol aksi hanya tersedia untuk pesanan yang sudah dikirim atau selesai.
            btnAksi.visibility = when (p.status) {
                Pesanan.DIKIRIM -> View.VISIBLE
                Pesanan.SELESAI -> View.VISIBLE
                else -> View.GONE
            }

            btnAksi.text = when (p.status) {
                Pesanan.DIKIRIM -> "Pesanan Diterima"
                Pesanan.SELESAI -> {
                    if (p.id in sudahDiulas) "Lihat Ulasan"
                    else "Beri Ulasan"
                }
                else -> ""
            }

            btnHapus.text = if (p.status == Pesanan.DIPROSES) "Batalkan" else "Hapus"
            btnAksi.setOnClickListener { onAksi(p) }
            btnHapus.setOnClickListener { onHapus(p) }
            btnQr.setOnClickListener { onQr(p) }
            btnHapus.text = if (p.status == Pesanan.DIPROSES) "Batalkan" else "Hapus"
            btnAksi.setOnClickListener { onAksi(p) }
            btnHapus.setOnClickListener { onHapus(p) }
            btnQr.setOnClickListener { onQr(p) }
        }
    }

    override fun getItemCount() = daftar.size

    fun isiData(data: List<Pesanan>) {
        daftar.clear()
        daftar.addAll(data)
        notifyDataSetChanged()
    }
}