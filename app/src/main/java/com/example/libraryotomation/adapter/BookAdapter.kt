package com.example.libraryotomation.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.libraryotomation.data.model.Book
import com.example.libraryotomation.databinding.ItemBookBinding

class BookAdapter(
    private val onEdit: (Book) -> Unit,
    private val onDelete: (Book) -> Unit,
    private val onRent: ((Book) -> Unit)? = null
) : ListAdapter<Book, BookAdapter.BookViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookViewHolder {
        val binding = ItemBookBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BookViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BookViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class BookViewHolder(private val binding: ItemBookBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(book: Book) {
            binding.apply {
                tvBookTitle.text = book.title
                tvBookAuthor.text = book.author
                tvBookCategory.text = book.category
                tvBookIsbn.text = if (book.isbn.isNotEmpty()) "ISBN: ${book.isbn}" else ""
                tvBookYear.text = if (book.publishYear > 0) "${book.publishYear}" else ""

                val available = book.availableCopies
                val total = book.totalCopies
                tvBookStock.text = "$available / $total"

                if (available > 0) {
                    tvBookStock.setTextColor(root.context.getColor(com.example.libraryotomation.R.color.success))
                    tvStockLabel.text = "Mevcut"
                    tvStockLabel.setTextColor(root.context.getColor(com.example.libraryotomation.R.color.success))
                } else {
                    tvBookStock.setTextColor(root.context.getColor(com.example.libraryotomation.R.color.error))
                    tvStockLabel.text = "Stok Yok"
                    tvStockLabel.setTextColor(root.context.getColor(com.example.libraryotomation.R.color.error))
                }

                // Kategori baş harfini avatar olarak göster
                tvBookAvatar.text = book.title.firstOrNull()?.uppercase() ?: "K"

                btnEdit.setOnClickListener { onEdit(book) }
                btnDelete.setOnClickListener { onDelete(book) }

                if (onRent != null) {
                    btnEdit.text = "Kirala"
                    btnDelete.visibility = android.view.View.GONE
                    btnEdit.setOnClickListener { onRent.invoke(book) }
                }
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<Book>() {
        override fun areItemsTheSame(oldItem: Book, newItem: Book) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Book, newItem: Book) = oldItem == newItem
    }
}
