package com.example.blog

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.blog.Model.BlogData
import com.example.blog.databinding.ActivityReadMoreBinding

class ReadMore : AppCompatActivity() {

    private lateinit var binding: ActivityReadMoreBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReadMoreBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.backBtn.setOnClickListener {
            finish()
        }

        val blog = intent.getParcelableExtra<BlogData>("blogItem")
        if (blog != null ){
            binding.heading.text = blog.heading
           binding.profileName.text = blog.profileName
            binding.date.text = blog.date
            binding.description.text = blog.post
//            Glide
        }else {
            Toast.makeText(this, "Failed to load", Toast.LENGTH_SHORT).show()
        }
    }
}