package com.example.vanjadragojevic2022200185

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.vanjadragojevic2022200185.databinding.ActivitySignupBinding
import com.example.vanjadragojevic2022200185.domain.InputValidator
import com.example.vanjadragojevic2022200185.domain.ValidationError
import com.google.firebase.auth.FirebaseAuth
import android.widget.Toast

class SignupActivity : AppCompatActivity() {

    lateinit var binding: ActivitySignupBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.createAccountBtn.setOnClickListener {
            val email = binding.emailEditText.text.toString()
            val password = binding.passwordEditText.text.toString()
            val confirmPassword = binding.confirmPasswordEditText.text.toString()

            when (InputValidator.validateSignup(email, password, confirmPassword)) {
                ValidationError.INVALID_EMAIL -> {
                    binding.emailEditText.error = "Invalid email"
                    return@setOnClickListener
                }
                ValidationError.PASSWORD_TOO_SHORT -> {
                    binding.passwordEditText.error = "Length should be at least ${InputValidator.MIN_PASSWORD_LENGTH} char"
                    return@setOnClickListener
                }
                ValidationError.PASSWORD_MISMATCH -> {
                    binding.confirmPasswordEditText.error = "Not the same as password"
                    return@setOnClickListener
                }
                null -> Unit
            }

            createAccountWithFireBase(email,password)



        }

        binding.gotoLoginBtn.setOnClickListener {
            finish()
        }

    }

    fun createAccountWithFireBase(email : String,password : String){

        setInProgress(true)
        FirebaseAuth.getInstance().createUserWithEmailAndPassword(email,password)
            .addOnSuccessListener {
                setInProgress(false)
                Toast.makeText(applicationContext,"User created successfully",Toast.LENGTH_SHORT).show()
                finish()
            }.addOnFailureListener { exception ->
                setInProgress(false)
                // Prikaz detaljne poruke greške
                val errorMessage = exception.message ?: "Unknown error"
                Toast.makeText(applicationContext, "Create account failed: $errorMessage", Toast.LENGTH_LONG).show()
            }

    }

    fun setInProgress(inProgress : Boolean){
        if(inProgress){
            binding.createAccountBtn.visibility = View.GONE
            binding.progressBar.visibility = View.VISIBLE
        }else{
            binding.createAccountBtn.visibility = View.VISIBLE
            binding.progressBar.visibility = View.GONE
        }
    }
}