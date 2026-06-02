package com.example.libraryotomation.ui.admin

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.libraryotomation.R
import com.example.libraryotomation.adapter.BookAdapter
import com.example.libraryotomation.data.model.Book
import com.example.libraryotomation.databinding.FragmentBooksBinding
import com.example.libraryotomation.viewmodel.BookViewModel
import com.google.android.material.chip.Chip

class BooksFragment : Fragment() {

    private var _binding: FragmentBooksBinding? = null
    private val binding get() = _binding!!

    private val viewModel: BookViewModel by activityViewModels()
    private lateinit var adapter: BookAdapter
    private var selectedCategory: String = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBooksBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupSearch()
        setupCategoryChips()
        setupListeners()
        setupObservers()
    }

    private fun setupRecyclerView() {
        adapter = BookAdapter(
            onEdit = { book ->
                AddEditBookDialog.newInstance(book.id).show(childFragmentManager, "edit_book")
            },
            onDelete = { book ->
                showDeleteConfirmDialog(book)
            }
        )
        binding.recyclerBooks.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerBooks.adapter = adapter
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.setSearchQuery(s?.toString() ?: "")
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun setupCategoryChips() {
        val categories = listOf(
            getString(R.string.tum_kategoriler) to "",
            getString(R.string.kategori_roman) to getString(R.string.kategori_roman),
            getString(R.string.kategori_bilim) to getString(R.string.kategori_bilim),
            getString(R.string.kategori_tarih) to getString(R.string.kategori_tarih),
            getString(R.string.kategori_felsefe) to getString(R.string.kategori_felsefe),
            getString(R.string.kategori_cocuk) to getString(R.string.kategori_cocuk),
            getString(R.string.kategori_egitim) to getString(R.string.kategori_egitim),
            getString(R.string.kategori_teknoloji) to getString(R.string.kategori_teknoloji),
            getString(R.string.kategori_sanat) to getString(R.string.kategori_sanat),
            getString(R.string.kategori_spor) to getString(R.string.kategori_spor),
            getString(R.string.kategori_diger) to getString(R.string.kategori_diger)
        )

        binding.categoryChipGroup.removeAllViews()

        categories.forEachIndexed { index, (displayName, valueName) ->
            val chip = Chip(requireContext()).apply {
                text = displayName
                isCheckable = true
                isChecked = if (index == 0) true else false
                // Görsel uyumluluk için stil
                setChipBackgroundColorResource(if (isChecked) R.color.chip_active_bg else android.R.color.transparent)
                setTextColor(ContextCompat.getColor(requireContext(), if (isChecked) R.color.chip_active_text else R.color.text_secondary))
                
                setOnClickListener {
                    // Diğer tüm chipleri kaldır
                    for (i in 0 until binding.categoryChipGroup.childCount) {
                        val otherChip = binding.categoryChipGroup.getChildAt(i) as Chip
                        otherChip.isChecked = (otherChip == this)
                        otherChip.setChipBackgroundColorResource(if (otherChip.isChecked) R.color.chip_active_bg else android.R.color.transparent)
                        otherChip.setTextColor(ContextCompat.getColor(requireContext(), if (otherChip.isChecked) R.color.chip_active_text else R.color.text_secondary))
                    }
                    selectedCategory = valueName
                    viewModel.setCategory(selectedCategory)
                }
            }
            binding.categoryChipGroup.addView(chip)
        }
    }

    private fun setupListeners() {
        binding.fabAddBook.setOnClickListener {
            AddEditBookDialog.newInstance().show(childFragmentManager, "add_book")
        }
    }

    private fun setupObservers() {
        viewModel.filteredBooks.observe(viewLifecycleOwner) { books ->
            adapter.submitList(books)
            binding.tvBookCount.text = "${books.size} kitap"
            if (books.isEmpty()) {
                binding.tvEmpty.visibility = View.VISIBLE
                binding.recyclerBooks.visibility = View.GONE
            } else {
                binding.tvEmpty.visibility = View.GONE
                binding.recyclerBooks.visibility = View.VISIBLE
            }
        }
    }

    private fun showDeleteConfirmDialog(book: Book) {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.kitap_sil)
            .setMessage(R.string.kitap_sil_onay)
            .setPositiveButton(R.string.sil) { _, _ ->
                viewModel.deleteBook(book)
            }
            .setNegativeButton(R.string.iptal, null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
