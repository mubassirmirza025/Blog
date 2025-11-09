package com.example.blog.Adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.blog.Model.BlogData
import com.example.blog.databinding.ArticleItemsBinding

class ArticleAdapter(
    private val context: Context,
    private var itemsList: List<BlogData>,
    private val itemClickListener: OnItemClickListener
) :
    RecyclerView.Adapter<ArticleAdapter.ArticleViewHolder>() {

    interface OnItemClickListener {
        fun onReadMoreClick(blogData: BlogData)
        fun onEditClick(blogData: BlogData)
        fun onDeleteClick(blogData: BlogData)
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ArticleViewHolder {
        val binding =
            ArticleItemsBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ArticleViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ArticleViewHolder, position: Int) {
        val blogData = itemsList[position]
        holder.bind(blogData)
    }

    override fun getItemCount(): Int {
        return itemsList.size
    }

    fun setData(blogSavedList: ArrayList<BlogData>){
        this.itemsList = blogSavedList
        notifyDataSetChanged()
    }


    inner class ArticleViewHolder(private val binding: ArticleItemsBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(blogData: BlogData) {
            binding.heading.text = blogData.heading
            binding.profileName.text = blogData.profileName
            binding.date.text = blogData.date
            binding.post.text = blogData.post

            binding.readMore.setOnClickListener {
                itemClickListener.onReadMoreClick(blogData)
            }

            binding.edit.setOnClickListener {
                itemClickListener.onEditClick(blogData)
            }

            binding.delete.setOnClickListener {
                itemClickListener.onDeleteClick(blogData)
            }
        }

    }

}

