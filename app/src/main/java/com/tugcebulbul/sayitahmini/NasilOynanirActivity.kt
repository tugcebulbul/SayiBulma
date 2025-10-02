package com.tugcebulbul.sayitahmini

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.tugcebulbul.sayitahmini.databinding.ActivityNasilOynanirBinding

class NasilOynanirActivity : AppCompatActivity() {
    private lateinit var binding: ActivityNasilOynanirBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNasilOynanirBinding.inflate(layoutInflater)
        setContentView(binding.root)

    }
}