package com.example.practicalproject

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.isVisible

class MovieDetailActivity : AppCompatActivity() {
    private var trailer: WebView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val movie = MovieCatalog.find(intent.getIntExtra(EXTRA_MOVIE_ID, -1))
        if (movie == null) {
            finish()
            return
        }

        setContentView(R.layout.activity_movie_detail)
        val cinemaBackground = ContextCompat.getColor(this, R.color.cinema_bg)
        window.statusBarColor = cinemaBackground
        window.navigationBarColor = cinemaBackground
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }
        findViewById<View>(R.id.backToMovies).setOnClickListener { finish() }
        val favorites = MovieFavorites(this)
        findViewById<ImageButton>(R.id.movieFavoriteToggle).apply {
            showMovieFavorite(movie, favorites.contains(movie.id))
            setOnClickListener { showMovieFavorite(movie, favorites.toggle(movie.id)) }
        }
        findViewById<TextView>(R.id.movieTitle).text = movie.title
        findViewById<TextView>(R.id.movieYear).text = movie.year.toString()
        findViewById<TextView>(R.id.movieOverview).text = movie.overview
        findViewById<ImageView>(R.id.movieBackdrop).setImageResource(movie.backdrop)
        findViewById<ImageView>(R.id.moviePoster).apply {
            setImageResource(movie.poster)
            contentDescription = getString(R.string.movie_poster_description, movie.title)
        }
        movie.trailerId?.let { videoId -> configureTrailer(movie, videoId) }
    }

    private fun configureTrailer(movie: Movie, videoId: String) {
        findViewById<View>(R.id.trailerSection).isVisible = true
        findViewById<ImageView>(R.id.movieTrailerThumbnail).setImageResource(movie.trailerThumbnail)
        findViewById<View>(R.id.playTrailer).apply {
            contentDescription = getString(R.string.movie_detail_play_for, movie.title)
            setOnClickListener { showTrailer(movie.title, videoId) }
        }
        findViewById<View>(R.id.openTrailer).setOnClickListener {
            try {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=$videoId")))
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(this, R.string.movie_trailer_unavailable, Toast.LENGTH_SHORT).show()
            }
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun showTrailer(title: String, videoId: String) {
        val player = try {
            WebView(this)
        } catch (_: RuntimeException) {
            Toast.makeText(this, R.string.movie_trailer_unavailable, Toast.LENGTH_SHORT).show()
            return
        }

        val container = findViewById<FrameLayout>(R.id.trailerPlayer)
        trailer = player
        player.contentDescription = getString(R.string.movie_trailer_description, title)
        player.settings.javaScriptEnabled = true
        player.settings.domStorageEnabled = true
        player.settings.allowFileAccess = false
        player.settings.allowContentAccess = false
        player.settings.mediaPlaybackRequiresUserGesture = false
        player.webViewClient = WebViewClient()
        container.addView(player, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT,
        ))
        container.isVisible = true
        findViewById<View>(R.id.playTrailer).isVisible = false
        player.loadUrl(
            "https://www.youtube.com/embed/$videoId?playsinline=1&autoplay=1",
            mapOf("Referer" to "https://$packageName"),
        )
    }

    override fun onStop() {
        trailer?.let { player ->
            findViewById<FrameLayout>(R.id.trailerPlayer).apply {
                removeView(player)
                isVisible = false
            }
            player.destroy()
            trailer = null
            findViewById<View>(R.id.playTrailer).isVisible = true
        }
        super.onStop()
    }

    companion object {
        private const val EXTRA_MOVIE_ID = "com.example.practicalproject.MOVIE_ID"

        internal fun intent(context: Context, movieId: Int): Intent =
            Intent(context, MovieDetailActivity::class.java).putExtra(EXTRA_MOVIE_ID, movieId)
    }
}
