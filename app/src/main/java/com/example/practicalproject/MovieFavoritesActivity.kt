package com.example.practicalproject

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MovieFavoritesActivity : AppCompatActivity() {
    private lateinit var favorites: MovieFavorites
    private lateinit var movieAdapter: MovieCardAdapter
    private lateinit var emptyMessage: View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_movie_favorites)
        val cinemaBackground = ContextCompat.getColor(this, R.color.cinema_bg)
        window.statusBarColor = cinemaBackground
        window.navigationBarColor = cinemaBackground
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }

        favorites = MovieFavorites(this)
        emptyMessage = findViewById(R.id.movieFavoritesEmpty)
        movieAdapter = MovieCardAdapter(
            favorites = favorites,
            openMovie = { movie -> startActivity(MovieDetailActivity.intent(this, movie.id)) },
            onFavoriteChanged = ::showFavorites,
        )
        findViewById<RecyclerView>(R.id.favoriteMovieGrid).apply {
            layoutManager = GridLayoutManager(context, resources.getInteger(R.integer.movie_grid_span_count))
            adapter = movieAdapter
        }
        findViewById<View>(R.id.backToMovies).setOnClickListener { finish() }
    }

    override fun onResume() {
        super.onResume()
        showFavorites()
    }

    private fun showFavorites() {
        val movies = favorites.movies()
        movieAdapter.submitMovies(movies)
        emptyMessage.isVisible = movies.isEmpty()
    }
}
