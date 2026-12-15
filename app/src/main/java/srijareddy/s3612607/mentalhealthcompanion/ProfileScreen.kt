package srijareddy.s3612607.mentalhealthcompanion

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.firebase.database.FirebaseDatabase

const val PROFILE_ROUTE = "profile"

@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current

    val email = remember(context) {
        AppUserData.getUserEmail(context).orEmpty().trim()
    }
    val userKey = remember(email) {
        email.replace('.', ',')
    }
    val userReference = remember(userKey) {
        if (userKey.isBlank()) null
        else FirebaseDatabase.getInstance()
            .getReference("RegisteredUsers")
            .child(userKey)
    }

    var fullName by remember(email) { mutableStateOf("") }
    var age by remember(email) { mutableStateOf("") }
    var gender by remember(email) { mutableStateOf("") }

    var isLoading by remember(email) { mutableStateOf(email.isNotBlank()) }
    var isEditing by rememberSaveable { mutableStateOf(false) }
    var isSaving by rememberSaveable { mutableStateOf(false) }
    var showValidation by rememberSaveable { mutableStateOf(false) }
    var showLogoutConfirmation by rememberSaveable { mutableStateOf(false) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var reloadToken by remember { mutableIntStateOf(0) }

    LaunchedEffect(email, userReference, reloadToken) {
        if (email.isBlank() || userReference == null) {
            isLoading = false
            loadError = "No signed-in email was found. Please sign in again."
            return@LaunchedEffect
        }

        isLoading = true
        loadError = null

        userReference.get().addOnCompleteListener { task ->
            isLoading = false

            if (task.isSuccessful) {
                val snapshot = task.result
                // Read only profile details. Never read or display a stored password.
                fullName = snapshot.child("fullname").getValue(String::class.java).orEmpty()
                age = snapshot.child("age").getValue(String::class.java).orEmpty()
                gender = snapshot.child("gender").getValue(String::class.java).orEmpty()
            } else {
                loadError =
                    "We couldn't load your profile. Check your connection and try again."
            }
        }
    }

    val initials = fullName
        .trim()
        .split(Regex("\\s+"))
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "🙂" }

    Scaffold(
        containerColor = Color(0xFFF4F7F3),
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onBack) {
                    Text("← Home", color = Color(0xFF547B68))
                }
                Text(
                    text = "My profile",
                    modifier = Modifier.padding(start = 8.dp),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF25332D)
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Profile header
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF86A994),
                                    Color(0xFF527B66)
                                )
                            )
                        )
                        .padding(22.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .background(Color.White.copy(alpha = 0.22f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initials,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = fullName.ifBlank { "Welcome" },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = email.ifBlank { "Email unavailable" },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                        Text(
                            text = "Your personal account",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color(0xFF638A72))
                }
            } else {
                loadError?.let { error ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFFFECE8)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(error, color = Color(0xFF9A463B))
                            TextButton(onClick = { reloadToken++ }) {
                                Text("Try again", color = Color(0xFF9A463B))
                            }
                        }
                    }
                }

                // Personal details
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "Personal details",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF25332D)
                                )
                                Text(
                                    "Keep your information up to date",
                                    color = Color(0xFF78827C)
                                )
                            }

                            if (!isEditing) {
                                TextButton(
                                    onClick = {
                                        message = null
                                        isEditing = true
                                    }
                                ) {
                                    Text("Edit", color = Color(0xFF547B68))
                                }
                            }
                        }

                        OutlinedTextField(
                            value = fullName,
                            onValueChange = {
                                fullName = it
                                message = null
                            },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Full name") },
                            enabled = isEditing && !isSaving,
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp)
                        )

                        OutlinedTextField(
                            value = age,
                            onValueChange = {
                                age = it.filter(Char::isDigit).take(3)
                                message = null
                            },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Age") },
                            enabled = isEditing && !isSaving,
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp)
                        )

                        OutlinedTextField(
                            value = gender,
                            onValueChange = {
                                gender = it
                                message = null
                            },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Gender") },
                            enabled = isEditing && !isSaving,
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp)
                        )

                       



                        if (showValidation) {
                            Text(
                                "Please enter your name, age, and gender.",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        message?.let {
                            Text(
                                text = it,
                                color = Color(0xFF547B68),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        if (isEditing) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                TextButton(
                                    enabled = !isSaving,
                                    onClick = {
                                        isEditing = false
                                        showValidation = false
                                        reloadToken++
                                    }
                                ) {
                                    Text("Cancel")
                                }

                                Button(
                                    enabled = !isSaving,
                                    onClick = {
                                        val ageNumber = age.toIntOrNull()
                                        if (
                                            fullName.isBlank() ||
                                            ageNumber == null ||
                                            ageNumber !in 1..120 ||
                                            gender.isBlank()
                                        ) {
                                            showValidation = true
                                            return@Button
                                        }

                                        val reference = userReference
                                        if (reference == null) {
                                            loadError =
                                                "No signed-in email was found. Please sign in again."
                                            return@Button
                                        }

                                        isSaving = true
                                        showValidation = false
                                        message = null

                                        // Do not write email or password to the profile record.
                                        val updates = mapOf(
                                            "fullname" to fullName.trim(),
                                            "age" to age.trim(),
                                            "gender" to gender.trim()
                                        )

                                        reference.updateChildren(updates)
                                            .addOnCompleteListener { task ->
                                                isSaving = false
                                                if (task.isSuccessful) {
                                                    fullName = fullName.trim()
                                                    age = age.trim()
                                                    gender = gender.trim()
                                                    isEditing = false
                                                    message = "Profile updated successfully."
                                                } else {
                                                    message =
                                                        "We couldn't save your changes. Please try again."
                                                }
                                            }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF547B68)
                                    )
                                ) {
                                    Text(if (isSaving) "Saving…" else "Save changes")
                                }
                            }
                        }
                    }
                }

                // Logout
                Button(
                    onClick = { showLogoutConfirmation = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFFEDEA),
                        contentColor = Color(0xFF9A463B)
                    )
                ) {
                    Text("Log out", fontWeight = FontWeight.SemiBold)
                }

                Spacer(Modifier.height(8.dp))
            }
        }
    }

    if (showLogoutConfirmation) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirmation = false },
            title = { Text("Log out?") },
            text = { Text("You can sign in again anytime to access your profile.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutConfirmation = false
                        onLogout()
                    }
                ) {
                    Text("Log out", color = Color(0xFF9A463B))
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirmation = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}