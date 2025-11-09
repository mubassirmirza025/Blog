package com.example.blog

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.blog.Adapter.ArticleAdapter
import com.example.blog.Model.BlogData
import com.example.blog.databinding.ActivityYourArticleBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class YourArticle : AppCompatActivity() {

    private lateinit var binding: ActivityYourArticleBinding
    private lateinit var recyclerView: RecyclerView
    private lateinit var articleAdapter: ArticleAdapter
    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityYourArticleBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.backBtn.setOnClickListener{
            finish()
        }

        recyclerView = binding.yourArticleRv
        recyclerView.layoutManager = LinearLayoutManager(this)
        articleAdapter = ArticleAdapter(this, emptyList(), object: ArticleAdapter.OnItemClickListener {

            override fun onReadMoreClick(blogData: BlogData) {
                val intent = Intent(this@YourArticle, ReadMore::class.java)
                intent.putExtra("blogItem", blogData)
                startActivity(intent)
            }

            override fun onEditClick(blogData: BlogData) {
                val intent = Intent(this@YourArticle, Edit::class.java)
                intent.putExtra("blogData", blogData)
                startActivity(intent)
            }

            override fun onDeleteClick(blogData: BlogData) {
                deleteBlogPost(blogData)
            }

        })
        recyclerView.adapter = articleAdapter

        // get data from the database
        val currentUserId = auth.currentUser?.uid
        val databaseReference = database.getReference("blogs")
        databaseReference.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val blogSavedList = ArrayList<BlogData>()
                for (postSnapshot in snapshot.children) {
                    val blogSaved = postSnapshot.getValue(BlogData::class.java)
                    if (blogSaved != null && currentUserId == blogSaved.userId) {
                        blogSavedList.add(blogSaved)
                    }
                }
                articleAdapter.setData(blogSavedList)
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@YourArticle, "Error loading saved blog", Toast.LENGTH_SHORT).show()
            }
        })
    }
    private fun deleteBlogPost(blogData: BlogData) {
        val postId = blogData.postId
        val postReference = database.getReference("blogs").child(postId)
        postReference.removeValue().addOnSuccessListener {
            Toast.makeText(this, "Delete post", Toast.LENGTH_SHORT).show()
        }.addOnFailureListener {
            Toast.makeText(this, "Failed delete post", Toast.LENGTH_SHORT).show()
        }
    }
}