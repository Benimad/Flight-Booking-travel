package com.example.kidslearning.ui.activities

import android.graphics.Color
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.kidslearning.R
import com.example.kidslearning.data.models.AlphabetType
import com.example.kidslearning.databinding.ActivityDrawingBinding
import com.example.kidslearning.utils.SoundPlayer
import com.example.kidslearning.utils.UISoundType
import com.example.kidslearning.viewmodel.AlphabetViewModel
import com.example.kidslearning.viewmodel.AlphabetViewModelFactory
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/**
 * Activity for letter tracing with custom drawing view
 */
class DrawingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDrawingBinding
    private lateinit var viewModel: AlphabetViewModel
    private lateinit var soundPlayer: SoundPlayer
    private lateinit var alphabetType: AlphabetType
    private var letterId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDrawingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        soundPlayer = SoundPlayer(this)

        // Get data from intent
        letterId = intent.getStringExtra("letterId") ?: ""
        val typeString = intent.getStringExtra("alphabetType") ?: AlphabetType.ARABIC.name
        alphabetType = AlphabetType.valueOf(typeString)

        // Setup toolbar
        setupToolbar()

        // Initialize ViewModel
        val factory = AlphabetViewModelFactory(this)
        viewModel = ViewModelProvider(this, factory)[AlphabetViewModel::class.java]

        // Load letters and find current one
        viewModel.loadLetters(alphabetType)

        // Observe current letter
        observeViewModel()

        // Setup click listeners
        setupClickListeners()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val title = "Tracer"
        binding.toolbar.title = title

        // Set toolbar color based on alphabet type
        val color = when (alphabetType) {
            AlphabetType.ARABIC -> getColor(R.color.primary_orange)
            AlphabetType.FRENCH -> getColor(R.color.primary_purple)
        }
        binding.toolbar.setBackgroundColor(color)

        binding.toolbar.setNavigationOnClickListener {
            onBackPressed()
        }
    }

    private fun observeViewModel() {
        viewModel.letters.observe(this) { letters ->
            val letter = letters.find { it.id == letterId }
            letter?.let {
                binding.drawingView.guideLetter = it.character

                // Set drawing color based on alphabet type
                val color = when (alphabetType) {
                    AlphabetType.ARABIC -> Color.parseColor("#F5A623")
                    AlphabetType.FRENCH -> Color.parseColor("#9013FE")
                }
                binding.drawingView.drawColor = color
            }
        }
    }

    private fun setupClickListeners() {
        // Undo button
        binding.undoButton.setOnClickListener {
            soundPlayer.playUISound(UISoundType.BUTTON_CLICK)
            binding.drawingView.undoLastStroke()
        }

        // Clear button
        binding.clearButton.setOnClickListener {
            soundPlayer.playUISound(UISoundType.BUTTON_CLICK)
            binding.drawingView.clearCanvas()
        }

        // Validate button
        binding.validateButton.setOnClickListener {
            soundPlayer.playUISound(UISoundType.BUTTON_CLICK)
            if (binding.drawingView.hasDrawing()) {
                soundPlayer.playUISound(UISoundType.SUCCESS)
                showSuccessDialog()
            }
        }
    }

    private fun showSuccessDialog() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Bravo ! 🎉")
            .setMessage("Tu as bien tracé la lettre !")
            .setPositiveButton("Continuer") { dialog, _ ->
                dialog.dismiss()
                finish()
            }
            .setNegativeButton("Recommencer") { dialog, _ ->
                dialog.dismiss()
                binding.drawingView.clearCanvas()
            }
            .show()
    }

    override fun onDestroy() {
        super.onDestroy()
        soundPlayer.cleanup()
    }
}
