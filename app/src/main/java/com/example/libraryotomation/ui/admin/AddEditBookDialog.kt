package com.example.libraryotomation.ui.admin

import android.app.Dialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.activityViewModels
import com.example.libraryotomation.R
import com.example.libraryotomation.data.model.Book
import com.example.libraryotomation.databinding.DialogAddEditBookBinding
import com.example.libraryotomation.viewmodel.BookViewModel

class AddEditBookDialog : DialogFragment() {

    private var _binding: DialogAddEditBookBinding? = null
    private val binding get() = _binding!!

    private val viewModel: BookViewModel by activityViewModels()
    private var bookId: Int = -1

    companion object {
        private const val ARG_BOOK_ID = "book_id"

        fun newInstance(bookId: Int = -1): AddEditBookDialog {
            val fragment = AddEditBookDialog()
            val args = Bundle()
            args.putInt(ARG_BOOK_ID, bookId)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bookId = arguments?.getInt(ARG_BOOK_ID, -1) ?: -1
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        _binding = DialogAddEditBookBinding.inflate(layoutInflater)

        setupCategoryDropdown()

        val builder = AlertDialog.Builder(requireContext())
            .setView(binding.root)
            .setTitle(if (bookId == -1) R.string.kitap_ekle else R.string.kitap_duzenle)
            .setPositiveButton(R.string.kaydet, null) // Override in onResume to prevent auto dismiss on validation fail
            .setNegativeButton(R.string.iptal, null)

        val dialog = builder.create()

        if (bookId != -1) {
            loadBookData()
        }

        return dialog
    }

    private fun setupCategoryDropdown() {
        val categories = arrayOf(
            getString(R.string.kategori_roman),
            getString(R.string.kategori_bilim),
            getString(R.string.kategori_tarih),
            getString(R.string.kategori_felsefe),
            getString(R.string.kategori_cocuk),
            getString(R.string.kategori_egitim),
            getString(R.string.kategori_teknoloji),
            getString(R.string.kategori_sanat),
            getString(R.string.kategori_spor),
            getString(R.string.kategori_diger)
        )
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, categories)
        binding.actvCategory.setAdapter(adapter)
    }

    private fun loadBookData() {
        // ViewModel'dan coroutine ile de çekilebilir, ancak LiveData allBooks içinden filtrelemek de kolaydır.
        val book = viewModel.allBooks.value?.find { it.id == bookId }
        if (book != null) {
            binding.etTitle.setText(book.title)
            binding.etAuthor.setText(book.author)
            binding.etIsbn.setText(book.isbn)
            binding.actvCategory.setText(book.category, false)
            binding.etTotalCopies.setText(book.totalCopies.toString())
            binding.etPublishYear.setText(if (book.publishYear > 0) book.publishYear.toString() else "")
            binding.etDescription.setText(book.description)
        }
    }

    override fun onResume() {
        super.onResume()
        val dialog = dialog as? AlertDialog
        val positiveButton = dialog?.getButton(AlertDialog.BUTTON_POSITIVE)
        positiveButton?.setOnClickListener {
            if (saveBook()) {
                dismiss()
            }
        }
    }

    private fun saveBook(): Boolean {
        val title = binding.etTitle.text.toString().trim()
        val author = binding.etAuthor.text.toString().trim()
        val isbn = binding.etIsbn.text.toString().trim()
        val category = binding.actvCategory.text.toString().trim()
        val totalCopiesStr = binding.etTotalCopies.text.toString().trim()
        val publishYearStr = binding.etPublishYear.text.toString().trim()
        val description = binding.etDescription.text.toString().trim()

        if (title.isEmpty()) {
            binding.tilTitle.error = getString(R.string.alan_bos)
            return false
        } else binding.tilTitle.error = null

        if (author.isEmpty()) {
            binding.tilAuthor.error = getString(R.string.alan_bos)
            return false
        } else binding.tilAuthor.error = null

        if (category.isEmpty()) {
            binding.tilCategory.error = getString(R.string.alan_bos)
            return false
        } else binding.tilCategory.error = null

        val totalCopies = totalCopiesStr.toIntOrNull() ?: 1
        val publishYear = publishYearStr.toIntOrNull() ?: 0

        val oldBook = viewModel.allBooks.value?.find { it.id == bookId }
        val rentedCopies = oldBook?.let { it.totalCopies - it.availableCopies } ?: 0

        if (bookId != -1 && totalCopies < rentedCopies) {
            Toast.makeText(
                requireContext(),
                "Kopya sayısı şu an kirada olan kitap sayısından ($rentedCopies adet) az olamaz!",
                Toast.LENGTH_LONG
            ).show()
            return false
        }

        // Yeni mevcut kopya sayısı hesabı (düzenleme modunda fark kadar güncellenir)
        val availableCopies = if (bookId == -1) {
            totalCopies
        } else {
            val difference = totalCopies - (oldBook?.totalCopies ?: totalCopies)
            ((oldBook?.availableCopies ?: totalCopies) + difference).coerceAtLeast(0)
        }

        val book = Book(
            id = if (bookId == -1) 0 else bookId,
            title = title,
            author = author,
            isbn = isbn,
            category = category,
            totalCopies = totalCopies,
            availableCopies = availableCopies,
            publishYear = publishYear,
            description = description
        )

        if (bookId == -1) {
            viewModel.insertBook(book)
            Toast.makeText(requireContext(), R.string.kitap_eklendi, Toast.LENGTH_SHORT).show()
        } else {
            viewModel.updateBook(book)
            Toast.makeText(requireContext(), R.string.kitap_guncellendi, Toast.LENGTH_SHORT).show()
        }

        return true
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
