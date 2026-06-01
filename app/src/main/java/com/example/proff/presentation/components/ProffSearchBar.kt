package com.example.proff.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proff.ui.theme.JostFontFamily
import com.example.proff.ui.theme.ProffPrimary
import com.example.proff.ui.theme.ProffSearchFocused
import com.example.proff.ui.theme.ProffSearchUnfocused
import com.example.proff.ui.theme.ProffText

@Composable
fun ProffSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    hint: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var focused by remember { mutableStateOf(false) }

    // Animate background color
    val bgAlpha by animateFloatAsState(
        targetValue = if (focused) 1f else 0f,
        animationSpec = tween(220),
        label = "search_bg"
    )
    val bgColor = if (focused) ProffSearchFocused else ProffSearchUnfocused

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp)
            .background(bgColor, RoundedCornerShape(28.dp))
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            singleLine = true,
            textStyle = TextStyle(
                color = ProffText,
                fontFamily = JostFontFamily,
                fontWeight = FontWeight.W600,
                fontSize = 16.sp
            ),
            cursorBrush = SolidColor(Color(0xFF6A1B9A)),
            modifier = Modifier
                .weight(1f)
                .onFocusChanged { focused = it.isFocused },
            decorationBox = { innerTextField ->
                if (query.isEmpty()) {
                    Text(
                        text = hint,
                        color = ProffPrimary,
                        fontFamily = JostFontFamily,
                        fontWeight = FontWeight.W600,
                        fontSize = 16.sp
                    )
                }
                innerTextField()
            }
        )

        Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "Close",
            tint = ProffPrimary.copy(alpha = if (focused) 1f else 0.4f),
            modifier = Modifier.clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClose
            )
        )
    }
}
