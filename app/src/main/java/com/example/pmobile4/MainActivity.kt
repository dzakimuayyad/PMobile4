package com.example.pmobile4

import AppExecutor
import android.R
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.pmobile4.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
        private lateinit var binding: ActivityMainBinding
        private lateinit var db: DatabaseWarga
        private lateinit var dao: WargaDao
        private lateinit var appExecutors: AppExecutor

        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
            binding = ActivityMainBinding.inflate(layoutInflater)
            setContentView(binding.root)

            appExecutors = AppExecutor()
            db = DatabaseWarga.getDatabase(applicationContext)
            dao = db.wargaDao()

            val statusAdapter = ArrayAdapter(
                this, R.layout.simple_spinner_item,
                listOf("Belum Menikah", "Menikah", "Cerai")
            )
            binding.spStatus.adapter = statusAdapter

            binding.btnSimpan.setOnClickListener {
                val nama = binding.etNama.text.toString()
                val nik = binding.etNik.text.toString()
                val kabupaten = binding.etKabupaten.text.toString()
                val kecamatan = binding.etKecamatan.text.toString()
                val desa = binding.etDesa.text.toString()
                val rt = binding.etRT.text.toString()
                val rw = binding.etRW.text.toString()
                val gender = if (binding.rbLaki.isChecked) "Laki-Laki" else "Perempuan"
                val status = binding.spStatus.selectedItem.toString()

                val warga = Warga(0, nama, nik, kabupaten, kecamatan, desa, rt, rw, gender, status)
                appExecutors.diskIO.execute {
                    dao.insert(warga)
                }
            }
            binding.btnReset.setOnClickListener {
                // Hapus semua input form
                binding.etNama.text.clear()
                binding.etNik.text.clear()
                binding.etKabupaten.text.clear()
                binding.etKecamatan.text.clear()
                binding.etDesa.text.clear()
                binding.etRT.text.clear()
                binding.etRW.text.clear()
                binding.rgGender.clearCheck()
                binding.spStatus.setSelection(0)

                // Jalankan perintah hapus data database
                appExecutors.diskIO.execute {
                    dao.deleteAll()
                    appExecutors.mainThread.execute {
                        Toast.makeText(this, "Semua data warga telah dihapus!", Toast.LENGTH_SHORT).show()
                    }
                }
            }


            dao.getAllWarga().observe(this) { list ->
                val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1,
                    list.map {
                        "${it.nama} (${it.jenisKelamin}) - ${it.statusPernikahan}\nNIK: ${it.nik}\nAlamat: RT ${it.rt}/RW ${it.rw}, ${it.desa}, ${it.kecamatan}, ${it.kabupaten}"
                    })
                binding.lvWarga.adapter = adapter
            }
        }
}