package com.amirbahadoramiri.kalayar.presentation.ui.fragments.add_transaction

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.amirbahadoramiri.kalayar.databinding.TransactionProductRecyclerviewItemBinding
import com.amirbahadoramiri.kalayar.domain.models.Product

class TransactionSearchProductAdapter :
    ListAdapter<Product, TransactionSearchProductAdapter.ProductHolder>(DIFF_CALLBACK) {

    private var onItemClickListener: OnItemClickListener? = null

    fun setOnItemClickListener(onItemClickListener: OnItemClickListener) {
        this.onItemClickListener = onItemClickListener
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ProductHolder(
        TransactionProductRecyclerviewItemBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
    )

    override fun onBindViewHolder(holder: ProductHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ProductHolder(private val binding: TransactionProductRecyclerviewItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(product: Product) {
            binding.product = product
            itemView.setOnClickListener {
                onItemClickListener?.onClick(product)
            }
            binding.executePendingBindings()
        }
    }

    interface OnItemClickListener {
        fun onClick(product: Product)
    }

    private companion object {
        val DIFF_CALLBACK = object : DiffUtil.ItemCallback<Product>() {
            override fun areItemsTheSame(oldItem: Product, newItem: Product) =
                oldItem.product_id != null && oldItem.product_id == newItem.product_id

            override fun areContentsTheSame(oldItem: Product, newItem: Product) =
                oldItem == newItem
        }
    }
}
