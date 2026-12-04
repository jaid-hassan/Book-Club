package com.bookclub.app.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ListenerRegistration
import com.bookclub.app.data.FirebaseRepository
import com.bookclub.app.data.BookPost
import com.bookclub.app.databinding.FragmentMyBooksBinding
import com.bookclub.app.util.ImageCodec
import com.bookclub.app.util.show
import com.bookclub.app.util.textValue

/** Editing happens in the top panel of this page, never on a separate screen. */
class MyBooksFragment : Fragment() {
    private var _binding: FragmentMyBooksBinding? = null
    private val binding get() = _binding!!
    private val repository = FirebaseRepository()
    private val adapter = BookAdapter(::openEditor)
    private var listener: ListenerRegistration? = null
    private var editingBook: BookPost? = null
    private var replacementCover: Uri? = null

    private val imagePicker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            persistReadPermission(it)
            replacementCover = it
            binding.editCoverPreview.setImageURI(it)
            binding.editCoverHint.text = "New cover image selected"
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMyBooksBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.booksList.layoutManager = LinearLayoutManager(requireContext())
        binding.booksList.adapter = adapter
        binding.changeCoverButton.setOnClickListener { imagePicker.launch(arrayOf("image/*")) }
        binding.saveButton.setOnClickListener { saveChanges() }
        binding.deleteButton.setOnClickListener { confirmDelete() }
        binding.cancelEditButton.setOnClickListener { closeEditor() }
        startListening()
    }

    private fun startListening() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        listener?.remove()
        binding.progress.show(true)
        listener = repository.listenToMyBooks(uid,
            onChanged = { books ->
                if (!isAdded) return@listenToMyBooks
                binding.progress.show(false)
                adapter.submitList(books)
                binding.emptyMessage.show(books.isEmpty())
            },
            onError = { error ->
                if (!isAdded) return@listenToMyBooks
                binding.progress.show(false)
                binding.errorMessage.text = error.localizedMessage ?: "Could not load your books."
                binding.errorMessage.show(true)
            }
        )
    }

    private fun openEditor(book: BookPost) = with(binding) {
        editingBook = book
        replacementCover = null
        editPanel.show(true)
        editBookTitleInput.editText?.setText(book.bookTitle)
        editGenreInput.editText?.setText(book.genre)
        editDescriptionInput.editText?.setText(book.description)
        editRatingBar.rating = book.rating.toFloat()
        ImageCodec.loadDataUri(editCoverPreview, book.coverImageBase64)
        editCoverHint.text = "Keep current cover image or choose a replacement"
        editPanel.requestFocus()
        scrollContainer.smoothScrollTo(0, 0)
    }

    private fun saveChanges() {
        val book = editingBook ?: return
        val title = binding.editBookTitleInput.textValue()
        val genre = binding.editGenreInput.textValue()
        val description = binding.editDescriptionInput.textValue()
        val rating = binding.editRatingBar.rating.toLong()
        listOf(binding.editBookTitleInput, binding.editGenreInput, binding.editDescriptionInput).forEach { it.error = null }
        binding.editRatingHint.text = ""
        when {
            title.length !in 2..60 -> binding.editBookTitleInput.error = "Use 2–60 characters."
            genre.length !in 2..30 -> binding.editGenreInput.error = "Use 2–30 characters."
            rating !in 1L..5L -> binding.editRatingHint.text = "Choose a rating from 1 to 5."
            description.length !in 10..1024 -> binding.editDescriptionInput.error = "Review must be 10–1024 characters."
            else -> {
                setLoading(true)
                val imageResult = replacementCover?.let { ImageCodec.toSmallDataUri(requireContext(), it) }
                    ?: Result.success(book.coverImageBase64)
                imageResult.onSuccess { image ->
                    repository.updateBook(book, title, genre, rating, description, image) { result ->
                        if (!isAdded) return@updateBook
                        setLoading(false)
                        result.onSuccess { closeEditor() }
                            .onFailure { showEditError(it.localizedMessage ?: "Could not save your changes.") }
                    }
                }.onFailure {
                    setLoading(false)
                    showEditError(it.localizedMessage ?: "Could not prepare this image.")
                }
            }
        }
    }

    private fun confirmDelete() {
        val book = editingBook ?: return
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Delete book?")
            .setMessage("This will permanently remove this book and its review.")
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton("Delete") { _, _ ->
                setLoading(true)
                repository.deleteBook(book.id) { result ->
                    if (!isAdded) return@deleteBook
                    setLoading(false)
                    result.onSuccess { closeEditor() }
                        .onFailure { showEditError(it.localizedMessage ?: "Could not delete this book.") }
                }
            }.show()
    }

    private fun showEditError(message: String) {
        binding.editMessage.text = message
        binding.editMessage.show(true)
    }

    private fun closeEditor() = with(binding) {
        editingBook = null
        replacementCover = null
        editPanel.show(false)
        editMessage.show(false)
    }

    private fun setLoading(loading: Boolean) {
        binding.saveButton.isEnabled = !loading
        binding.deleteButton.isEnabled = !loading
        binding.changeCoverButton.isEnabled = !loading
        binding.progress.show(loading)
        if (loading) binding.editMessage.show(false)
    }

    override fun onStop() {
        listener?.remove()
        listener = null
        super.onStop()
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
