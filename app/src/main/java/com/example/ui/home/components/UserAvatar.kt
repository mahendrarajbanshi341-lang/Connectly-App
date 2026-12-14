package com.example.ui.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.ui.theme.OnlineEmerald
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SkyPrimaryDark
import com.example.ui.theme.SkyPrimaryLight

@Composable
fun UserAvatar(
  displayName: String,
  avatarUrl: String?,
  modifier: Modifier = Modifier,
  size: Dp = 46.dp,
  showOnlineDot: Boolean = false,
  contentDescription: String? = null,
) {
  val initials = displayName
    .trim()
    .split(Regex("\\s+"))
    .filter { it.isNotEmpty() }
    .take(2)
    .joinToString("") { it.first().uppercaseChar().toString() }
    .ifBlank { "C" }

  Box(modifier = modifier.size(size)) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .clip(CircleShape)
        .background(
          Brush.linearGradient(
            colors = listOf(SkyPrimaryLight, SkyPrimaryDark)
          )
        )
        .border(1.5.dp, SkyContainer, CircleShape),
      contentAlignment = Alignment.Center,
    ) {
      if (!avatarUrl.isNullOrBlank()) {
        AsyncImage(
          model = avatarUrl,
          contentDescription = contentDescription ?: displayName,
          modifier = Modifier.fillMaxSize(),
          contentScale = ContentScale.Crop,
        )
      } else {
        Text(
          text = initials,
          style = MaterialTheme.typography.titleSmall.copy(
            fontWeight = FontWeight.Bold,
          ),
          color = PureWhite,
        )
      }
    }

    if (showOnlineDot) {
      Box(
        modifier = Modifier
          .align(Alignment.BottomEnd)
          .padding(1.dp)
          .size(12.dp)
          .clip(CircleShape)
          .background(PureWhite)
          .padding(2.dp)
          .clip(CircleShape)
          .background(OnlineEmerald)
      )
    }
  }
}
