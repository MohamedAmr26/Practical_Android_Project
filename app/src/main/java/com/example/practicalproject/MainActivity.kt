package com.example.practicalproject

import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val prefs = getSharedPreferences("auth", Context.MODE_PRIVATE)

        val authLayout = findViewById<View>(R.id.authLayout)
        val homeLayout = findViewById<View>(R.id.homeLayout)
        val titleText = findViewById<TextView>(R.id.titleText)
        val email = findViewById<EditText>(R.id.email)
        val password = findViewById<EditText>(R.id.password)
        val repeat = findViewById<EditText>(R.id.repeat)
        val submit = findViewById<Button>(R.id.submit)
        val question = findViewById<TextView>(R.id.question)
        val switchLink = findViewById<TextView>(R.id.switchLink)
        val welcome = findViewById<TextView>(R.id.welcome)
        val signOut = findViewById<Button>(R.id.signOut)

        var signUp = false

        fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

        fun showHome() {
            authLayout.visibility = View.GONE
            homeLayout.visibility = View.VISIBLE
            welcome.text = "Welcome, " + prefs.getString("email", "")
        }

        fun showForm(isSignUp: Boolean) {
            signUp = isSignUp
            homeLayout.visibility = View.GONE
            authLayout.visibility = View.VISIBLE
            email.text.clear()
            password.text.clear()
            repeat.text.clear()
            titleText.text = if (signUp) "Signup" else "Signin"
            submit.text = titleText.text
            repeat.visibility = if (signUp) View.VISIBLE else View.GONE
            question.text = if (signUp) "Already have an account? " else "Have no account? "
            switchLink.text = if (signUp) "Signin" else "SignUp"
        }

        switchLink.setOnClickListener { showForm(!signUp) }

        submit.setOnClickListener {
            val e = email.text.toString().trim()
            val p = password.text.toString()
            if (signUp) {
                if (e.isEmpty() || p.length < 4) {
                    toast("Enter an email and a password (min 4 characters)")
                } else if (p != repeat.text.toString()) {
                    toast("Passwords do not match")
                } else {
                    prefs.edit().putString("email", e).putString("password", p)
                        .putBoolean("signed_in", true).apply()
                    showHome()
                }
            } else {
                if (e == prefs.getString("email", null) && p == prefs.getString("password", null)) {
                    prefs.edit().putBoolean("signed_in", true).apply()
                    showHome()
                } else {
                    toast("Wrong email/password, or no account yet")
                }
            }
        }

        signOut.setOnClickListener {
            prefs.edit().putBoolean("signed_in", false).apply()
            showForm(false)
        }

        // Stay signed in: if the user signed in before, go straight to the home screen
        if (prefs.getBoolean("signed_in", false)) showHome() else showForm(false)
    }
}