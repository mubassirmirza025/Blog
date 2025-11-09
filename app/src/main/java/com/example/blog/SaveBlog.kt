package com.example.blog

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.blog.Adapter.BlogAdapter
import com.example.blog.Model.BlogData
import com.example.blog.databinding.ActivitySaveBlogBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class SaveBlog : AppCompatActivity() {

    private lateinit var binding: ActivitySaveBlogBinding
    private val auth = FirebaseAuth.getInstance()
    private val savedBlogArticle = mutableListOf<BlogData>()
    private lateinit var blogAdapter: BlogAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySaveBlogBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.backBtn.setOnClickListener {
            finish()
        }

        blogAdapter = BlogAdapter(savedBlogArticle.filter { it.isSaved }.toMutableList())
        val savedBlogRecyclerView = binding.saveBlogRv
        savedBlogRecyclerView.layoutManager = LinearLayoutManager(this)
        savedBlogRecyclerView.adapter = blogAdapter

        val userId = auth.currentUser?.uid
        if (userId != null) {
            val userReference =
                FirebaseDatabase.getInstance().getReference("users").child(userId).child("savePost")
            userReference.addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    for (postSnapshot in snapshot.children) {
                        val postId = postSnapshot.key
                        val isSaved = postSnapshot.value as Boolean
                        if (postId != null && isSaved) {
                            // fetch the corresponding blog item on postId using coroutine
                            CoroutineScope(Dispatchers.IO).launch {
                                val itemBlog = fetchBlogItem(postId)
                                if (itemBlog != null){
                                    savedBlogArticle.add(itemBlog)
                                }

                                launch(Dispatchers.Main){
                                    blogAdapter.updateData(savedBlogArticle)
                                }
                            }
                        }
                    }
                }
                override fun onCancelled(error: DatabaseError) {

                }
            })
        }

    }

    private suspend fun fetchBlogItem(postId: String): BlogData?{
        val blogReference = FirebaseDatabase.getInstance().getReference("blogs")
        return try {
            val dataSnapshot = blogReference.child(postId).get().await()
            val blogData = dataSnapshot.getValue(BlogData::class.java)
            blogData
        }catch (e: Exception){
            null
        }
    }
}