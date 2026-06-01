package com.example.proff.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.proff.ui.theme.JostFontFamily
import com.example.proff.ui.theme.ProffCardBackground
import com.example.proff.ui.theme.ProffTabInactive
import com.example.proff.ui.theme.ProffText

@Composable
fun ProffTabBar(
    tabs: List<String>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (tabs.isEmpty()) return

    // Animate slider 0..1 across all tabs
    val sliderFraction by animateFloatAsState(
        targetValue = if (tabs.size <= 1) 0f else selectedIndex.toFloat() / (tabs.size - 1),
        animationSpec = tween(durationMillis = 250),
        label = "tab_slider"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp)
            .clip(RoundedCornerShape(30.dp))
            .background(ProffCardBackground)
            .padding(4.dp)
    ) {
        val totalWidth = maxWidth
        val tabWidth = totalWidth / tabs.size
        val sliderOffset = tabWidth * sliderFraction * (tabs.size - 1)

        // Animated white pill sliding behind the tabs
        Box(
            modifier = Modifier
                .offset(x = sliderOffset)
                .width(tabWidth)
                .fillMaxHeight()
                .clip(RoundedCornerShape(30.dp))
                .background(Color.White)
        )

        // Tab labels row on top
        Row(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
            tabs.forEachIndexed { index, title ->
                val isActive = selectedIndex == index
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onTabSelected(index) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        color = if (isActive) ProffText else ProffTabInactive,
                        fontFamily = JostFontFamily,
                        fontWeight = if (isActive) FontWeight.W600 else FontWeight.W500,
                    )
                }
            }
        }
    }
}
