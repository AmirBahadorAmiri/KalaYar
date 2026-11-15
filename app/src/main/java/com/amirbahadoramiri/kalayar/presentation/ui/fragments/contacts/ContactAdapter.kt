package com.amirbahadoramiri.kalayar.presentation.ui.fragments.contacts

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.widget.PopupMenu
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.amirbahadoramiri.kalayar.R
import com.amirbahadoramiri.kalayar.databinding.ContactItemBinding
import com.amirbahadoramiri.kalayar.domain.models.Contact
import com.github.amirbahadoramiri.telegramdialog.TelegramConfirmDialog
import com.github.amirbahadoramiri.telegramdialog.direction.DialogDirection
import com.github.amirbahadoramiri.telegramdialog.listeners.OnConfirmListener

class ContactAdapter(private val contactEventListener: ContactEventListener) :
    ListAdapter<Contact, ContactAdapter.ContactHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ContactHolder(
        ContactItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: ContactHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ContactHolder(private val binding: ContactItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(contact: Contact) {
            binding.contact = contact
            binding.contactSms.setOnClickListener {
                contactEventListener.onContactSms(contact, bindingAdapterPosition)
            }
            binding.contactCall.setOnClickListener {
                contactEventListener.onContactCall(contact, bindingAdapterPosition)
            }
            itemView.setOnClickListener {
                contactEventListener.onContactClick(contact, bindingAdapterPosition)
            }
            itemView.setOnLongClickListener {
                showPopupMenu(contact)
                true
            }
            binding.executePendingBindings()
        }

        private fun showPopupMenu(contact: Contact) {
            val popupMenu = PopupMenu(itemView.context, itemView)
            popupMenu.menuInflater.inflate(R.menu.contact_recyclerview_popup_menu, popupMenu.menu)
            popupMenu.setOnMenuItemClickListener {
                when (it.itemId) {
                    R.id.delete -> {
                        val dialog = TelegramConfirmDialog(itemView.context, DialogDirection.RTL)
                            .setTitle(itemView.context.getString(R.string.contact_delete))
                            .setMessage(itemView.context.getString(R.string.contact_delete_message))
                            .setCardBackgroundColor(itemView.context.getColor(R.color.kalayar_page_background_color))
                            .setPositiveButtonText(itemView.context.getString(R.string.delete))
                            .setPositiveButtonTextColor(itemView.context.getColor(R.color.kalayar_dialog_red_color))
                            .setPositiveButtonRippleColor(itemView.context.getColor(R.color.kalayar_dialog_red_color_tint))
                            .setPositiveButtonBackgroundColor(itemView.context.getColor(R.color.kalayar_page_background_color))
                            .setNegativeButtonText(itemView.context.getString(R.string.cancel))
                            .setNegativeButtonTextColor(itemView.context.getColor(R.color.kalayar_dialog_blue_color))
                            .setNegativeButtonRippleColor(itemView.context.getColor(R.color.kalayar_dialog_blue_color_tint))
                            .setNegativeButtonBackgroundColor(itemView.context.getColor(R.color.kalayar_page_background_color))

                        dialog.setOnClickListener(object : OnConfirmListener {
                            override fun onPositiveButtonClicked() {
                                contactEventListener.onContactDelete(
                                    contact,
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
                        contactEventListener.onContactClick(contact, bindingAdapterPosition)
                    }
                }
                true
            }
            popupMenu.show()
        }
    }

    private companion object {
        val DIFF_CALLBACK = object : DiffUtil.ItemCallback<Contact>() {
            override fun areItemsTheSame(oldItem: Contact, newItem: Contact) =
                oldItem.contact_id != null && oldItem.contact_id == newItem.contact_id

            override fun areContentsTheSame(oldItem: Contact, newItem: Contact) =
                oldItem == newItem
        }
    }
}
