package com.amirbahadoramiri.kalayar.presentation.ui.fragments.transaction

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.PopupMenu
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.amirbahadoramiri.kalayar.R
import com.amirbahadoramiri.kalayar.databinding.TransactionRecyclerviewItemBinding
import com.amirbahadoramiri.kalayar.domain.models.Transaction
import com.github.amirbahadoramiri.telegramdialog.TelegramConfirmDialog
import com.github.amirbahadoramiri.telegramdialog.direction.DialogDirection
import com.github.amirbahadoramiri.telegramdialog.listeners.OnConfirmListener

class TransactionsAdapter(private val transactionEventListener: TransactionEventListener) :
    ListAdapter<Transaction, TransactionsAdapter.TransactionHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = TransactionHolder(
        TransactionRecyclerviewItemBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
    )

    override fun onBindViewHolder(holder: TransactionHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TransactionHolder(private val binding: TransactionRecyclerviewItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(transaction: Transaction) {
            binding.transaction = transaction
            binding.menuIcon.setOnClickListener { showPopupMenu(it, transaction) }
            itemView.setOnClickListener {
                transactionEventListener.onShowTransaction(transaction, bindingAdapterPosition)
            }
            itemView.setOnLongClickListener {
                showPopupMenu(it, transaction)
                true
            }
            binding.executePendingBindings()
        }

        private fun showPopupMenu(view: View, transaction: Transaction) {
            val popupMenu = PopupMenu(view.context, view)
            popupMenu.menuInflater.inflate(
                R.menu.transaction_recyclerview_popup_menu,
                popupMenu.menu
            )
            popupMenu.setOnMenuItemClickListener {
                when (it.itemId) {
                    R.id.transaction_show -> {
                        transactionEventListener.onShowTransaction(
                            transaction,
                            bindingAdapterPosition
                        )
                    }

                    R.id.print -> {
                        transactionEventListener.onPrintTransaction(
                            transaction,
                            bindingAdapterPosition
                        )
                    }

                    R.id.delete -> {
                        val dialog =
                            TelegramConfirmDialog(view.context, DialogDirection.RTL)
                                .setTitle(view.context.getString(R.string.transaction_delete))
                                .setMessage(view.context.getString(R.string.transaction_delete_message))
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
                                transactionEventListener.onRemoveTransaction(
                                    transaction,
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
                }
                true
            }
            popupMenu.show()
        }
    }

    private companion object {
        val DIFF_CALLBACK = object : DiffUtil.ItemCallback<Transaction>() {
            override fun areItemsTheSame(oldItem: Transaction, newItem: Transaction) =
                oldItem.transaction_id != null && oldItem.transaction_id == newItem.transaction_id

            override fun areContentsTheSame(oldItem: Transaction, newItem: Transaction) =
                oldItem == newItem
        }
    }
}
