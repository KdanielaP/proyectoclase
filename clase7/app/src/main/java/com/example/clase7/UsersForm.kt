package com.example.clase7

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.clase7.models.User
import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore

private const val USERS_COLLECTION = "users"

private fun parseRoles(input: String): List<String> =
    input.split(",")
        .map { it.trim() }
        .filter { it.isNotEmpty() }

private fun saveUser(
    db: FirebaseFirestore,
    user: User,
    onSuccess: () -> Unit,
    onError: (Throwable) -> Unit
) {
    db.collection(USERS_COLLECTION)
        .add(user)
        .addOnSuccessListener { onSuccess() }
        .addOnFailureListener { onError(it) }
}

@Composable
fun UsersFormScreen(navController: NavController) {

    var stateEmail by remember { mutableStateOf("") }
    var stateRoles by remember { mutableStateOf("") } // texto separado por comas
    var stateMessage by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }

    val db = Firebase.firestore

    Column(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        OutlinedTextField(
            value = stateEmail,
            onValueChange = { stateEmail = it },
            leadingIcon = { Icon(imageVector = Icons.Filled.Email, contentDescription = "email icon") },
            label = { Text("Email") }
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = stateRoles,
            onValueChange = { stateRoles = it },
            leadingIcon = { Icon(imageVector = Icons.Filled.Email, contentDescription = "roles icon") },
            label = { Text("Roles (separados por comas, ej: admin,editor)") }
        )

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            enabled = !isSaving,
            onClick = {
                stateMessage = ""
                if (stateEmail.isBlank()) {
                    stateMessage = "Ingresa un email válido."
                    return@Button
                }
                isSaving = true
                val rolesList = parseRoles(stateRoles)   // <-- String -> List<String>
                val user = User(id = "", email = stateEmail, roles = rolesList)

                saveUser(
                    db = db,
                    user = user,
                    onSuccess = {
                        isSaving = false
                        navController.navigate("users")
                    },
                    onError = { e ->
                        isSaving = false
                        stateMessage = "Error al guardar: ${e.message}"
                    }
                )
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFC9252B),
                contentColor = Color.White
            )
        ) {
            Text(if (isSaving) "Guardando..." else "Guardar")
        }

        Spacer(modifier = Modifier.height(8.dp))

        IconButton(onClick = { navController.popBackStack() }) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                contentDescription = "Volver"
            )
        }

        if (stateMessage.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = stateMessage, color = Color.Red)
        }
    }
}
