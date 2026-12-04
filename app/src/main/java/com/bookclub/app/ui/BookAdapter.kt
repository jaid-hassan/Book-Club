package com.bookclub.app.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.bookclub.app.R
import com.bookclub.app.data.BookPost
import com.bookclub.app.databinding.ItemBookBinding
import com.bookclub.app.util.ImageCodec
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BookAdapter(private val onEditClick: ((BookPost) -> Unit)? = null) :
    RecyclerView.Adapter<BookAdapter.BookViewHolder>() {

    private val items = mutableListOf<BookPost>()

    fun submitList(newItems: List<BookPost>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookViewHolder {
        val binding = ItemBookBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BookViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BookViewHolder, position: Int) = holder.bind(items[position])
    override fun getItemCount(): Int = items.size

    inner class BookViewHolder(private val binding: ItemBookBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(post: BookPost) = with(binding) {
            bookTitle.text = post.bookTitle
            genre.text = root.context.getString(R.string.genre_format, post.genre)
            rating.text = root.context.getString(R.string.rating_format, post.rating)
            usernameAndDate.text = root.context.getString(
                R.string.by_user_on_date,
                post.username,
                post.createdAt?.toDate()?.let(::formatDate) ?: root.context.getString(R.string.just_now)
            )
            description.text = post.description
            if (post.coverImageBase64.isNotBlank()) ImageCodec.loadDataUri(coverImage, post.coverImageBase64)
            else coverImage.setImageResource(android.R.drawable.ic_menu_report_image)
            editButton.isVisible = onEditClick != null
            editButton.setOnClickListener { onEditClick?.invoke(post) }
        }
    }

    private fun formatDate(date: Date): String =
        SimpleDateFormat("dd MMM yyyy, h:mm a", Locale.getDefault()).format(date)
}
