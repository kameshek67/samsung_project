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
import com.example.proff.presentation.components.ProffSearchBar
import com.example.proff.presentation.components.ProffTabBar
import com.example.proff.presentation.components.SurveyItemCard
import com.example.proff.ui.theme.JostFontFamily
import com.example.proff.ui.theme.ProffBackground
import com.example.proff.ui.theme.ProffText
import org.koin.androidx.compose.koinViewModel

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.ui.graphics.Color
import com.example.proff.ui.theme.ProffPrimary
import com.example.proff.domain.model.SurveyItem
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import com.example.proff.ui.theme.ProffCardBorder
import com.example.proff.ui.theme.ProffCardSurface
import com.example.proff.ui.theme.ProffCardBackground

@Composable
fun SurveysScreen(
    viewModel: SurveysViewModel = koinViewModel()
) {
    val selectedTab by viewModel.selectedTab.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val isSearchActive by viewModel.isSearchActive.collectAsState()
    val surveys by viewModel.surveys.collectAsState()
    val showWizard by viewModel.showWizard.collectAsState()

    var selectedSurvey by remember { mutableStateOf<SurveyItem?>(null) }

    val tabs = listOf("Непройденные", "Пройденные")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ProffBackground)
            .padding(top = 8.dp, start = 16.dp, end = 16.dp)
    ) {
        // AppBar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Опросы",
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

        if (isSearchActive) {
            ProffSearchBar(
                query = searchQuery,
                onQueryChange = viewModel::onSearchQueryChanged,
                hint = "Поиск опросов",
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
            items(surveys, key = { it.id }) { item ->
                SurveyItemCard(
                    item = item,
                    modifier = Modifier.clickable { selectedSurvey = item }
                )
            }
        }
    }

    selectedSurvey?.let { survey ->
        SurveyDetailDialog(
            item = survey,
            onStartTest = {
                viewModel.startTest(survey.id.toInt())
                selectedSurvey = null
            },
            onDismiss = { selectedSurvey = null }
        )
    }

    if (showWizard) {
        TestWizardDialog(
            viewModel = viewModel,
            onDismiss = { viewModel.clearActiveTest() }
        )
    }
}

