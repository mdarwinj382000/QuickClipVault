package com.darwin.quickclipvault.ui

import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.darwin.quickclipvault.data.ClipDao
import com.darwin.quickclipvault.data.ClipEntity
import com.darwin.quickclipvault.data.ClipTag
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class ClipViewModel(
    private val clipDao: ClipDao,
    private val preferences: SharedPreferences,
    systemDarkTheme: Boolean
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedTagFilter = MutableStateFlow<ClipTag?>(null)
    val selectedTagFilter: StateFlow<ClipTag?> = _selectedTagFilter.asStateFlow()

    private val _selectedClipId = MutableStateFlow<Long?>(null)

    private val _isSheetOpen = MutableStateFlow(false)
    val isSheetOpen: StateFlow<Boolean> = _isSheetOpen.asStateFlow()

    private val _editingClip = MutableStateFlow<ClipEntity?>(null)
    val editingClip: StateFlow<ClipEntity?> = _editingClip.asStateFlow()

    private val _pendingDeleteClip = MutableStateFlow<ClipEntity?>(null)
    val pendingDeleteClip: StateFlow<ClipEntity?> = _pendingDeleteClip.asStateFlow()

    private val _isDarkMode = MutableStateFlow(
        if (preferences.contains(KEY_DARK_MODE)) {
            preferences.getBoolean(KEY_DARK_MODE, systemDarkTheme)
        } else {
            systemDarkTheme
        }
    )
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    val totalCount: StateFlow<Int> = clipDao.observeTotalCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val filteredClips: StateFlow<List<ClipEntity>> = combine(
        _searchQuery,
        _selectedTagFilter
    ) { query, tag ->
        query.trim() to tag?.label
    }.flatMapLatest { (query, tagLabel) ->
        clipDao.observeFilteredClips(query, tagLabel)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val selectedClip: StateFlow<ClipEntity?> = _selectedClipId
        .flatMapLatest { id ->
            if (id == null) flowOf(null) else clipDao.observeClipById(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
    }

    fun onTagFilterSelected(tag: ClipTag?) {
        _selectedTagFilter.value = if (_selectedTagFilter.value == tag) null else tag
    }

    fun clearFilters() {
        _searchQuery.value = ""
        _selectedTagFilter.value = null
    }

    fun toggleDarkMode() {
        val next = !_isDarkMode.value
        _isDarkMode.value = next
        preferences.edit().putBoolean(KEY_DARK_MODE, next).apply()
    }

    fun openClipDetail(clipId: Long) {
        _selectedClipId.value = clipId
    }

    fun closeClipDetail() {
        _selectedClipId.value = null
    }

    fun openAddSheet() {
        _editingClip.value = null
        _isSheetOpen.value = true
    }

    fun openEditSheet(clip: ClipEntity) {
        _editingClip.value = clip
        _isSheetOpen.value = true
    }

    fun dismissSheet() {
        _isSheetOpen.value = false
        _editingClip.value = null
    }

    fun saveClip(rawContent: String, tag: ClipTag): Boolean {
        val trimmed = rawContent.trim()
        if (trimmed.isEmpty()) return false

        val currentEditing = _editingClip.value
        val now = System.currentTimeMillis()
        viewModelScope.launch {
            if (currentEditing == null) {
                clipDao.insertClip(
                    ClipEntity(
                        content = trimmed,
                        tag = tag.label,
                        createdAt = now,
                        updatedAt = now
                    )
                )
            } else {
                clipDao.updateClip(
                    currentEditing.copy(
                        content = trimmed,
                        tag = tag.label,
                        updatedAt = now
                    )
                )
            }
        }
        dismissSheet()
        return true
    }

    fun requestDeleteClip(clip: ClipEntity) {
        _pendingDeleteClip.value = clip
    }

    fun dismissDeleteDialog() {
        _pendingDeleteClip.value = null
    }

    fun confirmDeleteClip() {
        val target = _pendingDeleteClip.value ?: return
        _pendingDeleteClip.value = null
        if (_selectedClipId.value == target.id) {
            _selectedClipId.value = null
        }
        viewModelScope.launch {
            clipDao.deleteClip(target)
        }
    }

    companion object {
        const val PREFS_NAME = "quickclip_vault_prefs"
        private const val KEY_DARK_MODE = "dark_mode_enabled"

        fun factory(
            clipDao: ClipDao,
            preferences: SharedPreferences,
            systemDarkTheme: Boolean
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(ClipViewModel::class.java)) {
                    "Unknown ViewModel class: ${modelClass.name}"
                }
                return ClipViewModel(clipDao, preferences, systemDarkTheme) as T
            }
        }
    }
}
