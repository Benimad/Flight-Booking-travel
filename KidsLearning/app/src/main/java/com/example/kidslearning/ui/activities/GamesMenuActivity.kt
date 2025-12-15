package com.example.kidslearning.ui.activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.kidslearning.databinding.ActivityGamesMenuBinding
import com.example.kidslearning.utils.SoundPlayer
import com.example.kidslearning.utils.UISoundType
import com.google.android.material.snackbar.Snackbar

/**
 * Activity for games menu
 */
class GamesMenuActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGamesMenuBinding
    private lateinit var soundPlayer: SoundPlayer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGamesMenuBinding.inflate(layoutInflater)
        setContentView(binding.root)

        soundPlayer = SoundPlayer(this)

        setupToolbar()
        setupClickListeners()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        binding.toolbar.setNavigationOnClickListener {
            onBackPressed()
        }
    }

    private fun setupClickListeners() {
        // Quiz card
        binding.quizCard.setOnClickListener {
            soundPlayer.playUISound(UISoundType.BUTTON_CLICK)
            // TODO: Navigate to quiz activity
            Snackbar.make(binding.root, "Quiz - Prochainement disponible!", Snackbar.LENGTH_SHORT)
                .show()
        }

        // Memory game card
        binding.memoryCard.setOnClickListener {
            soundPlayer.playUISound(UISoundType.BUTTON_CLICK)
            // TODO: Navigate to memory game activity
            Snackbar.make(
                binding.root,
                "Jeu de Mémoire - Prochainement disponible!",
                Snackbar.LENGTH_SHORT
            ).show()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        soundPlayer.cleanup()
    }
}
