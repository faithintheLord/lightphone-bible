package com.faithinthelord.bible.ui.translations

import androidx.lifecycle.viewModelScope
import com.faithinthelord.bible.BibleApp
import com.faithinthelord.bible.data.db.TranslationEntity
import com.faithinthelord.bible.repository.BibleSyncState
import com.thelightphone.sdk.LightJobState
import com.thelightphone.sdk.LightViewModel
import com.thelightphone.sdk.LightWork
import com.thelightphone.sdk.SealedLightContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class TranslationListItem(
    val entity: TranslationEntity,
    val statusLabel: String,
    val isPrimary: Boolean,
)

data class TranslationsUiState(
    val isLoading: Boolean = true,
    val translations: List<TranslationListItem> = emptyList(),
    val syncState: BibleSyncState = BibleSyncState.IDLE,
)

class TranslationsViewModel(
    private val lightContext: SealedLightContext,
) : LightViewModel<Unit>() {
    private val app = BibleApp.ensureInitialized(lightContext)

    private val _uiState = MutableStateFlow(TranslationsUiState())
    val uiState: StateFlow<TranslationsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            combine(
                app.preferences.syncState,
                LightWork.observe(lightContext, BibleApp.SYNC_JOB_KEY),
                app.contentRepository.observeTranslations(),
                app.preferences.primaryTranslationId,
            ) { syncState, jobState, _, _ ->
                syncState to jobState
            }.collect { (syncState, jobState) ->
                refresh(syncState, jobState)
            }
        }
    }

    fun setPrimary(translationId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            if (app.contentRepository.getTranslation(translationId)?.isDownloaded != true) return@launch
            app.preferences.setPrimaryTranslationId(translationId)
            app.preferences.setCompareTranslationIds(app.preferences.compareTranslationIds.first() - translationId)
            val syncState = app.preferences.syncState.first()
            val jobState = LightWork.getState(lightContext, BibleApp.SYNC_JOB_KEY)
            refresh(syncState, jobState)
        }
    }

    fun download(translationId: String) {
        BibleApp.enqueueSyncIfNeeded(lightContext, translationId, restartPending = true)
    }

    fun syncAll() {
        BibleApp.enqueueSyncIfNeeded(lightContext, restartPending = true)
    }

    private suspend fun refresh(syncState: BibleSyncState, jobState: LightJobState) {
        app.contentRepository.ensureCatalogInDatabase()
        val primaryId = app.preferences.getPrimaryTranslationId()
            ?: app.registry.defaultTranslations().firstOrNull()?.id
            ?: "BSB"
        val entities = app.contentRepository.getTranslations()
        val items = entities.map { entity ->
            val status = when {
                jobState is LightJobState.Running && !entity.isDownloaded -> "Downloading…"
                entity.isDownloaded && entity.id == primaryId -> "Primary translation"
                entity.isDownloaded -> "Downloaded · tap to use"
                syncState == BibleSyncState.FAILED -> "Failed"
                else -> "Not downloaded"
            }
            TranslationListItem(
                entity = entity,
                statusLabel = status,
                isPrimary = entity.id == primaryId,
            )
        }
        withContext(Dispatchers.Main) {
            _uiState.update {
                it.copy(isLoading = false, translations = items, syncState = syncState)
            }
        }
    }
}
