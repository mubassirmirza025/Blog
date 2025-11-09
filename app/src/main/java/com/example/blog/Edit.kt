package com.example.blog

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.blog.Model.BlogData
import com.example.blog.databinding.ActivityEditBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class Edit : AppCompatActivity() {

    private lateinit var binding: ActivityEditBinding
    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val blogData = intent.getParcelableExtra<BlogData>("blogData")

        binding.addTitle.editText?.setText(blogData?.heading)
        binding.addDescription.editText?.setText(blogData?.post)

        binding.editBlog.setOnClickListener {
            val updateTitle = binding.addTitle.editText?.text.toString().trim()
            val updateDescription = binding.addDescription.editText?.text.toString().trim()

            if(updateTitle.isEmpty() && updateDescription.isEmpty()){
                Toast.makeText(this, "Please fill the details", Toast.LENGTH_SHORT).show()
            }else {
                blogData?.heading = updateTitle
                blogData?.post = updateDescription

                if (blogData != null){
                    updateDataInFirebase(blogData)
                }
            }
            finish()
        }
    }
    private fun updateDataInFirebase(blogData: BlogData) {
        val databaseReference = database.getReference("blogs")
        val postId = blogData.postId

        databaseReference.child(postId).setValue(blogData).addOnSuccessListener {
            Toast.makeText(this, "Updated successful", Toast.LENGTH_SHORT).show()
        }.addOnFailureListener {
            Toast.makeText(this, "Updated unsuccessful", Toast.LENGTH_SHORT).show()
        }
    }

}