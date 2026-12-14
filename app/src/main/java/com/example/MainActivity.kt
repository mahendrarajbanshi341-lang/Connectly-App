package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.ConnectlyRepository
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.attemptAutoSignIn
import com.example.ui.auth.isFirebaseConfigured
import com.example.ui.auth.signOut
import com.example.ui.home.ConnectlyHomeScreen
import com.example.ui.home.ConnectlyLiveViewModel
import com.example.ui.home.ConnectlyPrototypeViewModel
import com.example.ui.theme.ConnectlyTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      ConnectlyTheme {
        ConnectlyAppRoot()
      }
    }
  }
}

@Composable
fun ConnectlyAppRoot() {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }
  val firebaseConfigured = remember(context) { isFirebaseConfigured(context) }

  var currentUser by remember { mutableStateOf<FirebaseUser?>(Firebase.auth.currentUser) }
  var previewPrototypeMode by remember { mutableStateOf(false) }

  DisposableEffect(Unit) {
    val listener = FirebaseAuth.AuthStateListener { auth ->
      currentUser = auth.currentUser
      if (auth.currentUser != null) {
        previewPrototypeMode = false
      }
    }
    Firebase.auth.addAuthStateListener(listener)
    onDispose { Firebase.auth.removeAuthStateListener(listener) }
  }

  LaunchedEffect(Unit) {
    if (Firebase.auth.currentUser == null && firebaseConfigured) {
      attemptAutoSignIn(
        context = context,
        credentialManager = credentialManager,
        onAuthSuccess = {
          currentUser = Firebase.auth.currentUser
          previewPrototypeMode = false
        },
        onUnauthenticated = {},
        scope = scope,
      )
    }
  }

  val signedInUser = currentUser
  if (signedInUser != null) {
    val uid = signedInUser.uid
    key(uid) {
      val liveViewModel: ConnectlyLiveViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
          initializer {
            val app = checkNotNull(this[APPLICATION_KEY]) {
              "APPLICATION_KEY missing from CreationExtras"
            }
            val databaseId = app.getString(R.string.firestore_database_id)
            val db = FirebaseFirestore.getInstance(databaseId)
            ConnectlyLiveViewModel(
              repository = ConnectlyRepository(db),
              currentUserId = uid,
              firebaseUser = signedInUser,
              firebaseConfigured = firebaseConfigured,
            )
          }
        },
      )

      ConnectlyHomeScreen(
        controller = liveViewModel,
        onSignOutClick = {
          signOut(
            credentialManager = credentialManager,
            scope = scope,
            onSignOutComplete = {
              currentUser = null
              previewPrototypeMode = false
            },
          )
        },
        onConnectAccountClick = {},
      )
    }
  } else if (previewPrototypeMode) {
    val prototypeViewModel: ConnectlyPrototypeViewModel = viewModel(
      key = "prototype_preview",
      factory = viewModelFactory {
        initializer {
          ConnectlyPrototypeViewModel(firebaseConfigured = firebaseConfigured)
        }
      },
    )

    ConnectlyHomeScreen(
      controller = prototypeViewModel,
      onSignOutClick = { previewPrototypeMode = false },
      onConnectAccountClick = { previewPrototypeMode = false },
    )
  } else {
    AuthScreen(
      onAuthSuccess = {
        currentUser = Firebase.auth.currentUser
        previewPrototypeMode = false
      },
      onPreviewPrototype = {
        previewPrototypeMode = true
      },
    )
  }
}
