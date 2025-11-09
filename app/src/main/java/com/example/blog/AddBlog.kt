package com.example.blog

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.blog.Model.BlogData
import com.example.blog.Model.UserData
import com.example.blog.databinding.ActivityAddBlogBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AddBlog : AppCompatActivity() {

    private lateinit var binding: ActivityAddBlogBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var database: FirebaseDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddBlogBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.backBtn.setOnClickListener {
            finish()
        }

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance()
        val databaseReference = database.getReference("blogs")
        val userReference = database.getReference("users")

        binding.addBlog.setOnClickListener {
            val title = binding.addTitle.editText?.text.toString().trim()
            val description = binding.addDescription.editText?.text.toString().trim()

            if(title.isEmpty() || description.isEmpty()){
                Toast.makeText(this, "Please fill fields", Toast.LENGTH_SHORT).show()
            }

            // get current user
            val user: FirebaseUser?= auth.currentUser
            if(user != null){
                val userId = user.uid
                val userName = user.displayName?:"Anonymous"
//                val profileImage = user.photoUrl?:""

                // fetch user name and image from database
                userReference.child(userId).addListenerForSingleValueEvent(object: ValueEventListener{
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val userData = snapshot.getValue(UserData::class.java)
                        if(userData != null){
                            val userNameFromDB = userData.name
//                            val userImageUrlFromDB = userData.profileImage
                            val currentDate = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date())


                            // create a blogItemData
                            val blogItem = BlogData(
                                title,
                                userNameFromDB,
                                currentDate,
                                userId,
                                description,
                                0,
//                                userImageUrlFromDB
                            )

                            val key = databaseReference.push().key
                            if (key != null){
                                blogItem.postId = key
                                val blogReference = databaseReference.child(key)
                                blogReference.setValue(blogItem).addOnCompleteListener {
                                    if (it.isSuccessful){
                                        finish()
                                    }else{
                                        Toast.makeText(this@AddBlog, "Failed to add blog", Toast.LENGTH_SHORT).show()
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
    }
}