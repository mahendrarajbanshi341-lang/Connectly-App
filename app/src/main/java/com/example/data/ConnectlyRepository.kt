package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Locale

class ConnectlyRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth,
) {
  constructor(context: Context) : this(
    FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id)
    )
  )

  private fun requireUserId(): String =
    auth.currentUser?.uid
      ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

  fun observeCurrentUserProfile(userId: String): Flow<UserPrivateProfile?> = flow {
    val uid = requireUserId()
    check(uid == userId) { "Authenticated user mismatch." }
    val docRef = db.collection("users").document(uid)
    emitAll(
      docRef.snapshots()
        .map { snap ->
          if (snap.exists()) {
            snap.toObject(UserPrivateProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          } else {
            null
          }
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, OperationType.GET, docRef.path)
          }
          throw error
        }
    )
  }

  fun observeFriendRequests(userId: String): Flow<List<FriendRequest>> = flow {
    val uid = requireUserId()
    check(uid == userId) { "Authenticated user mismatch." }
    val path = "friend_requests"
    emitAll(
      db.collection(path)
        .whereArrayContains("participantUids", uid)
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(FriendRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  fun observeConversations(userId: String): Flow<List<Conversation>> = flow {
    val uid = requireUserId()
    check(uid == userId) { "Authenticated user mismatch." }
    val path = "conversations"
    emitAll(
      db.collection(path)
        .whereArrayContains("participantUids", uid)
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(Conversation::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  suspend fun ensureUserProfile(user: FirebaseUser): Result<UserPrivateProfile> {
    val userPath = "users/${user.uid}"
    return try {
      val uid = requireUserId()
      check(uid == user.uid) { "Signed-in user changed; refusing cross-user write." }
      val userRef = db.collection("users").document(uid)
      val existing = userRef.get().await()
      if (existing.exists()) {
        val profile = existing.toObject(
          UserPrivateProfile::class.java,
          DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
        )
        if (profile != null) {
          return Result.success(profile)
        }
      }

      val generatedFriendId = generateDeterministicFriendId(uid)
      val safeDisplayName = (user.displayName?.trim()?.take(60))
        ?.takeIf { it.isNotBlank() } ?: "Connectly User"
      val avatarUrl = user.photoUrl?.toString()?.take(500)
      val inviteCode = generatedFriendId.removePrefix("CONN-")

      val userPayload = mapOf(
        "uid" to uid,
        "displayName" to safeDisplayName,
        "friendId" to generatedFriendId,
        "avatarUrl" to avatarUrl,
        "inviteCode" to inviteCode,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      ).filterValues { it != null } as Map<String, Any>

      val directoryPayload = mapOf(
        "uid" to uid,
        "friendId" to generatedFriendId,
        "displayName" to safeDisplayName,
        "avatarUrl" to avatarUrl,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      ).filterValues { it != null } as Map<String, Any>

      val batch = db.batch()
      batch.set(userRef, userPayload)
      batch.set(db.collection("friend_directory").document(generatedFriendId), directoryPayload)
      batch.commit().await()

      Result.success(
        UserPrivateProfile(
          id = uid,
          uid = uid,
          displayName = safeDisplayName,
          friendId = generatedFriendId,
          avatarUrl = avatarUrl,
          inviteCode = inviteCode,
        )
      )
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, userPath)
      Result.failure(e)
    }
  }

  suspend fun lookupByFriendId(rawFriendId: String): Result<FriendDirectoryEntry?> {
    val normalized = normalizeFriendId(rawFriendId)
    if (normalized.length < 4 || normalized.length > 24 || !FRIEND_ID_REGEX.matches(normalized)) {
      return Result.success(null)
    }
    val docPath = "friend_directory/$normalized"
    return try {
      requireUserId()
      val snapshot = db.collection("friend_directory").document(normalized).get().await()
      if (!snapshot.exists()) {
        Result.success(null)
      } else {
        Result.success(
          snapshot.toObject(
            FriendDirectoryEntry::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
        )
      }
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.GET, docPath)
      Result.failure(e)
    }
  }

  suspend fun sendFriendRequest(
    currentUser: UserPrivateProfile,
    target: FriendDirectoryEntry,
  ): Result<Unit> {
    val requestId = deterministicPairId(currentUser.uid, target.uid)
    val docPath = "friend_requests/$requestId"
    return try {
      val uid = requireUserId()
      check(uid == currentUser.uid) { "Signed-in user changed; refusing cross-user write." }
      require(target.uid != uid) { "You cannot send a friend request to yourself." }
      require(target.friendId.isNotBlank()) { "Target Friend ID must not be blank." }

      val docRef = db.collection("friend_requests").document(requestId)
      val existing = docRef.get().await()
      if (existing.exists()) {
        val status = existing.getString("status") ?: ""
        if (status == FriendRequestStatus.PENDING.value || status == FriendRequestStatus.ACCEPTED.value) {
          return Result.success(Unit)
        }
        // Clean up prior rejected request before re-creating
        docRef.delete().await()
      }

      val payload = mapOf(
        "fromUid" to uid,
        "fromName" to currentUser.displayName.take(60),
        "fromFriendId" to currentUser.friendId.take(24),
        "fromAvatarUrl" to currentUser.avatarUrl?.take(500),
        "toUid" to target.uid,
        "toName" to target.displayName.take(60),
        "toFriendId" to target.friendId.take(24),
        "toAvatarUrl" to target.avatarUrl?.take(500),
        "participantUids" to listOf(uid, target.uid).sorted(),
        "status" to FriendRequestStatus.PENDING.value,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      ).filterValues { it != null } as Map<String, Any>

      docRef.set(payload).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun acceptFriendRequest(request: FriendRequest): Result<Unit> {
    val docPath = "friend_requests/${request.id}"
    return try {
      val uid = requireUserId()
      check(uid == request.toUid) { "Only the recipient can accept a friend request." }
      require(request.id.isNotBlank()) { "Friend request ID must not be blank." }

      val participants = listOf(request.fromUid, request.toUid).sorted()
      val conversationId = deterministicPairId(request.fromUid, request.toUid)

      val requestRef = db.collection("friend_requests").document(request.id)
      val convRef = db.collection("conversations").document(conversationId)

      val convPayload = mapOf(
        "participantUids" to participants,
        "participantNames" to mapOf(
          request.fromUid to request.fromName.take(60),
          request.toUid to request.toName.take(60),
        ),
        "participantFriendIds" to mapOf(
          request.fromUid to request.fromFriendId.take(24),
          request.toUid to request.toFriendId.take(24),
        ),
        "participantAvatars" to mapOf(
          request.fromUid to (request.fromAvatarUrl ?: "").take(500),
          request.toUid to (request.toAvatarUrl ?: "").take(500),
        ),
        "friendRequestId" to request.id,
        "lastMessageText" to "You are now connected! Say hello.",
        "lastMessageSenderUid" to uid,
        "lastMessageAt" to FieldValue.serverTimestamp(),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      )

      val batch = db.batch()
      batch.update(
        requestRef,
        mapOf(
          "status" to FriendRequestStatus.ACCEPTED.value,
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      )
      batch.set(convRef, convPayload)
      batch.commit().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun rejectFriendRequest(request: FriendRequest): Result<Unit> {
    val docPath = "friend_requests/${request.id}"
    return try {
      val uid = requireUserId()
      check(uid == request.toUid || uid == request.fromUid) {
        "Only request participants can decline or cancel."
      }
      require(request.id.isNotBlank()) { "Friend request ID must not be blank." }

      db.collection("friend_requests").document(request.id).update(
        mapOf(
          "status" to FriendRequestStatus.REJECTED.value,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  companion object {
    private val FRIEND_ID_REGEX = Regex("^[A-Z0-9\\-]{4,24}$")

    fun normalizeFriendId(input: String): String =
      input.trim().uppercase(Locale.US)

    fun deterministicPairId(uidA: String, uidB: String): String =
      listOf(uidA, uidB).sorted().joinToString("_")

    fun generateDeterministicFriendId(uid: String): String {
      val clean = uid.uppercase(Locale.US).filter { it in 'A'..'Z' || it in '0'..'9' }
      val suffix = if (clean.length >= 6) clean.take(6) else clean.padEnd(6, '7')
      return "CONN-$suffix"
    }
  }
}
