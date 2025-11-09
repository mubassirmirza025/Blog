package com.example.blog.register

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.blog.MainActivity
import com.example.blog.Model.UserData
import com.example.blog.databinding.ActivityLoginAndRegisterBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class LoginAndRegister : AppCompatActivity() {

    private lateinit var binding: ActivityLoginAndRegisterBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var database: FirebaseDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginAndRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance()

        val action = intent.getStringExtra("action")

        if (action == "login") {
            binding.loginImage.visibility = View.VISIBLE
            binding.tvWelcome.visibility = View.VISIBLE
            binding.tvDescription.visibility = View.VISIBLE
            binding.loginEmail.visibility = View.VISIBLE
            binding.loginPassword.visibility = View.VISIBLE
            binding.forgotPassword.visibility = View.VISIBLE
            binding.tvBlog.visibility = View.GONE
            binding.tvRegisterThought.visibility = View.GONE
            binding.tvCreateAcc.visibility = View.GONE
            binding.profileImage.visibility = View.GONE
            binding.userName.visibility = View.GONE
            binding.userEmail.visibility = View.GONE
            binding.userPassword.visibility = View.GONE
            binding.tvNewUser.alpha = 0.5f
            binding.register.isEnabled = false
            binding.register.alpha = 0.5f

            binding.login.setOnClickListener {
                val email = binding.loginEmail.text.toString()
                val password = binding.loginPassword.text.toString()

                if(email.isEmpty() || password.isEmpty()){
                    Toast.makeText(this, "Please fill detail", Toast.LENGTH_SHORT).show()
                }else {
                    auth.signInWithEmailAndPassword(email, password)
                        .addOnCompleteListener { task ->
                            if(task.isSuccessful){
                                auth.currentUser
                                startActivity(Intent(this, MainActivity::class.java))
                                finish()
                                Toast.makeText(this, "Login successful", Toast.LENGTH_SHORT).show()
                            }else{
                                Toast.makeText(this, "Please fill correct detail", Toast.LENGTH_SHORT).show()
                            }
                        }
                }
            }

        } else if (action == "register") {
            binding.login.isEnabled = false
            binding.login.alpha = 0.5f

            binding.register.setOnClickListener {
                val name = binding.userName.text.toString()
                val email = binding.userEmail.text.toString()
                val password = binding.userPassword.text.toString()

                if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                    Toast.makeText(this, "Please fill all details", Toast.LENGTH_SHORT).show()
                } else {
                    auth.createUserWithEmailAndPassword(email, password)
                        .addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                val user = auth.currentUser
                                auth.signOut()
                                user?.let {
                                    val userReference = database.getReference("users")
                                    val userID = user.uid
                                    val userData = UserData(name, email)
                                    userReference.child(userID).setValue(userData)
                                    startActivity(Intent(this, MainActivity::class.java))
                                    finish()
                                    Toast.makeText(this, "Register successful", Toast.LENGTH_SHORT).show()
                                }
                            }else{
                                Toast.makeText(this, "Registration failed", Toast.LENGTH_SHORT).show()
                            }
                        }
                }
            }
        }

    }

}
