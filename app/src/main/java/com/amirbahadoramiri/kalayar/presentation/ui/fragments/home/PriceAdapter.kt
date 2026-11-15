package com.amirbahadoramiri.kalayar.presentation.ui.fragments.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.amirbahadoramiri.kalayar.databinding.HomePriceItemBinding
import com.amirbahadoramiri.kalayar.domain.models.PriceItem

class PriceAdapter : ListAdapter<PriceItem, PriceAdapter.PriceHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        PriceHolder(
            HomePriceItemBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )

    override fun onBindViewHolder(holder: PriceHolder, position: Int) {
        holder.binding.item = getItem(position)
        holder.binding.executePendingBindings()
    }

    class PriceHolder(val binding: HomePriceItemBinding) : RecyclerView.ViewHolder(binding.root)

    private companion object {
        val DIFF_CALLBACK = object : DiffUtil.ItemCallback<PriceItem>() {
            override fun areItemsTheSame(oldItem: PriceItem, newItem: PriceItem) =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: PriceItem, newItem: PriceItem) =
                oldItem == newItem
        }
    }
}
