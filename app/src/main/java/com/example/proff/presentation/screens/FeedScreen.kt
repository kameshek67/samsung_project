package com.example.proff.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proff.presentation.components.FeedItemCard
import com.example.proff.presentation.components.ProffSearchBar
import com.example.proff.presentation.components.ProffTabBar
import com.example.proff.ui.theme.JostFontFamily
import com.example.proff.ui.theme.ProffBackground
import com.example.proff.ui.theme.ProffText
import org.koin.androidx.compose.koinViewModel

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.example.proff.domain.model.FeedItemType
import com.example.proff.domain.model.FeedItem
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.ui.graphics.Color
import com.example.proff.ui.theme.ProffPrimary
import coil.compose.AsyncImage

@Composable
fun FeedScreen(
    viewModel: FeedViewModel = koinViewModel()
) {
    val selectedTab by viewModel.selectedTab.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val isSearchActive by viewModel.isSearchActive.collectAsState()
    val feedItems by viewModel.feedItems.collectAsState()

    var selectedItem by remember { mutableStateOf<FeedItem?>(null) }

    val tabs = listOf("Организации", "Профессии", "Новости")
    val searchHints = listOf("Поиск организаций", "Поиск профессий", "Поиск новостей")

    // Full-screen background
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ProffBackground)
            .padding(top = 8.dp, start = 16.dp, end = 16.dp)
    ) {
        // AppBar: title (left) + search icon (right)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Лента",
                color = ProffText,
                fontFamily = JostFontFamily,
                fontWeight = FontWeight.W500,
                fontSize = 30.sp
            )
            if (!isSearchActive) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Поиск",
                    tint = ProffText,
                    modifier = Modifier
                        .size(50.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { viewModel.toggleSearch() }
                )
            }
        }

        // Tab bar or search bar
        if (isSearchActive) {
            ProffSearchBar(
                query = searchQuery,
                onQueryChange = viewModel::onSearchQueryChanged,
                hint = searchHints.getOrElse(selectedTab) { "Поиск" },
                onClose = { viewModel.toggleSearch() }
            )
        } else {
            ProffTabBar(
                tabs = tabs,
                selectedIndex = selectedTab,
                onTabSelected = viewModel::onTabSelected
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(feedItems, key = { it.id }) { item ->
                FeedItemCard(
                    item = item,
                    modifier = Modifier.clickable { selectedItem = item }
                )
            }
        }
    }

    selectedItem?.let { item ->
        FeedItemDetailDialog(
            item = item,
            onDismiss = { selectedItem = null }
        )
    }
}

@Composable
fun FeedItemDetailDialog(
    item: FeedItem,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White)
                .padding(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Image if available
                if (item.imageSrc != null) {
                    AsyncImage(
                        model = item.imageSrc,
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(16.dp)),
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Title
                Text(
                    text = item.name,
                    color = ProffText,
                    fontFamily = JostFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Custom Divider
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Color(0xFFE0E0E0))
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Detail display by type
                when (item.type) {
                    FeedItemType.NEWS -> {
                        Text(
                            text = item.description ?: "",
                            color = ProffText,
                            fontFamily = JostFontFamily,
                            fontSize = 16.sp,
                            lineHeight = 22.sp
                        )
                    }
                    FeedItemType.PROFESSION -> {
                        if (item.amount != null) {
                            Text(
                                text = "Средняя зарплата: ${item.amount} ₽/мес",
                                color = ProffPrimary,
                                fontFamily = JostFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        if (item.description != null) {
                            Text(
                                text = item.description,
                                color = ProffText,
                                fontFamily = JostFontFamily,
                                fontSize = 15.sp,
                                lineHeight = 20.sp
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        val skills = item.skills
                        if (!skills.isNullOrEmpty()) {
                            Text(
                                text = "Ключевые навыки:",
                                color = ProffText,
                                fontFamily = JostFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            skills.forEach { skill ->
                                Text(
                                    text = "• $skill",
                                    color = ProffText,
                                    fontFamily = JostFontFamily,
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(start = 8.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        val dirs = item.directions
                        if (!dirs.isNullOrEmpty()) {
                            Text(
                                text = "Где учиться (направления):",
                                color = ProffText,
                                fontFamily = JostFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            dirs.forEach { dir ->
                                Text(
                                    text = "• $dir",
                                    color = ProffText,
                                    fontFamily = JostFontFamily,
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(start = 8.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        val chars = item.characteristics
                        if (!chars.isNullOrEmpty() && chars.values.any { it > 0 }) {
                            Text(
                                text = "Требования к типу личности:",
                                color = ProffText,
                                fontFamily = JostFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            val labels = mapOf(
                                "R" to "Реалистичный (R)",
                                "I" to "Исследовательский (I)",
                                "A" to "Художественный (A)",
                                "S" to "Социальный (S)",
                                "E" to "Предприимчивый (E)",
                                "C" to "Традиционный (C)"
                            )
                            chars?.forEach { entry ->
                                val key = entry.key
                                val valScore = entry.value
                                if (valScore > 0) {
                                    Text(
                                        text = "${labels[key] ?: key}: $valScore баллов",
                                        color = ProffText,
                                        fontFamily = JostFontFamily,
                                        fontSize = 14.sp,
                                        modifier = Modifier.padding(start = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                    FeedItemType.STUDY -> {
                        if (item.address != null) {
                            Text(
                                text = "Адрес: ${item.address}",
                                color = ProffText,
                                fontFamily = JostFontFamily,
                                fontSize = 15.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        if (item.phone != null) {
                            Text(
                                text = "Телефон: ${item.phone}",
                                color = ProffText,
                                fontFamily = JostFontFamily,
                                fontSize = 15.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        if (item.email != null) {
                            Text(
                                text = "Email: ${item.email}",
                                color = ProffText,
                                fontFamily = JostFontFamily,
                                fontSize = 15.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        if (item.website != null) {
                            Text(
                                text = "Сайт: ${item.website}",
                                color = ProffPrimary,
                                fontFamily = JostFontFamily,
                                fontSize = 15.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        if (item.description != null && item.description != item.address) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = item.description,
                                color = ProffText,
                                fontFamily = JostFontFamily,
                                fontSize = 14.sp,
                                lineHeight = 18.sp
                            )
                        }

                        val dirs = item.directions
                        if (!dirs.isNullOrEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Направления подготовки:",
                                color = ProffText,
                                fontFamily = JostFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            dirs.forEach { dir ->
                                Text(
                                    text = "• $dir",
                                    color = ProffText,
                                    fontFamily = JostFontFamily,
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(start = 8.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Close Button
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = ProffPrimary),
                    modifier = Modifier.align(Alignment.End),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Закрыть", color = Color.White, fontFamily = JostFontFamily)
                }
            }
        }
    }
}
