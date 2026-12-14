package com.example.data

import com.google.firebase.Timestamp
import java.util.Date

object SamplePrototypeData {
  const val SAMPLE_USER_UID = "sample_maya_uid"
  const val SAMPLE_USER_NAME = "Maya Lin"
  const val SAMPLE_USER_FRIEND_ID = "CONN-4829"
  const val SAMPLE_INVITE_LINK = "https://connectly.app/invite/CONN-4829?exp=24h"

  val sampleDirectory: List<FriendDirectoryEntry> = listOf(
    FriendDirectoryEntry(
      id = "CONN-7412",
      uid = "sample_alex_uid",
      friendId = "CONN-7412",
      displayName = "Alex Rivera",
      avatarUrl = null,
    ),
    FriendDirectoryEntry(
      id = "CONN-3195",
      uid = "sample_sofia_uid",
      friendId = "CONN-3195",
      displayName = "Sofia Chen",
      avatarUrl = null,
    ),
    FriendDirectoryEntry(
      id = "CONN-9054",
      uid = "sample_liam_uid",
      friendId = "CONN-9054",
      displayName = "Liam Patel",
      avatarUrl = null,
    ),
    FriendDirectoryEntry(
      id = "CONN-6280",
      uid = "sample_noah_uid",
      friendId = "CONN-6280",
      displayName = "Noah Brooks",
      avatarUrl = null,
    ),
    FriendDirectoryEntry(
      id = "CONN-5518",
      uid = "sample_claire_uid",
      friendId = "CONN-5518",
      displayName = "Claire Park",
      avatarUrl = null,
    ),
    FriendDirectoryEntry(
      id = "CONN-2044",
      uid = "sample_ethan_uid",
      friendId = "CONN-2044",
      displayName = "Ethan Vance",
      avatarUrl = null,
    ),
  )

  val initialPendingRequests: List<FriendRequest> = listOf(
    FriendRequest(
      id = "req_noah_maya",
      fromUid = "sample_noah_uid",
      fromName = "Noah Brooks",
      fromFriendId = "CONN-6280",
      toUid = SAMPLE_USER_UID,
      toName = SAMPLE_USER_NAME,
      toFriendId = SAMPLE_USER_FRIEND_ID,
      participantUids = listOf("sample_noah_uid", SAMPLE_USER_UID),
      status = FriendRequestStatus.PENDING.value,
      createdAt = Timestamp(Date(System.currentTimeMillis() - 12 * 60_000L)),
    ),
    FriendRequest(
      id = "req_claire_maya",
      fromUid = "sample_claire_uid",
      fromName = "Claire Park",
      fromFriendId = "CONN-5518",
      toUid = SAMPLE_USER_UID,
      toName = SAMPLE_USER_NAME,
      toFriendId = SAMPLE_USER_FRIEND_ID,
      participantUids = listOf("sample_claire_uid", SAMPLE_USER_UID),
      status = FriendRequestStatus.PENDING.value,
      createdAt = Timestamp(Date(System.currentTimeMillis() - 48 * 60_000L)),
    ),
  )

  val initialRecentChats: List<ChatPreviewItem> = listOf(
    ChatPreviewItem(
      conversationId = "conv_alex",
      friendUid = "sample_alex_uid",
      friendName = "Alex Rivera",
      friendId = "CONN-7412",
      avatarUrl = null,
      lastMessage = "Just grabbed coffee near the park — free at 4?",
      timestampLabel = "2m",
      unreadCount = 2,
      online = true,
    ),
    ChatPreviewItem(
      conversationId = "conv_sofia",
      friendUid = "sample_sofia_uid",
      friendName = "Sofia Chen",
      friendId = "CONN-3195",
      avatarUrl = null,
      lastMessage = "Sent you the weekend hiking route notes!",
      timestampLabel = "18m",
      unreadCount = 0,
      online = true,
    ),
    ChatPreviewItem(
      conversationId = "conv_liam",
      friendUid = "sample_liam_uid",
      friendName = "Liam Patel",
      friendId = "CONN-9054",
      avatarUrl = null,
      lastMessage = "Sounds good, talk tonight.",
      timestampLabel = "Yesterday",
      unreadCount = 0,
      online = false,
    ),
  )
}
