package com.example.ui.home.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ConnectionRelation
import com.example.data.FriendSearchResult
import com.example.ui.theme.CardBorder
import com.example.ui.theme.InkSlate
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.SkyOnContainer
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SkyPrimaryDark
import com.example.ui.theme.SkySurfaceTint
import com.example.ui.theme.SlateHint
import com.example.ui.theme.SlateMuted

@Composable
fun FriendSearchSection(
  query: String,
  isSearching: Boolean,
  searchResult: FriendSearchResult?,
  searchFeedback: String?,
  isPrototypeMode: Boolean,
  onQueryChange: (String) -> Unit,
  onSearchSubmit: () -> Unit,
  onClearSearch: () -> Unit,
  onSendRequest: (FriendSearchResult) -> Unit,
  modifier: Modifier = Modifier,
) {
  val keyboardController = LocalSoftwareKeyboardController.current

  Column(modifier = modifier.fillMaxWidth()) {
    OutlinedTextField(
      value = query,
      onValueChange = onQueryChange,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("friend_search_input"),
      placeholder = {
        Text(
          text = stringResource(id = R.string.search_friends_placeholder),
          style = MaterialTheme.typography.bodyMedium,
          color = SlateHint,
        )
      },
      leadingIcon = {
        Icon(
          imageVector = Icons.Rounded.Search,
          contentDescription = null,
          tint = SkyPrimaryDark,
        )
      },
      trailingIcon = {
        Row(verticalAlignment = Alignment.CenterVertically) {
          if (query.isNotEmpty()) {
            IconButton(
              onClick = onClearSearch,
              modifier = Modifier.testTag("clear_search_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = stringResource(id = R.string.cd_clear_search),
                tint = SlateMuted,
              )
            }
          }
          if (isSearching) {
            CircularProgressIndicator(
              modifier = Modifier
                .padding(end = 12.dp)
                .size(18.dp),
              color = SkyPrimary,
              strokeWidth = 2.dp,
            )
          } else if (query.isNotBlank()) {
            Surface(
              modifier = Modifier
                .padding(end = 8.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable {
                  keyboardController?.hide()
                  onSearchSubmit()
                }
                .testTag("search_submit_button"),
              color = SkyContainer,
              shape = RoundedCornerShape(12.dp),
            ) {
              Text(
                text = "Find",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = SkyOnContainer,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
              )
            }
          }
        }
      },
      singleLine = true,
      shape = RoundedCornerShape(20.dp),
      colors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = PureWhite,
        unfocusedContainerColor = PureWhite,
        focusedBorderColor = SkyPrimary,
        unfocusedBorderColor = CardBorder,
        cursorColor = SkyPrimary,
        focusedTextColor = InkSlate,
        unfocusedTextColor = InkSlate,
      ),
      keyboardOptions = KeyboardOptions(
        capitalization = KeyboardCapitalization.Characters,
        imeAction = ImeAction.Search,
      ),
      keyboardActions = KeyboardActions(
        onSearch = {
          keyboardController?.hide()
          onSearchSubmit()
        }
      ),
    )

    if (isPrototypeMode && searchResult == null && query.isEmpty()) {
      Spacer(modifier = Modifier.height(8.dp))
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = "Try sample ID:",
          style = MaterialTheme.typography.labelSmall,
          color = SlateMuted,
        )
        listOf("CONN-2044", "CONN-7412").forEach { sampleId ->
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = SkySurfaceTint,
            border = BorderStroke(1.dp, CardBorder),
            modifier = Modifier
              .clip(RoundedCornerShape(10.dp))
              .clickable {
                onQueryChange(sampleId)
                onSearchSubmit()
              },
          ) {
            Text(
              text = sampleId,
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
              color = SkyPrimaryDark,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            )
          }
        }
      }
    }

    AnimatedVisibility(
      visible = searchResult != null,
      enter = fadeIn() + expandVertically(),
      exit = fadeOut() + shrinkVertically(),
    ) {
      searchResult?.let { result ->
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp)
            .testTag("search_result_card"),
          shape = RoundedCornerShape(20.dp),
          color = PureWhite,
          border = BorderStroke(1.dp, SkyPrimary.copy(alpha = 0.25f)),
          shadowElevation = 2.dp,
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
                displayName = result.displayName,
                avatarUrl = result.avatarUrl,
                size = 46.dp,
              )
              Column {
                Text(
                  text = result.displayName,
                  style = MaterialTheme.typography.titleMedium,
                  color = InkSlate,
                )
                Text(
                  text = "ID: ${result.friendId}",
                  style = MaterialTheme.typography.bodySmall,
                  color = SlateMuted,
                )
              }
            }

            Spacer(modifier = Modifier.width(8.dp))

            when (result.relation) {
              ConnectionRelation.NONE -> {
                Button(
                  onClick = { onSendRequest(result) },
                  shape = RoundedCornerShape(14.dp),
                  colors = ButtonDefaults.buttonColors(
                    containerColor = SkyPrimary,
                    contentColor = PureWhite,
                  ),
                  contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                  modifier = Modifier.testTag("search_send_request_button"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.PersonAdd,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = stringResource(id = R.string.send_request_action),
                    style = MaterialTheme.typography.labelMedium,
                  )
                }
              }
              ConnectionRelation.OUTGOING_PENDING -> {
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = SkySurfaceTint,
                  border = BorderStroke(1.dp, CardBorder),
                ) {
                  Text(
                    text = stringResource(id = R.string.request_sent_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = SkyPrimaryDark,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                  )
                }
              }
              ConnectionRelation.INCOMING_PENDING -> {
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = SkyContainer,
                ) {
                  Text(
                    text = "Check Requests",
                    style = MaterialTheme.typography.labelMedium,
                    color = SkyOnContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                  )
                }
              }
              ConnectionRelation.FRIENDS -> {
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = SkySurfaceTint,
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Check,
                      contentDescription = null,
                      tint = SkyPrimaryDark,
                      modifier = Modifier.size(16.dp),
                    )
                    Text(
                      text = stringResource(id = R.string.already_friends_label),
                      style = MaterialTheme.typography.labelMedium,
                      color = SkyPrimaryDark,
                    )
                  }
                }
              }
              ConnectionRelation.SELF -> {
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = SkySurfaceTint,
                ) {
                  Text(
                    text = "You",
                    style = MaterialTheme.typography.labelMedium,
                    color = SlateMuted,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                  )
                }
              }
            }
          }
        }
      }
    }

    AnimatedVisibility(
      visible = !searchFeedback.isNullOrBlank(),
      enter = fadeIn() + expandVertically(),
      exit = fadeOut() + shrinkVertically(),
    ) {
      Text(
        text = searchFeedback.orEmpty(),
        style = MaterialTheme.typography.bodySmall,
        color = SlateMuted,
        modifier = Modifier.padding(top = 8.dp, start = 4.dp),
      )
    }
  }
}
