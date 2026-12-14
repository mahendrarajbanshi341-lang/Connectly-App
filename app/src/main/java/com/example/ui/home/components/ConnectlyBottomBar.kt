package com.example.ui.home.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.HomeTab
import com.example.ui.theme.CardBorder
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.SkyOnContainer
import com.example.ui.theme.SkyPrimaryDark
import com.example.ui.theme.SlateMuted

@Composable
fun ConnectlyBottomBar(
  selectedTab: HomeTab,
  onSelectTab: (HomeTab) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier) {
    HorizontalDivider(color = CardBorder, thickness = 1.dp)
    NavigationBar(
      containerColor = PureWhite,
      tonalElevation = 0.dp,
      windowInsets = WindowInsets.navigationBars,
    ) {
      NavigationBarItem(
        selected = selectedTab == HomeTab.CHATS,
        onClick = { onSelectTab(HomeTab.CHATS) },
        modifier = Modifier.testTag("nav_chats"),
        icon = {
          Icon(
            imageVector = if (selectedTab == HomeTab.CHATS) {
              Icons.Filled.ChatBubble
            } else {
              Icons.Outlined.ChatBubbleOutline
            },
            contentDescription = stringResource(id = R.string.nav_chats),
          )
        },
        label = {
          Text(
            text = stringResource(id = R.string.nav_chats),
            style = MaterialTheme.typography.labelMedium,
          )
        },
        colors = NavigationBarItemDefaults.colors(
          selectedIconColor = SkyOnContainer,
          selectedTextColor = SkyPrimaryDark,
          indicatorColor = SkyContainer,
          unselectedIconColor = SlateMuted,
          unselectedTextColor = SlateMuted,
        ),
      )

      NavigationBarItem(
        selected = selectedTab == HomeTab.FRIENDS,
        onClick = { onSelectTab(HomeTab.FRIENDS) },
        modifier = Modifier.testTag("nav_friends"),
        icon = {
          Icon(
            imageVector = if (selectedTab == HomeTab.FRIENDS) {
              Icons.Filled.Group
            } else {
              Icons.Outlined.Group
            },
            contentDescription = stringResource(id = R.string.nav_friends),
          )
        },
        label = {
          Text(
            text = stringResource(id = R.string.nav_friends),
            style = MaterialTheme.typography.labelMedium,
          )
        },
        colors = NavigationBarItemDefaults.colors(
          selectedIconColor = SkyOnContainer,
          selectedTextColor = SkyPrimaryDark,
          indicatorColor = SkyContainer,
          unselectedIconColor = SlateMuted,
          unselectedTextColor = SlateMuted,
        ),
      )

      NavigationBarItem(
        selected = selectedTab == HomeTab.PROFILE,
        onClick = { onSelectTab(HomeTab.PROFILE) },
        modifier = Modifier.testTag("nav_profile"),
        icon = {
          Icon(
            imageVector = if (selectedTab == HomeTab.PROFILE) {
              Icons.Filled.Person
            } else {
              Icons.Outlined.Person
            },
            contentDescription = stringResource(id = R.string.nav_profile),
          )
        },
        label = {
          Text(
            text = stringResource(id = R.string.nav_profile),
            style = MaterialTheme.typography.labelMedium,
          )
        },
        colors = NavigationBarItemDefaults.colors(
          selectedIconColor = SkyOnContainer,
          selectedTextColor = SkyPrimaryDark,
          indicatorColor = SkyContainer,
          unselectedIconColor = SlateMuted,
          unselectedTextColor = SlateMuted,
        ),
      )
    }
  }
}
