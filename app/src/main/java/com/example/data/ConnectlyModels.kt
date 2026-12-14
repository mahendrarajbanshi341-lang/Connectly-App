package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class FriendRequestStatus(val value: String) {
  PENDING("pending"),
  ACCEPTED("accepted"),
  REJECTED("rejected");

  companion object {
    fun fromRaw(raw: String): FriendRequestStatus =
      entries.firstOrNull { it.value.equals(raw, ignoreCase = true) } ?: PENDING
  }
}

/**
 * Private user profile stored under /users/{uid}.
 * Never includes email in public-facing lookups; strictly owner-accessible.
 */
@Keep
@IgnoreExtraProperties
data class UserPrivateProfile(
  @DocumentId val id: String = "",
  val uid: String = "",
  val displayName: String = "",
  val friendId: String = "",
  val avatarUrl: String? = null,
  val inviteCode: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

/**
 * Safe public directory card stored under /friend_directory/{friendId}.
 * Contains zero PII (no email, phone, or address) and is accessed only via exact Friend ID lookup.
 */
@Keep
@IgnoreExtraProperties
data class FriendDirectoryEntry(
  @DocumentId val id: String = "",
  val uid: String = "",
  val friendId: String = "",
  val displayName: String = "",
  val avatarUrl: String? = null,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

/**
 * Friend request stored under /friend_requests/{requestId}.
 */
@Keep
@IgnoreExtraProperties
data class FriendRequest(
  @DocumentId val id: String = "",
  val fromUid: String = "",
  val fromName: String = "",
  val fromFriendId: String = "",
  val fromAvatarUrl: String? = null,
  val toUid: String = "",
  val toName: String = "",
  val toFriendId: String = "",
  val toAvatarUrl: String? = null,
  val participantUids: List<String> = emptyList(),
  val status: String = FriendRequestStatus.PENDING.value,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  val parsedStatus: FriendRequestStatus
    get() = FriendRequestStatus.fromRaw(status)
}

/**
 * 1-to-1 private conversation stored under /conversations/{conversationId}.
 * Created atomically when a friend request is accepted.
 */
@Keep
@IgnoreExtraProperties
data class Conversation(
  @DocumentId val id: String = "",
  val participantUids: List<String> = emptyList(),
  val participantNames: Map<String, String> = emptyMap(),
  val participantFriendIds: Map<String, String> = emptyMap(),
  val participantAvatars: Map<String, String> = emptyMap(),
  val friendRequestId: String = "",
  val lastMessageText: String = "",
  val lastMessageSenderUid: String = "",
  @ServerTimestamp val lastMessageAt: Timestamp? = null,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

/**
 * UI-ready summary of a recent chat item for the Home Screen.
 */
data class ChatPreviewItem(
  val conversationId: String,
  val friendUid: String,
  val friendName: String,
  val friendId: String,
  val avatarUrl: String?,
  val lastMessage: String,
  val timestampLabel: String,
  val unreadCount: Int = 0,
  val online: Boolean = false,
)

enum class ConnectionRelation {
  NONE,
  OUTGOING_PENDING,
  INCOMING_PENDING,
  FRIENDS,
  SELF,
}

data class FriendSearchResult(
  val uid: String,
  val friendId: String,
  val displayName: String,
  val avatarUrl: String?,
  val relation: ConnectionRelation,
)

enum class HomeTab {
  CHATS,
  FRIENDS,
  PROFILE,
}
