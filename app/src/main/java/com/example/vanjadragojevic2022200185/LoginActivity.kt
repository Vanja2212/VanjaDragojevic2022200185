package com.example.vanjadragojevic2022200185

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.vanjadragojevic2022200185.databinding.ActivityLoginBinding
import com.example.vanjadragojevic2022200185.domain.InputValidator
import com.example.vanjadragojevic2022200185.domain.ValidationError
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : AppCompatActivity() {

    lateinit var binding : ActivityLoginBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.loginBtn.setOnClickListener {

            val email = binding.emailEditText.text.toString()
            val password = binding.passwordEditText.text.toString()


            when (InputValidator.validateLogin(email, password)) {
                ValidationError.INVALID_EMAIL -> {
                    binding.emailEditText.error = "Invalid email"
                    return@setOnClickListener
                }
                ValidationError.PASSWORD_TOO_SHORT -> {
                    binding.passwordEditText.error = "Length should be at least ${InputValidator.MIN_PASSWORD_LENGTH} char"
                    return@setOnClickListener
                }
                else -> Unit
            }


            loginWithFireBase(email,password)

        }

        binding.gotoSignupBtn.setOnClickListener {
            startActivity(Intent(this, SignupActivity::class.java))
        }

    }

    fun loginWithFireBase(email : String,password : String){

        setInProgress(true)
        FirebaseAuth.getInstance().signInWithEmailAndPassword(email,password)
            .addOnSuccessListener {
                setInProgress(false)
                startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                finish()

            }.addOnFailureListener { exception ->
                setInProgress(false)
                // Prikaz detaljne poruke greške
                val errorMessage = exception.message ?: "Unknown error"
                Toast.makeText(applicationContext, "Login account failed: $errorMessage", Toast.LENGTH_LONG).show()
            }

    }
//AKO JE KORISNIK VEC ULOGOVAN DA GA UPAMTI
    override fun onResume() {
        super.onResume()
        FirebaseAuth.getInstance().currentUser?.apply {
            startActivity(Intent(this@LoginActivity, MainActivity::class.java))
            finish()
        }
    }

    fun setInProgress(inProgress : Boolean){
        if(inProgress){
            binding.loginBtn.visibility = View.GONE
            binding.progressBar.visibility = View.VISIBLE
        }else{
            binding.loginBtn.visibility = View.VISIBLE
            binding.progressBar.visibility = View.GONE
        }
    }
}