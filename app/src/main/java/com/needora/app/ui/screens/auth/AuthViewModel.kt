package com.needora.app.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.needora.app.data.auth.AuthRepository
import com.needora.app.data.auth.AuthResult
import com.needora.app.data.auth.AuthSession
import com.needora.app.data.auth.AuthValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginFormState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val formError: String? = null,
    val isSubmitting: Boolean = false,
)

data class RegisterFormState(
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val fullNameError: String? = null,
    val emailError: String? = null,
    val phoneError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val formError: String? = null,
    val isSubmitting: Boolean = false,
)

class AuthViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {

    val sessionState: StateFlow<AuthSession> =
        authRepository.sessionFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AuthSession(),
        )

    private val _loginState = MutableStateFlow(LoginFormState())
    val loginState: StateFlow<LoginFormState> = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow(RegisterFormState())
    val registerState: StateFlow<RegisterFormState> = _registerState.asStateFlow()

    fun onLoginEmailChange(value: String) {
        _loginState.update { it.copy(email = value, emailError = null, formError = null) }
    }

    fun onLoginPasswordChange(value: String) {
        _loginState.update { it.copy(password = value, passwordError = null, formError = null) }
    }

    fun submitLogin(onSuccess: () -> Unit) {
        val current = _loginState.value
        val emailError = AuthValidator.validateEmail(current.email)
        val passwordError = AuthValidator.validateLoginPassword(current.password)

        if (emailError != null || passwordError != null) {
            _loginState.update {
                it.copy(
                    emailError = emailError,
                    passwordError = passwordError,
                    formError = null,
                )
            }
            return
        }

        _loginState.update { it.copy(isSubmitting = true, formError = null) }
        viewModelScope.launch {
            when (val result = authRepository.login(current.email, current.password)) {
                is AuthResult.Success -> {
                    _loginState.value = LoginFormState()
                    onSuccess()
                }
                is AuthResult.Error -> {
                    _loginState.update {
                        it.copy(isSubmitting = false, formError = result.message)
                    }
                }
            }
        }
    }

    fun onRegisterNameChange(value: String) {
        _registerState.update { it.copy(fullName = value, fullNameError = null, formError = null) }
    }

    fun onRegisterEmailChange(value: String) {
        _registerState.update { it.copy(email = value, emailError = null, formError = null) }
    }

    fun onRegisterPhoneChange(value: String) {
        _registerState.update { it.copy(phone = value, phoneError = null, formError = null) }
    }

    fun onRegisterPasswordChange(value: String) {
        _registerState.update { it.copy(password = value, passwordError = null, formError = null) }
    }

    fun onRegisterConfirmPasswordChange(value: String) {
        _registerState.update {
            it.copy(confirmPassword = value, confirmPasswordError = null, formError = null)
        }
    }

    fun submitRegister(onSuccess: () -> Unit) {
        val current = _registerState.value
        val nameError = AuthValidator.validateFullName(current.fullName)
        val emailError = AuthValidator.validateEmail(current.email)
        val phoneError = AuthValidator.validatePhone(current.phone)
        val passwordError = AuthValidator.validatePassword(current.password)
        val confirmError = AuthValidator.validateConfirmPassword(current.password, current.confirmPassword)

        if (listOf(nameError, emailError, phoneError, passwordError, confirmError).any { it != null }) {
            _registerState.update {
                it.copy(
                    fullNameError = nameError,
                    emailError = emailError,
                    phoneError = phoneError,
                    passwordError = passwordError,
                    confirmPasswordError = confirmError,
                    formError = null,
                )
            }
            return
        }

        _registerState.update { it.copy(isSubmitting = true, formError = null) }
        viewModelScope.launch {
            when (
                val result = authRepository.register(
                    fullName = current.fullName,
                    email = current.email,
                    phone = current.phone,
                    password = current.password,
                )
            ) {
                is AuthResult.Success -> {
                    _registerState.value = RegisterFormState()
                    onSuccess()
                }
                is AuthResult.Error -> {
                    _registerState.update {
                        it.copy(isSubmitting = false, formError = result.message)
                    }
                }
            }
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            authRepository.logout()
            _loginState.value = LoginFormState()
            _registerState.value = RegisterFormState()
            onLoggedOut()
        }
    }

    companion object {
        fun provideFactory(
            authRepository: AuthRepository,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(AuthViewModel::class.java)) {
                    "Unknown ViewModel class: ${modelClass.name}"
                }
                return AuthViewModel(authRepository) as T
            }
        }
    }
}
