package com.example.photoeditor.ui.view

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import android.widget.Toolbar
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import coil.load
import com.example.photoeditor.R
import com.example.photoeditor.ui.viewmodel.ImageEditorViewModel

class HomeActivity : AppCompatActivity() {

    private lateinit var viewModel: ImageEditorViewModel
    private lateinit var imagePreview: ImageView
    private lateinit var imageDisplayView: ImageView

    private lateinit var toolbar: Toolbar
    private lateinit var btnFilters: ImageButton
    private lateinit var btnCrop: ImageButton

    private lateinit var btnClose: ImageButton
    private lateinit var btnSave: TextView

    private lateinit var addImageText: TextView
    private lateinit var btnUndo: ImageButton
    private lateinit var btnRedo: ImageButton

    private lateinit var filterPanel: FrameLayout
    private lateinit var mainMenuPanel: FrameLayout
    private lateinit var btnCloseFilter: ImageView
    private lateinit var seekFilter: SeekBar
    private lateinit var recyclerFilters: LinearLayout
    private lateinit var tvPercent: TextView
    private lateinit var tvFilterName: TextView

    private lateinit var warmfilterimage: ImageButton
    private lateinit var coolfilterimage: ImageButton
    private lateinit var noirfilterimage: ImageButton
    private lateinit var vividfilterimage: ImageButton
    private lateinit var blurfilterimage: ImageButton
    private lateinit var saturationfilterimage: ImageButton
    private lateinit var sharpenfilterimage: ImageButton
    private lateinit var vintagefilterimage: ImageButton
    private lateinit var grayscalefilterimage: ImageButton
    private lateinit var brightnessfilterimage: ImageButton
//    private lateinit var adjustSeekbar: SeekBar

    private lateinit var filterName : TextView



    private val pickImage =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let {
                viewModel.loadImage(it)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)
        viewModel = ViewModelProvider.AndroidViewModelFactory.getInstance(application)
            .create(ImageEditorViewModel::class.java)

        imagePreview = findViewById(R.id.imagePreview)
        btnFilters = findViewById(R.id.filters_icon)
        btnCrop = findViewById(R.id.crop_icon)
        btnSave = findViewById(R.id.txt_save)
        btnUndo = findViewById(R.id.btn_undo)
        btnRedo = findViewById(R.id.btn_redo)
        imageDisplayView = findViewById(R.id.image_Display_view)
        addImageText = findViewById(R.id.add_image_text)
        toolbar = findViewById(R.id.toolbar)
        btnClose = findViewById(R.id.btn_close)
        filterPanel = findViewById(R.id.filter_menu)
        mainMenuPanel = findViewById(R.id.menu_fram)
        btnCloseFilter = findViewById(R.id.btn_filter_close)
        seekFilter = findViewById(R.id.seekFilterStrength)
//        recyclerFilters = findViewById(R.id.recyclerFilters)
        tvPercent = findViewById(R.id.tvPercent)
        tvFilterName = findViewById(R.id.tvFilterName)
        warmfilterimage = findViewById(R.id.warm_filter_btn)
        coolfilterimage = findViewById(R.id.cool_filter_btn)
        noirfilterimage = findViewById(R.id.noir_filter_btn)
        vividfilterimage = findViewById(R.id.vivid_filter)
        blurfilterimage = findViewById(R.id.blur_filter_btn)
        saturationfilterimage = findViewById(R.id.saturation_filter_btn)
        sharpenfilterimage = findViewById(R.id.sharpen_filter_btn)
        vintagefilterimage = findViewById(R.id.vintage_filter_btn)
        grayscalefilterimage = findViewById(R.id.grayscale_filter_btn)
        brightnessfilterimage = findViewById(R.id.brightness_filter_btn)
        filterName = findViewById(R.id.tvFilterTitle)
//        adjustSeekbar = findViewById(R.id.adjustSeekbar)



        warmfilterimage.setOnClickListener { filterLayoutSetting("Warm") }
        coolfilterimage.setOnClickListener { filterLayoutSetting("Cool") }
        noirfilterimage.setOnClickListener { filterLayoutSetting("Noir") }
        vividfilterimage.setOnClickListener { filterLayoutSetting("Vivid") }
        blurfilterimage.setOnClickListener { filterLayoutSetting("Blur") }
        saturationfilterimage.setOnClickListener { filterLayoutSetting("Saturation") }
        sharpenfilterimage.setOnClickListener { filterLayoutSetting("Sharpen") }
        vintagefilterimage.setOnClickListener { filterLayoutSetting("Vintage") }
        grayscalefilterimage.setOnClickListener { filterLayoutSetting("Gray Scale") }
        brightnessfilterimage.setOnClickListener { filterLayoutSetting("Brightness") }

        // Observe can undo/redo

