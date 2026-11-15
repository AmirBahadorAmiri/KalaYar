package com.amirbahadoramiri.kalayar.presentation.ui.fragments.transaction

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.amirbahadoramiri.kalayar.databinding.TransactionItemRecyclerviewItemBinding
import com.amirbahadoramiri.kalayar.domain.models.TransactionItem

class TransactionItemAdapter :
    ListAdapter<TransactionItem, TransactionItemAdapter.TransactionItemHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        TransactionItemHolder(
            TransactionItemRecyclerviewItemBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )

    override fun onBindViewHolder(holder: TransactionItemHolder, position: Int) {
        holder.binding.item = getItem(position)
        holder.binding.executePendingBindings()
    }

    class TransactionItemHolder(val binding: TransactionItemRecyclerviewItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    private companion object {
        val DIFF_CALLBACK = object : DiffUtil.ItemCallback<TransactionItem>() {
            override fun areItemsTheSame(oldItem: TransactionItem, newItem: TransactionItem) =
                oldItem.item_id != null && oldItem.item_id == newItem.item_id

            override fun areContentsTheSame(oldItem: TransactionItem, newItem: TransactionItem) =
                oldItem == newItem
        }
    }
}
