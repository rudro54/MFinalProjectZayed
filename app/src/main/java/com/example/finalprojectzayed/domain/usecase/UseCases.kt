package com.example.finalprojectzayed.domain.usecase

import com.example.finalprojectzayed.data.local.entity.SessionEntity
import com.example.finalprojectzayed.data.local.entity.UserEntity
import com.example.finalprojectzayed.data.repository.QuoteRepository
import com.example.finalprojectzayed.data.repository.SessionRepository
import com.example.finalprojectzayed.data.repository.UserRepository

class AddSession(private val repo: SessionRepository) {
    suspend operator fun invoke(session: SessionEntity): Long = repo.addSession(session)
}

class GetSessions(private val repo: SessionRepository) {
    suspend operator fun invoke(userId: Long) = repo.getAllSessionsForUser(userId)
}

class GetCompletedCount(private val repo: SessionRepository) {
    // Now requires a userId so counts are per-user
    suspend operator fun invoke(type: String, userId: Long) = repo.getCompletedCount(type, userId)
}

class SignUpUser(private val repo: UserRepository) {
    suspend operator fun invoke(user: UserEntity): Long = repo.signUp(user)
}

class GetUserByEmail(private val repo: UserRepository) {
    suspend operator fun invoke(email: String): UserEntity? = repo.getByEmail(email)
}

class GetRandomQuote(private val repo: QuoteRepository) {
    suspend operator fun invoke(): String? = repo.getRandomQuote()
}
