package com.example.libraryotomation.ui.admin

import android.app.DatePickerDialog
import android.app.Dialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.activityViewModels
import com.example.libraryotomation.R
import com.example.libraryotomation.data.model.Book
import com.example.libraryotomation.data.model.User
import com.example.libraryotomation.databinding.DialogNewRentalBinding
import com.example.libraryotomation.utils.DateUtils
import com.example.libraryotomation.viewmodel.BookViewModel
import com.example.libraryotomation.viewmodel.RentalViewModel
import com.example.libraryotomation.viewmodel.UserViewModel
import java.util.*

class NewRentalDialog : DialogFragment() {

    private var _binding: DialogNewRentalBinding? = null
    private val binding get() = _binding!!

    private val userViewModel: UserViewModel by activityViewModels()
    private val bookViewModel: BookViewModel by activityViewModels()
    private val rentalViewModel: RentalViewModel by activityViewModels()

    private var membersList = listOf<User>()
    private var booksList = listOf<Book>()

    private var selectedMemberId: Int = -1
    private var selectedBookId: Int = -1

    private var startDateCalendar = Calendar.getInstance()
    private var dueDateCalendar = Calendar.getInstance()

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        _binding = DialogNewRentalBinding.inflate(layoutInflater)

        setupDatePickers()
        setupObservers()

        val builder = AlertDialog.Builder(requireContext())
            .setView(binding.root)
            .setTitle(R.string.yeni_kiralama)
            .setPositiveButton(R.string.kaydet, null)
            .setNegativeButton(R.string.iptal, null)

        val dialog = builder.create()
        return dialog
    }

    private fun setupDatePickers() {
        // Varsayılan tarihler (Başlangıç: Bugün, Bitiş: 15 gün sonra)
        dueDateCalendar.add(Calendar.DAY_OF_YEAR, 15)

        updateDateTextFields()
        updateDurationInfo()

        binding.etStartDate.setOnClickListener {
            showDatePicker(startDateCalendar) {
                updateDateTextFields()
                updateDurationInfo()
            }
        }

        binding.etDueDate.setOnClickListener {
            showDatePicker(dueDateCalendar) {
                updateDateTextFields()
                updateDurationInfo()
            }
        }
    }

    private fun showDatePicker(calendar: Calendar, onDateSelected: () -> Unit) {
        DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                calendar.set(Calendar.YEAR, year)
                calendar.set(Calendar.MONTH, month)
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
                onDateSelected()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun updateDateTextFields() {
        binding.etStartDate.setText(DateUtils.formatDate(startDateCalendar.timeInMillis))
        binding.etDueDate.setText(DateUtils.formatDate(dueDateCalendar.timeInMillis))
    }

    private fun updateDurationInfo() {
        val start = startDateCalendar.timeInMillis
        val end = dueDateCalendar.timeInMillis
        val days = DateUtils.daysBetween(start, end)
        if (days >= 0) {
            binding.tvDurationInfo.text = "Kiralama süresi: $days gün"
            binding.tvDurationInfo.setTextColor(resources.getColor(R.color.primary, null))
        } else {
            binding.tvDurationInfo.text = "Geçersiz tarih aralığı!"
            binding.tvDurationInfo.setTextColor(resources.getColor(R.color.error, null))
        }
    }

    private fun setupObservers() {
        // Üyeleri gözlemle
        userViewModel.allMembers.observe(this) { members ->
            val userMembers = members.filter { it.role == "user" }
            membersList = userMembers
            val memberNames = userMembers.map { "${it.name} (TC: ${it.nationalId})" }
            val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, memberNames)
            binding.actvMember.setAdapter(adapter)
        }

        binding.actvMember.setOnItemClickListener { _, _, position, _ ->
            selectedMemberId = membersList[position].id
        }

        // Mevcut kitapları gözlemle ( availableCopies > 0 )
        bookViewModel.availableBooks.observe(this) { books ->
            booksList = books
            val bookTitles = books.map { "${it.title} - ${it.author} (${it.availableCopies} adet)" }
            val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, bookTitles)
            binding.actvBook.setAdapter(adapter)
        }

        binding.actvBook.setOnItemClickListener { _, _, position, _ ->
            selectedBookId = booksList[position].id
        }
    }

    override fun onResume() {
        super.onResume()
        val dialog = dialog as? AlertDialog
        val positiveButton = dialog?.getButton(AlertDialog.BUTTON_POSITIVE)
        positiveButton?.setOnClickListener {
            if (saveRental()) {
                dismiss()
            }
        }
    }

    private fun saveRental(): Boolean {
        if (selectedMemberId == -1) {
            binding.tilMember.error = getString(R.string.alan_bos)
            return false
        } else binding.tilMember.error = null

        if (selectedBookId == -1) {
            binding.tilBook.error = getString(R.string.alan_bos)
            return false
        } else binding.tilBook.error = null

        val start = startDateCalendar.timeInMillis
        val end = dueDateCalendar.timeInMillis

        if (end <= start) {
            Toast.makeText(requireContext(), "Bitiş tarihi başlangıç tarihinden sonra olmalıdır!", Toast.LENGTH_LONG).show()
            return false
        }

        val notes = binding.etNotes.text.toString().trim()

        // Kiralamayı oluştur
        rentalViewModel.createRental(selectedBookId, selectedMemberId, start, end, notes)
        // Kitap kopyasını bir azalt
        bookViewModel.decreaseCopies(selectedBookId)

        Toast.makeText(requireContext(), R.string.kiralama_basarili, Toast.LENGTH_SHORT).show()
        return true
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
