package com.example.kidslearning.ui.activities

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.kidslearning.data.models.AlphabetType
import com.example.kidslearning.databinding.ActivityHomeBinding
import com.example.kidslearning.utils.SoundPlayer
import com.example.kidslearning.utils.UISoundType

/**
 * Home Activity - Main navigation hub
 */
class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private lateinit var soundPlayer: SoundPlayer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        soundPlayer = SoundPlayer(this)

        setupClickListeners()
    }

    private fun setupClickListeners() {
        // Arabic Alphabet
        binding.arabicAlphabetCard.setOnClickListener {
            soundPlayer.playUISound(UISoundType.BUTTON_CLICK)
            val intent = Intent(this, AlphabetGridActivity::class.java)
            intent.putExtra("alphabetType", AlphabetType.ARABIC.name)
            startActivity(intent)
        }

        // French Alphabet
        binding.frenchAlphabetCard.setOnClickListener {
            soundPlayer.playUISound(UISoundType.BUTTON_CLICK)
            val intent = Intent(this, AlphabetGridActivity::class.java)
            intent.putExtra("alphabetType", AlphabetType.FRENCH.name)
            startActivity(intent)
        }

        // Drawing
        binding.drawingCard.setOnClickListener {
            soundPlayer.playUISound(UISoundType.BUTTON_CLICK)
            startActivity(Intent(this, DrawingSelectionActivity::class.java))
        }

        // Sounds
        binding.soundsCard.setOnClickListener {
            soundPlayer.playUISound(UISoundType.BUTTON_CLICK)
            startActivity(Intent(this, SoundsActivity::class.java))
        }

        // Games
        binding.gamesCard.setOnClickListener {
            soundPlayer.playUISound(UISoundType.BUTTON_CLICK)
            startActivity(Intent(this, GamesMenuActivity::class.java))
        }

        // Progress
        binding.progressCard.setOnClickListener {
            soundPlayer.playUISound(UISoundType.BUTTON_CLICK)
            startActivity(Intent(this, ProgressActivity::class.java))
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        soundPlayer.cleanup()
    }
}
