package com.example.proff.presentation.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proff.domain.model.SurveyItem
import com.example.proff.domain.model.TestDetail
import com.example.proff.domain.usecase.GetSurveysUseCase
import com.example.proff.domain.usecase.GetTestDetailUseCase
import com.example.proff.domain.usecase.SubmitTestUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SurveysViewModel(
    private val getSurveysUseCase: GetSurveysUseCase,
    private val getTestDetailUseCase: GetTestDetailUseCase,
    private val submitTestUseCase: SubmitTestUseCase
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(0)
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isSearchActive = MutableStateFlow(false)
    val isSearchActive: StateFlow<Boolean> = _isSearchActive.asStateFlow()

    private val _surveys = MutableStateFlow<List<SurveyItem>>(emptyList())
    val surveys: StateFlow<List<SurveyItem>> = _surveys.asStateFlow()

    // Active test-taking state
    private val _activeTestDetail = MutableStateFlow<TestDetail?>(null)
    val activeTestDetail: StateFlow<TestDetail?> = _activeTestDetail.asStateFlow()

    private val _currentQuestionIndex = MutableStateFlow(0)
    val currentQuestionIndex: StateFlow<Int> = _currentQuestionIndex.asStateFlow()

    private val _selectedOptionIds = MutableStateFlow<Map<Int, Int>>(emptyMap()) // Maps questionId -> optionId
    val selectedOptionIds: StateFlow<Map<Int, Int>> = _selectedOptionIds.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _testSubmitResult = MutableStateFlow<Map<String, Int>?>(null)
    val testSubmitResult: StateFlow<Map<String, Int>?> = _testSubmitResult.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _showWizard = MutableStateFlow(false)
    val showWizard: StateFlow<Boolean> = _showWizard.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            val isCompleted = _selectedTab.value == 1
            val result = getSurveysUseCase(isCompleted, _searchQuery.value)
            result.onSuccess { items ->
                _surveys.value = items
            }.onFailure {
                _surveys.value = emptyList()
            }
        }
    }

    fun onTabSelected(index: Int) {
        _selectedTab.value = index
        _isSearchActive.value = false
        _searchQuery.value = ""
        loadData()
    }

    fun toggleSearch() {
        _isSearchActive.value = !_isSearchActive.value
        if (!_isSearchActive.value) {
            _searchQuery.value = ""
            loadData()
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
        loadData()
    }

    // Test Passage Logic
    fun startTest(testId: Int) {
        _showWizard.value = true
        viewModelScope.launch {
            _error.value = null
            _activeTestDetail.value = null
            _currentQuestionIndex.value = 0
            _selectedOptionIds.value = emptyMap()
            _testSubmitResult.value = null

            getTestDetailUseCase(testId)
                .onSuccess { detail ->
                    _activeTestDetail.value = detail
                }
                .onFailure { t ->
                    _error.value = "Не удалось загрузить тест: ${t.localizedMessage}"
                }
        }
    }

    fun selectOption(questionId: Int, optionId: Int) {
        val updated = _selectedOptionIds.value.toMutableMap()
        updated[questionId] = optionId
        _selectedOptionIds.value = updated
    }

    fun nextQuestion() {
        val detail = _activeTestDetail.value ?: return
        val currentIndex = _currentQuestionIndex.value
        if (currentIndex < detail.questions.size - 1) {
            _currentQuestionIndex.value = currentIndex + 1
        } else {
            submitAnswers()
        }
    }

    fun previousQuestion() {
        val currentIndex = _currentQuestionIndex.value
        if (currentIndex > 0) {
            _currentQuestionIndex.value = currentIndex - 1
        }
    }

    fun submitAnswers() {
        val detail = _activeTestDetail.value ?: return
        val testId = detail.id.toIntOrNull() ?: return
        val selectedMap = _selectedOptionIds.value

        // Collect all option IDs
        val optionIds = selectedMap.values.toList()

        viewModelScope.launch {
            _isSubmitting.value = true
            _error.value = null
            submitTestUseCase(testId, optionIds)
                .onSuccess { results ->
                    _isSubmitting.value = false
                    _testSubmitResult.value = results
                    // Refresh current surveys lists
                    loadData()
                }
                .onFailure { t ->
                    _isSubmitting.value = false
                    _error.value = "Не удалось отправить результаты: ${t.localizedMessage}"
                }
        }
    }

    fun clearActiveTest() {
        _showWizard.value = false
        _activeTestDetail.value = null
        _currentQuestionIndex.value = 0
        _selectedOptionIds.value = emptyMap()
        _testSubmitResult.value = null
        _error.value = null
    }
}
