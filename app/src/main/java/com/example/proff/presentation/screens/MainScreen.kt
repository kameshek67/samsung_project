package com.example.proff.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.proff.presentation.components.BottomNavItem
import com.example.proff.presentation.components.ProffBottomNavigationBar
import com.example.proff.ui.theme.ProffBackground

@Composable
fun MainScreen(
    onLogout: () -> Unit
) {
    // Start on Feed (index 1) like Flutter: currentIndex = 1
    var currentIndex by rememberSaveable { mutableIntStateOf(1) }

    val bottomNavItems = listOf(
        BottomNavItem("Опросы", Icons.Filled.List),
        BottomNavItem("Лента", Icons.Filled.Home),
        BottomNavItem("Профиль", Icons.Filled.AccountCircle)
    )

    Scaffold(
        bottomBar = {
            ProffBottomNavigationBar(
                items = bottomNavItems,
                currentIndex = currentIndex,
                onItemSelected = { currentIndex = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(bottom = 24.dp, start = 16.dp, end = 16.dp)
            )
        },
        containerColor = ProffBackground
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ProffBackground)
                .padding(innerPadding)
        ) {
            when (currentIndex) {
                0 -> SurveysScreen()
                1 -> FeedScreen()
                2 -> ProfileScreen(onLogout = onLogout)
            }
        }
    }
}
