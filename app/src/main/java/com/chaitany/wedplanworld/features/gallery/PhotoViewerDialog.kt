package com.chaitany.wedplanworld.features.gallery

import android.app.Dialog
import android.os.Bundle
import androidx.fragment.app.DialogFragment
import com.bumptech.glide.Glide
import com.chaitany.wedplanworld.R
import com.chaitany.wedplanworld.data.entities.PhotoEntity
import com.chaitany.wedplanworld.databinding.DialogPhotoViewerBinding

class PhotoViewerDialog : DialogFragment() {
    
    private var _binding: DialogPhotoViewerBinding? = null
    private val binding get() = _binding!!
    
    companion object {
        private const val ARG_PHOTO = "photo"
        
        fun newInstance(photo: PhotoEntity): PhotoViewerDialog {
            val fragment = PhotoViewerDialog()
            val args = Bundle()
            args.putSerializable(ARG_PHOTO, photo)
            fragment.arguments = args
            return fragment
        }
    }
    
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = Dialog(requireContext())
        _binding = DialogPhotoViewerBinding.inflate(layoutInflater)
        dialog.setContentView(binding.root)
        
        val photo = arguments?.getSerializable(ARG_PHOTO) as? PhotoEntity
        photo?.let { setupPhoto(it) }
        
        binding.closeButton.setOnClickListener {
            dismiss()
        }
        
        return dialog
    }
    
    private fun setupPhoto(photo: PhotoEntity) {
        binding.photoTitle.text = photo.title
        binding.photoDescription.text = photo.description
        
        Glide.with(this)
            .load(photo.uri)
            .into(binding.photoImageView)
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
