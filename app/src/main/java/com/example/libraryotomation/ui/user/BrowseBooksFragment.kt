package com.example.libraryotomation.ui.user

import android.app.DatePickerDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.libraryotomation.R
import com.example.libraryotomation.adapter.BookAdapter
import com.example.libraryotomation.data.model.Book
import com.example.libraryotomation.databinding.FragmentBrowseBooksBinding
import com.example.libraryotomation.utils.SessionManager
import com.example.libraryotomation.viewmodel.BookViewModel
import com.example.libraryotomation.viewmodel.RentalViewModel
import java.util.*

class BrowseBooksFragment : Fragment() {

    private var _binding: FragmentBrowseBooksBinding? = null
    private val binding get() = _binding!!

    private val bookViewModel: BookViewModel by activityViewModels()
    private val rentalViewModel: RentalViewModel by activityViewModels()
    private lateinit var adapter: BookAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBrowseBooksBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupSearch()
        setupObservers()
    }

    private fun setupRecyclerView() {
        adapter = BookAdapter(
            onEdit = {},
            onDelete = {},
            onRent = { book ->
                if (book.availableCopies > 0) {
                    showRentDatePickerDialog(book)
                } else {
                    Toast.makeText(requireContext(), "Bu kitap şu an stokta yok!", Toast.LENGTH_SHORT).show()
                }
            }
        )
        binding.recyclerBrowseBooks.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerBrowseBooks.adapter = adapter
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                bookViewModel.setSearchQuery(s?.toString() ?: "")
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun setupObservers() {
        bookViewModel.filteredBooks.observe(viewLifecycleOwner) { books ->
            adapter.submitList(books)
            if (books.isEmpty()) {
                binding.tvEmpty.visibility = View.VISIBLE
                binding.recyclerBrowseBooks.visibility = View.GONE
            } else {
                binding.tvEmpty.visibility = View.GONE
                binding.recyclerBrowseBooks.visibility = View.VISIBLE
            }
        }
    }

    private fun showRentDatePickerDialog(book: Book) {
        val today = Calendar.getInstance()
        val defaultDueDate = Calendar.getInstance()
        defaultDueDate.add(Calendar.DAY_OF_YEAR, 15) // Varsayılan olarak 15 gün

        DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                val selectedDate = Calendar.getInstance()
                selectedDate.set(year, month, dayOfMonth, 23, 59, 59)

                if (selectedDate.timeInMillis <= today.timeInMillis) {
                    Toast.makeText(requireContext(), "Geri dönüş tarihi gelecekte olmalıdır!", Toast.LENGTH_LONG).show()
                } else {
                    val userId = SessionManager.getUserId(requireContext())
                    if (userId != -1) {
                        // Kiralama kaydı oluştur
                        rentalViewModel.createRental(
                            bookId = book.id,
                            userId = userId,
                            startDate = today.timeInMillis,
                            dueDate = selectedDate.timeInMillis,
                            notes = "Kullanıcı tarafından rezerve edildi."
                        )
                        // Kitap stoğunu düşür
                        bookViewModel.decreaseCopies(book.id)
                        Toast.makeText(requireContext(), "${book.title} kiralandı!", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(requireContext(), "Oturum hatası, tekrar giriş yapın.", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            defaultDueDate.get(Calendar.YEAR),
            defaultDueDate.get(Calendar.MONTH),
            defaultDueDate.get(Calendar.DAY_OF_MONTH)
        ).apply {
            // Başlangıç tarihi olarak en erken yarın seçilebilsin
            val minDate = Calendar.getInstance()
            minDate.add(Calendar.DAY_OF_YEAR, 1)
            datePicker.minDate = minDate.timeInMillis
            setTitle("İade Tarihi Seçin")
        }.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
