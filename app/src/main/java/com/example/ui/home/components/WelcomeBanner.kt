package com.example.ui.home.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.CardBorder
import com.example.ui.theme.InkSlate
import com.example.ui.theme.OnlineEmerald
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.SkyOnContainer
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SkyPrimaryDark
import com.example.ui.theme.SkySurfaceTint
import com.example.ui.theme.SlateSecondary

@Composable
fun WelcomeBanner(
  firstName: String,
  friendId: String,
  isPrototypeMode: Boolean,
  isFirebaseConfigured: Boolean,
  onCopyFriendId: () -> Unit,
  onConnectAccountClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(24.dp),
    color = PureWhite,
    border = BorderStroke(1.dp, CardBorder),
    shadowElevation = 1.dp,
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .background(
          Brush.linearGradient(
            colors = listOf(PureWhite, SkySurfaceTint)
          )
        )
        .padding(18.dp),
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Top,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Hi, $firstName",
              style = MaterialTheme.typography.headlineMedium,
              color = InkSlate,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = stringResource(id = R.string.welcome_subtitle),
              style = MaterialTheme.typography.bodyMedium,
              color = SlateSecondary,
            )
          }

          Surface(
            shape = RoundedCornerShape(14.dp),
            color = SkyContainer,
            modifier = Modifier
              .clip(RoundedCornerShape(14.dp))
              .clickable(onClick = onCopyFriendId)
              .testTag("copy_friend_id_chip"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = friendId,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = SkyOnContainer,
              )
              Icon(
                imageVector = Icons.Rounded.ContentCopy,
                contentDescription = "Copy your Friend ID",
                tint = SkyOnContainer,
                modifier = Modifier.size(14.dp),
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Honest Firebase / Prototype status pill
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = if (!isFirebaseConfigured) {
            PendingAmber.copy(alpha = 0.12f)
          } else {
            PureWhite.copy(alpha = 0.9f)
          },
          border = BorderStroke(
            1.dp,
            if (!isFirebaseConfigured) PendingAmber.copy(alpha = 0.35f) else CardBorder,
          ),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.weight(1f),
            ) {
              Icon(
                imageVector = when {
                  !isFirebaseConfigured -> Icons.Rounded.CloudOff
                  isPrototypeMode -> Icons.Rounded.Info
                  else -> Icons.Rounded.CheckCircle
                },
                contentDescription = null,
                tint = when {
                  !isFirebaseConfigured -> PendingAmber
                  isPrototypeMode -> SkyPrimary
                  else -> OnlineEmerald
                },
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = when {
                  !isFirebaseConfigured -> stringResource(id = R.string.firebase_setup_needed_badge)
                  isPrototypeMode -> stringResource(id = R.string.prototype_badge)
                  else -> stringResource(id = R.string.firebase_connected_badge)
                },
                style = MaterialTheme.typography.labelMedium,
                color = InkSlate,
              )
            }

            if (isPrototypeMode) {
              Spacer(modifier = Modifier.width(6.dp))
              TextButton(
                onClick = onConnectAccountClick,
                modifier = Modifier.testTag("prototype_connect_button"),
              ) {
                Text(
                  text = stringResource(id = R.string.prototype_sign_in_cta),
                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                  color = SkyPrimaryDark,
                )
              }
            }
          }
        }
      }
    }
  }
}
