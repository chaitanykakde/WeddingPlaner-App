package com.chaitany.wedplanworld.features.gallery

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.GridLayoutManager
import com.chaitany.wedplanworld.databinding.FragmentPhotoGalleryBinding
import com.chaitany.wedplanworld.features.gallery.adapter.PhotoAdapter

class PhotoGalleryFragment : Fragment() {
    
    private var _binding: FragmentPhotoGalleryBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: PhotoGalleryViewModel by viewModels()
    private lateinit var photoAdapter: PhotoAdapter
    
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            openImagePicker()
        } else {
            Toast.makeText(requireContext(), "Permission denied", Toast.LENGTH_SHORT).show()
        }
    }
    
    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                viewModel.addPhoto(uri.toString(), "Wedding Photo")
            }
        }
    }
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPhotoGalleryBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupRecyclerView()
        setupClickListeners()
        observeViewModel()
    }
    
    private fun setupRecyclerView() {
        photoAdapter = PhotoAdapter(
            onPhotoClick = { photo ->
                // Open photo in full screen
                viewModel.selectPhoto(photo)
            },
            onPhotoDelete = { photo ->
                viewModel.deletePhoto(photo.id)
            }
        )
        
        binding.photosRecyclerView.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            adapter = photoAdapter
        }
    }
    
    private fun setupClickListeners() {
        binding.addPhotoFab.setOnClickListener {
            checkPermissionAndPickImage()
        }
        
        binding.cameraFab.setOnClickListener {
            openCamera()
        }
    }
    
    private fun observeViewModel() {
        viewModel.photos.observe(viewLifecycleOwner) { photos ->
            photoAdapter.submitList(photos)
            binding.emptyStateLayout.visibility = if (photos.isEmpty()) View.VISIBLE else View.GONE
        }
        
        viewModel.selectedPhoto.observe(viewLifecycleOwner) { photo ->
            photo?.let {
                // Show full screen photo dialog
                showFullScreenPhoto(it)
            }
        }
    }
    
    private fun checkPermissionAndPickImage() {
        when {
            ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.READ_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED -> {
                openImagePicker()
            }
            else -> {
                requestPermissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
            }
        }
    }
    
    private fun openImagePicker() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        imagePickerLauncher.launch(intent)
    }
    
    private fun openCamera() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        if (intent.resolveActivity(requireActivity().packageManager) != null) {
            imagePickerLauncher.launch(intent)
        } else {
            Toast.makeText(requireContext(), "Camera not available", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun showFullScreenPhoto(photo: com.chaitany.wedplanworld.data.entities.PhotoEntity) {
        // Create and show full screen photo dialog
        val dialog = PhotoViewerDialog.newInstance(photo)
        dialog.show(parentFragmentManager, "PhotoViewer")
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
