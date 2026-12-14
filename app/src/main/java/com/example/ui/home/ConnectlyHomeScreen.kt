package com.example.ui.home

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.HomeTab
import com.example.ui.home.components.AddFriendAndRequestsSection
import com.example.ui.home.components.AddFriendBottomSheet
import com.example.ui.home.components.ConnectlyBottomBar
import com.example.ui.home.components.FriendSearchSection
import com.example.ui.home.components.HomeHeader
import com.example.ui.home.components.NotificationsBottomSheet
import com.example.ui.home.components.ProfileQuickBottomSheet
import com.example.ui.home.components.RecentChatsSection
import com.example.ui.home.components.WelcomeBanner
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SoftWhite
import kotlinx.coroutines.launch

@Composable
fun ConnectlyHomeScreen(
  controller: ConnectlyHomeController,
  onSignOutClick: () -> Unit,
  onConnectAccountClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val uiState by controller.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val clipboardManager = LocalClipboardManager.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  var showAddFriendSheet by remember { mutableStateOf(false) }
  var showNotificationsSheet by remember { mutableStateOf(false) }
  var showProfileSheet by remember { mutableStateOf(false) }

  LaunchedEffect(uiState.errorMessage) {
    val msg = uiState.errorMessage
    if (!msg.isNullOrBlank()) {
      snackbarHostState.showSnackbar(msg)
      controller.dismissError()
    }
  }

  val shareInvite: () -> Unit = {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(
        Intent.EXTRA_TEXT,
        "Add me on Connectly! My Friend ID is ${uiState.friendId} — or open ${uiState.inviteLink}"
      )
    }
    val chooser = Intent.createChooser(sendIntent, "Share Connectly Invite")
    context.startActivity(chooser)
  }

  val copyFriendId: () -> Unit = {
    clipboardManager.setText(AnnotatedString(uiState.friendId))
    scope.launch {
      snackbarHostState.showSnackbar("Copied Friend ID: ${uiState.friendId}")
    }
  }

  val copyInviteLink: () -> Unit = {
    clipboardManager.setText(AnnotatedString(uiState.inviteLink))
    scope.launch {
      snackbarHostState.showSnackbar("Temporary invite link copied")
    }
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = SoftWhite,
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    topBar = {
      Column(modifier = Modifier.statusBarsPadding()) {
        HomeHeader(
          displayName = uiState.displayName,
          avatarUrl = uiState.avatarUrl,
          pendingRequestCount = uiState.incomingRequests.size,
          isPrototypeMode = uiState.isPrototypeMode,
          onNotificationClick = { showNotificationsSheet = true },
          onAvatarClick = { showProfileSheet = true },
        )
        if (uiState.isLoading) {
          LinearProgressIndicator(
            modifier = Modifier.fillMaxWidth(),
            color = SkyPrimary,
          )
        }
      }
    },
    bottomBar = {
      ConnectlyBottomBar(
        selectedTab = HomeTab.CHATS,
        onSelectTab = { tab ->
          when (tab) {
            HomeTab.CHATS -> Unit
            HomeTab.FRIENDS -> {
              scope.launch {
                snackbarHostState.showSnackbar("Friends screen is queued for the next step.")
              }
            }
            HomeTab.PROFILE -> {
              showProfileSheet = true
            }
          }
        },
      )
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(SoftWhite)
        .padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 600.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
      ) {
        item(key = "welcome_section") {
          WelcomeBanner(
            firstName = uiState.firstName,
            friendId = uiState.friendId,
            isPrototypeMode = uiState.isPrototypeMode,
            isFirebaseConfigured = uiState.isFirebaseConfigured,
            onCopyFriendId = copyFriendId,
            onConnectAccountClick = onConnectAccountClick,
          )
        }

        item(key = "search_section") {
          FriendSearchSection(
            query = uiState.searchQuery,
            isSearching = uiState.isSearching,
            searchResult = uiState.searchResult,
            searchFeedback = uiState.searchFeedback,
            isPrototypeMode = uiState.isPrototypeMode,
            onQueryChange = controller::onSearchQueryChanged,
            onSearchSubmit = controller::searchFriendById,
            onClearSearch = controller::clearSearch,
            onSendRequest = { result ->
              controller.sendFriendRequest(
                targetUid = result.uid,
                targetFriendId = result.friendId,
                targetName = result.displayName,
                targetAvatarUrl = result.avatarUrl,
              )
              scope.launch {
                snackbarHostState.showSnackbar("Friend request sent to ${result.displayName}")
              }
            },
          )
        }

        item(key = "add_friend_and_requests") {
          AddFriendAndRequestsSection(
            incomingRequests = uiState.incomingRequests,
            outgoingRequests = uiState.outgoingRequests,
            actionInProgress = uiState.actionInProgress,
            onAddFriendClick = { showAddFriendSheet = true },
            onShareInviteClick = shareInvite,
            onAcceptRequest = { req ->
              controller.acceptFriendRequest(req)
              scope.launch {
                snackbarHostState.showSnackbar("Accepted ${req.fromName}! You can now connect.")
              }
            },
            onRejectRequest = { req ->
              controller.rejectFriendRequest(req)
              scope.launch {
                snackbarHostState.showSnackbar("Request dismissed.")
              }
            },
          )
        }

        item(key = "recent_chats") {
          RecentChatsSection(
            chats = uiState.recentChats,
            onChatClick = { chat ->
              scope.launch {
                snackbarHostState.showSnackbar("Opening chat with ${chat.friendName} in the next step.")
              }
            },
          )
        }
      }
    }
  }

  if (showAddFriendSheet) {
    AddFriendBottomSheet(
      uiState = uiState,
      onDismiss = { showAddFriendSheet = false },
      onQueryChange = controller::onSearchQueryChanged,
      onSearchSubmit = controller::searchFriendById,
      onClearSearch = controller::clearSearch,
      onSendRequest = { result ->
        controller.sendFriendRequest(
          targetUid = result.uid,
          targetFriendId = result.friendId,
          targetName = result.displayName,
          targetAvatarUrl = result.avatarUrl,
        )
        scope.launch {
          snackbarHostState.showSnackbar("Friend request sent to ${result.displayName}")
        }
      },
      onCopyInviteLink = copyInviteLink,
      onShareInviteLink = shareInvite,
    )
  }

  if (showNotificationsSheet) {
    NotificationsBottomSheet(
      incomingRequests = uiState.incomingRequests,
      actionInProgress = uiState.actionInProgress,
      onAccept = { req ->
        controller.acceptFriendRequest(req)
        showNotificationsSheet = false
        scope.launch {
          snackbarHostState.showSnackbar("Accepted ${req.fromName}!")
        }
      },
      onDecline = { req ->
        controller.rejectFriendRequest(req)
      },
      onDismiss = { showNotificationsSheet = false },
    )
  }

  if (showProfileSheet) {
    ProfileQuickBottomSheet(
      uiState = uiState,
      onCopyFriendId = copyFriendId,
      onShareInviteLink = shareInvite,
      onSignOut = {
        showProfileSheet = false
        onSignOutClick()
      },
      onConnectAccount = {
        showProfileSheet = false
        onConnectAccountClick()
      },
      onDismiss = { showProfileSheet = false },
    )
  }
}
