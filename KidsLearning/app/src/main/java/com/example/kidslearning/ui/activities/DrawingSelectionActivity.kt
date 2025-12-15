package com.example.kidslearning.ui.activities

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.kidslearning.data.models.AlphabetType
import com.example.kidslearning.databinding.ActivityHomeBinding
import com.example.kidslearning.utils.SoundPlayer
import com.example.kidslearning.utils.UISoundType

/**
 * Activity for selecting alphabet to trace
 */
class DrawingSelectionActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private lateinit var soundPlayer: SoundPlayer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        soundPlayer = SoundPlayer(this)

        // Hide unnecessary cards, show only alphabet selection
        // This is a simplified version, ideally create a dedicated layout
        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.arabicAlphabetCard.setOnClickListener {
            soundPlayer.playUISound(UISoundType.BUTTON_CLICK)
            val intent = Intent(this, AlphabetGridActivity::class.java)
            intent.putExtra("alphabetType", AlphabetType.ARABIC.name)
            intent.putExtra("selectionMode", "drawing")
            startActivity(intent)
        }

        binding.frenchAlphabetCard.setOnClickListener {
            soundPlayer.playUISound(UISoundType.BUTTON_CLICK)
            val intent = Intent(this, AlphabetGridActivity::class.java)
            intent.putExtra("alphabetType", AlphabetType.FRENCH.name)
            intent.putExtra("selectionMode", "drawing")
            startActivity(intent)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        soundPlayer.cleanup()
    }
}
