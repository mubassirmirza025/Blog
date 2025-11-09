package com.example.blog.Adapter

import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.blog.Model.BlogData
import com.example.blog.R
import com.example.blog.ReadMore
import com.example.blog.databinding.BlogItemsBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class BlogAdapter(private val items: MutableList<BlogData>) :
    RecyclerView.Adapter<BlogAdapter.BlogViewHolder>() {

    private val databaseReference = FirebaseDatabase.getInstance().reference
    private val currentUser = FirebaseAuth.getInstance().currentUser

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BlogViewHolder {
        val binding = BlogItemsBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BlogViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BlogViewHolder, position: Int) {
        val blogItem = items[position]
        holder.bind(blogItem)
    }

    override fun getItemCount(): Int {
        return items.size
    }

    inner class BlogViewHolder(private val binding: BlogItemsBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(blogData: BlogData) {

            val postId = blogData.postId
            binding.heading.text = blogData.heading
            binding.profileName.text = blogData.profileName
            binding.date.text = blogData.date
            binding.post.text = blogData.post
            binding.likeCount.text = blogData.likeCount.toString()

            // Read more button click listener
            binding.readMore.setOnClickListener {
                val context = binding.root.context
                val intent = Intent(context, ReadMore::class.java)
                intent.putExtra("blogItem", blogData)
                context.startActivity(intent)
            }

            // check if the currentUser has liked the post and update the liked button image
            val postLikeReference = databaseReference.child("blogs").child(postId).child("likes")
            val currentUserLiked = currentUser?.uid?.let { uid ->
                postLikeReference.child(uid)
                    .addListenerForSingleValueEvent(object : ValueEventListener {
                        override fun onDataChange(snapshot: DataSnapshot) {
                            if (snapshot.exists()) {
                                binding.like.setImageResource(R.drawable.heart_fill)
                            } else {
                                binding.like.setImageResource(R.drawable.love)
                            }
                        }

                        override fun onCancelled(error: DatabaseError) {
                        }
                    })
            }

            // handle the like button click
            binding.like.setOnClickListener {
                if (currentUser != null) {
                    handleLikeButtonClicked(binding, postId, blogData)
                }
            }

            // set the initial image based on the saved status
            val userReference = databaseReference.child("users").child(currentUser!!.uid)
            val postSaveReference = userReference.child("savePost").child(postId)
            postSaveReference.addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (snapshot.exists()) {
                        binding.save.setImageResource(R.drawable.save_fill)
                    } else {
                        binding.save.setImageResource(R.drawable.save)
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                }
            })

            // handle the save button click
            binding.save.setOnClickListener {
                handleSaveButtonClicked(binding, postId, blogData)
            }

        }

    }

    private fun handleLikeButtonClicked(
        binding: BlogItemsBinding, postId: String, blogData: BlogData
    ) {
        val userReference = databaseReference.child("users").child(currentUser!!.uid)
        val postLikeReference = databaseReference.child("blogs").child(postId).child("likes")

        // user already liked the post, so unliked it
        postLikeReference.child(currentUser.uid)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (snapshot.exists()) {
                        userReference.child("likes").child(postId).removeValue()
                            .addOnSuccessListener {
                                postLikeReference.child(currentUser.uid).removeValue()
                                blogData.likedBy?.remove(currentUser.uid)
                                updateLikeButtonImage(binding, false)

                                // decrement like in database
                                val newLikeCount = blogData.likeCount - 1
                                blogData.likeCount = newLikeCount
                                databaseReference.child("blogs").child(postId).child("likeCount")
                                    .setValue(newLikeCount)
                                notifyDataSetChanged()
                            }
                            .addOnFailureListener { e ->
                                Log.d("likedClicked", "onDataChange: Failed to liked the post $e")
                            }
                    } else {
                        userReference.child("likes").child(postId).setValue(true)
                            .addOnSuccessListener {
                                postLikeReference.child(currentUser.uid).setValue(true)
                                blogData.likedBy?.add(currentUser.uid)
                                updateLikeButtonImage(binding, true)

                                // Increment like in database
                                val newLikeCount = blogData.likeCount + 1
                                blogData.likeCount = newLikeCount
                                databaseReference.child("blogs").child(postId).child("likeCount")
                                    .setValue(newLikeCount)
                                notifyDataSetChanged()
                            }.addOnFailureListener { e ->
                                Log.d("likedClicked", "onDataChange: Failed to liked the post $e")
                            }
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                }

            })
    }

    private fun updateLikeButtonImage(binding: BlogItemsBinding, liked: Boolean) {
        if (liked) {
            binding.like.setImageResource(R.drawable.love)
        } else {
            binding.like.setImageResource(R.drawable.heart_fill)
        }
    }

    private fun handleSaveButtonClicked(
        binding: BlogItemsBinding,
        postId: String,
        blogData: BlogData
    ) {
        val userReference = databaseReference.child("users").child(currentUser!!.uid)
        userReference.child("savePost").child(postId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {

                    // user already save the post, so unsave it
                    if (snapshot.exists()) {
                        userReference.child("savePost").child(postId).removeValue()
                            .addOnSuccessListener {
                                val clickedBlogItem = items.find { it.postId == postId }
                                clickedBlogItem?.isSaved = false
                                notifyDataSetChanged()
                            }
                            .addOnFailureListener {
                                val context = binding.root.context
                                Toast.makeText(
                                    context,
                                    "Failed to unsave the blog",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        binding.save.setImageResource(R.drawable.save)
                    }

                    // post is not currently saved, so saved it
                    else {
                        userReference.child("savePost").child(postId).setValue(true)
                            .addOnSuccessListener {
                                val clickedBlogItem = items.find { it.postId == postId }
                                clickedBlogItem?.isSaved = true
                                notifyDataSetChanged()
                            }
                            .addOnFailureListener {
                                val context = binding.root.context
                                Toast.makeText(
                                    context,
                                    "Failed to save the blog",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        binding.save.setImageResource(R.drawable.save_fill)
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                }
            })
    }

    fun updateData(savedBlogArticle: List<BlogData>){
        items.clear()
        items.addAll(savedBlogArticle)
        notifyDataSetChanged()
    }
}
