package com.example.practicalproject

import android.content.Context
import android.widget.ImageButton

internal class MovieFavorites(context: Context) {
    private val preferences = context.getSharedPreferences("movie_favorites", Context.MODE_PRIVATE)
    private val movieIds: Set<String>
        get() = preferences.getStringSet("movie_ids", emptySet()).orEmpty()

    fun contains(movieId: Int) = movieId.toString() in movieIds

    fun movies(): List<Movie> {
        val savedIds = movieIds
        return MovieCatalog.movies.filter { it.id.toString() in savedIds }
    }

    fun toggle(movieId: Int): Boolean {
        val updated = movieIds.toMutableSet()
        val id = movieId.toString()
        val added = updated.add(id)
        if (!added) updated.remove(id)
        preferences.edit().putStringSet("movie_ids", updated).apply()
        return added
    }
}

internal fun ImageButton.showMovieFavorite(movie: Movie, favorite: Boolean) {
    setImageResource(if (favorite) R.drawable.movie_favorite_filled else R.drawable.movie_favorite_outline)
    isSelected = favorite
    contentDescription = context.getString(
        if (favorite) R.string.movie_favorite_remove else R.string.movie_favorite_add,
        movie.title,
    )
}