        viewModel.canUndoLiveData.observe(this) { can ->
            btnUndo.isEnabled = can
        }
        viewModel.canRedoLiveData.observe(this) { can ->
            btnRedo.isEnabled = can
        }

        // Observe edited bitmap
        viewModel.editedBitmap.observe(this) { bmp ->
            if (bmp != null) {
//                imagePreview.load(bmp)
                imagePreview.isVisible = false
                addImageText.isVisible = false
                imageDisplayView.isVisible = true
                toolbar.isVisible = true

                imageDisplayView.load(bmp)
                warmfilterimage.load(viewModel.resizeBitmap(bmp))
                coolfilterimage.load(viewModel.resizeBitmap(bmp))
                noirfilterimage.load(viewModel.resizeBitmap(bmp))
                vividfilterimage.load(viewModel.resizeBitmap(bmp))
                blurfilterimage.load(viewModel.resizeBitmap(bmp))
                saturationfilterimage.load(viewModel.resizeBitmap(bmp))
                sharpenfilterimage.load(viewModel.resizeBitmap(bmp))
                vintagefilterimage.load(viewModel.resizeBitmap(bmp))
                grayscalefilterimage.load(viewModel.resizeBitmap(bmp))
                brightnessfilterimage.load(viewModel.resizeBitmap(bmp))
//                adjustSeekbar.isVisible = true
            } else {
                imagePreview.setImageResource(R.drawable.ic_add_24)
            }
        }

        // load image button (tap image area)
        imagePreview.setOnClickListener {
            requestStoragePermissionThenOpenPicker()
        }

        btnFilters.setOnClickListener {
            // show filter UI — for demo apply a sample filter
            mainMenuPanel.isVisible = false
            filterPanel.isVisible = true
//            viewModel.applyFilter(com.example.photoeditor.data.model.FilterType.SEPIA, 0.8f)
        }

        btnCrop.setOnClickListener {
            // Launch cropper with current bitmap Uri — use library or implement cropping screen
            // Example: open image picker to select for cropping. Better: pass current Uri to crop library.
            // I'll call pickImage for simplicity
//            requestStoragePermissionThenOpenPicker()
        }

        btnUndo.setOnClickListener { viewModel.undo() }
        btnRedo.setOnClickListener { viewModel.redo() }

        btnClose.setOnClickListener {
            toolbar.isVisible = false
            imageDisplayView.isVisible = false
            imagePreview.isVisible = true
            addImageText.isVisible = true
            viewModel.closeImage()
        }

        btnCloseFilter.setOnClickListener {
            mainMenuPanel.isVisible = true
            filterPanel.isVisible = false
        }



        btnSave.setOnClickListener {
            viewModel.saveImage(context = this)
        }

        // Show saved uri/confirmation
        viewModel.savedUri.observe(this) { uri ->
            uri?.let {
                // TODO: show Snackbar/Toast "Saved" and allow share
            }
        }
    }

    private fun requestStoragePermissionThenOpenPicker() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.READ_MEDIA_IMAGES
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(arrayOf(Manifest.permission.READ_MEDIA_IMAGES), 101)
                return
            }
        } else {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.READ_EXTERNAL_STORAGE
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE), 101)
                return
            }
        }
        openPicker()
    }

    private fun openPicker() {
        pickImage.launch("image/*")
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 101 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            openPicker()
        }
    }

    private fun filterLayoutSetting(name: String) {
        tvFilterName.text = name
        filterName.text = name

        seekFilter.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                tvPercent.text = "$progress%"

                if (fromUser) {
                    val intensity = progress / 100f // Convert to 0.0f - 1.0f

                    when (name) {
                        "Warm" -> viewModel.applyFilter(com.example.photoeditor.data.model.FilterType.WARM, intensity)
                        "Cool" -> viewModel.applyFilter(com.example.photoeditor.data.model.FilterType.COOL, intensity)
                        "Noir" -> viewModel.applyFilter(com.example.photoeditor.data.model.FilterType.NOIR, intensity)
                        "Vivid" -> viewModel.applyFilter(com.example.photoeditor.data.model.FilterType.VIVID, intensity)
                        "Blur" -> viewModel.applyFilter(com.example.photoeditor.data.model.FilterType.BLUR, intensity)
                        "Saturation" -> viewModel.adjustSaturation(intensity)
                        "Sharpen" -> viewModel.applyFilter(com.example.photoeditor.data.model.FilterType.SHARPEN, intensity)
                        "Vintage" -> viewModel.applyFilter(com.example.photoeditor.data.model.FilterType.VINTAGE, intensity)
                        "Gray Scale" -> viewModel.applyFilter(com.example.photoeditor.data.model.FilterType.GRAYSCALE, intensity)
                        "Brightness" -> viewModel.adjustBrightness(intensity)
                    }
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

}
