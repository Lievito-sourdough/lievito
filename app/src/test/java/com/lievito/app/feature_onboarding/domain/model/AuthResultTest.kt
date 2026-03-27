package com.lievito.app.feature_onboarding.domain.model

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*

class AuthResultTest {

    @Test
    fun `AuthResult Success contains data`() {
        val session = Session("token", "refresh", "userId")
        val result = AuthResult.Success(session)
        
        assertTrue(result is AuthResult.Success)
        assertEquals("token", result.data.accessToken)
        assertEquals("refresh", result.data.refreshToken)
        assertEquals("userId", result.data.userId)
    }

    @Test
    fun `AuthResult Error contains message`() {
        val result = AuthResult.Error("Something went wrong")
        
        assertTrue(result is AuthResult.Error)
        assertEquals("Something went wrong", result.message)
    }

    @Test
    fun `AuthResult Loading is singleton`() {
        assertSame(AuthResult.Loading, AuthResult.Loading)
    }

    @Test
    fun `AuthResult EmailConfirmationPending is singleton`() {
        assertSame(AuthResult.EmailConfirmationPending, AuthResult.EmailConfirmationPending)
    }

    @Test
    fun `Session has correct properties`() {
        val session = Session("access", "refresh", "uuid")
        
        assertEquals("access", session.accessToken)
        assertEquals("refresh", session.refreshToken)
        assertEquals("uuid", session.userId)
    }
}