package com.amirbahadoramiri.kalayar.presentation.ui.fragments.product

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.PopupMenu
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.amirbahadoramiri.kalayar.R
import com.amirbahadoramiri.kalayar.databinding.ProductRecyclerviewItemBinding
import com.amirbahadoramiri.kalayar.domain.models.Product
import com.github.amirbahadoramiri.telegramdialog.TelegramConfirmDialog
import com.github.amirbahadoramiri.telegramdialog.direction.DialogDirection
import com.github.amirbahadoramiri.telegramdialog.listeners.OnConfirmListener

class ProductAdapter(private val productEventListener: ProductEventListener) :
    ListAdapter<Product, ProductAdapter.ProductHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ProductHolder(
        ProductRecyclerviewItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: ProductHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ProductHolder(private val binding: ProductRecyclerviewItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(product: Product) {
            binding.product = product
            binding.menuIcon.setOnClickListener { showPopupMenu(it, product) }
            itemView.setOnClickListener {
                productEventListener.onShowProduct(product, bindingAdapterPosition)
            }
            itemView.setOnLongClickListener {
                showPopupMenu(it, product)
                true
            }
            binding.executePendingBindings()
        }

        private fun showPopupMenu(view: View, product: Product) {
            val popupMenu = PopupMenu(view.context, view)
            popupMenu.menuInflater.inflate(R.menu.product_recyclerview_popup_menu, popupMenu.menu)
            popupMenu.setOnMenuItemClickListener {
                when (it.itemId) {
                    R.id.delete -> {
                        val dialog = TelegramConfirmDialog(itemView.context, DialogDirection.RTL)
                            .setTitle(view.context.getString(R.string.product_delete))
                            .setMessage(view.context.getString(R.string.product_delete_message))
                            .setCardBackgroundColor(itemView.context.getColor(R.color.kalayar_page_background_color))
                            .setPositiveButtonText(view.context.getString(R.string.delete))
                            .setPositiveButtonTextColor(itemView.context.getColor(R.color.kalayar_dialog_red_color))
                            .setPositiveButtonRippleColor(itemView.context.getColor(R.color.kalayar_dialog_red_color_tint))
                            .setPositiveButtonBackgroundColor(itemView.context.getColor(R.color.kalayar_page_background_color))
                            .setNegativeButtonText(view.context.getString(R.string.cancel))
                            .setNegativeButtonTextColor(itemView.context.getColor(R.color.kalayar_dialog_blue_color))
                            .setNegativeButtonRippleColor(itemView.context.getColor(R.color.kalayar_dialog_blue_color_tint))
                            .setNegativeButtonBackgroundColor(itemView.context.getColor(R.color.kalayar_page_background_color))

                        dialog.setOnClickListener(object : OnConfirmListener {
                            override fun onPositiveButtonClicked() {
                                productEventListener.onRemoveProduct(
                                    product,
                                    bindingAdapterPosition
                                )
                                dialog.dismiss()
                            }

                            override fun onNegativeButtonClicked() {
                                dialog.dismiss()
                            }
                        })

                        dialog.show()
                    }

                    R.id.edit -> {
                        productEventListener.onShowProduct(product, bindingAdapterPosition)
                    }
                }
                true
            }
            popupMenu.show()
        }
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
