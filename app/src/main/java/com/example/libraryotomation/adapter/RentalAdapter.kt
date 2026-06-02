package com.example.libraryotomation.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.libraryotomation.R
import com.example.libraryotomation.data.model.RentalWithDetails
import com.example.libraryotomation.databinding.ItemRentalBinding
import com.example.libraryotomation.utils.DateUtils

class RentalAdapter(
    private val onReturn: (RentalWithDetails) -> Unit,
    private val onDelete: (RentalWithDetails) -> Unit,
    private val showActions: Boolean = true
) : ListAdapter<RentalWithDetails, RentalAdapter.RentalViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RentalViewHolder {
        val binding = ItemRentalBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return RentalViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RentalViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class RentalViewHolder(private val binding: ItemRentalBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: RentalWithDetails) {
            val rental = item.rental
            val book = item.book
            val user = item.user

            binding.apply {
                tvRentalBookTitle.text = book.title
                tvRentalBookAuthor.text = book.author
                tvRentalMemberName.text = user.name
                tvRentalStartDate.text = "Başlangıç: ${DateUtils.formatDate(rental.startDate)}"
                tvRentalDueDate.text = "Bitiş: ${DateUtils.formatDate(rental.dueDate)}"

                when (rental.status) {
                    "active" -> {
                        tvRentalStatus.text = "Aktif"
                        tvRentalStatus.setBackgroundResource(R.drawable.bg_chip_active)
                        tvRentalStatus.setTextColor(root.context.getColor(R.color.chip_active_text))
                        tvRentalRemaining.text = DateUtils.getRemainingText(rental.dueDate)
                        tvRentalRemaining.visibility = View.VISIBLE
                        btnReturnBook.visibility = if (showActions) View.VISIBLE else View.GONE
                    }
                    "overdue" -> {
                        tvRentalStatus.text = "Gecikti"
                        tvRentalStatus.setBackgroundResource(R.drawable.bg_chip_overdue)
                        tvRentalStatus.setTextColor(root.context.getColor(R.color.chip_overdue_text))
                        tvRentalRemaining.text = DateUtils.getRemainingText(rental.dueDate)
                        tvRentalRemaining.visibility = View.VISIBLE
                        btnReturnBook.visibility = if (showActions) View.VISIBLE else View.GONE
                    }
                    "returned" -> {
                        tvRentalStatus.text = "İade Edildi"
                        tvRentalStatus.setBackgroundResource(R.drawable.bg_chip_returned)
                        tvRentalStatus.setTextColor(root.context.getColor(R.color.chip_returned_text))
                        val returnText = rental.returnDate?.let { "İade: ${DateUtils.formatDate(it)}" } ?: ""
                        tvRentalRemaining.text = returnText
                        tvRentalRemaining.visibility = if (returnText.isNotEmpty()) View.VISIBLE else View.GONE
                        btnReturnBook.visibility = View.GONE
                    }
                }

                if (!showActions) {
                    btnDeleteRental.visibility = View.GONE
                    tvRentalMemberName.visibility = View.GONE
                }

                btnReturnBook.setOnClickListener { onReturn(item) }
                btnDeleteRental.setOnClickListener { onDelete(item) }
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<RentalWithDetails>() {
        override fun areItemsTheSame(oldItem: RentalWithDetails, newItem: RentalWithDetails) =
            oldItem.rental.id == newItem.rental.id
        override fun areContentsTheSame(oldItem: RentalWithDetails, newItem: RentalWithDetails) =
            oldItem == newItem
    }
}
