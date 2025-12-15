package com.example.kidslearning.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.lifecycle.ViewModel

/**
 * ViewModel for managing drawing canvas state
 */
class DrawingViewModel : ViewModel() {

    private val _paths = mutableStateListOf<Path>()
    val paths: List<Path> = _paths
    
    private val _currentPath = mutableStateOf(Path())
    val currentPath: State<Path> = _currentPath
    
    private val _isDrawing = mutableStateOf(false)
    val isDrawing: State<Boolean> = _isDrawing
    
    /**
     * Start drawing at given position
     */
    fun startDrawing(position: Offset) {
        _currentPath.value = Path().apply {
            moveTo(position.x, position.y)
        }
        _isDrawing.value = true
    }
    
    /**
     * Continue drawing to new position
     */
    fun continueDrawing(position: Offset) {
        if (_isDrawing.value) {
            _currentPath.value.lineTo(position.x, position.y)
            _currentPath.value = Path().apply {
                addPath(_currentPath.value)
            }
        }
    }
    
    /**
     * End drawing stroke
     */
    fun endDrawing() {
        if (_isDrawing.value) {
            _paths.add(_currentPath.value)
            _currentPath.value = Path()
            _isDrawing.value = false
        }
    }
    
    /**
     * Clear all drawn paths
     */
    fun clearCanvas() {
        _paths.clear()
        _currentPath.value = Path()
        _isDrawing.value = false
    }
    
    /**
     * Undo last stroke
     */
    fun undoLastStroke() {
        if (_paths.isNotEmpty()) {
            _paths.removeAt(_paths.size - 1)
        }
    }
    
    /**
     * Check if canvas has any drawing
     */
    fun hasDrawing(): Boolean {
        return _paths.isNotEmpty()
    }
}
