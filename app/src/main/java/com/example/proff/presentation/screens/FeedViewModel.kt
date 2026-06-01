package com.example.proff.presentation.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proff.domain.model.FeedItem
import com.example.proff.domain.model.FeedItemType
import com.example.proff.domain.usecase.GetFeedItemsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FeedViewModel(
    private val getFeedItemsUseCase: GetFeedItemsUseCase
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(0)
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isSearchActive = MutableStateFlow(false)
    val isSearchActive: StateFlow<Boolean> = _isSearchActive.asStateFlow()

    private val _feedItems = MutableStateFlow<List<FeedItem>>(emptyList())
    val feedItems: StateFlow<List<FeedItem>> = _feedItems.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            val type = when (_selectedTab.value) {
                0 -> FeedItemType.STUDY
                1 -> FeedItemType.PROFESSION
                2 -> FeedItemType.NEWS
                else -> null
            }
            val result = getFeedItemsUseCase(type, _searchQuery.value)
            result.onSuccess { items ->
                _feedItems.value = items
            }.onFailure {
                _feedItems.value = emptyList() // Handle error here if needed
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
}
