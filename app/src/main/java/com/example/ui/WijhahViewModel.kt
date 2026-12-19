package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiRepository
import com.example.data.ai.PlaceholderAiRepository
import com.example.data.document.DocumentExtractor
import com.example.data.local.LibraryItemEntity
import com.example.data.local.LibraryRepository
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.UserPrefsState
import com.example.data.local.WijhahDatabase
import com.example.data.model.AiResultState
import com.example.data.model.BayanStyle
import com.example.data.model.BayanType
import com.example.data.model.FahmTool
import com.example.data.model.ItemCategory
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FahmFormState(
    val documentTitle: String = "",
    val documentExtension: String = "",
    val documentText: String = "",
    val importStatus: String = "",
    val isImporting: Boolean = false,
    val selectedTool: FahmTool = FahmTool.SUMMARY
)

data class BayanFormState(
    val topic: String = "",
    val notes: String = "",
    val selectedType: BayanType = BayanType.REFLECTION,
    val selectedStyle: BayanStyle = BayanStyle.ELOQUENT,
    val targetWords: Int = 500
)

class WijhahViewModel @JvmOverloads constructor(
    application: Application,
    private val aiRepository: AiRepository = PlaceholderAiRepository()
) : AndroidViewModel(application) {

    private val database = WijhahDatabase.getInstance(application)
    private val libraryRepo = LibraryRepository(database.libraryDao())
    private val prefsRepo = UserPreferencesRepository(application)

    val isLiveAiEnabled: Boolean get() = aiRepository.isLiveAiEnabled

    val prefs: StateFlow<UserPrefsState> = prefsRepo.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPrefsState())

    val allLibraryItems: StateFlow<List<LibraryItemEntity>> = libraryRepo.allItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentItems: StateFlow<List<LibraryItemEntity>> = libraryRepo.recentItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalCount: StateFlow<Int> = libraryRepo.totalCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val fahmCount: StateFlow<Int> = libraryRepo.observeCountByCategory(ItemCategory.FAHM.name)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val bayanCount: StateFlow<Int> = libraryRepo.observeCountByCategory(ItemCategory.BAYAN.name)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private val _fahmForm = MutableStateFlow(FahmFormState())
    val fahmForm: StateFlow<FahmFormState> = _fahmForm.asStateFlow()

    private val _fahmAiState = MutableStateFlow<AiResultState>(AiResultState.Idle)
    val fahmAiState: StateFlow<AiResultState> = _fahmAiState.asStateFlow()

    private val _bayanForm = MutableStateFlow(BayanFormState())
    val bayanForm: StateFlow<BayanFormState> = _bayanForm.asStateFlow()

    private val _bayanAiState = MutableStateFlow<AiResultState>(AiResultState.Idle)
    val bayanAiState: StateFlow<AiResultState> = _bayanAiState.asStateFlow()

    private val _snackbarMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarMessage = _snackbarMessage.asSharedFlow()

    private fun emitMessage(msg: String) {
        _snackbarMessage.tryEmit(msg)
    }

    // ---- Preferences & Profile ----
    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefsRepo.setThemeMode(mode) }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { prefsRepo.setLanguage(language) }
    }

    fun updateProfile(name: String, bio: String) {
        viewModelScope.launch {
            prefsRepo.updateProfile(name, bio)
            emitMessage("تم حفظ الملف الشخصي بنجاح")
        }
    }

    fun setCityKey(cityKey: String) {
        viewModelScope.launch { prefsRepo.setCityKey(cityKey) }
    }

    // ---- Tasbeeh ----
    fun incrementTasbeeh() {
        viewModelScope.launch { prefsRepo.incrementTasbeeh() }
    }

    fun resetTasbeeh() {
        viewModelScope.launch { prefsRepo.resetTasbeehCount() }
    }

    fun setTasbeehPhrase(index: Int) {
        viewModelScope.launch { prefsRepo.setTasbeehPhrase(index) }
    }

    fun setTasbeehTarget(target: Int) {
        viewModelScope.launch { prefsRepo.setTasbeehTarget(target) }
    }

    // ---- Fahm ----
    fun updateFahmText(text: String) {
        _fahmForm.value = _fahmForm.value.copy(documentText = text)
    }

    fun updateFahmTitle(title: String) {
        _fahmForm.value = _fahmForm.value.copy(documentTitle = title)
    }

    fun selectFahmTool(tool: FahmTool) {
        _fahmForm.value = _fahmForm.value.copy(selectedTool = tool)
    }

    fun clearFahm() {
        _fahmForm.value = FahmFormState()
        _fahmAiState.value = AiResultState.Idle
    }

    fun importDocument(uri: Uri) {
        viewModelScope.launch {
            _fahmForm.value = _fahmForm.value.copy(isImporting = true, importStatus = "جارٍ قراءة الملف...")
            val result = DocumentExtractor.extractFromUri(getApplication(), uri)
            result.onSuccess { extracted ->
                _fahmForm.value = _fahmForm.value.copy(
                    documentTitle = extracted.fileName,
                    documentExtension = extracted.extension,
                    documentText = extracted.text.ifBlank { _fahmForm.value.documentText },
                    importStatus = extracted.infoMessage,
                    isImporting = false
                )
                emitMessage(extracted.infoMessage)
            }.onFailure { err ->
                _fahmForm.value = _fahmForm.value.copy(
                    isImporting = false,
                    importStatus = err.localizedMessage ?: "تعذّر قراءة الملف."
                )
                emitMessage("تعذّر استيراد الملف")
            }
        }
    }

    fun runFahmAnalysis(tool: FahmTool = _fahmForm.value.selectedTool) {
        val form = _fahmForm.value
        _fahmForm.value = form.copy(selectedTool = tool)
        if (form.documentText.isBlank()) {
            _fahmAiState.value = AiResultState.Error("يُرجى استيراد ملف نصي/DOCX أو لصق النص المراد تحليله أولاً.")
            return
        }
        viewModelScope.launch {
            _fahmAiState.value = AiResultState.Loading(tool.arTitle)
            try {
                val output = aiRepository.analyzeDocument(
                    documentTitle = form.documentTitle.ifBlank { "نص مُدخَل" },
                    documentText = form.documentText,
                    tool = tool
                )
                _fahmAiState.value = AiResultState.Success(output)
            } catch (e: Exception) {
                _fahmAiState.value = AiResultState.Error(e.localizedMessage ?: "حدث خطأ أثناء التحليل.")
            }
        }
    }

    fun saveFahmOutputToLibrary(title: String, content: String, tool: FahmTool, sourceName: String) {
        viewModelScope.launch {
            libraryRepo.saveItem(
                LibraryItemEntity(
                    title = title.ifBlank { tool.arTitle },
                    content = content,
                    category = ItemCategory.FAHM.name,
                    subType = tool.arTitle,
                    sourceName = sourceName,
                    tags = "فهم,${tool.arTitle}",
                    isPlaceholderAi = !aiRepository.isLiveAiEnabled
                )
            )
            emitMessage("تم الحفظ في المكتبة")
        }
    }

    // ---- Bayan ----
    fun updateBayanTopic(topic: String) {
        _bayanForm.value = _bayanForm.value.copy(topic = topic)
    }

    fun updateBayanNotes(notes: String) {
        _bayanForm.value = _bayanForm.value.copy(notes = notes)
    }

    fun selectBayanType(type: BayanType) {
        _bayanForm.value = _bayanForm.value.copy(selectedType = type)
    }

    fun selectBayanStyle(style: BayanStyle) {
        _bayanForm.value = _bayanForm.value.copy(selectedStyle = style)
    }

    fun updateBayanWordCount(count: Int) {
        _bayanForm.value = _bayanForm.value.copy(targetWords = count.coerceIn(100, 2000))
    }

    fun runBayanGeneration() {
        val form = _bayanForm.value
        if (form.topic.isBlank()) {
            _bayanAiState.value = AiResultState.Error("يُرجى كتابة موضوع المحتوى أولاً.")
            return
        }
        viewModelScope.launch {
            _bayanAiState.value = AiResultState.Loading(form.selectedType.arLabel)
            try {
                val output = aiRepository.generateBayanContent(
                    topic = form.topic,
                    type = form.selectedType,
                    style = form.selectedStyle,
                    targetWordCount = form.targetWords,
                    notes = form.notes
                )
                _bayanAiState.value = AiResultState.Success(output)
            } catch (e: Exception) {
                _bayanAiState.value = AiResultState.Error(e.localizedMessage ?: "حدث خطأ أثناء الإنشاء.")
            }
        }
    }

    fun saveBayanOutputToLibrary(title: String, content: String, type: BayanType, style: BayanStyle) {
        viewModelScope.launch {
            libraryRepo.saveItem(
                LibraryItemEntity(
                    title = title.ifBlank { type.arLabel },
                    content = content,
                    category = ItemCategory.BAYAN.name,
                    subType = "${type.arLabel} • ${style.arLabel}",
                    tags = "بيان,${type.arLabel},${style.arLabel}",
                    isPlaceholderAi = !aiRepository.isLiveAiEnabled
                )
            )
            emitMessage("تم حفظ العمل في المكتبة")
        }
    }

    // ---- Library CRUD ----
    fun saveManualItem(title: String, content: String, category: ItemCategory, tags: String = "", sourceName: String = "") {
        viewModelScope.launch {
            libraryRepo.saveItem(
                LibraryItemEntity(
                    title = title.trim().ifBlank { category.arLabel },
                    content = content.trim(),
                    category = category.name,
                    subType = category.arLabel,
                    sourceName = sourceName.trim(),
                    tags = tags.trim()
                )
            )
            emitMessage("تمت الإضافة إلى المكتبة")
        }
    }

    fun updateLibraryItem(item: LibraryItemEntity) {
        viewModelScope.launch {
            libraryRepo.updateItem(item)
            emitMessage("تم تحديث العنصر")
        }
    }

    fun toggleFavorite(item: LibraryItemEntity) {
        viewModelScope.launch {
            libraryRepo.toggleFavorite(item.id, item.isFavorite)
        }
    }

    fun deleteLibraryItem(id: Long) {
        viewModelScope.launch {
            libraryRepo.deleteById(id)
            emitMessage("تم حذف العنصر من المكتبة")
        }
    }

    fun clearAllLibrary() {
        viewModelScope.launch {
            libraryRepo.clearAll()
            emitMessage("تم مسح جميع عناصر المكتبة")
        }
    }

    fun notifyCopied() {
        emitMessage("تم النسخ إلى الحافظة")
    }
}
