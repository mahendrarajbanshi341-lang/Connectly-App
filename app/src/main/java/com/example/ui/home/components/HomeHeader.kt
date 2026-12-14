package com.example.ui.home.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.CardBorder
import com.example.ui.theme.InkSlate
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SkyPrimaryDark
import com.example.ui.theme.SkySurfaceTint
import com.example.ui.theme.SlateMuted

@Composable
fun HomeHeader(
  displayName: String,
  avatarUrl: String?,
  pendingRequestCount: Int,
  isPrototypeMode: Boolean,
  onNotificationClick: () -> Unit,
  onAvatarClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    color = PureWhite,
    shadowElevation = 0.dp,
  ) {
    Column {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = SkySurfaceTint,
            border = BorderStroke(1.dp, CardBorder),
          ) {
            Image(
              painter = painterResource(id = R.drawable.img_connectly_logo_1797244196351),
              contentDescription = stringResource(id = R.string.cd_connectly_logo),
              modifier = Modifier
                .size(40.dp)
                .padding(4.dp)
                .clip(RoundedCornerShape(10.dp)),
              contentScale = ContentScale.Crop,
            )
          }

          Column {
            Text(
              text = stringResource(id = R.string.app_name),
              style = MaterialTheme.typography.titleLarge,
              color = InkSlate,
            )
            Text(
              text = if (isPrototypeMode) "Visual Prototype" else "Private Messaging",
              style = MaterialTheme.typography.labelSmall,
              color = SlateMuted,
            )
          }
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            IconButton(
              onClick = onNotificationClick,
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(CircleShape)
                .background(SkySurfaceTint)
                .testTag("notifications_button"),
            ) {
              Icon(
                imageVector = if (pendingRequestCount > 0) {
                  Icons.Filled.Notifications
                } else {
                  Icons.Outlined.Notifications
                },
                contentDescription = stringResource(id = R.string.cd_notifications),
                tint = if (pendingRequestCount > 0) SkyPrimaryDark else SlateMuted,
              )
            }

            androidx.compose.animation.AnimatedVisibility(
              visible = pendingRequestCount > 0,
              enter = scaleIn(),
              exit = scaleOut(),
              modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 4.dp, end = 4.dp),
            ) {
              Box(
                modifier = Modifier
                  .size(18.dp)
                  .clip(CircleShape)
                  .background(SkyPrimary),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = if (pendingRequestCount > 9) "9+" else pendingRequestCount.toString(),
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  color = PureWhite,
                )
              }
            }
          }

          Spacer(modifier = Modifier.width(2.dp))

          Box(
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .clip(CircleShape)
              .clickable(onClick = onAvatarClick)
              .testTag("header_avatar_button"),
            contentAlignment = Alignment.Center,
          ) {
            UserAvatar(
              displayName = displayName,
              avatarUrl = avatarUrl,
              size = 42.dp,
              showOnlineDot = true,
              contentDescription = stringResource(id = R.string.cd_profile_avatar),
            )
          }
        }
      }
    }
  }
}
