package com.example.ui.home.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ChatPreviewItem
import com.example.ui.theme.CardBorder
import com.example.ui.theme.InkSlate
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SkyPrimaryDark
import com.example.ui.theme.SkySurfaceTint
import com.example.ui.theme.SlateMuted

@Composable
fun RecentChatsSection(
  chats: List<ChatPreviewItem>,
  onChatClick: (ChatPreviewItem) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = stringResource(id = R.string.recent_chats_title),
        style = MaterialTheme.typography.titleMedium,
        color = InkSlate,
      )
      Text(
        text = "${chats.size} connected",
        style = MaterialTheme.typography.labelMedium,
        color = SlateMuted,
      )
    }

    if (chats.isEmpty()) {
      EmptyChatsCard()
    } else {
      chats.forEach { chat ->
        RecentChatCard(
          chat = chat,
          onClick = { onChatClick(chat) },
        )
      }
    }
  }
}

@Composable
private fun RecentChatCard(
  chat: ChatPreviewItem,
  onClick: () -> Unit,
) {
  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(20.dp))
      .clickable(onClick = onClick)
      .testTag("chat_item_${chat.conversationId}"),
    shape = RoundedCornerShape(20.dp),
    color = PureWhite,
    border = BorderStroke(1.dp, CardBorder),
    shadowElevation = 1.dp,
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 13.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      UserAvatar(
        displayName = chat.friendName,
        avatarUrl = chat.avatarUrl,
        size = 50.dp,
        showOnlineDot = chat.online,
      )

      Spacer(modifier = Modifier.width(12.dp))

      Column(modifier = Modifier.weight(1f)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = chat.friendName,
            style = MaterialTheme.typography.titleMedium,
            color = InkSlate,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = chat.timestampLabel,
            style = MaterialTheme.typography.labelSmall,
            color = if (chat.unreadCount > 0) SkyPrimaryDark else SlateMuted,
          )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = chat.lastMessage,
            style = MaterialTheme.typography.bodyMedium,
            color = if (chat.unreadCount > 0) InkSlate else SlateMuted,
            fontWeight = if (chat.unreadCount > 0) FontWeight.Medium else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )

          if (chat.unreadCount > 0) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
              modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(SkyPrimary),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = chat.unreadCount.toString(),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = PureWhite,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun EmptyChatsCard() {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(24.dp),
    color = PureWhite,
    border = BorderStroke(1.dp, CardBorder),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 24.dp, vertical = 28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Image(
        painter = painterResource(id = R.drawable.img_empty_chats_1797244198687),
        contentDescription = stringResource(id = R.string.cd_empty_chats_art),
        modifier = Modifier
          .height(140.dp)
          .clip(RoundedCornerShape(18.dp))
          .background(SkySurfaceTint),
        contentScale = ContentScale.Fit,
      )
      Spacer(modifier = Modifier.height(14.dp))
      Text(
        text = stringResource(id = R.string.empty_chats_title),
        style = MaterialTheme.typography.titleMedium,
        color = InkSlate,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = stringResource(id = R.string.empty_chats_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = SlateMuted,
        textAlign = TextAlign.Center,
      )
    }
  }
}
