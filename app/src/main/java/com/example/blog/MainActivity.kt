package com.example.blog

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.blog.Adapter.BlogAdapter
import com.example.blog.Model.BlogData
import com.example.blog.Model.UserData
import com.example.blog.databinding.ActivityMainBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var database: FirebaseDatabase
    private val blogItems = mutableListOf<BlogData>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.profileImage.setOnClickListener {
            startActivity(Intent(this, Profile::class.java))
        }

        binding.saveBlog.setOnClickListener {
            val intent = Intent(this, SaveBlog::class.java)
            startActivity(intent)
        }

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance()
        val databaseReference = database.reference.child("blogs")
        val userId = auth.currentUser?.uid

        // set user profile
//        if (userId != null) {
//            loadUserProfileImage(userId)
//        }

        // set blog post into recycler view

        val recyclerView = binding.recyclerView
        recyclerView.layoutManager = LinearLayoutManager(this)
        val blogAdapter = BlogAdapter(blogItems)
        recyclerView.adapter = blogAdapter


        // fetch data from firebase database
        databaseReference.addValueEventListener(object : ValueEventListener{
            override fun onDataChange(snapshot: DataSnapshot) {
                blogItems.clear()
                for (snapshot in snapshot.children){
                    val blogItem = snapshot.getValue(BlogData::class.java)
                    if (blogItem != null){
                        blogItems.add(blogItem)
                    }
                }
                blogItems.reverse()

                // notify the adapter that the data change
                blogAdapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MainActivity, "Failed data loading", Toast.LENGTH_SHORT).show()
            }
        })

        binding.addBlogBtn.setOnClickListener {
            val intent = Intent(this, AddBlog::class.java)
            startActivity(intent)
        }

    }

//    private fun loadUserProfileImage(userId: String) {
//        val userReference = database.reference.child("users").child(userId)
//        userReference.child(profileImage).addValueEventListener(object: ValueEventListener{
//            override fun onDataChange(snapshot: DataSnapshot) {
//                val profileImage = snapshot.getValue(UserData::class.java)
//                if (profileImage != null) {
//                    Glide
//                }
//            }
//
//            override fun onCancelled(error: DatabaseError) {
//
//            }
//        })
//    }
}