package com.example.proff.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proff.domain.model.User
import com.example.proff.domain.repository.AuthRepository
import com.example.proff.presentation.components.ProffCard
import com.example.proff.ui.theme.JostFontFamily
import com.example.proff.ui.theme.ProffBackground
import com.example.proff.ui.theme.ProffCardBackground
import com.example.proff.ui.theme.ProffPrimary
import com.example.proff.ui.theme.ProffText
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@Composable
fun ProfileScreen(
    onLogout: () -> Unit,
    authRepository: AuthRepository = koinInject()
) {
    val scope = rememberCoroutineScope()
    var user by remember { mutableStateOf<User?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        authRepository.getMyProfile()
            .onSuccess {
                user = it
                isLoading = false
            }
            .onFailure {
                error = it.localizedMessage ?: "Не удалось загрузить профиль"
                isLoading = false
            }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ProffBackground)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(color = ProffPrimary)
        } else if (error != null) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = error ?: "Ошибка",
                    color = Color.Red,
                    fontFamily = JostFontFamily,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        isLoading = true
                        error = null
                        scope.launch {
                            authRepository.getMyProfile()
                                .onSuccess {
                                    user = it
                                    isLoading = false
                                }
                                .onFailure {
                                    error = it.localizedMessage ?: "Не удалось загрузить профиль"
                                    isLoading = false
                                }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ProffPrimary),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Text("Повторить", color = Color.White, fontFamily = JostFontFamily, fontSize = 16.sp)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        scope.launch {
                            authRepository.logout()
                            onLogout()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = ProffPrimary),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Text("Выйти из аккаунта", fontFamily = JostFontFamily, fontSize = 16.sp)
                }
            }
        } else {
            val profileUser = user
            if (profileUser != null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Профиль",
                        color = ProffText,
                        fontFamily = JostFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 32.sp,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )

                    // User Info Card
                    ProffCard {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(CircleShape)
                                    .background(ProffCardBackground),
                                contentAlignment = Alignment.Center
                            ) {
                                val initial = (profileUser.name ?: profileUser.email).firstOrNull()?.uppercase() ?: ""
                                Text(
                                    text = initial,
                                    color = ProffText,
                                    fontFamily = JostFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 24.sp
                                )
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column {
                                Text(
                                    text = profileUser.name ?: "Пользователь",
                                    color = ProffText,
                                    fontFamily = JostFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp
                                )
                                Text(
                                    text = profileUser.email,
                                    color = Color.Gray,
                                    fontFamily = JostFontFamily,
                                    fontSize = 14.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                val roleText = when (profileUser.role) {
                                    "admin" -> "Администратор"
                                    "enterprise" -> "Организация"
                                    else -> "Студент / Школьник"
                                }
                                Text(
                                    text = roleText,
                                    color = ProffPrimary,
                                    fontFamily = JostFontFamily,
                                    fontWeight = FontWeight.W500,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // RIASEC Profile Card
                    val chars = profileUser.characteristics
                    if (chars != null && (chars.R > 0 || chars.I > 0 || chars.A > 0 || chars.S > 0 || chars.E > 0 || chars.C > 0)) {
                        ProffCard {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "Ваш тип личности (RIASEC)",
                                    color = ProffText,
                                    fontFamily = JostFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                                Spacer(modifier = Modifier.height(12.dp))

                                val maxVal = maxOf(chars.R, chars.I, chars.A, chars.S, chars.E, chars.C, 10).toFloat()

                                val riasecList = listOf(
                                    Triple("Реалистичный (R)", chars.R, Color(0xFFE57373)),
                                    Triple("Интеллектуальный (I)", chars.I, Color(0xFF64B5F6)),
                                    Triple("Художественный (A)", chars.A, Color(0xFFBA68C8)),
                                    Triple("Социальный (S)", chars.S, Color(0xFF81C784)),
                                    Triple("Предприимчивый (E)", chars.E, Color(0xFFFFB74D)),
                                    Triple("Офисный / Систематический (C)", chars.C, Color(0xFFA1887F))
                                )

                                riasecList.forEach { (label, value, progressColor) ->
                                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                        Row(
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = label,
                                                fontFamily = JostFontFamily,
                                                fontSize = 14.sp,
                                                color = ProffText
                                            )
                                            Text(
                                                text = "$value баллов",
                                                fontFamily = JostFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = ProffText
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        LinearProgressIndicator(
                                            progress = { value / maxVal },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(8.dp)
                                                .clip(RoundedCornerShape(4.dp)),
                                            color = progressColor,
                                            trackColor = ProffCardBackground
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // Enterprise Card (if user is enterprise)
                    val ent = profileUser.enterprise
                    if (profileUser.role == "enterprise" && ent != null) {
                        ProffCard {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "Информация о компании",
                                    color = ProffText,
                                    fontFamily = JostFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = ent.name,
                                    fontFamily = JostFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = ProffText
                                )
                                if (ent.description != null) {
                                    Text(
                                        text = ent.description,
                                        fontFamily = JostFontFamily,
                                        fontSize = 14.sp,
                                        color = Color.Gray,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }
                                if (ent.address != null) {
                                    Text(
                                        text = "Адрес: ${ent.address}",
                                        fontFamily = JostFontFamily,
                                        fontSize = 14.sp,
                                        color = ProffText,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }
                                if (ent.website != null) {
                                    Text(
                                        text = "Сайт: ${ent.website}",
                                        fontFamily = JostFontFamily,
                                        fontSize = 14.sp,
                                        color = ProffPrimary,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // Logout Button
                    Button(
                        onClick = {
                            scope.launch {
                                authRepository.logout()
                                onLogout()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ProffPrimary),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .padding(horizontal = 16.dp)
                    ) {
                        Text("Выйти из аккаунта", color = Color.White, fontFamily = JostFontFamily, fontSize = 16.sp)
                    }
                    
                    Spacer(modifier = Modifier.height(40.dp))
                }
            }
        }
    }
}
