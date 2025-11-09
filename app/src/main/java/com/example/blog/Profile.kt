package com.example.blog

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.blog.databinding.ActivityProfileBinding
import com.example.blog.register.WelcomeActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class Profile : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding
    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)


        val userId = auth.currentUser?.uid
        if (userId != null) {
            uploadUserData(userId)
        }

        binding.addArticle.setOnClickListener {
            startActivity(Intent(this, AddBlog::class.java))
        }

        binding.yourArticle.setOnClickListener {
            startActivity(Intent(this, YourArticle::class.java))
        }

        binding.signOut.setOnClickListener {
            auth.signOut()
            startActivity(Intent(this, WelcomeActivity::class.java))
            finish()
        }

    }

    private fun uploadUserData(userId: String) {

//        // load user profile image
//        val userReference = database.getReference("users")
//        userReference.child("profileImage").addValueEventListener(object: ValueEventListener{})

        // fetch user name from database
        val userReference = database.getReference("users").child(userId)
        userReference.child("name").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val profileName = snapshot.getValue(String::class.java)
                if (profileName != null) {
                    binding.profileName.text = profileName
                }
            }

            override fun onCancelled(error: DatabaseError) {
            }
        })
    }
}