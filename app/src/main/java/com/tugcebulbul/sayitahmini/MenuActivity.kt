package com.tugcebulbul.sayitahmini

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.tugcebulbul.sayitahmini.data.PrefsManager
import com.tugcebulbul.sayitahmini.databinding.ActivityMenuBinding
import com.tugcebulbul.sayitahmini.logic.LevelManager

class MenuActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMenuBinding
    private lateinit var prefs: PrefsManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMenuBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefs = PrefsManager(this)
    }

    override fun onResume() {
        super.onResume()
        updateUI()
    }

    private fun updateUI() {
        // User Stats
        val level = prefs.currentLevel
        val currentXp = prefs.currentXP
        val nextXp = LevelManager.getXpForNextLevel(level)
        val progress = (currentXp.toFloat() / nextXp.toFloat() * 100).toInt()

        binding.tvLevel.text = level.toString()
        binding.pbXp.max = 100
        binding.pbXp.progress = progress
        binding.tvXpInfo.text = getString(R.string.menu_xp_info, currentXp, nextXp)
        binding.tvGold.text = getString(R.string.menu_gold, prefs.gold)

        // Mode Locking
        setupButton(binding.btn4, 4, level)
        setupButton(binding.btn5, 5, level)
        setupButton(binding.btn6, 6, level)

        binding.btnNasilOynanir.setOnClickListener {
            startActivity(Intent(this, HowToPlayActivity::class.java))
        }
    }

    private fun setupButton(button: android.widget.Button, digits: Int, level: Int) {
        val isUnlocked = LevelManager.isModeUnlocked(digits, level)
        button.isEnabled = isUnlocked
        
        if (isUnlocked) {
            button.alpha = 1.0f
            if (digits == 4) { // Primary Button Style manually applied if needed or just rely on XML
                // XML handles style
            }
            button.text = getString(R.string.menu_mode_digits, digits)
            button.setOnClickListener { startGame(digits) }
        } else {
            button.alpha = 0.5f // Dim locked buttons
            val unlockLevel = if (digits == 5) 5 else 10
            button.text = getString(R.string.menu_mode_locked, unlockLevel)
            button.setOnClickListener {
                Toast.makeText(this, getString(R.string.menu_toast_locked, unlockLevel), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun startGame(digitCount: Int) {
        val intent = Intent(this, MainActivity::class.java)
        intent.putExtra("digitCount", digitCount)
        startActivity(intent)
    }
}