package com.example.ui.home.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.FriendRequest
import com.example.ui.theme.CardBorder
import com.example.ui.theme.InkSlate
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.SkyOnContainer
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SkyPrimaryDark
import com.example.ui.theme.SkySurfaceTint
import com.example.ui.theme.SlateMuted

@Composable
fun AddFriendAndRequestsSection(
  incomingRequests: List<FriendRequest>,
  outgoingRequests: List<FriendRequest>,
  actionInProgress: Boolean,
  onAddFriendClick: () -> Unit,
  onShareInviteClick: () -> Unit,
  onAcceptRequest: (FriendRequest) -> Unit,
  onRejectRequest: (FriendRequest) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Button(
        onClick = onAddFriendClick,
        modifier = Modifier
          .weight(1f)
          .height(54.dp)
          .testTag("add_friend_button"),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = SkyPrimary,
          contentColor = PureWhite,
        ),
        elevation = ButtonDefaults.buttonElevation(
          defaultElevation = 3.dp,
          pressedElevation = 1.dp,
        ),
      ) {
        Icon(
          imageVector = Icons.Rounded.PersonAdd,
          contentDescription = null,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = stringResource(id = R.string.add_friend_button),
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
        )
      }

      OutlinedButton(
        onClick = onShareInviteClick,
        modifier = Modifier
          .height(54.dp)
          .testTag("share_invite_quick_button"),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.2.dp, SkyPrimary.copy(alpha = 0.35f)),
        colors = ButtonDefaults.outlinedButtonColors(
          containerColor = PureWhite,
          contentColor = SkyPrimaryDark,
        ),
        contentPadding = PaddingValues(horizontal = 16.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Share,
          contentDescription = stringResource(id = R.string.share_invite_link),
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = "Invite",
          style = MaterialTheme.typography.labelLarge,
        )
      }
    }

    AnimatedVisibility(
      visible = incomingRequests.isNotEmpty() || outgoingRequests.isNotEmpty(),
      enter = fadeIn() + expandVertically(),
      exit = fadeOut() + shrinkVertically(),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = stringResource(id = R.string.pending_requests_title),
            style = MaterialTheme.typography.titleMedium,
            color = InkSlate,
          )
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = SkyContainer,
          ) {
            Text(
              text = "${incomingRequests.size + outgoingRequests.size}",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              color = SkyOnContainer,
              modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
            )
          }
        }

        incomingRequests.forEach { request ->
          PendingIncomingRequestCard(
            request = request,
            enabled = !actionInProgress,
            onAccept = { onAcceptRequest(request) },
            onDecline = { onRejectRequest(request) },
          )
        }

        outgoingRequests.forEach { request ->
          PendingOutgoingRequestCard(
            request = request,
            enabled = !actionInProgress,
            onCancel = { onRejectRequest(request) },
          )
        }
      }
    }
  }
}

@Composable
private fun PendingIncomingRequestCard(
  request: FriendRequest,
  enabled: Boolean,
  onAccept: () -> Unit,
  onDecline: () -> Unit,
) {
  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("incoming_request_${request.id}"),
    shape = RoundedCornerShape(20.dp),
    color = PureWhite,
    border = BorderStroke(1.dp, CardBorder),
    shadowElevation = 1.dp,
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.weight(1f),
      ) {
        UserAvatar(
          displayName = request.fromName,
          avatarUrl = request.fromAvatarUrl,
          size = 44.dp,
        )
        Column {
          Text(
            text = request.fromName,
            style = MaterialTheme.typography.titleSmall,
            color = InkSlate,
          )
          Text(
            text = "ID: ${request.fromFriendId}",
            style = MaterialTheme.typography.bodySmall,
            color = SlateMuted,
          )
        }
      }

      Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedButton(
          onClick = onDecline,
          enabled = enabled,
          modifier = Modifier
            .height(40.dp)
            .testTag("decline_request_${request.id}"),
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, CardBorder),
          contentPadding = PaddingValues(horizontal = 10.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = stringResource(id = R.string.decline_action),
            tint = SlateMuted,
            modifier = Modifier.size(16.dp),
          )
        }

        Button(
          onClick = onAccept,
          enabled = enabled,
          modifier = Modifier
            .height(40.dp)
            .testTag("accept_request_${request.id}"),
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = SkyPrimary,
            contentColor = PureWhite,
          ),
          contentPadding = PaddingValues(horizontal = 12.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Check,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = stringResource(id = R.string.accept_action),
            style = MaterialTheme.typography.labelMedium,
          )
        }
      }
    }
  }
}

@Composable
private fun PendingOutgoingRequestCard(
  request: FriendRequest,
  enabled: Boolean,
  onCancel: () -> Unit,
) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    color = SkySurfaceTint,
    border = BorderStroke(1.dp, CardBorder),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.weight(1f),
      ) {
        UserAvatar(
          displayName = request.toName,
          avatarUrl = request.toAvatarUrl,
          size = 36.dp,
        )
        Column {
          Text(
            text = "Sent to ${request.toName}",
            style = MaterialTheme.typography.titleSmall,
            color = InkSlate,
          )
          Text(
            text = "Pending • ${request.toFriendId}",
            style = MaterialTheme.typography.bodySmall,
            color = SlateMuted,
          )
        }
      }

      TextButton(
        onClick = onCancel,
        enabled = enabled,
      ) {
        Text(
          text = "Cancel",
          style = MaterialTheme.typography.labelMedium,
          color = SlateMuted,
        )
      }
    }
  }
}
