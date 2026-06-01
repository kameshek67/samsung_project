package com.example.proff.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proff.ui.theme.JostFontFamily
import com.example.proff.ui.theme.ProffNavBackground
import com.example.proff.ui.theme.ProffNavUnselected
import com.example.proff.ui.theme.ProffPrimary

data class BottomNavItem(
    val title: String,
    val icon: ImageVector
)

@Composable
fun ProffBottomNavigationBar(
    items: List<BottomNavItem>,
    currentIndex: Int,
    onItemSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(70.dp)
            .background(ProffNavBackground, RoundedCornerShape(40.dp)),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEachIndexed { index, item ->
            val isSelected = currentIndex == index
            ProffNavItem(
                item = item,
                isSelected = isSelected,
                onTap = { onItemSelected(index) }
            )
        }
    }
}

@Composable
private fun ProffNavItem(
    item: BottomNavItem,
    isSelected: Boolean,
    onTap: () -> Unit
) {
    val iconColor = if (isSelected) ProffPrimary else ProffNavUnselected

    val horizontalPadding by animateDpAsState(
        targetValue = if (isSelected) 20.dp else 8.dp,
        animationSpec = tween(200),
        label = "horizontal_padding"
    )

    Row(
        modifier = Modifier
            .then(
                if (isSelected) Modifier
                    .border(2.dp, ProffPrimary, RoundedCornerShape(30.dp))
                else Modifier
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onTap
            )
            .padding(horizontal = horizontalPadding, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = item.title,
            tint = iconColor,
            modifier = Modifier.height(28.dp)
        )

        AnimatedVisibility(
            visible = isSelected,
            enter = fadeIn(animationSpec = tween(220)) +
                    slideInHorizontally(
                        animationSpec = tween(220),
                        initialOffsetX = { it / 2 }
                    )
        ) {
            Text(
                text = item.title,
                color = ProffPrimary,
                fontFamily = JostFontFamily,
                fontWeight = FontWeight.W600,
                fontSize = 16.sp,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
}
