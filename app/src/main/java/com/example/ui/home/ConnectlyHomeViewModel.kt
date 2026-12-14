package com.example.ui.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ChatPreviewItem
import com.example.data.ConnectionRelation
import com.example.data.ConnectlyRepository
import com.example.data.Conversation
import com.example.data.FriendDirectoryEntry
import com.example.data.FriendRequest
import com.example.data.FriendRequestStatus
import com.example.data.FriendSearchResult
import com.example.data.SamplePrototypeData
import com.example.data.UserPrivateProfile
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ConnectlyHomeUiState(
  val uid: String = "",
  val displayName: String = "",
  val firstName: String = "",
  val friendId: String = "",
  val avatarUrl: String? = null,
  val inviteLink: String = "",
  val isPrototypeMode: Boolean = false,
  val isFirebaseConfigured: Boolean = true,
  val searchQuery: String = "",
  val isSearching: Boolean = false,
  val searchResult: FriendSearchResult? = null,
  val searchFeedback: String? = null,
  val incomingRequests: List<FriendRequest> = emptyList(),
  val outgoingRequests: List<FriendRequest> = emptyList(),
  val recentChats: List<ChatPreviewItem> = emptyList(),
  val isLoading: Boolean = false,
  val actionInProgress: Boolean = false,
  val errorMessage: String? = null,
)

interface ConnectlyHomeController {
  val uiState: StateFlow<ConnectlyHomeUiState>
  fun onSearchQueryChanged(query: String)
  fun searchFriendById()
  fun clearSearch()
  fun sendFriendRequest(targetUid: String, targetFriendId: String, targetName: String, targetAvatarUrl: String?)
  fun acceptFriendRequest(request: FriendRequest)
  fun rejectFriendRequest(request: FriendRequest)
  fun dismissError()
}

private data class HomeInteractionState(
  val searchQuery: String = "",
  val isSearching: Boolean = false,
  val searchEntry: FriendDirectoryEntry? = null,
  val searchFeedback: String? = null,
  val actionInProgress: Boolean = false,
  val errorMessage: String? = null,
)

/**
 * Live Firestore-backed ViewModel scoped to an authenticated Google user (`key = uid`).
 */
