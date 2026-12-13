package com.example.practicalproject

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowCompat
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {
    private lateinit var movieAdapter: MovieCardAdapter

    var selectedCategory: String? = null
        private set

    private fun onHomeCategorySelected(categoryName: String) {
        selectedCategory = categoryName
        // Home team: invoke your movie filtering function here.
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        val cinemaBackground = ContextCompat.getColor(this, R.color.cinema_bg)
        window.statusBarColor = cinemaBackground
        window.navigationBarColor = cinemaBackground
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }
        val prefs = getSharedPreferences("auth", Context.MODE_PRIVATE)
        val authLayout = findViewById<View>(R.id.authLayout)
        val homeLayout = findViewById<View>(R.id.homeLayout)
        val categoriesLayout = findViewById<View>(R.id.categoriesLayout)
        val categoriesBack = findViewById<View>(R.id.categoriesBack)
        val categoryGrid = findViewById<RecyclerView>(R.id.categoryGrid)
        val titleText = findViewById<TextView>(R.id.titleText)
        val email = findViewById<EditText>(R.id.email)
        val password = findViewById<EditText>(R.id.password)
        val repeat = findViewById<EditText>(R.id.repeat)
        val repeatField = findViewById<View>(R.id.repeatField)
        val submit = findViewById<Button>(R.id.submit)
        val question = findViewById<TextView>(R.id.question)
        val switchLink = findViewById<TextView>(R.id.switchLink)
        val signOut = findViewById<Button>(R.id.signOut)
        val movieSearch = findViewById<EditText>(R.id.movieSearch)
        val movieSearchEmpty = findViewById<View>(R.id.movieSearchEmpty)
        val movieGrid = findViewById<RecyclerView>(R.id.movieGrid)
        movieAdapter = MovieCardAdapter(MovieFavorites(this), openMovie = { movie ->
            WindowCompat.getInsetsController(window, movieSearch).hide(WindowInsetsCompat.Type.ime())
            startActivity(MovieDetailActivity.intent(this, movie.id))
        })
        movieAdapter.submitMovies(MovieCatalog.movies, MovieCatalog.featuredMovie.id)
        val columns = resources.getInteger(R.integer.movie_grid_span_count)
        movieGrid.layoutManager = GridLayoutManager(this, columns).apply {
            spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
                override fun getSpanSize(position: Int) = if (movieAdapter.isFeatured(position)) columns else 1
            }
        }
        movieGrid.adapter = movieAdapter
        movieSearch.doAfterTextChanged { query ->
            val title = query.toString().trim()
            if (title.isEmpty()) {
                movieAdapter.submitMovies(MovieCatalog.movies, MovieCatalog.featuredMovie.id)
            } else {
                movieAdapter.submitMovies(MovieCatalog.movies.filter { it.title.contains(title, ignoreCase = true) })
            }
            movieSearchEmpty.isVisible = movieAdapter.itemCount == 0
            movieGrid.scrollToPosition(0)
        }
        movieSearch.setOnEditorActionListener { _, action, _ ->
            if (action == EditorInfo.IME_ACTION_SEARCH) {
                WindowCompat.getInsetsController(window, movieSearch).hide(WindowInsetsCompat.Type.ime())
                true
            } else {
                false
            }
        }
        var signUp = false

        fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

        findViewById<View>(R.id.movieFavorites).setOnClickListener {
            WindowCompat.getInsetsController(window, movieSearch).hide(WindowInsetsCompat.Type.ime())
            startActivity(Intent(this, MovieFavoritesActivity::class.java))
        }

        fun showHome() {
            categoriesLayout.visibility = View.GONE
            authLayout.visibility = View.GONE
            homeLayout.visibility = View.VISIBLE
        }
        fun showForm(isSignUp: Boolean) {
            signUp = isSignUp
            categoriesLayout.visibility = View.GONE
            selectedCategory = null
            homeLayout.visibility = View.GONE
            authLayout.visibility = View.VISIBLE
            email.text.clear()
            password.text.clear()
            repeat.text.clear()
            titleText.setText(if (signUp) R.string.movie_auth_sign_up else R.string.movie_auth_sign_in)
            submit.setText(if (signUp) R.string.movie_auth_create_account else R.string.movie_auth_sign_in)
            repeatField.visibility = if (signUp) View.VISIBLE else View.GONE
            question.setText(if (signUp) R.string.movie_auth_existing_account else R.string.movie_auth_new_here)
            switchLink.setText(if (signUp) R.string.movie_auth_sign_in else R.string.movie_auth_sign_up)
        }

        categoryGrid.layoutManager = GridLayoutManager(this, columns)
        categoryGrid.adapter = CategoryAdapter(CategoryCatalog.categories) { category ->
            onHomeCategorySelected(category.name)
            showHome()
        }
        findViewById<View>(R.id.movieCategories).setOnClickListener {
            if (prefs.getBoolean("signed_in", false)) {
                WindowCompat.getInsetsController(window, movieSearch).hide(WindowInsetsCompat.Type.ime())
                authLayout.visibility = View.GONE
                homeLayout.visibility = View.GONE
                categoriesLayout.visibility = View.VISIBLE
            }
        }
        categoriesBack.setOnClickListener { showHome() }
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (categoriesLayout.visibility == View.VISIBLE) {
                    showHome()
                } else {
                    isEnabled = false
                    try {
                        onBackPressedDispatcher.onBackPressed()
                    } finally {
                        isEnabled = true
                    }
                }
            }
        })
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
            WindowCompat.getInsetsController(window, movieSearch).hide(WindowInsetsCompat.Type.ime())
            movieSearch.text.clear()
            prefs.edit().putBoolean("signed_in", false).apply()
            showForm(false)
        }

        // Stay signed in: if the user signed in before, go straight to the home screen
        if (prefs.getBoolean("signed_in", false)) showHome() else showForm(false)
    }
    override fun onResume() {
        super.onResume()
        movieAdapter.notifyDataSetChanged()
    }
}
