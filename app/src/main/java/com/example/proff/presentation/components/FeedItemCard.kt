package com.example.proff.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.proff.domain.model.FeedItem
import com.example.proff.domain.model.FeedItemType
import com.example.proff.ui.theme.JostFontFamily
import com.example.proff.ui.theme.ProffCardBackground
import com.example.proff.ui.theme.ProffCardBorder
import com.example.proff.ui.theme.ProffCardSurface
import com.example.proff.ui.theme.ProffText

/**
 * Card container — white background, border #CAC4D0, 16dp corners
 * Matches Flutter card.dart
 */
@Composable
fun ProffCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(ProffCardSurface)
            .border(1.dp, ProffCardBorder, RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        content()
    }
}

@Composable
fun FeedItemCard(
    item: FeedItem,
    modifier: Modifier = Modifier
) {
    when (item.type) {
        FeedItemType.STUDY -> StudyCard(item, modifier)
        FeedItemType.PROFESSION -> ProfessionCard(item, modifier)
        FeedItemType.NEWS -> NewsCard(item, modifier)
    }
}

/** Study card: CircleAvatar + name + description */
@Composable
private fun StudyCard(item: FeedItem, modifier: Modifier = Modifier) {
    ProffCard(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Circle avatar with first letter — matches Flutter CircleAvatar
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(ProffCardBackground),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = item.name.firstOrNull()?.uppercase() ?: "",
                    color = ProffText,
                    fontFamily = JostFontFamily,
                    fontWeight = FontWeight.W500,
                    fontSize = MaterialTheme.typography.titleLarge.fontSize
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = item.name,
                    color = ProffText,
                    fontFamily = JostFontFamily,
                    fontWeight = FontWeight.W600,
                    fontSize = MaterialTheme.typography.titleMedium.fontSize
                )
                if (item.description != null) {
                    Text(
                        text = item.description,
                        color = ProffText,
                        fontFamily = JostFontFamily,
                        fontWeight = FontWeight.W600
                    )
                }
            }
        }
    }
}

/** Profession card: text left, image right clipped to 80dp height, no inner padding */
@Composable
private fun ProfessionCard(item: FeedItem, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(80.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(ProffCardSurface)
            .border(1.dp, ProffCardBorder, RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(8.dp)
            ) {
                Text(
                    text = item.name,
                    color = ProffText,
                    fontFamily = JostFontFamily,
                    fontWeight = FontWeight.W600,
                    fontSize = MaterialTheme.typography.titleMedium.fontSize
                )
                if (item.description != null) {
                    Text(
                        text = item.description,
                        color = ProffText,
                        fontFamily = JostFontFamily,
                        fontWeight = FontWeight.W600
                    )
                }
            }
            if (item.imageSrc != null) {
                AsyncImage(
                    model = item.imageSrc,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(100.dp)
                        .clip(
                            RoundedCornerShape(
                                topEnd = 16.dp,
                                bottomEnd = 16.dp
                            )
                        )
                )
            }
        }
    }
}

/** News card: full-width image top, title (large), description below */
@Composable
private fun NewsCard(item: FeedItem, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(ProffCardSurface)
            .border(1.dp, ProffCardBorder, RoundedCornerShape(16.dp))
    ) {
        Column {
            if (item.imageSrc != null) {
                AsyncImage(
                    model = item.imageSrc,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                )
            }
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Text(
                    text = item.name,
                    color = ProffText,
                    fontFamily = JostFontFamily,
                    fontWeight = FontWeight.W500,
                    fontSize = MaterialTheme.typography.titleLarge.fontSize
                )
                Spacer(modifier = Modifier.height(4.dp))
                if (item.description != null) {
                    Text(
                        text = item.description,
                        color = ProffText,
                        fontFamily = JostFontFamily,
                        fontWeight = FontWeight.W600
                    )
                }
            }
        }
    }
}
