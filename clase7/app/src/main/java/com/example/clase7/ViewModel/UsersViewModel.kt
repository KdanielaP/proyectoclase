
package com.example.clase7.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.clase7.data.UsersRepository
import com.example.clase7.models.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

data class UsersUiState(
    val isLoading: Boolean = false,
    val users: List<User> = emptyList(),
    val error: String? = null
)

class UsersViewModel(
    private val repo: UsersRepository
) : ViewModel() {

    var uiState: androidx.compose.runtime.MutableState<UsersUiState> =
        androidx.compose.runtime.mutableStateOf(UsersUiState(isLoading = true))
        private set

    init {
        refresh()
    }

    fun refresh() {
        uiState.value = uiState.value.copy(isLoading = true, error = null)
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val list = repo.getUsers()
                uiState.value = UsersUiState(
                    isLoading = false,
                    users = list,
                    error = null
                )
            } catch (e: Exception) {
                uiState.value = UsersUiState(
                    isLoading = false,
                    users = emptyList(),
                    error = e.message ?: "Error inesperado"
                )
            }
        }
    }
}
