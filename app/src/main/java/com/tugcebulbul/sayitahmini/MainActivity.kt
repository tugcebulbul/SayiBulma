package com.tugcebulbul.sayitahmini

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.tugcebulbul.sayitahmini.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    private var gizliSayi=""
    private var tahminGecmisi= mutableListOf<String>()
    private var tahminGecmisi2 = mutableListOf<String>()
    private var basamak = 4

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        basamak = intent.getIntExtra("basamak", 4)
        binding.tvSubtitle.text = "$basamak haneli sayıyı bul!"

        setupEditText()
        yeniGizliSayiUret()

        binding.buttonYeniOyun.setOnClickListener {
            yeniGizliSayiUret()
            Toast.makeText(this, "Yeni sayı üretildi", Toast.LENGTH_SHORT).show()
        }

        binding.buttonDene.setOnClickListener {
            tahminKontrolEt()
        }
        binding.editText6.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                tahminKontrolEt()
                true
            }else false

        }

        binding.textViewSayi.setOnClickListener {
            bitirOyunu()
        }
    }

    private fun bitirOyunu() {
        binding.textViewSayi.text = gizliSayi
        Toast.makeText(this, "Oyun bitti", Toast.LENGTH_SHORT).show()
        binding.buttonDene.visibility = View.GONE
        binding.numberlinearLayout.visibility = View.GONE
    }
    private fun setupEditText() {
        val editTexts = listOf(
            binding.editText1, binding.editText2, binding.editText3,
            binding.editText4, binding.editText5, binding.editText6
        )

        // Tüm EditTextleri önce gizle
        editTexts.forEach { it.visibility = View.GONE }

        // Sadece basamak sayısına kadar olanları göster
        for (i in 0 until basamak) {
            editTexts[i].visibility = View.VISIBLE
        }

        // TextWatcher ile otomatik focus geçişi ayarla
        for (i in 0 until basamak) {
            editTexts[i].addTextChangedListener(object : TextWatcher {
                var beforeLength = 0
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                    beforeLength = s?.length ?: 0
                }
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    // Bir karakter girilince bir sonraki EditText'e geç
                    if (s?.length == 1 && i < basamak - 1) {
                        editTexts[i + 1].requestFocus()
                    }
                }
                override fun afterTextChanged(s: Editable?) {
                    // Silme işlemi yapıldığında bir önceki EditText'e geç
                    if (beforeLength == 1 && (s?.length ?: 0) == 0 && i > 0) {
                        editTexts[i - 1].requestFocus()
                    }
                }
            })
        }
    }

    private  fun yeniGizliSayiUret(){
        val ilkBasamak = (1..9).random()
        val kalanRakamlar = (0..9).filter { it != ilkBasamak }.shuffled().take(basamak-1)
        val sayiListesi = listOf(ilkBasamak)+kalanRakamlar
        gizliSayi = sayiListesi.joinToString("") { it.toString() }

        binding.textViewSayi.text = "*".repeat(basamak)
        tahminGecmisi.clear()
        tahminGecmisi2.clear()
        binding.textViewGecmis.text = ""
        binding.textViewGecmisi2.text = ""

        binding.buttonDene.visibility = View.VISIBLE
        binding.numberlinearLayout.visibility = View.VISIBLE
    }

    private fun tahminKontrolEt() {
        val editTexts = listOf(
            binding.editText1, binding.editText2, binding.editText3,
            binding.editText4, binding.editText5, binding.editText6
        ).take(basamak)

        val tahmin = editTexts.joinToString("") { it.text.toString() }

        // Tahminin doğru uzunlukta olup olmadığını kontrol et
        if (tahmin.length != basamak) {
            Toast.makeText(this, "Lütfen tüm kutuları doldurun", Toast.LENGTH_SHORT).show()
            return
        }

        // Rakamların tekrar etmediğini kontrol et
        if (tahmin.toSet().size != basamak) {
            Toast.makeText(this, "Rakamlar tekrar etmemeli!", Toast.LENGTH_SHORT).show()
            return
        }

        // Tahmin sonucunu hesapla
        val sonuc = tahminKontrol(tahmin)
        tahminGecmisi.add(tahmin)
        tahminGecmisi2.add(sonuc)

        // Tahmin geçmişini güncelle
        binding.textViewGecmis.text = tahminGecmisi.joinToString("\n")
        binding.textViewGecmisi2.text = tahminGecmisi2.joinToString("\n")

        // ScrollView otomatik kaydır
        binding.scrollView.post { binding.scrollView.fullScroll(View.FOCUS_DOWN) }
        binding.scrollView2.post { binding.scrollView2.fullScroll(View.FOCUS_DOWN) }

        // EditTextleri temizle ve ilk EditText'e focus
        editTexts.forEach { it.text.clear() }
        editTexts[0].requestFocus()

        // Eğer doğru tahmin ise oyunu bitir
        if (tahmin == gizliSayi) {
            binding.textViewSayi.text = gizliSayi
            Toast.makeText(this, "Tebrikler! Doğru sayıyı buldunuz", Toast.LENGTH_SHORT).show()
            binding.buttonDene.visibility = View.GONE
            binding.numberlinearLayout.visibility = View.GONE
            binding.confettiView.visibility = View.VISIBLE
            binding.confettiView.playAnimation()
        }
    }

    private fun tahminKontrol(tahmin: String): String {
        var arti = 0
        var eksi = 0

        val gizliSayiKopya = gizliSayi.toCharArray()
        val tahminKopya = tahmin.toCharArray()

        // Önce artıları say (doğru rakam ve doğru yer)
        for (i in tahmin.indices) {
            if (tahmin[i] == gizliSayi[i]) {
                arti++
                gizliSayiKopya[i] = '-' // bir daha kullanılmasın
                tahminKopya[i] = '*'     // bir daha sayılmasın
            }
        }

        // Şimdi eksileri say (doğru rakam ama yanlış yer)
        for (i in tahmin.indices) {
            if (tahminKopya[i] != '*') {
                val index = gizliSayiKopya.indexOf(tahminKopya[i])
                if (index != -1) {
                    eksi++
                    gizliSayiKopya[index] = '-' // bu rakamı kullandık birdaha saymamak için
                }
            }
        }
        return "+$arti  -$eksi"
    }
}