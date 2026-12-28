package com.example.a216718_rimaniza_lab1

import android.app.Application
import android.database.sqlite.SQLiteConstraintException
import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    val sessionOwner: ViewModelStoreOwner = object : ViewModelStoreOwner {
        override val viewModelStore = ViewModelStore()
    }

    // No Firebase dependency for account registration, login or logout.
    private val accounts = LocalAccountRepository(LocalAccountDatabase.getDatabase(application))

    var account by mutableStateOf<AccountSession?>(null)
        private set
    var busy by mutableStateOf(false)
        private set
    var message by mutableStateOf<String?>(null)
        private set

    var isSigningUp by mutableStateOf(false)
        private set
    var registeredEmail by mutableStateOf<String?>(null)
        private set
    var registrationNotice by mutableStateOf<String?>(null)
        private set

    init {
        runAccountOperation { account = accounts.restoreSession() }
    }

    fun clearMessage() {
        message = null
        registrationNotice = null
    }

    fun openSignUp() {
        if (busy) return
        clearMessage()
        registeredEmail = null
        isSigningUp = true
    }

    fun openLogin() {
        if (busy) return
        clearMessage()
        registeredEmail = null
        isSigningUp = false
    }

    fun signIn(email: String, password: String) {
        if (busy) return
        clearMessage()
        val address = normalizeEmail(email)
        if (address.length > 254 || !Patterns.EMAIL_ADDRESS.matcher(address).matches() ||
            password.isEmpty() || password.length > 128) {
            message = "Enter a valid email address and password."
            return
        }
        runAccountOperation {
            val session = accounts.login(address, password)
            if (session == null) message = "Incorrect email or password. Sign up first if you are new."
            else account = session
        }
    }

    fun signUp(name: String, email: String, password: String, confirmation: String) {
        if (busy) return
        val cleanName = name.trim()
        val address = normalizeEmail(email)
        when {
            cleanName.isBlank() || cleanName.length > 80 -> { message = "Enter a name (1–80 characters)."; return }
            address.length > 254 || !Patterns.EMAIL_ADDRESS.matcher(address).matches() -> {
                message = "Enter a valid email address."; return
            }
            password.length !in 12..128 -> { message = "Use 12–128 characters for your password."; return }
            password != confirmation -> { message = "Your passwords do not match."; return }
        }
        runAccountOperation {
            accounts.register(cleanName, address, password)
            // Save only the new user in Room. Leave account null until an explicit login.
            registeredEmail = address
            registrationNotice = "Account created successfully! Please log in."
            isSigningUp = false
        }
    }

    private fun runAccountOperation(operation: suspend () -> Unit) {
        if (busy) return
        busy = true
        clearMessage()
        viewModelScope.launch {
            try {
                operation()
            } catch (e: CancellationException) {
                throw e
            } catch (e: SQLiteConstraintException) {
                message = "An account with that email already exists on this device. Please log in."
            } catch (e: Exception) {
                message = "Could not complete the account operation. Check the device storage and try again."
            } finally {
                busy = false
            }
        }
    }

    fun signOut() = runAccountOperation {
        // This changes the persisted login session, not any saved account or its wellness data.
        accounts.logout()
        account = null
        registeredEmail = null
        isSigningUp = false
        sessionOwner.viewModelStore.clear()
    }

    override fun onCleared() {
        sessionOwner.viewModelStore.clear()
        super.onCleared()
    }
}
