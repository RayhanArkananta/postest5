package com.rayhan.rayhanpost5

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.recyclerview.widget.RecyclerView
import com.rayhan.rayhanpost5.R
import com.rayhan.rayhanpost5.databinding.PostItemBinding
import java.io.File

class PostAdapter(
    private val dataList: List<Post>,
    private val onEditClick: (Post) -> Unit,
    private val onRemoveClick: (Post) -> Unit
) : RecyclerView.Adapter<PostAdapter.PostViewHolder>() {

    inner class PostViewHolder(val binding: PostItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(data: Post) = with(binding) {
            tvUsername.text = data.username
            tvCaption.text = data.caption

            // Cek sumber gambar
            val imageFile = data.imageUri?.path?.let { File(it) }

            when {
                data.imageUri != null && imageFile?.exists() == true -> {
                    imgPost.visibility = View.VISIBLE
                    imgPost.setImageURI(data.imageUri)
                }
                data.imageRes != null -> {
                    imgPost.visibility = View.VISIBLE
                    imgPost.setImageResource(data.imageRes)
                }
                else -> {
                    // Tidak ada gambar, sembunyikan ImageView
                    imgPost.visibility = View.GONE
                }
            }

            // Menu opsi (Edit / Hapus)
            btnMenu.setOnClickListener { view ->
                PopupMenu(view.context, view).apply {
                    menuInflater.inflate(R.menu.post_menu_item, menu)
                    setOnMenuItemClickListener { item ->
                        when (item.itemId) {
                            R.id.action_edit -> onEditClick(data)
                            R.id.action_delete -> onRemoveClick(data)
                        }
                        true
                    }
                    show()
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = PostItemBinding.inflate(inflater, parent, false)
        return PostViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        holder.bind(dataList[position])
    }

    override fun getItemCount(): Int = dataList.size
}