@Composable
fun SurveyDetailDialog(
    item: SurveyItem,
    onStartTest: () -> Unit,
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
                // Title
                Text(
                    text = item.title,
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

                // Status tag
                val statusText = if (item.isCompleted) "Пройден" else "Не пройден"
                val statusColor = if (item.isCompleted) Color(0xFF81C784) else Color(0xFFFFB74D)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(statusColor)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = statusText,
                        color = Color.White,
                        fontFamily = JostFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))

                // Description
                Text(
                    text = item.description,
                    color = ProffText,
                    fontFamily = JostFontFamily,
                    fontSize = 15.sp,
                    lineHeight = 20.sp
                )

                // Results if completed
                val results = item.result
                if (item.isCompleted && !results.isNullOrEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Результаты теста:",
                        color = ProffText,
                        fontFamily = JostFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    val maxVal = maxOf(results.values.maxOrNull() ?: 10, 10).toFloat()
                    val labels = mapOf(
                        "R" to "Реалистичный (R)",
                        "I" to "Интеллектуальный (I)",
                        "A" to "Художественный (A)",
                        "S" to "Социальный (S)",
                        "E" to "Предприимчивый (E)",
                        "C" to "Традиционный (C)"
                    )
                    val colors = mapOf(
                        "R" to Color(0xFFE57373),
                        "I" to Color(0xFF64B5F6),
                        "A" to Color(0xFFBA68C8),
                        "S" to Color(0xFF81C784),
                        "E" to Color(0xFFFFB74D),
                        "C" to Color(0xFFA1887F)
                    )

                    labels.forEach { (key, label) ->
                        val value = results[key] ?: 0
                        val progressColor = colors[key] ?: ProffPrimary
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = label,
                                    fontFamily = JostFontFamily,
                                    fontSize = 13.sp,
                                    color = ProffText
                                )
                                Text(
                                    text = "$value б.",
                                    fontFamily = JostFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = ProffText
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            LinearProgressIndicator(
                                progress = { value / maxVal },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = progressColor,
                                trackColor = Color(0xFFEDEDED)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Action Buttons
                if (item.isCompleted) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = ProffPrimary),
                        modifier = Modifier.align(Alignment.End),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Закрыть", color = Color.White, fontFamily = JostFontFamily)
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = ProffPrimary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Отмена", fontFamily = JostFontFamily)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = onStartTest,
                            colors = ButtonDefaults.buttonColors(containerColor = ProffPrimary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Начать тест", color = Color.White, fontFamily = JostFontFamily)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TestWizardDialog(
    viewModel: SurveysViewModel,
    onDismiss: () -> Unit
) {
    val activeTestDetail by viewModel.activeTestDetail.collectAsState()
    val currentQuestionIndex by viewModel.currentQuestionIndex.collectAsState()
    val selectedOptionIds by viewModel.selectedOptionIds.collectAsState()
    val isSubmitting by viewModel.isSubmitting.collectAsState()
    val testSubmitResult by viewModel.testSubmitResult.collectAsState()
    val error by viewModel.error.collectAsState()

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
                if (error != null) {
                    Text(
                        text = "Ошибка",
                        color = Color.Red,
                        fontFamily = JostFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = error ?: "",
                        color = ProffText,
                        fontFamily = JostFontFamily,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = ProffPrimary),
                        modifier = Modifier.align(Alignment.End),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Закрыть", color = Color.White, fontFamily = JostFontFamily)
                    }
                } else if (testSubmitResult != null) {
                    val results = testSubmitResult!!
                    Text(
                        text = "Тест пройден!",
                        color = ProffText,
                        fontFamily = JostFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Поздравляем! Вы успешно завершили тест. Ваши результаты:",
                        color = ProffText,
                        fontFamily = JostFontFamily,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    val maxVal = maxOf(results.values.maxOrNull() ?: 10, 10).toFloat()
                    val labels = mapOf(
                        "R" to "Реалистичный (R)",
                        "I" to "Интеллектуальный (I)",
                        "A" to "Художественный (A)",
                        "S" to "Социальный (S)",
                        "E" to "Предприимчивый (E)",
                        "C" to "Традиционный (C)"
                    )
                    val colors = mapOf(
                        "R" to Color(0xFFE57373),
                        "I" to Color(0xFF64B5F6),
                        "A" to Color(0xFFBA68C8),
                        "S" to Color(0xFF81C784),
                        "E" to Color(0xFFFFB74D),
                        "C" to Color(0xFFA1887F)
                    )

                    labels.forEach { (key, label) ->
                        val value = results[key] ?: 0
                        val progressColor = colors[key] ?: ProffPrimary
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = label,
                                    fontFamily = JostFontFamily,
                                    fontSize = 13.sp,
                                    color = ProffText
                                )
                                Text(
                                    text = "$value б.",
                                    fontFamily = JostFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = ProffText
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            LinearProgressIndicator(
                                progress = { value / maxVal },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = progressColor,
                                trackColor = Color(0xFFEDEDED)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = ProffPrimary),
                        modifier = Modifier.align(Alignment.End),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Закрыть", color = Color.White, fontFamily = JostFontFamily)
                    }
                } else if (isSubmitting) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(color = ProffPrimary)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Отправка результатов...",
                            fontFamily = JostFontFamily,
                            color = ProffText,
                            fontSize = 16.sp
                        )
                    }
                } else {
                    activeTestDetail?.let { detail ->
                        val questions = detail.questions
                        if (questions.isNotEmpty() && currentQuestionIndex in questions.indices) {
                            val currentQuestion = questions[currentQuestionIndex]
                            val selectedOptionId = selectedOptionIds[currentQuestion.id]

                            // Title & Close Button Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = detail.title,
                                    color = ProffText,
                                    fontFamily = JostFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close wizard",
                                    tint = ProffText,
                                    modifier = Modifier
                                        .clickable { onDismiss() }
                                        .padding(4.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))

                            // Question progress
                            val progress = (currentQuestionIndex + 1).toFloat() / questions.size
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Вопрос ${currentQuestionIndex + 1} из ${questions.size}",
                                    fontFamily = JostFontFamily,
                                    fontSize = 13.sp,
                                    color = ProffText,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = ProffPrimary,
                                trackColor = Color(0xFFEDEDED)
                            )
                            Spacer(modifier = Modifier.height(20.dp))

                            // Question text
                            Text(
                                text = currentQuestion.content,
                                color = ProffText,
                                fontFamily = JostFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 17.sp,
                                lineHeight = 22.sp
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            // Answer Options List
                            currentQuestion.options.forEach { option ->
                                val isSelected = selectedOptionId == option.id
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp)
                                        .clickable {
                                            viewModel.selectOption(
                                                currentQuestion.id,
                                                option.id
                                            )
                                        },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(
                                        width = 1.dp,
                                        color = if (isSelected) ProffPrimary else ProffCardBorder
                                    ),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSelected) ProffCardBackground else ProffCardSurface
                                    )
                                ) {
                                    Text(
                                        text = option.content,
                                        color = ProffText,
                                        fontFamily = JostFontFamily,
                                        fontSize = 15.sp,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            // Action buttons (Back / Next / Finish)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                // Back Button
                                if (currentQuestionIndex > 0) {
                                    Button(
                                        onClick = { viewModel.previousQuestion() },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color.Transparent,
                                            contentColor = ProffPrimary
                                        ),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("Назад", fontFamily = JostFontFamily)
                                    }
                                } else {
                                    Spacer(modifier = Modifier.width(1.dp))
                                }

                                val isLastQuestion = currentQuestionIndex == questions.size - 1
                                val nextButtonText = if (isLastQuestion) "Завершить" else "Далее"

                                Button(
                                    onClick = { viewModel.nextQuestion() },
                                    enabled = selectedOptionId != null,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ProffPrimary,
                                        disabledContainerColor = Color(0xFFE0E0E0),
                                        disabledContentColor = Color(0xFF9E9E9E)
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        text = nextButtonText,
                                        color = if (selectedOptionId != null) Color.White else Color(0xFF9E9E9E),
                                        fontFamily = JostFontFamily
                                    )
                                }
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = ProffPrimary)
                            }
                        }
                    } ?: run {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = ProffPrimary)
                        }
                    }
                }
            }
        }
    }
}
