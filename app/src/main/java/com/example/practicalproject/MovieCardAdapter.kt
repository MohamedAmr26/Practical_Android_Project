package com.example.practicalproject

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

internal class MovieCardAdapter(
    private val favorites: MovieFavorites,
    private val openMovie: (Movie) -> Unit,
    private val onFavoriteChanged: () -> Unit = {},
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private var movies: List<Movie> = emptyList()
    private var featuredId: Int? = null

    init {
        setHasStableIds(true)
    }

    override fun getItemCount() = movies.size

    fun submitMovies(movies: List<Movie>, featuredId: Int? = null) {
        this.movies = movies
        this.featuredId = featuredId
        notifyDataSetChanged()
    }

    fun isFeatured(position: Int) = featuredId != null && movies.getOrNull(position)?.id == featuredId

    override fun getItemId(position: Int) = movies[position].id.toLong()

    override fun getItemViewType(position: Int) =
        if (isFeatured(position)) R.layout.item_movie_library_header else R.layout.item_movie_card

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(viewType, parent, false)
        return if (viewType == R.layout.item_movie_library_header) FeatureHolder(view)
        else PosterHolder(view)
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val movie = movies[position]
        if (holder is FeatureHolder) {
            holder.bind(movie, movies.size - 1, openMovie)
        } else {
            (holder as PosterHolder).bind(movie, openMovie)
        }
        holder.itemView.findViewById<ImageButton>(R.id.movieFavoriteToggle).apply {
            showMovieFavorite(movie, favorites.contains(movie.id))
            setOnClickListener {
                showMovieFavorite(movie, favorites.toggle(movie.id))
                onFavoriteChanged()
            }
        }
    }

    private class FeatureHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val card = view.findViewById<View>(R.id.movieFeaturedCard)
        private val backdrop = view.findViewById<ImageView>(R.id.movieFeaturedBackdrop)
        private val title = view.findViewById<TextView>(R.id.movieFeaturedTitle)
        private val year = view.findViewById<TextView>(R.id.movieFeaturedYear)
        private val count = view.findViewById<TextView>(R.id.movieLibraryCount)

        fun bind(movie: Movie, libraryCount: Int, openMovie: (Movie) -> Unit) {
            backdrop.setImageResource(movie.backdrop)
            title.text = movie.title
            year.text = movie.year.toString()
            count.text = count.resources.getQuantityString(R.plurals.movie_library_count, libraryCount, libraryCount)
            card.contentDescription = card.context.getString(
                R.string.movie_feature_description, movie.title, year.text,
            )
            card.setOnClickListener { openMovie(movie) }
        }
    }

    private class PosterHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val poster = view.findViewById<ImageView>(R.id.cardPoster)
        private val title = view.findViewById<TextView>(R.id.cardTitle)
        private val year = view.findViewById<TextView>(R.id.movie_card_year)

        fun bind(movie: Movie, openMovie: (Movie) -> Unit) {
            poster.setImageResource(movie.poster)
            title.text = movie.title
            year.text = movie.year.toString()
            itemView.contentDescription = itemView.context.getString(
                R.string.movie_card_description, movie.title, year.text,
            )
            itemView.setOnClickListener { openMovie(movie) }
        }
    }
}
