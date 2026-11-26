package com.flexplus.pda.data

import kotlinx.coroutines.delay

class AuthException(message: String) : Exception(message)

/**
 * Fake auth backend. Replace the bodies with Retrofit/Ktor calls to your FLEX+ API.
 * Demo rule: any ID works with a password of 4+ characters; "0000" simulates a rejected login.
 */
class AuthRepository(private val session: SessionManager) {

    suspend fun connectClient(clientId: String, password: String, server: String): Result<Unit> {
        delay(NETWORK_DELAY_MS)
        if (password == REJECTED_PASSWORD) {
            return Result.failure(AuthException("Invalid Client ID or password"))
        }
        session.startClientSession(clientId, server)
        return Result.success(Unit)
    }

    suspend fun login(userId: String, password: String): Result<Unit> {
        delay(NETWORK_DELAY_MS)
        if (session.clientId == null) {
            return Result.failure(AuthException("Connect to a server first"))
        }
        if (password == REJECTED_PASSWORD) {
            return Result.failure(AuthException("Invalid User ID or password"))
        }
        session.completeLogin(
            userId = userId,
            storeName = "TradeOn Wholesale Store",
            phone = "0893564776",
        )
        return Result.success(Unit)
    }

    suspend fun requestPasswordReset(email: String): Result<Unit> {
        delay(NETWORK_DELAY_MS)
        return Result.success(Unit)
    }

    private companion object {
        const val NETWORK_DELAY_MS = 900L
        const val REJECTED_PASSWORD = "0000"
    }
}
