package ir.radioonline.app.ui

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import ir.radioonline.app.R
import ir.radioonline.app.data.Station
import ir.radioonline.app.databinding.ItemStationBinding

class StationAdapter(
    private val onPlay: (Station) -> Unit,
    private val onFavorite: (Station) -> Unit,
    private val onDelete: (Station) -> Unit
) : ListAdapter<Station, StationAdapter.StationViewHolder>(DIFF) {

    private var playingId: String? = null
    private var isPlaying: Boolean = false
    private var favorites: Set<String> = emptySet()

    fun submit(
        items: List<Station>,
        playingId: String?,
        isPlaying: Boolean,
        favorites: Set<String>
    ) {
        this.playingId = playingId
        this.isPlaying = isPlaying
        this.favorites = favorites
        submitList(items.toList())
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StationViewHolder {
        val binding = ItemStationBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return StationViewHolder(binding)
    }

    override fun onBindViewHolder(holder: StationViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class StationViewHolder(
        private val binding: ItemStationBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(station: Station) {
            val context = binding.root.context
            val isCurrent = station.id == playingId
            val isFavorite = station.id in favorites

            binding.tvName.text = station.name
            binding.tvSubtitle.text = buildString {
                append(station.category.title)
                if (station.description.isNotBlank()) {
                    append(" • ")
                    append(station.description)
                }
            }

            binding.tvName.setTextColor(
                ContextCompat.getColor(
                    context,
                    if (isCurrent) R.color.accent else R.color.text_primary
                )
            )
            binding.card.setStrokeColor(
                ContextCompat.getColor(
                    context,
                    if (isCurrent) R.color.accent else R.color.stroke
                )
            )
            binding.card.strokeWidth = if (isCurrent) {
                context.resources.getDimensionPixelSize(R.dimen.stroke_active)
            } else {
                context.resources.getDimensionPixelSize(R.dimen.stroke_normal)
            }

            val leadingColor = ContextCompat.getColor(
                context,
                if (isCurrent) R.color.accent else R.color.text_secondary
            )
            if (station.logoUrl.isNotBlank()) {
                val density = context.resources.displayMetrics.density
                val logoPad = (2 * density).toInt()
                binding.ivLeading.setPadding(logoPad, logoPad, logoPad, logoPad)
                binding.ivLeading.imageTintList = null
                binding.ivLeading.clipToOutline = true
                binding.ivLeading.load(station.logoUrl) {
                    placeholder(R.drawable.ic_radio)
                    error(R.drawable.ic_radio)
                    fallback(R.drawable.ic_radio)
                    crossfade(true)
                }
            } else {
                val iconPad = (9 * context.resources.displayMetrics.density).toInt()
                binding.ivLeading.setPadding(iconPad, iconPad, iconPad, iconPad)
                binding.ivLeading.clipToOutline = false
                binding.ivLeading.setImageResource(R.drawable.ic_radio)
                binding.ivLeading.imageTintList = ColorStateList.valueOf(leadingColor)
            }

            binding.ivLeading.alpha = when {
                isCurrent && isPlaying -> 1f
                isCurrent -> 0.75f
                else -> 1f
            }

            binding.btnFavorite.setImageResource(
                if (isFavorite) R.drawable.ic_star_filled else R.drawable.ic_star_outline
            )
            binding.btnFavorite.imageTintList = ColorStateList.valueOf(
                ContextCompat.getColor(
                    context,
                    if (isFavorite) R.color.star else R.color.text_secondary
                )
            )
            binding.btnFavorite.contentDescription = context.getString(
                if (isFavorite) R.string.cd_remove_favorite else R.string.cd_add_favorite
            )

            binding.btnDelete.isVisible = station.isCustom

            binding.root.setOnClickListener { onPlay(station) }
            binding.btnFavorite.setOnClickListener { onFavorite(station) }
            binding.btnDelete.setOnClickListener { onDelete(station) }
        }
    }

    private companion object {
        val DIFF = object : DiffUtil.ItemCallback<Station>() {
            override fun areItemsTheSame(oldItem: Station, newItem: Station): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: Station, newItem: Station): Boolean =
                oldItem == newItem
        }
    }
}
