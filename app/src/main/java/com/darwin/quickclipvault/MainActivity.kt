package com.darwin.quickclipvault

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.darwin.quickclipvault.data.AppDatabase
import com.darwin.quickclipvault.ui.AddClipSheet
import com.darwin.quickclipvault.ui.ClipDetailScreen
import com.darwin.quickclipvault.ui.ClipViewModel
import com.darwin.quickclipvault.ui.HomeScreen
import com.darwin.quickclipvault.ui.components.DeleteConfirmDialog
import com.darwin.quickclipvault.ui.theme.QuickClipVaultTheme
import com.darwin.quickclipvault.util.ClipboardHelper
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val clipDao = AppDatabase.getInstance(applicationContext).clipDao()
        val preferences = getSharedPreferences(ClipViewModel.PREFS_NAME, Context.MODE_PRIVATE)

        setContent {
            val systemDark = isSystemInDarkTheme()
            val clipViewModel: ClipViewModel = viewModel(
                factory = ClipViewModel.factory(
                    clipDao = clipDao,
                    preferences = preferences,
                    systemDarkTheme = systemDark
                )
            )

            val isDarkMode by clipViewModel.isDarkMode.collectAsStateWithLifecycle()
            val clips by clipViewModel.filteredClips.collectAsStateWithLifecycle()
            val totalCount by clipViewModel.totalCount.collectAsStateWithLifecycle()
            val searchQuery by clipViewModel.searchQuery.collectAsStateWithLifecycle()
            val selectedTagFilter by clipViewModel.selectedTagFilter.collectAsStateWithLifecycle()
            val selectedClip by clipViewModel.selectedClip.collectAsStateWithLifecycle()
            val isSheetOpen by clipViewModel.isSheetOpen.collectAsStateWithLifecycle()
            val editingClip by clipViewModel.editingClip.collectAsStateWithLifecycle()
            val pendingDeleteClip by clipViewModel.pendingDeleteClip.collectAsStateWithLifecycle()

            LaunchedEffect(isDarkMode) {
                val transparent = Color.Transparent.toArgb()
                enableEdgeToEdge(
                    statusBarStyle = if (isDarkMode) {
                        SystemBarStyle.dark(transparent)
                    } else {
                        SystemBarStyle.light(transparent, transparent)
                    },
                    navigationBarStyle = if (isDarkMode) {
                        SystemBarStyle.dark(transparent)
                    } else {
                        SystemBarStyle.light(transparent, transparent)
                    }
                )
            }

            val context = LocalContext.current
            val scope = rememberCoroutineScope()
            val snackbarHostState = remember { SnackbarHostState() }
            val copiedMessage = context.getString(R.string.copied_snackbar)

            val handleCopy: (String) -> Unit = { text ->
                ClipboardHelper.copyText(context, text)
                scope.launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(
                        message = copiedMessage,
                        duration = SnackbarDuration.Short
                    )
                }
            }

            QuickClipVaultTheme(darkTheme = isDarkMode) {
                Crossfade(
                    targetState = selectedClip,
                    animationSpec = tween(durationMillis = 200),
                    label = "screen_transition"
                ) { detailClip ->
                    if (detailClip == null) {
                        HomeScreen(
                            clips = clips,
                            totalCount = totalCount,
                            searchQuery = searchQuery,
                            selectedTagFilter = selectedTagFilter,
                            isDarkMode = isDarkMode,
                            snackbarHostState = snackbarHostState,
                            onSearchQueryChange = clipViewModel::onSearchQueryChange,
                            onTagFilterSelected = clipViewModel::onTagFilterSelected,
                            onClearFilters = clipViewModel::clearFilters,
                            onToggleDarkMode = clipViewModel::toggleDarkMode,
                            onClipClick = { clip -> clipViewModel.openClipDetail(clip.id) },
                            onCopyClip = { clip -> handleCopy(clip.content) },
                            onDeleteClip = clipViewModel::requestDeleteClip,
                            onAddClick = clipViewModel::openAddSheet
                        )
                    } else {
                        ClipDetailScreen(
                            clip = detailClip,
                            isDarkMode = isDarkMode,
                            snackbarHostState = snackbarHostState,
                            onBack = clipViewModel::closeClipDetail,
                            onToggleDarkMode = clipViewModel::toggleDarkMode,
                            onCopy = { clip -> handleCopy(clip.content) },
                            onEdit = clipViewModel::openEditSheet,
                            onDelete = clipViewModel::requestDeleteClip
                        )
                    }
                }

                if (isSheetOpen) {
                    AddClipSheet(
                        editingClip = editingClip,
                        onDismiss = clipViewModel::dismissSheet,
                        onSave = clipViewModel::saveClip
                    )
                }

                if (pendingDeleteClip != null) {
                    DeleteConfirmDialog(
                        onCancel = clipViewModel::dismissDeleteDialog,
                        onConfirm = clipViewModel::confirmDeleteClip
                    )
                }
            }
        }
    }
}
