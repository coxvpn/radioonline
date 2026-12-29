package ir.radioonline.app

import android.Manifest
import android.content.ComponentName
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.SeekBar
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.common.util.concurrent.ListenableFuture
import ir.radioonline.app.data.Station
import ir.radioonline.app.data.StationCategory
import ir.radioonline.app.data.StationStore
import ir.radioonline.app.data.Stations
import ir.radioonline.app.databinding.ActivityMainBinding
import ir.radioonline.app.databinding.DialogAddStationBinding
import ir.radioonline.app.player.RadioService
import ir.radioonline.app.ui.StationAdapter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var store: StationStore
    private lateinit var adapter: StationAdapter

    private var controller: MediaController? = null
    private var controllerFuture: ListenableFuture<MediaController>? = null

    private var allStations: List<Station> = Stations.builtIn
    private var customStations: List<Station> = emptyList()
    private var favorites: Set<String> = emptySet()
    private var lastStationId: String? = null

    private var selectedCategory: String = KEY_ALL
    private var query: String = ""

    /** Station shown in the player bar and highlighted in the list. */
    private var currentStation: Station? = null
    private var hasError: Boolean = false
    private var lastError: String? = null

    private var lastVolume: Float = DEFAULT_VOLUME
    private var isMuted: Boolean = false

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    private val playerListener = object : Player.Listener {
        override fun onPlaybackStateChanged(playbackState: Int) {
            if (playbackState == Player.STATE_READY) hasError = false
            updatePlayerUi()
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            updatePlayerUi()
            refreshList()
        }

        override fun onPlayerError(error: PlaybackException) {
            hasError = true
            lastError = errorMessage(error)
            updatePlayerUi()
            refreshList()
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            val station = stationForId(mediaItem?.mediaId)
            if (station != null && station.id != currentStation?.id) {
                currentStation = station
                lifecycleScope.launch { store.setLastStation(station.id) }
            }
            updatePlayerUi()
            refreshList()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        store = StationStore(this)
        setupWindow()
        setupList()
        setupSearch()
        setupChips()
        setupPlayerBar()
        buildChips()
        observeStore()
        updatePlayerUi()
        refreshList()
    }

    override fun onStart() {
        super.onStart()
        connectController()
    }

    override fun onStop() {
        super.onStop()
        persistVolume()
        controller?.removeListener(playerListener)
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controllerFuture = null
        controller = null
    }

    // ---------------------------------------------------------------- setup

    private fun setupWindow() {
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            view.updatePadding(
                left = bars.left,
                top = bars.top,
                right = bars.right,
                bottom = bars.bottom
            )
            insets
        }
    }

    private fun setupList() {
        adapter = StationAdapter(
            onPlay = { station -> playStation(station) },
            onFavorite = { station ->
                lifecycleScope.launch { store.toggleFavorite(station.id) }
            },
            onDelete = { station -> confirmDeleteCustomStation(station) }
        )
        binding.rvStations.layoutManager = LinearLayoutManager(this)
        binding.rvStations.adapter = adapter
        binding.rvStations.setHasFixedSize(false)
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                query = s?.toString().orEmpty()
                refreshList()
            }
        })
        binding.etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                hideKeyboard()
                true
            } else {
                false
            }
        }
    }

    private fun setupChips() {
        binding.chipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            val id = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            val chip = group.findViewById<Chip>(id) ?: return@setOnCheckedStateChangeListener
            selectedCategory = chip.tag as? String ?: KEY_ALL
            refreshList()
        }
    }

    private fun buildChips() {
        val accent = ContextCompat.getColor(this, R.color.accent)
        val onAccent = ContextCompat.getColor(this, R.color.on_accent)
        val surfaceVariant = ContextCompat.getColor(this, R.color.surface_variant)
        val textPrimary = ContextCompat.getColor(this, R.color.text_primary)

        val chipBackground = ColorStateList(
            arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
            intArrayOf(accent, surfaceVariant)
        )
        val chipText = ColorStateList(
            arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
            intArrayOf(onAccent, textPrimary)
        )

        val chips = listOf(
            KEY_ALL to "همه",
            KEY_FAVORITES to "برگزیده‌ها"
        ) + StationCategory.builtIn.map { it.key to it.title } +
            listOf(StationCategory.CUSTOM.key to StationCategory.CUSTOM.title)

        binding.chipGroup.removeAllViews()
        chips.forEach { (key, title) ->
            val chip = Chip(this).apply {
                text = title
                tag = key
                isCheckable = true
                isCheckedIconVisible = false
                isChipIconVisible = false
                chipBackgroundColor = chipBackground
                setTextColor(chipText)
                chipStrokeWidth = 0f
                rippleColor = ColorStateList.valueOf(accent)
                textSize = 13f
                isChecked = key == selectedCategory
            }
            binding.chipGroup.addView(chip)
        }
    }

    private fun setupPlayerBar() {
        binding.btnPlay.setOnClickListener { togglePlayback() }

        binding.btnRetry.setOnClickListener {
            val c = controller ?: return@setOnClickListener
            if (c.currentMediaItem == null) {
                currentStation?.let { playStation(it) }
            } else {
                hasError = false
                lastError = null
                c.prepare()
                c.play()
                updatePlayerUi()
            }
        }

        binding.btnMute.setOnClickListener {
            if (isMuted || lastVolume <= 0f) {
                isMuted = false
                if (lastVolume <= 0f) lastVolume = DEFAULT_VOLUME
                controller?.setVolume(lastVolume)
            } else {
                isMuted = true
                controller?.setVolume(0f)
            }
            applyVolumeUi()
            persistVolume()
        }

        binding.btnAdd.setOnClickListener { showAddStationDialog() }

        binding.seekVolume.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (!fromUser) return
                if (progress > 0) {
                    lastVolume = progress / 100f
                    isMuted = false
                    controller?.setVolume(lastVolume)
                } else {
                    isMuted = true
                    controller?.setVolume(0f)
                }
                updateMuteIcon()
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                persistVolume()
            }
        })
    }

    // ---------------------------------------------------------------- data

    private fun observeStore() {
        lifecycleScope.launch {
            lastVolume = (store.volume.first() ?: DEFAULT_VOLUME).coerceIn(0f, 1f)
            if (lastVolume <= 0f) lastVolume = DEFAULT_VOLUME
            applyVolumeUi()
            controller?.setVolume(lastVolume)
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    store.customStations.collect { list ->
                        customStations = list
                        rebuildAllStations()
                    }
                }
                launch {
                    store.favorites.collect { favs ->
                        favorites = favs
                        refreshList()
                    }
                }
                launch {
                    store.lastStationId.collect { id ->
                        lastStationId = id
                        if (controller?.currentMediaItem == null) updatePlayerUi()
                    }
                }
            }
        }
    }

    private fun rebuildAllStations() {
        allStations = Stations.builtIn + customStations
        val current = currentStation
        if (current != null && current.isCustom && allStations.none { it.id == current.id }) {
            currentStation = null
            controller?.let {
                it.stop()
                it.clearMediaItems()
            }
        }
        refreshList()
        updatePlayerUi()
    }

    private fun refreshList() {
        val normalizedQuery = normalize(query)
        val filtered = allStations.filter { station ->
            val inCategory = when (selectedCategory) {
                KEY_ALL -> true
                KEY_FAVORITES -> station.id in favorites
                else -> station.category.key == selectedCategory
            }
            val matchesQuery = normalizedQuery.isEmpty() ||
                normalize(station.name).contains(normalizedQuery) ||
                normalize(station.description).contains(normalizedQuery) ||
                normalize(station.category.title).contains(normalizedQuery)
            inCategory && matchesQuery
        }

        val playingNow = controller?.isPlaying == true && !hasError
        adapter.submit(filtered, currentStation?.id, playingNow, favorites)

        binding.tvCount.text = "${toPersianDigits(filtered.size)} ایستگاه"

        binding.tvEmpty.isVisible = filtered.isEmpty()
        binding.tvEmpty.text = when {
            selectedCategory == KEY_FAVORITES && favorites.isEmpty() ->
                getString(R.string.empty_favorites)

            selectedCategory == StationCategory.CUSTOM.key && customStations.isEmpty() ->
                getString(R.string.empty_custom)

            normalizedQuery.isNotEmpty() ->
                getString(R.string.empty_search)

            else -> getString(R.string.empty_default)
        }
    }

    private fun stationForId(id: String?): Station? =
        if (id == null) null else allStations.firstOrNull { it.id == id }

    // ---------------------------------------------------------------- playback

    private fun connectController() {
        val token = SessionToken(this, ComponentName(this, RadioService::class.java))
        val future = MediaController.Builder(this, token).buildAsync()
        controllerFuture = future
        future.addListener({
            val c = try {
                future.get()
            } catch (e: Exception) {
                null
            }
            if (c == null || isFinishing || isDestroyed) return@addListener
            controller = c
            c.addListener(playerListener)
            c.setVolume(if (isMuted) 0f else lastVolume)
            currentStation = stationForId(c.currentMediaItem?.mediaId) ?: currentStation
            updatePlayerUi()
            refreshList()
        }, ContextCompat.getMainExecutor(this))
    }

    private fun playStation(station: Station) {
        val c = controller
        if (c == null) {
            Toast.makeText(this, R.string.player_not_ready, Toast.LENGTH_SHORT).show()
            return
        }
        requestNotificationPermission()

        currentStation = station
        hasError = false
        lastError = null

        val metadata = MediaMetadata.Builder()
            .setTitle(station.name)
            .setArtist("رادیو آنلاین")
            .setAlbumTitle(station.category.title)
            .apply {
                if (station.logoUrl.isNotBlank()) setArtworkUri(Uri.parse(station.logoUrl))
            }
            .build()

        val item = MediaItem.Builder()
            .setMediaId(station.id)
            .setUri(station.url)
            .setMediaMetadata(metadata)
            .build()

        c.setMediaItem(item)
        c.prepare()
        c.play()

        lifecycleScope.launch { store.setLastStation(station.id) }
        updatePlayerUi()
        refreshList()
    }

    private fun togglePlayback() {
        val c = controller
        if (c == null) {
            Toast.makeText(this, R.string.player_not_ready, Toast.LENGTH_SHORT).show()
            return
        }
        val station = currentStation ?: stationForId(lastStationId) ?: allStations.firstOrNull()
        if (station == null) return

        val loadedId = c.currentMediaItem?.mediaId
        if (loadedId != station.id) {
            playStation(station)
            return
        }

        if (hasError || c.playbackState == Player.STATE_IDLE || c.playbackState == Player.STATE_ENDED) {
            hasError = false
            lastError = null
            if (c.playbackState == Player.STATE_IDLE || c.playbackState == Player.STATE_ENDED) {
                c.prepare()
            }
            c.play()
        } else if (c.isPlaying) {
            c.pause()
        } else {
            c.play()
        }
        updatePlayerUi()
    }

    private fun updatePlayerUi() {
        val c = controller
        val playing = c?.isPlaying == true
        val buffering = !hasError && c?.playbackState == Player.STATE_BUFFERING
        val station = currentStation ?: stationForId(lastStationId)

        binding.btnPlay.setImageResource(if (playing) R.drawable.ic_pause else R.drawable.ic_play)
        binding.btnPlay.contentDescription = getString(if (playing) R.string.cd_pause else R.string.cd_play)
        binding.progressBar.isVisible = buffering
        binding.btnRetry.isVisible = hasError

        val dotColorRes = when {
            hasError -> R.color.error
            playing -> R.color.accent
            buffering -> R.color.star
            else -> R.color.text_hint
        }
        binding.statusDot.backgroundTintList =
            ColorStateList.valueOf(ContextCompat.getColor(this, dotColorRes))

        if (station == null) {
            binding.tvNowName.text = getString(R.string.no_station_title)
            binding.tvNowStatus.text = getString(R.string.no_station_status)
        } else {
            binding.tvNowName.text = station.name
            binding.tvNowStatus.text = when {
                hasError -> lastError ?: getString(R.string.error_playback)
                buffering -> getString(R.string.status_buffering)
                playing -> getString(R.string.status_playing)
                c?.playbackState == Player.STATE_READY -> getString(R.string.status_paused)
                else -> getString(R.string.status_ready_to_play)
            }
        }
        binding.tvNowStatus.setTextColor(
            ContextCompat.getColor(this, if (hasError) R.color.error else R.color.text_secondary)
        )
        updateMuteIcon()
    }

    // ---------------------------------------------------------------- volume

    private fun applyVolumeUi() {
        val progress = (lastVolume * 100).roundToInt().coerceIn(0, 100)
        binding.seekVolume.progress = if (isMuted) 0 else progress
        updateMuteIcon()
    }

    private fun updateMuteIcon() {
        val muted = isMuted || lastVolume <= 0f
        binding.btnMute.setImageResource(
            if (muted) R.drawable.ic_volume_off else R.drawable.ic_volume_up
        )
        binding.btnMute.contentDescription =
            getString(if (muted) R.string.cd_unmute else R.string.cd_mute)
    }

    private fun persistVolume() {
        val value = lastVolume
        lifecycleScope.launch { store.setVolume(value) }
    }

    // ---------------------------------------------------------------- custom stations

    private fun showAddStationDialog() {
        val dialogBinding = DialogAddStationBinding.inflate(layoutInflater)
        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle(R.string.add_station_title)
            .setView(dialogBinding.root)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.add, null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)?.setOnClickListener {
                val name = dialogBinding.etName.text?.toString()?.trim().orEmpty()
                val url = dialogBinding.etUrl.text?.toString()?.trim().orEmpty()

                var valid = true
                if (name.isEmpty()) {
                    dialogBinding.nameLayout.error = getString(R.string.error_name_required)
                    valid = false
                } else {
                    dialogBinding.nameLayout.error = null
                }

                val urlError = validateStreamUrl(url)
                if (urlError != null) {
                    dialogBinding.urlLayout.error = urlError
                    valid = false
                } else {
                    dialogBinding.urlLayout.error = null
                }

                if (!valid) return@setOnClickListener

                lifecycleScope.launch {
                    val station = store.addCustomStation(name, url)
                    dialog.dismiss()
                    hideKeyboard()
                    selectCategory(StationCategory.CUSTOM.key)
                    Toast.makeText(
                        this@MainActivity,
                        getString(R.string.station_added, name),
                        Toast.LENGTH_SHORT
                    ).show()
                    playStation(station)
                }
            }
        }
        dialog.show()
    }

    private fun validateStreamUrl(url: String): String? {
        if (url.isEmpty()) return getString(R.string.error_url_required)
        if (!url.startsWith("https://", ignoreCase = true) &&
            !url.startsWith("http://", ignoreCase = true)
        ) {
            return getString(R.string.error_url_scheme)
        }
        val uri = try {
            Uri.parse(url)
        } catch (e: Exception) {
            null
        }
        if (uri == null || uri.host.isNullOrBlank()) {
            return getString(R.string.error_url_invalid)
        }
        return null
    }

    private fun confirmDeleteCustomStation(station: Station) {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.delete_station_title)
            .setMessage(getString(R.string.delete_station_message, station.name))
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.delete) { _, _ ->
                lifecycleScope.launch {
                    if (currentStation?.id == station.id) {
                        controller?.let {
                            it.stop()
                            it.clearMediaItems()
                        }
                        currentStation = null
                        hasError = false
                        lastError = null
                    }
                    store.removeCustomStation(station.id)
                    updatePlayerUi()
                    refreshList()
                }
            }
            .show()
    }

    private fun selectCategory(key: String) {
        selectedCategory = key
        for (i in 0 until binding.chipGroup.childCount) {
            val chip = binding.chipGroup.getChildAt(i) as? Chip ?: continue
            if (chip.tag == key) {
                chip.isChecked = true
                break
            }
        }
        refreshList()
    }

    // ---------------------------------------------------------------- helpers

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun errorMessage(error: PlaybackException): String = when (error.errorCode) {
        PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED,
        PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT,
        PlaybackException.ERROR_CODE_IO_UNSPECIFIED,
        PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS,
        PlaybackException.ERROR_CODE_IO_INVALID_HTTP_CONTENT_TYPE,
        PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND,
        PlaybackException.ERROR_CODE_IO_NO_PERMISSION,
        PlaybackException.ERROR_CODE_IO_CLEARTEXT_NOT_PERMITTED,
        PlaybackException.ERROR_CODE_IO_READ_POSITION_OUT_OF_RANGE ->
            getString(R.string.error_network)

        PlaybackException.ERROR_CODE_PARSING_CONTAINER_MALFORMED,
        PlaybackException.ERROR_CODE_PARSING_MANIFEST_MALFORMED,
        PlaybackException.ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED,
        PlaybackException.ERROR_CODE_PARSING_MANIFEST_UNSUPPORTED ->
            getString(R.string.error_format)

        else -> getString(R.string.error_playback)
    }

    private fun hideKeyboard() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as? android.view.inputmethod.InputMethodManager
        imm?.hideSoftInputFromWindow(binding.root.windowToken, 0)
        binding.etSearch.clearFocus()
    }

    private fun normalize(text: String): String = text
        .replace('ي', 'ی')
        .replace('ك', 'ک')
        .replace('\u200c', ' ')
        .replace("  ", " ")
        .trim()
        .lowercase()

    private fun toPersianDigits(value: Int): String = value.toString()
        .map { if (it in '0'..'9') ('۰' + (it - '0')) else it }
        .joinToString("")

    companion object {
        private const val KEY_ALL = "all"
        private const val KEY_FAVORITES = "favorites"
        private const val DEFAULT_VOLUME = 0.8f
    }
}