class ConnectlyLiveViewModel(
  private val repository: ConnectlyRepository,
  private val currentUserId: String,
  private val firebaseUser: FirebaseUser,
  private val firebaseConfigured: Boolean,
) : ViewModel(), ConnectlyHomeController {

  private val interactionState = MutableStateFlow(HomeInteractionState())
  private val fallbackProfile = UserPrivateProfile(
    id = currentUserId,
    uid = currentUserId,
    displayName = firebaseUser.displayName?.takeIf { it.isNotBlank() } ?: "Connectly User",
    friendId = ConnectlyRepository.generateDeterministicFriendId(currentUserId),
    avatarUrl = firebaseUser.photoUrl?.toString(),
    inviteCode = ConnectlyRepository.generateDeterministicFriendId(currentUserId).removePrefix("CONN-"),
  )

  private val profileFlow = repository.observeCurrentUserProfile(currentUserId)
    .catch { error ->
      val firestoreError = unwrapFirestoreError(error)
      if (firestoreError == null && error is CancellationException) throw error
      Log.w(TAG, "Error observing profile", firestoreError ?: error)
      interactionState.update {
        it.copy(errorMessage = (firestoreError ?: error).localizedMessage ?: "Failed to load profile")
      }
      emit(null)
    }

  private val requestsFlow = repository.observeFriendRequests(currentUserId)
    .catch { error ->
      val firestoreError = unwrapFirestoreError(error)
      if (firestoreError == null && error is CancellationException) throw error
      Log.w(TAG, "Error observing friend requests", firestoreError ?: error)
      interactionState.update {
        it.copy(errorMessage = (firestoreError ?: error).localizedMessage ?: "Failed to load requests")
      }
      emit(emptyList())
    }

  private val conversationsFlow = repository.observeConversations(currentUserId)
    .catch { error ->
      val firestoreError = unwrapFirestoreError(error)
      if (firestoreError == null && error is CancellationException) throw error
      Log.w(TAG, "Error observing conversations", firestoreError ?: error)
      interactionState.update {
        it.copy(errorMessage = (firestoreError ?: error).localizedMessage ?: "Failed to load chats")
      }
      emit(emptyList())
    }

  private var ensuredProfileCache: UserPrivateProfile? = null

  init {
    viewModelScope.launch {
      val result = repository.ensureUserProfile(firebaseUser)
      result.onSuccess { ensured ->
        ensuredProfileCache = ensured
      }.onFailure { err ->
        interactionState.update {
          it.copy(errorMessage = err.localizedMessage ?: "Could not initialize Connectly profile")
        }
      }
    }
  }

  override val uiState: StateFlow<ConnectlyHomeUiState> = combine(
    profileFlow,
    requestsFlow,
    conversationsFlow,
    interactionState,
  ) { profile, requests, conversations, interaction ->
    val activeProfile = profile ?: ensuredProfileCache ?: fallbackProfile
    val incoming = requests
      .filter { it.toUid == currentUserId && it.parsedStatus == FriendRequestStatus.PENDING }
      .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
    val outgoing = requests
      .filter { it.fromUid == currentUserId && it.parsedStatus == FriendRequestStatus.PENDING }
      .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
    val acceptedUids = requests
      .filter { it.parsedStatus == FriendRequestStatus.ACCEPTED }
      .flatMap { it.participantUids }
      .filter { it != currentUserId }
      .toSet() + conversations.flatMap { it.participantUids }.filter { it != currentUserId }.toSet()

    val searchResult = interaction.searchEntry?.let { entry ->
      val relation = when {
        entry.uid == currentUserId -> ConnectionRelation.SELF
        acceptedUids.contains(entry.uid) -> ConnectionRelation.FRIENDS
        outgoing.any { it.toUid == entry.uid } -> ConnectionRelation.OUTGOING_PENDING
        incoming.any { it.fromUid == entry.uid } -> ConnectionRelation.INCOMING_PENDING
        else -> ConnectionRelation.NONE
      }
      FriendSearchResult(
        uid = entry.uid,
        friendId = entry.friendId,
        displayName = entry.displayName,
        avatarUrl = entry.avatarUrl,
        relation = relation,
      )
    }

    val recentChats = conversations
      .sortedByDescending { it.lastMessageAt ?: it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
      .mapNotNull { conv -> conv.toPreviewItem(currentUserId) }

    val firstName = activeProfile.displayName.trim().substringBefore(" ").ifBlank { "Friend" }

    ConnectlyHomeUiState(
      uid = activeProfile.uid,
      displayName = activeProfile.displayName,
      firstName = firstName,
      friendId = activeProfile.friendId,
      avatarUrl = activeProfile.avatarUrl,
      inviteLink = "https://connectly.app/invite/${activeProfile.friendId}?exp=24h",
      isPrototypeMode = false,
      isFirebaseConfigured = firebaseConfigured,
      searchQuery = interaction.searchQuery,
      isSearching = interaction.isSearching,
      searchResult = searchResult,
      searchFeedback = interaction.searchFeedback,
      incomingRequests = incoming,
      outgoingRequests = outgoing,
      recentChats = recentChats,
      isLoading = false,
      actionInProgress = interaction.actionInProgress,
      errorMessage = interaction.errorMessage,
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000L),
    initialValue = ConnectlyHomeUiState(
      uid = currentUserId,
      displayName = fallbackProfile.displayName,
      firstName = fallbackProfile.displayName.substringBefore(" "),
      friendId = fallbackProfile.friendId,
      avatarUrl = fallbackProfile.avatarUrl,
      inviteLink = "https://connectly.app/invite/${fallbackProfile.friendId}?exp=24h",
      isPrototypeMode = false,
      isFirebaseConfigured = firebaseConfigured,
      isLoading = true,
    ),
  )

  override fun onSearchQueryChanged(query: String) {
    interactionState.update {
      it.copy(
        searchQuery = query,
        searchFeedback = null,
        searchEntry = if (query.isBlank()) null else it.searchEntry,
      )
    }
  }

  override fun searchFriendById() {
    val query = interactionState.value.searchQuery.trim()
    if (query.isBlank()) {
      interactionState.update {
        it.copy(searchEntry = null, searchFeedback = "Enter a Friend ID like CONN-4829 to search.")
      }
      return
    }
    viewModelScope.launch {
      interactionState.update { it.copy(isSearching = true, searchFeedback = null) }
      val result = repository.lookupByFriendId(query)
      result.onSuccess { entry ->
        interactionState.update {
          it.copy(
            isSearching = false,
            searchEntry = entry,
            searchFeedback = if (entry == null) {
              "No Connectly profile found for \"${ConnectlyRepository.normalizeFriendId(query)}\"."
            } else {
              null
            },
          )
        }
      }.onFailure { err ->
        interactionState.update {
          it.copy(
            isSearching = false,
            searchEntry = null,
            searchFeedback = err.localizedMessage ?: "Friend search failed.",
          )
        }
      }
    }
  }

  override fun clearSearch() {
    interactionState.update {
      it.copy(searchQuery = "", searchEntry = null, searchFeedback = null, isSearching = false)
    }
  }

  override fun sendFriendRequest(
    targetUid: String,
    targetFriendId: String,
    targetName: String,
    targetAvatarUrl: String?,
  ) {
    val current = uiState.value
    val myProfile = UserPrivateProfile(
      id = current.uid,
      uid = current.uid,
      displayName = current.displayName,
      friendId = current.friendId,
      avatarUrl = current.avatarUrl,
      inviteCode = current.friendId.removePrefix("CONN-"),
    )
    val target = FriendDirectoryEntry(
      id = targetFriendId,
      uid = targetUid,
      friendId = targetFriendId,
      displayName = targetName,
      avatarUrl = targetAvatarUrl,
    )
    viewModelScope.launch {
      interactionState.update { it.copy(actionInProgress = true) }
      val result = repository.sendFriendRequest(myProfile, target)
      result.onFailure { err ->
        interactionState.update {
          it.copy(errorMessage = err.localizedMessage ?: "Could not send friend request.")
        }
      }
      interactionState.update { it.copy(actionInProgress = false) }
    }
  }

  override fun acceptFriendRequest(request: FriendRequest) {
    viewModelScope.launch {
      interactionState.update { it.copy(actionInProgress = true) }
      val result = repository.acceptFriendRequest(request)
      result.onFailure { err ->
        interactionState.update {
          it.copy(errorMessage = err.localizedMessage ?: "Could not accept friend request.")
        }
      }
      interactionState.update { it.copy(actionInProgress = false) }
    }
  }

  override fun rejectFriendRequest(request: FriendRequest) {
    viewModelScope.launch {
      interactionState.update { it.copy(actionInProgress = true) }
      val result = repository.rejectFriendRequest(request)
      result.onFailure { err ->
        interactionState.update {
          it.copy(errorMessage = err.localizedMessage ?: "Could not decline friend request.")
        }
      }
      interactionState.update { it.copy(actionInProgress = false) }
    }
  }

  override fun dismissError() {
    interactionState.update { it.copy(errorMessage = null) }
  }

  private fun unwrapFirestoreError(error: Throwable): FirebaseFirestoreException? =
    generateSequence(error) { it.cause }
      .filterIsInstance<FirebaseFirestoreException>()
      .firstOrNull()

  private fun Conversation.toPreviewItem(selfUid: String): ChatPreviewItem? {
    val friendUid = participantUids.firstOrNull { it != selfUid } ?: return null
    val friendName = participantNames[friendUid].orEmpty().ifBlank { "Friend" }
    val friendId = participantFriendIds[friendUid].orEmpty().ifBlank { "CONN-USER" }
    val avatar = participantAvatars[friendUid]?.takeIf { it.isNotBlank() }
    val ts = (lastMessageAt ?: updatedAt ?: createdAt)?.toDate()
    return ChatPreviewItem(
      conversationId = id,
      friendUid = friendUid,
      friendName = friendName,
      friendId = friendId,
      avatarUrl = avatar,
      lastMessage = lastMessageText.ifBlank { "Say hello!" },
      timestampLabel = formatShortTimestamp(ts),
      unreadCount = 0,
      online = true,
    )
  }

  private companion object {
    const val TAG = "ConnectlyLiveVM"
  }
}

/**
 * Pure in-memory ViewModel for the visual Home Screen Prototype (zero Firestore queries/writes).
 */
class ConnectlyPrototypeViewModel(
  private val firebaseConfigured: Boolean,
) : ViewModel(), ConnectlyHomeController {

  private val _uiState = MutableStateFlow(
    ConnectlyHomeUiState(
      uid = SamplePrototypeData.SAMPLE_USER_UID,
      displayName = SamplePrototypeData.SAMPLE_USER_NAME,
      firstName = SamplePrototypeData.SAMPLE_USER_NAME.substringBefore(" "),
      friendId = SamplePrototypeData.SAMPLE_USER_FRIEND_ID,
      avatarUrl = null,
      inviteLink = SamplePrototypeData.SAMPLE_INVITE_LINK,
      isPrototypeMode = true,
      isFirebaseConfigured = firebaseConfigured,
      incomingRequests = SamplePrototypeData.initialPendingRequests,
      outgoingRequests = emptyList(),
      recentChats = SamplePrototypeData.initialRecentChats,
    )
  )

  override val uiState: StateFlow<ConnectlyHomeUiState> = _uiState

  private var lastMatchedEntry: FriendDirectoryEntry? = null

  override fun onSearchQueryChanged(query: String) {
    _uiState.update { state ->
      if (query.isBlank()) {
        lastMatchedEntry = null
        state.copy(searchQuery = query, searchResult = null, searchFeedback = null)
      } else {
        state.copy(searchQuery = query, searchFeedback = null)
      }
    }
  }

  override fun searchFriendById() {
    val normalized = ConnectlyRepository.normalizeFriendId(_uiState.value.searchQuery)
    if (normalized.isBlank()) {
      _uiState.update {
        it.copy(searchResult = null, searchFeedback = "Try searching CONN-2044 or CONN-7412.")
      }
      return
    }

    if (normalized == SamplePrototypeData.SAMPLE_USER_FRIEND_ID) {
      lastMatchedEntry = null
      _uiState.update {
        it.copy(
          searchResult = FriendSearchResult(
            uid = SamplePrototypeData.SAMPLE_USER_UID,
            friendId = SamplePrototypeData.SAMPLE_USER_FRIEND_ID,
            displayName = SamplePrototypeData.SAMPLE_USER_NAME,
            avatarUrl = null,
            relation = ConnectionRelation.SELF,
          ),
          searchFeedback = null,
        )
      }
      return
    }

    val match = SamplePrototypeData.sampleDirectory.firstOrNull {
      it.friendId.equals(normalized, ignoreCase = true)
    }
    lastMatchedEntry = match
    _uiState.update { state ->
      if (match == null) {
        state.copy(
          searchResult = null,
          searchFeedback = "No user found for \"$normalized\". Try CONN-2044.",
        )
      } else {
        state.copy(
          searchResult = computeResult(match, state),
          searchFeedback = null,
        )
      }
    }
  }

  override fun clearSearch() {
    lastMatchedEntry = null
    _uiState.update {
      it.copy(searchQuery = "", searchResult = null, searchFeedback = null)
    }
  }

  override fun sendFriendRequest(
    targetUid: String,
    targetFriendId: String,
    targetName: String,
    targetAvatarUrl: String?,
  ) {
    _uiState.update { state ->
      if (state.outgoingRequests.any { it.toUid == targetUid } ||
        state.recentChats.any { it.friendUid == targetUid }
      ) {
        return@update state
      }
      val newReq = FriendRequest(
        id = "req_sample_$targetUid",
        fromUid = state.uid,
        fromName = state.displayName,
        fromFriendId = state.friendId,
        toUid = targetUid,
        toName = targetName,
        toFriendId = targetFriendId,
        participantUids = listOf(state.uid, targetUid),
        status = FriendRequestStatus.PENDING.value,
        createdAt = Timestamp.now(),
      )
      val next = state.copy(outgoingRequests = listOf(newReq) + state.outgoingRequests)
      next.copy(searchResult = lastMatchedEntry?.let { computeResult(it, next) })
    }
  }

  override fun acceptFriendRequest(request: FriendRequest) {
    _uiState.update { state ->
      val remaining = state.incomingRequests.filterNot { it.id == request.id }
      val newChat = ChatPreviewItem(
        conversationId = "conv_${request.fromUid}",
        friendUid = request.fromUid,
        friendName = request.fromName,
        friendId = request.fromFriendId,
        avatarUrl = request.fromAvatarUrl,
        lastMessage = "You are now connected! Say hello.",
        timestampLabel = "Just now",
        unreadCount = 1,
        online = true,
      )
      val updatedChats = if (state.recentChats.any { it.friendUid == request.fromUid }) {
        state.recentChats
      } else {
        listOf(newChat) + state.recentChats
      }
      val next = state.copy(incomingRequests = remaining, recentChats = updatedChats)
      next.copy(searchResult = lastMatchedEntry?.let { computeResult(it, next) })
    }
  }

  override fun rejectFriendRequest(request: FriendRequest) {
    _uiState.update { state ->
      val next = state.copy(
        incomingRequests = state.incomingRequests.filterNot { it.id == request.id },
        outgoingRequests = state.outgoingRequests.filterNot { it.id == request.id },
      )
      next.copy(searchResult = lastMatchedEntry?.let { computeResult(it, next) })
    }
  }

  override fun dismissError() {
    _uiState.update { it.copy(errorMessage = null) }
  }

  private fun computeResult(
    entry: FriendDirectoryEntry,
    state: ConnectlyHomeUiState,
  ): FriendSearchResult {
    val relation = when {
      entry.uid == state.uid -> ConnectionRelation.SELF
      state.recentChats.any { it.friendUid == entry.uid } -> ConnectionRelation.FRIENDS
      state.outgoingRequests.any { it.toUid == entry.uid } -> ConnectionRelation.OUTGOING_PENDING
      state.incomingRequests.any { it.fromUid == entry.uid } -> ConnectionRelation.INCOMING_PENDING
      else -> ConnectionRelation.NONE
    }
    return FriendSearchResult(
      uid = entry.uid,
      friendId = entry.friendId,
      displayName = entry.displayName,
      avatarUrl = entry.avatarUrl,
      relation = relation,
    )
  }
}

private fun formatShortTimestamp(date: Date?): String {
  if (date == null) return "Now"
  val diffMs = (System.currentTimeMillis() - date.time).coerceAtLeast(0L)
  val mins = diffMs / 60_000L
  return when {
    mins < 1 -> "Now"
    mins < 60 -> "${mins}m"
    mins < 24 * 60 -> SimpleDateFormat("h:mm a", Locale.getDefault()).format(date)
    else -> SimpleDateFormat("MMM d", Locale.getDefault()).format(date)
  }
}
