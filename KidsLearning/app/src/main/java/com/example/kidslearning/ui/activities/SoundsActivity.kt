package com.example.kidslearning.ui.activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.kidslearning.databinding.ActivityHomeBinding
import com.example.kidslearning.utils.SoundPlayer
import com.google.android.material.snackbar.Snackbar

/**
 * Activity for sounds playground
 */
class SoundsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private lateinit var soundPlayer: SoundPlayer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        soundPlayer = SoundPlayer(this)

        // TODO: Create dedicated sounds layout
        Snackbar.make(binding.root, "Sons - Prochainement disponible!", Snackbar.LENGTH_SHORT)
            .show()
    }

    override fun onDestroy() {
        super.onDestroy()
        soundPlayer.cleanup()
    }
}
