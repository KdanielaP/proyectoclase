// data/UsersRepository.kt
package com.example.clase7.data

import com.example.clase7.models.User
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.toObject
import kotlinx.coroutines.tasks.await

private const val USERS_COLLECTION = "users"

class UsersRepository(
    private val db: FirebaseFirestore
) {
    suspend fun getUsers(): List<User> {
        val snapshot = db.collection(USERS_COLLECTION)
            .get()
            .await()

        return snapshot.documents.mapNotNull { doc ->
            val base = doc.toObject<User>()
            // Aseguramos id y campos manuales por si el documento no los mapea
            base?.copy(
                id = doc.id,
                email = (doc.get("email") as? String) ?: base.email,
                roles = when (val r = doc.get("roles")) {
                    is List<*> -> r.filterIsInstance<String>()
                    is String -> r.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    else -> base.roles
                }
            )
        }
    }
}
