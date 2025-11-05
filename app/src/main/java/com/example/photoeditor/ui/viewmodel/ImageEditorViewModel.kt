package com.example.photoeditor.ui.viewmodel


import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Rect
import android.net.Uri
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.photoeditor.data.model.EditAction
import com.example.photoeditor.data.model.FilterType
import com.example.photoeditor.data.model.TextOverlay
import com.example.photoeditor.data.repository.ImageRepository
import kotlinx.coroutines.launch
import java.util.*

class ImageEditorViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ImageRepository(application)

    private val _originalBitmap = MutableLiveData<Bitmap?>()
    val originalBitmap: LiveData<Bitmap?> = _originalBitmap

    private val _editedBitmap = MutableLiveData<Bitmap?>()
    val editedBitmap: LiveData<Bitmap?> = _editedBitmap

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _saveStatus = MutableLiveData<Boolean>()
    val saveStatus: LiveData<Boolean> = _saveStatus

    private val undoStack = Stack<EditAction>()
    private val redoStack = Stack<EditAction>()

    private var currentRotation = 0f
    private var isFlippedHorizontal = false
    private var isFlippedVertical = false

    private val _canUndoLiveData = MutableLiveData<Boolean>(false)
    val canUndoLiveData: LiveData<Boolean> = _canUndoLiveData

    private val _canRedoLiveData = MutableLiveData<Boolean>(false)
    val canRedoLiveData: LiveData<Boolean> = _canRedoLiveData

    private fun updateUndoRedoState() {
        _canUndoLiveData.postValue(undoStack.isNotEmpty())
        _canRedoLiveData.postValue(redoStack.isNotEmpty())
    }
    fun loadImage(uri: Uri) {
        viewModelScope.launch {
            _isLoading.value = true
            val bitmap = repository.loadImage(uri)
            _originalBitmap.value = bitmap
            _editedBitmap.value = bitmap
            undoStack.clear()
            redoStack.clear()
            _isLoading.value = false
        }
    }

    fun applyFilter(filterType: FilterType, intensity: Float = 1.0f) {
        val current = _editedBitmap.value ?: return
        viewModelScope.launch {
            _isLoading.value = true
            saveToUndoStack(current)
            val filtered = repository.applyFilter(current, filterType, intensity)
            _editedBitmap.value = filtered
            _isLoading.value = false
        }
    }

    fun rotateImage(degrees: Float) {
        val current = _editedBitmap.value ?: return
        viewModelScope.launch {
            _isLoading.value = true
            saveToUndoStack(current)
            currentRotation += degrees
            val rotated = repository.rotateImage(current, degrees)
            _editedBitmap.value = rotated
            _isLoading.value = false
        }
    }

    fun flipImage(horizontal: Boolean) {
        val current = _editedBitmap.value ?: return
        viewModelScope.launch {
            _isLoading.value = true
            saveToUndoStack(current)
            if (horizontal) isFlippedHorizontal = !isFlippedHorizontal
            else isFlippedVertical = !isFlippedVertical
            val flipped = repository.flipImage(current, horizontal, !horizontal)
            _editedBitmap.value = flipped
            _isLoading.value = false
        }
    }

    fun cropImage(rect: Rect) {
        val current = _editedBitmap.value ?: return
        viewModelScope.launch {
            _isLoading.value = true
            saveToUndoStack(current)
            val cropped = repository.cropImage(current, rect)
            _editedBitmap.value = cropped
            _isLoading.value = false
        }
    }
    fun undo() {
        if (undoStack.isEmpty()) return
        val current = _editedBitmap.value
        if (current != null) {
            redoStack.push(EditAction(current, null))
        }
        val previous = undoStack.pop()
        _editedBitmap.value = previous.bitmap
        updateUndoRedoState()
    }

    fun redo() {
        if (redoStack.isEmpty()) return
        val current = _editedBitmap.value
        if (current != null) {
            undoStack.push(EditAction(current, null))
        }
        val next = redoStack.pop()
        _editedBitmap.value = next.bitmap
        updateUndoRedoState()
    }

    fun closeImage(){
        _editedBitmap.value = null
        _originalBitmap.value = null
        undoStack.clear()
        redoStack.clear()
    }

    private fun saveToUndoStack(bitmap: Bitmap) {
        val config = bitmap.config ?: Bitmap.Config.ARGB_8888
        undoStack.push(EditAction(bitmap.copy(config, true), null))
        redoStack.clear()
        updateUndoRedoState()
    }
    fun canUndo(): Boolean = undoStack.isNotEmpty()
    fun canRedo(): Boolean = redoStack.isNotEmpty()

    fun resetImage() {
        _editedBitmap.value = _originalBitmap.value
        undoStack.clear()
        redoStack.clear()
        currentRotation = 0f
        isFlippedHorizontal = false
        isFlippedVertical = false
    }

    private val _savedUri = MutableLiveData<Uri?>()
    val savedUri: LiveData<Uri?> = _savedUri



    fun saveImage(context: Context) {
        val bitmap = _editedBitmap.value ?: return
        // Show confirmation dialog
        AlertDialog.Builder(context) // or 'requireContext()' if in Fragment
            .setTitle("Save Image")
            .setMessage("Do you want to save this image to gallery?")
            .setPositiveButton("Yes") { dialog, _ ->
                // User chose Yes → Save image
                viewModelScope.launch {
                    _isLoading.value = true
                    val fileName = "edited_${System.currentTimeMillis()}"
                    val uri = repository.saveImageToMediaStore(bitmap, fileName)
                    _savedUri.value = uri
                    _saveStatus.value = uri != null
                    _isLoading.value = false

                    if (uri != null) {
                        Toast.makeText(context, "Image saved successfully!", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Failed to save image.", Toast.LENGTH_SHORT).show()
                    }
                }
                dialog.dismiss()
            }
            .setNegativeButton("No") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }


//    private fun saveToUndoStack(bitmap: Bitmap) {
//        val config = bitmap.config ?: Bitmap.Config.ARGB_8888
//        undoStack.push(EditAction(bitmap.copy(config, true), null))
//        redoStack.clear()
//    }

    fun addText(text: String, x: Float, y: Float, size: Float, color: Int) {
        val current = _editedBitmap.value ?: return
        viewModelScope.launch {
            _isLoading.value = true
            saveToUndoStack(current)
            val textOverlay = TextOverlay(text, x, y, size, color)
            val result = repository.addTextToImage(current, textOverlay)
            _editedBitmap.value = result
            _isLoading.value = false
        }
    }

    fun adjustBrightness(brightness: Float) {
        applyFilter(FilterType.BRIGHTNESS, brightness)
    }

    fun adjustContrast(contrast: Float) {
        applyFilter(FilterType.CONTRAST, contrast)
    }

    fun adjustSaturation(saturation: Float) {
        applyFilter(FilterType.SATURATION, saturation)
    }

    fun applyVignette(intensity: Float = 0.5f) {
        val current = _editedBitmap.value ?: return
        viewModelScope.launch {
            _isLoading.value = true
            saveToUndoStack(current)
            val result = repository.applyVignette(current, intensity)
            _editedBitmap.value = result
            _isLoading.value = false
        }
    }

    fun adjustTemperature(temperature: Float) {
        val current = _editedBitmap.value ?: return
        viewModelScope.launch {
            _isLoading.value = true
            saveToUndoStack(current)
            val result = repository.adjustTemperature(current, temperature)
            _editedBitmap.value = result
            _isLoading.value = false
        }
    }

    fun resizeImage(newWidth: Int, newHeight: Int) {
        val current = _editedBitmap.value ?: return
        viewModelScope.launch {
            _isLoading.value = true
            saveToUndoStack(current)
            val result = repository.resizeImage(current, newWidth, newHeight)
            _editedBitmap.value = result
            _isLoading.value = false
        }
    }

    fun addBorder(borderWidth: Int, borderColor: Int) {
        val current = _editedBitmap.value ?: return
        viewModelScope.launch {
            _isLoading.value = true
            saveToUndoStack(current)
            val result = repository.addBorderToImage(current, borderWidth, borderColor)
            _editedBitmap.value = result
            _isLoading.value = false
        }
    }

    fun resizeBitmap(source: Bitmap): Bitmap {
        return Bitmap.createScaledBitmap(source, 200, 200, true)
    }



}