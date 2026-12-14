package com.example.ui.home.components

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
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.FriendRequest
import com.example.data.FriendSearchResult
import com.example.ui.home.ConnectlyHomeUiState
import com.example.ui.theme.CardBorder
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.InkSlate
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.SkyOnContainer
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SkyPrimaryDark
import com.example.ui.theme.SkySurfaceTint
import com.example.ui.theme.SlateMuted

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddFriendBottomSheet(
  uiState: ConnectlyHomeUiState,
  onDismiss: () -> Unit,
  onQueryChange: (String) -> Unit,
  onSearchSubmit: () -> Unit,
  onClearSearch: () -> Unit,
  onSendRequest: (FriendSearchResult) -> Unit,
  onCopyInviteLink: () -> Unit,
  onShareInviteLink: () -> Unit,
) {
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = PureWhite,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = SkyContainer,
        ) {
          Icon(
            imageVector = Icons.Rounded.PersonAdd,
            contentDescription = null,
            tint = SkyOnContainer,
            modifier = Modifier
              .padding(8.dp)
              .size(22.dp),
          )
        }
        Column {
          Text(
            text = stringResource(id = R.string.add_friend_button),
            style = MaterialTheme.typography.titleLarge,
            color = InkSlate,
          )
          Text(
            text = "Connect using a Friend ID or temporary link",
            style = MaterialTheme.typography.bodySmall,
            color = SlateMuted,
          )
        }
      }

      FriendSearchSection(
        query = uiState.searchQuery,
        isSearching = uiState.isSearching,
        searchResult = uiState.searchResult,
        searchFeedback = uiState.searchFeedback,
        isPrototypeMode = uiState.isPrototypeMode,
        onQueryChange = onQueryChange,
        onSearchSubmit = onSearchSubmit,
        onClearSearch = onClearSearch,
        onSendRequest = onSendRequest,
      )

      HorizontalDivider(color = CardBorder)

      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = SkySurfaceTint,
        border = BorderStroke(1.dp, CardBorder),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Link,
              contentDescription = null,
              tint = SkyPrimaryDark,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = stringResource(id = R.string.share_invite_link_title),
              style = MaterialTheme.typography.titleSmall,
              color = InkSlate,
            )
          }

          Surface(
            shape = RoundedCornerShape(12.dp),
            color = PureWhite,
            border = BorderStroke(1.dp, CardBorder),
          ) {
            Text(
              text = uiState.inviteLink,
              style = MaterialTheme.typography.bodySmall,
              color = SkyOnContainer,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            OutlinedButton(
              onClick = onCopyInviteLink,
              modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("copy_invite_link_button"),
              shape = RoundedCornerShape(14.dp),
              border = BorderStroke(1.dp, SkyPrimary.copy(alpha = 0.4f)),
            ) {
              Icon(
                imageVector = Icons.Rounded.ContentCopy,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(text = stringResource(id = R.string.copy_invite_link))
            }

            Button(
              onClick = onShareInviteLink,
              modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("share_invite_link_button"),
              shape = RoundedCornerShape(14.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = SkyPrimary,
                contentColor = PureWhite,
              ),
            ) {
              Icon(
                imageVector = Icons.Rounded.Share,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(text = stringResource(id = R.string.share_invite_link))
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsBottomSheet(
  incomingRequests: List<FriendRequest>,
  actionInProgress: Boolean,
  onAccept: (FriendRequest) -> Unit,
  onDecline: (FriendRequest) -> Unit,
  onDismiss: () -> Unit,
) {
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = PureWhite,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = stringResource(id = R.string.pending_requests_title),
        style = MaterialTheme.typography.titleLarge,
        color = InkSlate,
      )

      if (incomingRequests.isEmpty()) {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(20.dp),
          color = SkySurfaceTint,
          border = BorderStroke(1.dp, CardBorder),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Icon(
              imageVector = Icons.Rounded.NotificationsNone,
              contentDescription = null,
              tint = SkyPrimary,
              modifier = Modifier.size(34.dp),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = "All caught up",
              style = MaterialTheme.typography.titleMedium,
              color = InkSlate,
            )
            Text(
              text = "New friend requests will appear here.",
              style = MaterialTheme.typography.bodySmall,
              color = SlateMuted,
            )
          }
        }
      } else {
        incomingRequests.forEach { req ->
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = SkySurfaceTint,
            border = BorderStroke(1.dp, CardBorder),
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
                  displayName = req.fromName,
                  avatarUrl = req.fromAvatarUrl,
                  size = 44.dp,
                )
                Column {
                  Text(
                    text = req.fromName,
                    style = MaterialTheme.typography.titleSmall,
                    color = InkSlate,
                  )
                  Text(
                    text = "Wants to connect • ${req.fromFriendId}",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateMuted,
                  )
                }
              }

              Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(
                  onClick = { onDecline(req) },
                  enabled = !actionInProgress,
                  shape = RoundedCornerShape(12.dp),
                  contentPadding = PaddingValues(horizontal = 10.dp),
                ) {
                  Text(stringResource(id = R.string.decline_action))
                }
                Button(
                  onClick = { onAccept(req) },
                  enabled = !actionInProgress,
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
                  Text(stringResource(id = R.string.accept_action))
                }
              }
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileQuickBottomSheet(
  uiState: ConnectlyHomeUiState,
  onCopyFriendId: () -> Unit,
  onShareInviteLink: () -> Unit,
  onSignOut: () -> Unit,
  onConnectAccount: () -> Unit,
  onDismiss: () -> Unit,
) {
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = PureWhite,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      UserAvatar(
        displayName = uiState.displayName,
        avatarUrl = uiState.avatarUrl,
        size = 72.dp,
        showOnlineDot = true,
      )

      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
          text = uiState.displayName,
          style = MaterialTheme.typography.titleLarge,
          color = InkSlate,
        )
        Text(
          text = if (uiState.isPrototypeMode) {
            "Prototype Mode (email hidden)"
          } else {
            "Signed in with Google • Email private"
          },
          style = MaterialTheme.typography.bodySmall,
          color = SlateMuted,
        )
      }

      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = SkySurfaceTint,
        border = BorderStroke(1.dp, CardBorder),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column {
            Text(
              text = stringResource(id = R.string.your_friend_id_label),
              style = MaterialTheme.typography.labelSmall,
              color = SlateMuted,
            )
            Text(
              text = uiState.friendId,
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = SkyOnContainer,
            )
          }
          OutlinedButton(
            onClick = onCopyFriendId,
            shape = RoundedCornerShape(12.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.ContentCopy,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Copy")
          }
        }
      }

      Button(
        onClick = onShareInviteLink,
        modifier = Modifier
          .fillMaxWidth()
          .height(48.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = SkyPrimary,
          contentColor = PureWhite,
        ),
      ) {
        Icon(
          imageVector = Icons.Rounded.Share,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(stringResource(id = R.string.share_invite_link_title))
      }

      if (uiState.isPrototypeMode) {
        OutlinedButton(
          onClick = onConnectAccount,
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("sheet_connect_google_button"),
          shape = RoundedCornerShape(14.dp),
        ) {
          Text(stringResource(id = R.string.sign_in_with_google))
        }
      } else {
        OutlinedButton(
          onClick = onSignOut,
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("sign_out_button"),
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, ErrorCoral.copy(alpha = 0.4f)),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorCoral),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.Logout,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(stringResource(id = R.string.sign_out_action))
        }
      }
    }
  }
}
