package com.tugcebulbul.sayitahmini

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.tugcebulbul.sayitahmini.databinding.ActivityMenuBinding

class MenuActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMenuBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMenuBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btn4.setOnClickListener {
            startGame(4)
        }
        binding.btn5.setOnClickListener {
            startGame(5)
        }
        binding.btn6.setOnClickListener {
            startGame(6)

        }
        binding.btnNasilOynanir.setOnClickListener {
            val intent = Intent(this, NasilOynanirActivity::class.java)
            startActivity(intent)
        }


    }
    private fun startGame(basamak:Int){
        val intent = Intent(this, MainActivity::class.java)
        intent.putExtra("basamak", basamak)
        startActivity(intent)
    }
}