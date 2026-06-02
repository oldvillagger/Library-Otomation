package com.example.libraryotomation.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.libraryotomation.data.model.User
import com.example.libraryotomation.databinding.ItemMemberBinding
import com.example.libraryotomation.utils.DateUtils

class MemberAdapter(
    private val onEdit: (User) -> Unit,
    private val onDelete: (User) -> Unit
) : ListAdapter<User, MemberAdapter.MemberViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MemberViewHolder {
        val binding = ItemMemberBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MemberViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MemberViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class MemberViewHolder(private val binding: ItemMemberBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(user: User) {
            binding.apply {
                tvMemberName.text = user.name
                tvMemberEmail.text = user.email
                tvMemberPhone.text = user.phone.ifEmpty { "Telefon girilmemiş" }
                tvMemberNationalId.text = if (user.nationalId.isNotEmpty()) "TC: ${user.nationalId}" else ""
                tvMemberDate.text = "Kayıt: ${DateUtils.formatDate(user.registrationDate)}"
                tvMemberAvatar.text = user.name.firstOrNull()?.uppercase() ?: "Ü"

                btnEditMember.setOnClickListener { onEdit(user) }
                btnDeleteMember.setOnClickListener { onDelete(user) }
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<User>() {
        override fun areItemsTheSame(oldItem: User, newItem: User) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: User, newItem: User) = oldItem == newItem
    }
}
