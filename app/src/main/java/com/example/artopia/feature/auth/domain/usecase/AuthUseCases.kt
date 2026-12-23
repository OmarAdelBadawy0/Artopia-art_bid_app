package com.example.artopia.feature.auth.domain.usecase

import com.example.artopia.domain.repository.AuthRepository
import javax.inject.Inject

class ValidateEmailUseCase @Inject constructor() {
    private val emailRegex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$")

    operator fun invoke(email: String): String? {
        if (email.isBlank()) return "Email or username is required"
        if (email.contains("@") && !emailRegex.matches(email)) {
            return "Please enter a valid email address"
        }
        return null
    }
}

class ValidatePasswordUseCase @Inject constructor() {
    operator fun invoke(password: String): String? {
        if (password.isBlank()) return "Password is required"
        if (password.length < 6) return "Password must be at least 6 characters"
        return null
    }
}

class ValidateFullNameUseCase @Inject constructor() {
    operator fun invoke(name: String): String? {
        if (name.isBlank()) return "Full name is required"
        if (name.trim().length < 2) return "Name must be at least 2 characters"
        return null
    }
}

class SignInUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): Result<Unit> {
        return authRepository.signIn(email, password)
    }
}

class SignUpUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String, fullName: String): Result<Unit> {
        return authRepository.signUp(email, password, fullName)
    }
}
