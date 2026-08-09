package com.tugcebulbul.sayitahmini

import android.app.AlertDialog
import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.os.CountDownTimer
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.LinearLayout
import android.widget.TextView
import android.view.KeyEvent
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.tugcebulbul.sayitahmini.data.PrefsManager
import com.tugcebulbul.sayitahmini.databinding.ActivityMainBinding
import com.tugcebulbul.sayitahmini.databinding.DialogGameOverBinding
import com.tugcebulbul.sayitahmini.logic.ScoreManager
import com.tugcebulbul.sayitahmini.logic.GameLogic

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var prefs: PrefsManager

    private var secretNumber = ""
    private var digitCount = 4

    // Game State
    private var score = 0
    private var startTimeMillis = 0L
    private var attempts = 0
    private var isGameRunning = false
    private val eliminatedDigits = mutableSetOf<Char>()

    // Timer
    private var timer: CountDownTimer? = null
    private var timeSeconds = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefs = PrefsManager(this)
        digitCount = intent.getIntExtra("digitCount", 4)

        setupUI()
        startNewGame()
    }

    private fun setupUI() {
        binding.tvLevelInfo.text = getString(R.string.game_level_info, digitCount)

        binding.buttonDene.setOnClickListener { checkGuess() }

        // Hints
        binding.btnHintReveal.setOnClickListener { useHint(true) }
        binding.btnHintEliminate.setOnClickListener { useHint(false) }

        // Give Up by clicking hidden number
        binding.textViewSayi.setOnClickListener {
            if (isGameRunning) {
                showGiveUpDialog()
            }
        }

        setupEditTexts()
    }

    private fun showGiveUpDialog() {
        AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle("Pes mi ediyorsun?")
                .setMessage("Sayıyı bulamadın mı? Gizli sayıyı görmek ve pes etmek istiyor musun? Puan kazanamayacaksın.")
                .setPositiveButton("Evet, Pes Et") { _, _ -> onGameLost() }
                .setNegativeButton("İptal", null)
                .show()
    }

    private fun startNewGame() {
        // Reset State
        isGameRunning = true
        attempts = 0
        timeSeconds = 0
        score = 0
        eliminatedDigits.clear()

        binding.confettiView.visibility = View.GONE
        binding.historyContainer.removeAllViews()
        binding.tvHistoryPlaceholder.visibility = View.VISIBLE
        binding.buttonDene.visibility = View.VISIBLE
        binding.inputCard.visibility = View.VISIBLE
        binding.bottomBar.visibility = View.VISIBLE

        binding.tvGameGold.text = getString(R.string.game_gold, prefs.gold)
        binding.tvScore.text = getString(R.string.game_score, 0)

        // Generate Number using GameLogic
        secretNumber = GameLogic.generateSecretNumber(digitCount)

        binding.textViewSayi.text = "*".repeat(digitCount)

        // Start Timer
        startTimer()
    }

    private fun startTimer() {
        timer?.cancel()
        timer =
                object : CountDownTimer(300000, 1000) { // 5 min cap
                            override fun onTick(millisUntilFinished: Long) {
                                timeSeconds++
                                val min = timeSeconds / 60
                                val sec = timeSeconds % 60
                                binding.tvTime.text = String.format("%02d:%02d", min, sec)
                                
                                // Update dynamic score
                                val currentScore = ScoreManager.calculateScore(digitCount, attempts + 1, timeSeconds)
                                binding.tvScore.text = "Puan: $currentScore"
                            }
                            override fun onFinish() {
                                // Time up logic (optional)
                            }
                        }
                        .start()
    }

    private fun setupEditTexts() {
        val allEdits =
                listOf(
                        binding.editText1,
                        binding.editText2,
                        binding.editText3,
                        binding.editText4,
                        binding.editText5,
                        binding.editText6
                )

        allEdits.forEach {
            it.visibility = View.GONE
            it.text.clear()
        }

        val activeEdits = allEdits.take(digitCount)
        activeEdits.forEachIndexed { i, editText ->
            editText.visibility = View.VISIBLE
            editText.addTextChangedListener(
                    object : TextWatcher {
                        override fun beforeTextChanged(
                                s: CharSequence?,
                                start: Int,
                                count: Int,
                                after: Int
                        ) {}
                        override fun onTextChanged(
                                s: CharSequence?,
                                start: Int,
                                before: Int,
                                count: Int
                        ) {
                            if ((s?.length ?: 0) == 1 && i < digitCount - 1) {
                                activeEdits[i + 1].requestFocus()
                            }
                        }
                        override fun afterTextChanged(s: Editable?) {
                            // Don't auto-jump backwards here. Let the KeyListener handle backspace.
                        }
                    }
            )
            
            editText.setOnKeyListener { _, keyCode, event ->
                if (keyCode == KeyEvent.KEYCODE_DEL && event.action == KeyEvent.ACTION_DOWN) {
                    if (editText.text.isEmpty() && i > 0) {
                        activeEdits[i - 1].requestFocus()
                        return@setOnKeyListener true
                    }
                }
                false
            }
        }
        
        activeEdits.last().imeOptions = EditorInfo.IME_ACTION_DONE
        activeEdits.last().setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                checkGuess()
                true
            } else false
        }
        
        activeEdits[0].requestFocus()
    }

    private fun checkGuess() {
        val editTexts =
                listOf(
                                binding.editText1,
                                binding.editText2,
                                binding.editText3,
                                binding.editText4,
                                binding.editText5,
                                binding.editText6
                        )
                        .take(digitCount)

        val guess = editTexts.joinToString("") { it.text.toString() }

        if (guess.length != digitCount) {
            Toast.makeText(this, "Lütfen tüm kutuları doldurun", Toast.LENGTH_SHORT).show()
            return
        }
        if (guess.toSet().size != digitCount) {
            Toast.makeText(this, "Rakamlar tekrar etmemeli!", Toast.LENGTH_SHORT).show()
            return
        }

        attempts++
        
        // Evaluate with GameLogic
        val result = GameLogic.evaluateGuess(secretNumber, guess)
        val resultString = "+${result.first}  -${result.second}"
        
        addHistoryRow(guess, resultString)
        
        // Update dynamic score immediately after attempt increases
        val currentScore = ScoreManager.calculateScore(digitCount, attempts + 1, timeSeconds)
        binding.tvScore.text = "Puan: $currentScore"

        // Clear inputs safely backwards to prevent focus jumping
        for (i in editTexts.indices.reversed()) {
            editTexts[i].text.clear()
        }
        editTexts[0].requestFocus()
        
        val imm = getSystemService(android.content.Context.INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager
        imm.showSoftInput(editTexts[0], android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT)

        if (guess == secretNumber) {
            onGameWon()
        }
    }

    private fun addHistoryRow(guess: String, resultString: String) {
        binding.tvHistoryPlaceholder.visibility = View.GONE

        val row =
                LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    weightSum = 2f
                    setPadding(16, 16, 16, 16)
                }

        val guessContainer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        for (char in guess) {
            val tvDigit = TextView(this).apply {
                text = char.toString()
                setTextColor(Color.WHITE)
                textSize = 20f
                typeface = android.graphics.Typeface.DEFAULT_BOLD
                setPadding(8, 0, 8, 0)
                
                setOnClickListener {
                    if (eliminatedDigits.contains(char)) {
                        eliminatedDigits.remove(char)
                    } else {
                        eliminatedDigits.add(char)
                    }
                    refreshHistoryStrikeThroughs()
                }
            }
            guessContainer.addView(tvDigit)
        }


        val tvResult =
                TextView(this).apply {
                    text = resultString
                    layoutParams =
                            LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                    setTextColor(Color.parseColor("#4CC9F0")) // Neon Blue
                    textSize = 20f
                    gravity = Gravity.CENTER
                    typeface = android.graphics.Typeface.DEFAULT_BOLD
                }

        row.addView(guessContainer)
        row.addView(tvResult)

        binding.historyContainer.addView(row, 0) // Add to top
        refreshHistoryStrikeThroughs()
    }

    private fun refreshHistoryStrikeThroughs() {
        for (i in 0 until binding.historyContainer.childCount) {
            val row = binding.historyContainer.getChildAt(i) as? LinearLayout ?: continue
            val guessContainer = row.getChildAt(0) as? LinearLayout ?: continue
            for (j in 0 until guessContainer.childCount) {
                val tvDigit = guessContainer.getChildAt(j) as? TextView ?: continue
                val char = tvDigit.text.toString().firstOrNull() ?: continue
                if (eliminatedDigits.contains(char)) {
                    tvDigit.paintFlags = tvDigit.paintFlags or android.graphics.Paint.STRIKE_THRU_TEXT_FLAG
                    tvDigit.setTextColor(android.graphics.Color.RED)
                } else {
                    tvDigit.paintFlags = tvDigit.paintFlags and android.graphics.Paint.STRIKE_THRU_TEXT_FLAG.inv()
                    tvDigit.setTextColor(android.graphics.Color.WHITE)
                }
            }
        }
    }


    private fun useHint(isReveal: Boolean) {
        val cost = if (isReveal) 500 else 250
        if (prefs.gold < cost) {
            Toast.makeText(this, "Yetersiz Altın!", Toast.LENGTH_SHORT).show()
            return
        }

        prefs.gold -= cost
        binding.tvGameGold.text = "${prefs.gold} G"

        if (isReveal) {
            // Reveal random unrevealed digit
            val index = (0 until digitCount).random()
            val digit = secretNumber[index]
            Toast.makeText(this, "${index+1}. Rakam: $digit", Toast.LENGTH_LONG).show()
        } else {
            // Eliminate wrong digits
            val allDigits = (0..9).toList()
            val secretDigits = secretNumber.map { it.digitToInt() }
            val wrongDigits = allDigits.filter { !secretDigits.contains(it) }
            val eliminated = wrongDigits.shuffled().take(2)
            
            // Auto strike-through the eliminated digits
            eliminated.forEach { eliminatedDigits.add(it.digitToChar()) }
            refreshHistoryStrikeThroughs()
            
            Toast.makeText(this, "Sayıda yok: ${eliminated.joinToString(", ")}", Toast.LENGTH_LONG)
                    .show()
        }
    }

    private fun onGameWon() {
        isGameRunning = false
        timer?.cancel()

        binding.textViewSayi.text = secretNumber
        binding.confettiView.visibility = View.VISIBLE
        binding.confettiView.playAnimation()
        binding.inputCard.visibility = View.GONE
        binding.bottomBar.visibility = View.GONE
        binding.buttonDene.visibility = View.GONE

        // Calculate Score & XP
        val finalScore = ScoreManager.calculateScore(digitCount, attempts, timeSeconds)
        val xpGained = (finalScore / 10).coerceAtLeast(10)

        // Save
        prefs.currentXP += xpGained
        prefs.gold += (finalScore / 5) // Bonus gold
        
        val leveledUp = com.tugcebulbul.sayitahmini.logic.LevelManager.checkLevelUp(prefs)

        // Show Dialog
        showGameOverDialog(finalScore, xpGained, leveledUp, isLost = false)
    }

    private fun onGameLost() {
        isGameRunning = false
        timer?.cancel()

        binding.textViewSayi.text = secretNumber
        binding.textViewSayi.setTextColor(android.graphics.Color.RED)
        
        binding.inputCard.visibility = View.GONE
        binding.bottomBar.visibility = View.GONE
        binding.buttonDene.visibility = View.GONE

        // 0 XP, 0 Score
        showGameOverDialog(0, 0, false, isLost = true)
    }

    private fun showGameOverDialog(score: Int, xp: Int, leveledUp: Boolean, isLost: Boolean = false) {
        val dialog = Dialog(this)
        val dBinding = DialogGameOverBinding.inflate(layoutInflater)
        dialog.setContentView(dBinding.root)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.setCancelable(false)

        dBinding.tvFinalScore.text = "Puan: $score"
        dBinding.tvFinalTime.text = "Süre: ${timeSeconds}sn"
        
        if (isLost) {
            dBinding.tvDialogTitle.text = "OYUN BİTTİ"
            dBinding.tvDialogTitle.setTextColor(android.graphics.Color.RED)
            dBinding.tvXpGained.text = "0 XP"
            dBinding.tvXpGained.setTextColor(android.graphics.Color.GRAY)
        } else {
            if (leveledUp) {
                dBinding.tvXpGained.text = "+$xp XP\nSEVİYE ATLADIN!"
            } else {
                dBinding.tvXpGained.text = "+$xp XP"
            }
        }


        dBinding.btnHome.setOnClickListener {
            dialog.dismiss()
            finish()
        }

        dialog.show()
    }
}
