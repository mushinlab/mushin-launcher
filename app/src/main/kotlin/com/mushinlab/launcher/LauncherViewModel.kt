package com.mushinlab.launcher

import android.content.ContentResolver
import android.content.res.Resources
import android.graphics.Bitmap
import android.os.Bundle
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.snapshotFlow
import androidx.core.os.bundleOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mushinlab.launcher.core.apps.icons.IconKey
import com.mushinlab.launcher.core.data.repo.resolveCurrentSpace
import com.mushinlab.launcher.core.data.snapshot.HomeSnapshot
import com.mushinlab.launcher.core.model.AppEntry
import com.mushinlab.launcher.core.model.AppKey
import com.mushinlab.launcher.core.model.IconMode
import com.mushinlab.launcher.core.model.Palette
import com.mushinlab.launcher.core.model.Palettes
import com.mushinlab.launcher.core.model.SpaceType
import com.mushinlab.launcher.core.model.swipesByApp
import com.mushinlab.launcher.core.search.SearchIndex
import com.mushinlab.launcher.feature.home.HomeRow
import com.mushinlab.launcher.feature.home.HomeSuggestion
import com.mushinlab.launcher.feature.home.HomeUiState
import com.mushinlab.launcher.feature.home.R as HomeR
import com.mushinlab.launcher.feature.settings.SettingsRoute
import com.mushinlab.launcher.feature.settings.SettingsRouteCodec
import com.mushinlab.launcher.feature.settings.SettingsUiState
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.runningFold
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class LauncherViewModel(
    private val container: AppContainer,
    contentResolver: ContentResolver,
    private val resources: Resources,
    initial: HomeSnapshot?,
    private val versionName: String,
    savedState: SavedStateHandle,
) : ViewModel() {
    private val roleHeld = MutableStateFlow(true)
    private val notificationAccess = MutableStateFlow(false)
    private val capacity = MutableStateFlow(0)
    private val effectChannel = Channel<LauncherEffect>(Channel.UNLIMITED)
    private val iconsWarm = MutableStateFlow(false)

    private val catalog: StateFlow<Map<AppKey, AppEntry>?> =
        combine(container.catalog.apps, container.catalog.loaded) { list, loaded ->
            if (loaded) list.associateBy { it.key } else null
        }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val untitledFolder = resources.getString(HomeR.string.home_folder_untitled)

    private val data: StateFlow<LauncherData?> = combine(
        combine(container.spaces.spaces, container.spaces.items, container.folders.folders, ::Triple),
        catalog,
        container.overrides.overrides,
        container.settings.loaded,
    ) { (spaces, items, folders), apps, overrides, settings ->
        if (apps == null || settings == null) {
            null
        } else {
            LauncherData(
                spaces,
                resolveCurrentSpace(spaces, settings.currentSpaceId),
                items,
                apps,
                overrides,
                settings,
                folders,
                untitledFolder,
            )
        }
    }
        .filter { it != null && it.spaces.isNotEmpty() }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val effects: Flow<LauncherEffect> = effectChannel.receiveAsFlow()
    val minute = mutableLongStateOf(System.currentTimeMillis())
    val iconsReady: StateFlow<Boolean> = iconsWarm.asStateFlow()
    val settings = container.settings.settings
    val onboardingDone: StateFlow<Boolean?> = container.settings.loaded.map { it?.onboardingDone }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)
    val usage = container.history.usage
    val gestureBindings = container.gestures.bindings
    val learnedGestures = container.gestureLearning.samples

    val spaces = SpaceEditor(container, { id -> data.value?.items?.get(id).orEmpty() }, { capacity.value })
    val apps = AppEditor(container)
    val themes = ThemeEditor(container)
    val preferences = PreferencesEditor(container)
    val memory = MemoryEditor(container)
    val suggestions = SuggestionEditor(container) { id -> data.value?.items?.get(id).orEmpty() }
    val folders = FolderEditor(container) { capacity.value }

    val model: LauncherModel = RepositoryLauncherModel(container, data, spaces, apps, preferences)
    val navigator = LauncherNavigator()
    val backgrounds = SpaceBackgroundEditor(container, contentResolver, resources, viewModelScope, navigator) {
        effectChannel.trySend(it)
    }
    val widgets = WidgetEditor(
        container,
        viewModelScope,
        { model.currentSpace?.id },
        { effectChannel.trySend(it) },
    )
    val widgetHost = container.widgetHost
    val widgetState = container.widgets.loaded
    val launches = AppLaunches(model, navigator)
    val homeInput = HomeInteractions(model, navigator, launches) { effectChannel.trySend(it) }
    val searchInput = SearchInteractions(model, navigator, launches) { effectChannel.trySend(it) }

    val ready: StateFlow<Boolean> = data.map { it != null }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val palette: StateFlow<Palette> = data.map { it?.current?.palette ?: initial?.palette ?: Palettes.Graphite }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.Eagerly, initial?.palette ?: Palettes.Graphite)

    val spaceBackground: StateFlow<SpaceBitmap> =
        combine(container.spaces.spaces, container.settings.loaded) { spaces, s ->
            s?.let { resolveCurrentSpace(spaces, it.currentSpaceId)?.id }
        }
            .combine(container.backgrounds.versions) { id, versions -> id to id?.let { versions[it] } }
            .distinctUntilChanged()
            .mapLatest { (id, version) ->
                SpaceBitmap(id, if (id != null && version != null) container.backgrounds.load(id) else null)
            }
            .flowOn(Dispatchers.IO)
            .stateIn(viewModelScope, SharingStarted.Eagerly, SpaceBitmap(null, null))

    val background: StateFlow<Bitmap?> = spaceBackground.map { it.bitmap }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val coloredIcons: StateFlow<Boolean> = data.map { it?.current?.coloredIcons == true }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    private val suggestion: StateFlow<HomeSuggestion?> = combine(
        data,
        combine(container.history.spaceUsage, container.history.launchDays, ::SpaceStats),
        container.gestures.bindings,
        capacity,
    ) { d, stats, bindings, cap ->
        d?.let { suggestionFor(it, stats, bindings.swipesByApp().keys, cap, System.currentTimeMillis()) }
    }
        .distinctUntilChanged()
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val baseHome: StateFlow<HomeUiState> = combine(
        data,
        roleHeld,
        container.notificationCounts,
        container.gestures.bindings,
        suggestion,
    ) { d, role, counts, bindings, hint ->
        d?.let { homeState(it, role, counts, bindings.swipesByApp()).copy(suggestion = hint) }
            ?: snapshotState(initial, role)
    }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.Eagerly, snapshotState(initial, roleHeld.value))

    val home: StateFlow<HomeUiState> = combine(
        baseHome,
        widgetState,
        data.map {
            it?.current?.id
        },
    ) { state, widgets, space ->
        val id = space ?: initial?.spaceId
        val layout = if (widgets == null && initial != null && initial.spaceId == id) {
            initial.widgetLayout
        } else {
            widgets?.layouts?.get(id) ?: com.mushinlab.launcher.core.model.WidgetLayout()
        }
        state.copy(widgetPanels = widgetPanels(layout))
    }.stateIn(viewModelScope, SharingStarted.Eagerly, snapshotState(initial, roleHeld.value))

    val pager = SpacePager(container, viewModelScope, data, home, spaceBackground, SlideFacts(roleHeld, capacity))
    val privateSpace = PrivateSpaceController(container, viewModelScope, resources, data, navigator)
    val reset = ResetController(container, viewModelScope, resources, privateSpace, navigator)
    val spaceSchedule = SpaceScheduler(
        schedule = { data.value?.settings?.spaceSchedule },
        currentId = { data.value?.current?.id },
        atHome = {
            onboardingDone.value == true && navigator.overlay == Overlay.None && !navigator.homeEditing &&
                !navigator.settings.isOpen && privateSpace.gate.value == null
        },
        switchTo = { id ->
            if (data.value?.spaces?.any { it.id == id && it.type != SpaceType.PRIVATE } == true) {
                viewModelScope.launch { container.settings.update { it.copy(currentSpaceId = id) } }
            }
        },
    )

    val folderRows: StateFlow<Map<Long, ImmutableList<HomeRow>>> = data.map { it?.let(::folderRows).orEmpty() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    val popupSpaces = data.map(::popupSpaces).stateIn(viewModelScope, SharingStarted.Eagerly, popupSpaces(null))

    val searchIndex: StateFlow<SearchIndex> = data
        .map { d -> d?.let(::searchIndex) ?: SearchIndex.EMPTY }
        .distinctUntilChanged { a, b -> a === b }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.Eagerly, SearchIndex.EMPTY)

    val recents = combine(data, container.history.recents, ::recentKeys)
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.Eagerly, recentKeys(null, emptyMap()))

    val settingsState: StateFlow<SettingsUiState> = combine(
        combine(data, container.gestures.bindings, roleHeld, capacity, notificationAccess) { d, g, role, cap, access ->
            d?.let { settingsState(it, g, role, cap, versionName).copy(notificationAccess = access) }
                ?: SettingsUiState(capacity = cap, isDefaultLauncher = role, versionName = versionName)
        },
        container.gestureLearning.samples,
        container.history.usage,
        container.history.spaceUsage,
        container.backgrounds.versions,
    ) { state, samples, usage, spaceUsage, backgrounds ->
        state.withMemory(samples, usage, spaceUsage).withBackgrounds(backgrounds)
    }
        .stateIn(viewModelScope, SharingStarted.Eagerly, SettingsUiState(versionName = versionName))

    init {
        viewModelScope.launch {
            container.spaces.spaces.filter { it.isNotEmpty() }.collect { spaces ->
                widgets.refresh(spaces.map { it.id }.toSet())
            }
        }
        savedState.get<Bundle>(SETTINGS_ROUTES)
            ?.getStringArrayList(SETTINGS_ROUTES)
            ?.mapNotNull(SettingsRouteCodec::decode)
            ?.let(navigator.settings::restore)
        savedState.setSavedStateProvider(SETTINGS_ROUTES) {
            bundleOf(SETTINGS_ROUTES to ArrayList(navigator.settings.routes.map(SettingsRouteCodec::encode)))
        }
        combine(home, palette) { state, _ -> state }
            .debounce(SNAPSHOT_DEBOUNCE_MS)
            .onEach { state -> data.value?.let { homeSnapshot(it, state) }?.let(container.snapshots::write) }
            .flowOn(Dispatchers.IO)
            .launchIn(viewModelScope)
        viewModelScope.launch { warmIcons() }
        snapshotFlow { navigator.settings.routes.mapNotNull { (it as? SettingsRoute.HomeFolder)?.folderId }.toSet() }
            .runningFold(emptySet<Long>() to emptySet<Long>()) { (_, open), now -> open to now }
            .onEach { (was, now) -> (was - now).forEach(folders::dropIfEmpty) }
            .launchIn(viewModelScope)
    }

    fun addFolder() {
        val space = data.value?.current ?: return
        viewModelScope.launch {
            folders.create(space.id)?.let { id ->
                settingsState.first { id in it.folders }
                navigator.openSettings(SettingsRoute.HomeFolder(id))
            }
        }
    }

    fun setAccess(roleHeld: Boolean, notificationAccess: Boolean) {
        this.roleHeld.value = roleHeld
        this.notificationAccess.value = notificationAccess
    }

    fun setCapacity(value: Int) {
        capacity.value = value
    }

    fun request(effect: LauncherEffect) {
        effectChannel.trySend(effect)
    }

    fun appLanguage(): String? = container.language.current()

    fun setAppLanguage(tag: String?) = container.language.set(tag)

    private suspend fun warmIcons() {
        val d = data.filterNotNull().first()
        if (d.settings.iconMode != IconMode.NONE) {
            val coloured = d.current?.coloredIcons == true
            val sizePx = (HOME_ICON_DP * container.densityScale()).toInt()
            withContext(Dispatchers.IO) {
                d.currentItems().forEach { key ->
                    d.apps[key]?.let { container.icons.load(IconKey(key, it.lastUpdateTime, sizePx, coloured)) }
                }
            }
        }
        iconsWarm.value = true
    }

    private companion object {
        const val SNAPSHOT_DEBOUNCE_MS = 500L
        const val HOME_ICON_DP = 28f
        const val SETTINGS_ROUTES = "settings_routes"
    }
}
