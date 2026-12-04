package com.bookclub.app.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.bookclub.app.data.FirebaseRepository
import com.bookclub.app.databinding.FragmentCreateBookBinding
import com.bookclub.app.util.ImageCodec
import com.bookclub.app.util.show
import com.bookclub.app.util.textValue

class CreateBookFragment : Fragment() {
    private var _binding: FragmentCreateBookBinding? = null
    private val binding get() = _binding!!
    private val repository = FirebaseRepository()
    private var selectedCover: Uri? = null

    private val coverPicker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            persistReadPermission(it)
            selectedCover = it
            binding.coverPreview.setImageURI(it)
            binding.coverHint.text = "Cover image selected"
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCreateBookBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.chooseCoverButton.setOnClickListener { coverPicker.launch(arrayOf("image/*")) }
        binding.postButton.setOnClickListener { postBook() }
    }

    private fun postBook() {
        val title = binding.bookTitleInput.textValue()
        val genre = binding.genreInput.textValue()
        val description = binding.descriptionInput.textValue()
        val rating = binding.ratingBar.rating.toLong()
        listOf(binding.bookTitleInput, binding.genreInput, binding.descriptionInput).forEach { it.error = null }
        binding.ratingHint.text = ""
        when {
            title.length !in 2..60 -> binding.bookTitleInput.error = "Use 2–60 characters."
            genre.length !in 2..30 -> binding.genreInput.error = "Use 2–30 characters."
            rating !in 1L..5L -> binding.ratingHint.text = "Choose a rating from 1 to 5."
            description.length !in 10..1024 -> binding.descriptionInput.error = "Review must be 10–1024 characters."
            selectedCover == null -> binding.message.apply { text = "Choose one cover image first."; show(true) }
            else -> {
                setLoading(true)
                ImageCodec.toSmallDataUri(requireContext(), selectedCover!!)
                    .onSuccess { coverData ->
                        repository.addBook(title, genre, rating, description, coverData) { result ->
                            if (!isAdded) return@addBook
                            setLoading(false)
                            result.onSuccess {
                                binding.message.text = "Book posted!"
                                binding.message.show(true)
                                clearForm()
                                findNavController().popBackStack()
                            }.onFailure { error ->
                                binding.message.text = error.localizedMessage ?: "Could not post your book."
                                binding.message.show(true)
                            }
                        }
                    }
                    .onFailure { error ->
                        setLoading(false)
                        binding.message.text = error.localizedMessage ?: "Could not prepare this image."
                        binding.message.show(true)
                    }
            }
        }
    }

    private fun clearForm() = with(binding) {
        bookTitleInput.editText?.text?.clear()
        genreInput.editText?.text?.clear()
        descriptionInput.editText?.text?.clear()
        ratingBar.rating = 0f
        selectedCover = null
        coverPreview.setImageResource(android.R.drawable.ic_menu_report_image)
        coverHint.text = "One cover image is required"
    }

    private fun setLoading(loading: Boolean) {
        binding.postButton.isEnabled = !loading
        binding.chooseCoverButton.isEnabled = !loading
        binding.progress.show(loading)
        if (loading) binding.message.show(false)
    }

    private fun persistReadPermission(uri: Uri) {
        try {
            requireContext().contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: SecurityException) {
            // Some providers do not support persistence; the immediate read permission still works.
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
