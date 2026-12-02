package com.example.phsar_agri

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    FirebaseTestScreen()
                }
            }
        }
    }
}

/**
 * TEMPORARY test screen for Step 1.
 * 1. Checks that Firebase Authentication is available.
 * 2. Writes one document to Firestore (collection "connectionTest").
 * We will delete this screen in Step 2.
 */
@Composable
fun FirebaseTestScreen() {
    var authStatus by remember { mutableStateOf("Checking Authentication…") }
    var firestoreStatus by remember { mutableStateOf("Testing Firestore…") }
    var retryCount by remember { mutableIntStateOf(0) }

    // Runs when the screen opens, and again every time retryCount changes (Retry button).
    LaunchedEffect(retryCount) {
        // --- Test 1: Firebase Authentication ---
        try {
            val auth = FirebaseAuth.getInstance()
            authStatus = if (auth.currentUser == null) {
                "✅ Authentication ready (no user logged in yet)"
            } else {
                "✅ Authentication ready (logged in: ${auth.currentUser?.email})"
            }
        } catch (e: Exception) {
            authStatus = "❌ Authentication error: ${e.message}"
            Log.e("FirebaseTest", "Auth error", e)
        }

        // --- Test 2: Cloud Firestore write ---
        firestoreStatus = "Testing Firestore…"
        val testData = mapOf(
            "message" to "Hello from Phsar-Agri",
            "createdAt" to FieldValue.serverTimestamp() // time from Firebase server
        )
        FirebaseFirestore.getInstance()
            .collection("connectionTest")
            .add(testData)
            .addOnSuccessListener { doc ->
                firestoreStatus = "✅ Firestore connected!\nDocument ID: ${doc.id}"
                Log.d("FirebaseTest", "Saved document ${doc.id}")
            }
            .addOnFailureListener { e ->
                firestoreStatus = "❌ Firestore error:\n${e.message}"
                Log.e("FirebaseTest", "Firestore write failed", e)
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Phsar-Agri · Firebase Test",
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(Modifier.height(24.dp))
        Text(text = authStatus, textAlign = TextAlign.Center)
        Spacer(Modifier.height(16.dp))
        Text(text = firestoreStatus, textAlign = TextAlign.Center)
        Spacer(Modifier.height(24.dp))
        Button(onClick = { retryCount++ }) {
            Text("Retry")
        }
    }
}