package com.example.service

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Base64
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.example.data.local.DevotionalDao
import com.example.data.local.UserAccountEntity
import com.example.data.local.UserSessionEntity
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.TimeZone
import java.util.UUID
import javax.crypto.Mac
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

enum class PasswordStrength(val labelTelugu: String, val labelEnglish: String, val score: Float) {
    WEAK("బలహీనం", "Weak", 0.33f),
    MEDIUM("మధ్యస్థం", "Medium", 0.66f),
    STRONG("బలమైనది", "Strong", 1.0f)
}

data class AuthenticatedUser(
    val userId: String,
    val fullName: String,
    val email: String,
    val mobileNumber: String,
    val authProvider: String,
    val accessToken: String,
    val refreshToken: String = "",
    val rememberMe: Boolean,
    val issuedAt: Long,
    val expiresAt: Long,
    val refreshExpiresAt: Long = expiresAt
)

sealed class AuthResult<out T> {
    data class Success<T>(val data: T, val messageTelugu: String, val messageEnglish: String) : AuthResult<T>()
    data class Error(val messageTelugu: String, val messageEnglish: String) : AuthResult<Nothing>()
}

/**
 * Cryptographic Authentication & Persistent Session Service for Divya Kathalu.
 * - Local accounts persist in Room using PBKDF2WithHmacSHA256 + 16-byte random salt (never plaintext).
 * - Duplicate email (and duplicate mobile when provided) checks are strictly enforced.
 * - Sessions use access tokens + refresh tokens with automatic token refresh and safe expiry cleanup.
 * - Google Sign-In uses Jetpack Credential Manager (GetSignInWithGoogleOption) + Firebase Auth + Firestore.
 */
class AuthService(private val dao: DevotionalDao) {

    private val secureRandom = SecureRandom()

    val activeSessionFlow: Flow<AuthenticatedUser?> = dao.observeActiveSession().map { session ->
        val now = System.currentTimeMillis()
        if (session == null || session.refreshExpiresAt <= now) null
        else session.toAuthenticatedUser()
    }

    /**
     * Restores the persisted login session on app launch or process recreation.
     * - If the access token is valid -> returns the user immediately.
     * - If the access token expired while the refresh token is still valid -> silently rotates access token.
     * - If the refresh token expired -> clears the expired session and returns null (triggers Login redirect).
     */
    suspend fun restoreOrRefreshSession(nowMillis: Long = System.currentTimeMillis()): AuthenticatedUser? {
        val session = dao.getActiveSession() ?: return null
        if (session.refreshExpiresAt <= nowMillis) {
            dao.clearActiveSession()
            return null
        }
        if (session.expiresAt <= nowMillis) {
            val newAccessExpiresAt = (nowMillis + ACCESS_TOKEN_TTL_MS).coerceAtMost(session.refreshExpiresAt)
            val newAccessToken = withContext(Dispatchers.Default) {
                generateSignedSessionToken(
                    userId = session.userId,
                    subject = session.email.lowercase(),
                    iat = nowMillis,
                    exp = newAccessExpiresAt,
                    tokenType = "access"
                )
            }
            val refreshed = session.copy(
                accessToken = newAccessToken,
                issuedAt = nowMillis,
                expiresAt = newAccessExpiresAt
            )
            dao.upsertActiveSession(refreshed)
            return refreshed.toAuthenticatedUser()
        }
        return session.toAuthenticatedUser()
    }

    suspend fun getCurrentUser(nowMillis: Long = System.currentTimeMillis()): AuthenticatedUser? =
        restoreOrRefreshSession(nowMillis)

    suspend fun register(
        fullName: String,
        email: String,
        mobileNumber: String = "",
        password: String,
        confirmPassword: String,
        acceptedTerms: Boolean
    ): AuthResult<UserAccountEntity> {
        val cleanName = fullName.trim()
        val cleanEmail = email.trim()
        val normalizedEmail = cleanEmail.lowercase()
        val cleanMobile = mobileNumber.trim()
        val normalizedMobile = if (cleanMobile.isNotEmpty()) normalizeMobile(cleanMobile) else ""

        if (cleanName.length < 2) {
            return AuthResult.Error(
                messageTelugu = "దయచేసి కనీసం 2 అక్షరాల పూర్తి పేరు నమోదు చేయండి.",
                messageEnglish = "Please enter your full name (at least 2 characters)."
            )
        }
        if (!isValidEmail(normalizedEmail)) {
            return AuthResult.Error(
                messageTelugu = "దయచేసి సరైన ఇమెయిల్ చిరునామాను నమోదు చేయండి.",
                messageEnglish = "Please enter a valid email address."
            )
        }
        if (cleanMobile.isNotEmpty() && !isValidMobile(normalizedMobile)) {
            return AuthResult.Error(
                messageTelugu = "దయచేసి సరైన 10 అంకెల మొబైల్ నంబర్ నమోదు చేయండి.",
                messageEnglish = "Please enter a valid 10-digit mobile number."
            )
        }
        val pwdError = validatePassword(password)
        if (pwdError != null) return pwdError

        if (password != confirmPassword) {
            return AuthResult.Error(
                messageTelugu = "పాస్‌వర్డ్ మరియు నిర్ధారణ పాస్‌వర్డ్ సరిపోలడం లేదు.",
                messageEnglish = "Password and Confirm Password do not match."
            )
        }
        if (!acceptedTerms) {
            return AuthResult.Error(
                messageTelugu = "కొనసాగడానికి నిబంధనలు & షరతులను అంగీకరించండి.",
                messageEnglish = "Please accept the Terms and Conditions to continue."
            )
        }

        // Duplicate email check
        if (dao.getUserByEmail(normalizedEmail) != null) {
            return AuthResult.Error(
                messageTelugu = "ఈ ఇమెయిల్ చిరునామాతో ఇప్పటికే ఖాతా ఉంది. దయచేసి లాగిన్ చేయండి.",
                messageEnglish = "An account with this email already exists. Please log in."
            )
        }

        // Duplicate mobile check (only when a mobile number was provided)
        if (normalizedMobile.isNotEmpty() && dao.getUserByMobile(normalizedMobile) != null) {
            return AuthResult.Error(
                messageTelugu = "ఈ మొబైల్ నంబర్‌తో ఇప్పటికే ఖాతా ఉంది. దయచేసి లాగిన్ చేయండి.",
                messageEnglish = "An account with this mobile number already exists. Please log in."
            )
        }

        val (saltBase64, hashBase64) = withContext(Dispatchers.Default) {
            val saltBytes = ByteArray(16).also { secureRandom.nextBytes(it) }
            val salt = Base64.encodeToString(saltBytes, Base64.NO_WRAP)
            val hash = hashPassword(password, saltBytes)
            salt to hash
        }
        val now = System.currentTimeMillis()

        val account = UserAccountEntity(
            userId = "usr_${UUID.randomUUID().toString().replace("-", "").take(16)}",
            fullName = cleanName,
            email = cleanEmail,
            emailNormalized = normalizedEmail,
            mobileNumber = cleanMobile,
            mobileNormalized = normalizedMobile,
            passwordHash = hashBase64,
            passwordSalt = saltBase64,
            authProvider = "local",
            firebaseUid = null,
            acceptedTerms = true,
            createdAt = now,
            updatedAt = now
        )
        dao.insertUserAccount(account)

        return AuthResult.Success(
            data = account,
            messageTelugu = "ఖాతా విజయవంతంగా నమోదు చేయబడింది! దివ్య కథలకు స్వాగతం.",
            messageEnglish = "Account created successfully! Welcome to Divya Kathalu."
        )
    }

    /**
     * Immediately creates and persists an authenticated session for a newly registered account
     * so first-time users proceed smoothly from Registration directly into Home.
     */
    suspend fun createSessionForAccount(
        account: UserAccountEntity,
        rememberMe: Boolean = true
    ): AuthenticatedUser {
        return createAndStoreSession(account, rememberMe).toAuthenticatedUser()
    }

    suspend fun login(
        identifier: String,
        password: String,
        rememberMe: Boolean
    ): AuthResult<AuthenticatedUser> {
        val cleanId = identifier.trim()
        if (cleanId.isEmpty()) {
            return AuthResult.Error(
                messageTelugu = "దయచేసి ఇమెయిల్ లేదా మొబైల్ నంబర్ నమోదు చేయండి.",
                messageEnglish = "Please enter your email address or mobile number."
            )
        }
        if (password.isEmpty()) {
            return AuthResult.Error(
                messageTelugu = "దయచేసి మీ పాస్‌వర్డ్ నమోదు చేయండి.",
                messageEnglish = "Please enter your password."
            )
        }

        val account = findAccountByIdentifier(cleanId)
            ?: return AuthResult.Error(
                messageTelugu = "ఈ ఇమెయిల్ లేదా మొబైల్ నంబర్‌తో ఖాతా కనుగొనబడలేదు.",
                messageEnglish = "No account found with this email or mobile number."
            )

        if (account.authProvider == "google" && account.passwordHash.isBlank()) {
            return AuthResult.Error(
                messageTelugu = "ఈ ఖాతా Google ద్వారా నమోదు చేయబడింది. దయచేసి Google లాగిన్ ఉపయోగించండి.",
                messageEnglish = "This account uses Google Sign-In. Please continue with Google."
            )
        }

        val passwordMatches = withContext(Dispatchers.Default) {
            val saltBytes = try {
                Base64.decode(account.passwordSalt, Base64.NO_WRAP)
            } catch (_: Exception) {
                ByteArray(0)
            }
            if (saltBytes.isEmpty()) return@withContext false
            val expectedHash = hashPassword(password, saltBytes)
            constantTimeEquals(expectedHash, account.passwordHash)
        }
        if (!passwordMatches) {
            return AuthResult.Error(
                messageTelugu = "పాస్‌వర్డ్ తప్పుగా ఉంది. దయచేసి మళ్ళీ ప్రయత్నించండి.",
                messageEnglish = "Incorrect password. Please try again."
            )
        }

        val session = createAndStoreSession(account, rememberMe)
        return AuthResult.Success(
            data = session.toAuthenticatedUser(),
            messageTelugu = "స్వాగతం, ${account.fullName}!",
            messageEnglish = "Welcome back, ${account.fullName}!"
        )
    }

    suspend fun forgotPasswordReset(
        identifier: String,
        newPassword: String,
        confirmPassword: String
    ): AuthResult<Unit> {
        val cleanId = identifier.trim()
        if (cleanId.isEmpty()) {
            return AuthResult.Error(
                messageTelugu = "దయచేసి నమోదైన ఇమెయిల్ లేదా మొబైల్ నంబర్ నమోదు చేయండి.",
                messageEnglish = "Please enter your registered email or mobile number."
            )
        }
        val account = findAccountByIdentifier(cleanId)
            ?: return AuthResult.Error(
                messageTelugu = "ఈ ఇమెయిల్ లేదా మొబైల్ నంబర్‌తో ఖాతా కనుగొనబడలేదు.",
                messageEnglish = "No account found for the given email or mobile number."
            )

        val pwdError = validatePassword(newPassword)
        if (pwdError != null) return pwdError

        if (newPassword != confirmPassword) {
            return AuthResult.Error(
                messageTelugu = "కొత్త పాస్‌వర్డ్ మరియు నిర్ధారణ పాస్‌వర్డ్ సరిపోలడం లేదు.",
                messageEnglish = "New password and confirmation do not match."
            )
        }

        val (newSaltB64, newHashB64) = withContext(Dispatchers.Default) {
            val newSaltBytes = ByteArray(16).also { secureRandom.nextBytes(it) }
            val salt = Base64.encodeToString(newSaltBytes, Base64.NO_WRAP)
            val hash = hashPassword(newPassword, newSaltBytes)
            salt to hash
        }

        dao.upsertUserAccount(
            account.copy(
                passwordHash = newHashB64,
                passwordSalt = newSaltB64,
                authProvider = if (account.authProvider == "google") "local" else account.authProvider,
                updatedAt = System.currentTimeMillis()
            )
        )
        // Clear any existing session so user authenticates cleanly with the new password
        dao.clearActiveSession()

        return AuthResult.Success(
            data = Unit,
            messageTelugu = "పాస్‌వర్డ్ విజయవంతంగా మార్చబడింది! కొత్త పాస్‌వర్డ్‌తో లాగిన్ చేయండి.",
            messageEnglish = "Password reset successfully! Please log in with your new password."
        )
    }

    suspend fun signInWithGoogleProfile(
        firebaseUid: String,
        fullName: String,
        email: String
    ): AuthResult<AuthenticatedUser> {
        val cleanEmail = email.trim()
        val normalizedEmail = cleanEmail.lowercase()
        val cleanName = fullName.trim().ifBlank { cleanEmail.substringBefore("@").ifBlank { "Devotee" } }
        val now = System.currentTimeMillis()

        val existing = dao.getUserByFirebaseUid(firebaseUid)
            ?: if (normalizedEmail.isNotBlank()) dao.getUserByEmail(normalizedEmail) else null

        val account = if (existing != null) {
            existing.copy(
                fullName = cleanName,
                firebaseUid = firebaseUid,
                updatedAt = now
            ).also { dao.upsertUserAccount(it) }
        } else {
            UserAccountEntity(
                userId = "gusr_${firebaseUid.take(20)}",
                fullName = cleanName,
                email = cleanEmail,
                emailNormalized = normalizedEmail,
                mobileNumber = "",
                mobileNormalized = "",
                passwordHash = "",
                passwordSalt = "",
                authProvider = "google",
                firebaseUid = firebaseUid,
                acceptedTerms = true,
                createdAt = now,
                updatedAt = now
            ).also { dao.upsertUserAccount(it) }
        }

        val session = createAndStoreSession(account, rememberMe = true)
        return AuthResult.Success(
            data = session.toAuthenticatedUser(),
            messageTelugu = "Google ఖాతాతో స్వాగతం, ${account.fullName}!",
            messageEnglish = "Signed in with Google as ${account.fullName}!"
        )
    }

    suspend fun logout() {
        dao.clearActiveSession()
    }

    private suspend fun findAccountByIdentifier(identifier: String): UserAccountEntity? {
        val normalizedEmail = identifier.trim().lowercase()
        if (identifier.contains("@")) {
            return dao.getUserByEmail(normalizedEmail)
        }
        val normalizedMobile = normalizeMobile(identifier)
        if (normalizedMobile.length >= 10) {
            val byMobile = dao.getUserByMobile(normalizedMobile)
            if (byMobile != null) return byMobile
        }
        return dao.getUserByEmail(normalizedEmail)
    }

    private suspend fun createAndStoreSession(
        account: UserAccountEntity,
        rememberMe: Boolean,
        nowMillis: Long = System.currentTimeMillis()
    ): UserSessionEntity {
        val refreshTtlMs = if (rememberMe) REMEMBER_ME_TTL_MS else STANDARD_SESSION_TTL_MS
        val refreshExpiresAt = nowMillis + refreshTtlMs
        val accessExpiresAt = (nowMillis + ACCESS_TOKEN_TTL_MS).coerceAtMost(refreshExpiresAt)
        val (accessToken, refreshToken) = withContext(Dispatchers.Default) {
            val access = generateSignedSessionToken(account.userId, account.emailNormalized, nowMillis, accessExpiresAt, "access")
            val refresh = generateSignedSessionToken(account.userId, account.emailNormalized, nowMillis, refreshExpiresAt, "refresh")
            access to refresh
        }

        val session = UserSessionEntity(
            id = 1,
            userId = account.userId,
            accessToken = accessToken,
            refreshToken = refreshToken,
            rememberMe = rememberMe,
            authProvider = account.authProvider,
            fullName = account.fullName,
            email = account.email,
            mobileNumber = account.mobileNumber,
            issuedAt = nowMillis,
            expiresAt = accessExpiresAt,
            refreshExpiresAt = refreshExpiresAt
        )
        dao.upsertActiveSession(session)
        return session
    }

    private fun generateSignedSessionToken(
        userId: String,
        subject: String,
        iat: Long,
        exp: Long,
        tokenType: String = "access"
    ): String {
        val header = Base64.encodeToString(
            """{"alg":"HS256","typ":"JWT"}""".toByteArray(Charsets.UTF_8),
            Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP
        )
        val payload = Base64.encodeToString(
            """{"sub":"$userId","email":"$subject","use":"$tokenType","iat":${iat / 1000},"exp":${exp / 1000}}""".toByteArray(Charsets.UTF_8),
            Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP
        )
        val ephemeralKey = ByteArray(32).also { secureRandom.nextBytes(it) }
        val mac = Mac.getInstance("HmacSHA256").apply {
            init(SecretKeySpec(ephemeralKey, "HmacSHA256"))
        }
        val sig = Base64.encodeToString(
            mac.doFinal("$header.$payload".toByteArray(Charsets.UTF_8)),
            Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP
        )
        return "$header.$payload.$sig"
    }

    private fun hashPassword(password: String, salt: ByteArray): String {
        val spec = PBEKeySpec(password.toCharArray(), salt, PBKDF2_ITERATIONS, KEY_LENGTH_BITS)
        return try {
            val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            val derived = factory.generateSecret(spec).encoded
            "pbkdf2_sha256\$$PBKDF2_ITERATIONS\$${Base64.encodeToString(derived, Base64.NO_WRAP)}"
        } finally {
            spec.clearPassword()
        }
    }

    private fun constantTimeEquals(a: String, b: String): Boolean {
        return MessageDigest.isEqual(a.toByteArray(Charsets.UTF_8), b.toByteArray(Charsets.UTF_8))
    }

    private fun validatePassword(password: String): AuthResult.Error? {
        if (password.length < 8) {
            return AuthResult.Error(
                messageTelugu = "పాస్‌వర్డ్ కనీసం 8 అక్షరాలు ఉండాలి.",
                messageEnglish = "Password must be at least 8 characters long."
            )
        }
        val hasLetter = password.any { it.isLetter() }
        val hasDigit = password.any { it.isDigit() }
        if (!hasLetter || !hasDigit) {
            return AuthResult.Error(
                messageTelugu = "పాస్‌వర్డ్‌లో కనీసం ఒక అక్షరం మరియు ఒక అంకె ఉండాలి.",
                messageEnglish = "Password must include at least one letter and one number."
            )
        }
        return null
    }

    private fun UserSessionEntity.toAuthenticatedUser() = AuthenticatedUser(
        userId = userId,
        fullName = fullName,
        email = email,
        mobileNumber = mobileNumber,
        authProvider = authProvider,
        accessToken = accessToken,
        refreshToken = refreshToken,
        rememberMe = rememberMe,
        issuedAt = issuedAt,
        expiresAt = expiresAt,
        refreshExpiresAt = refreshExpiresAt
    )

    companion object {
        private const val PBKDF2_ITERATIONS = 65_536
        private const val KEY_LENGTH_BITS = 256
        private const val TAG = "DivyaAuth"
        const val ACCESS_TOKEN_TTL_MS = 60L * 60 * 1000 // 1 hour
        const val STANDARD_SESSION_TTL_MS = 24L * 60 * 60 * 1000 // 24 hours
        const val REMEMBER_ME_TTL_MS = 30L * 24 * 60 * 60 * 1000 // 30 days

        private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

        fun isValidEmail(email: String): Boolean = EMAIL_REGEX.matches(email.trim())

        fun normalizeMobile(mobile: String): String {
            val digits = mobile.filter { it.isDigit() }
            return when {
                digits.length == 12 && digits.startsWith("91") -> digits.substring(2)
                digits.length == 11 && digits.startsWith("0") -> digits.substring(1)
                else -> digits
            }
        }

        fun isValidMobile(normalizedMobile: String): Boolean =
            normalizedMobile.length == 10 && normalizedMobile.all { it.isDigit() }

        fun evaluatePasswordStrength(password: String): PasswordStrength {
            if (password.length < 8) return PasswordStrength.WEAK
            val hasUpper = password.any { it.isUpperCase() }
            val hasLower = password.any { it.isLowerCase() }
            val hasDigit = password.any { it.isDigit() }
            val hasSpecial = password.any { !it.isLetterOrDigit() }
            val criteria = listOf(hasUpper, hasLower, hasDigit, hasSpecial).count { it }
            return when {
                password.length >= 10 && criteria >= 3 -> PasswordStrength.STRONG
                criteria >= 2 -> PasswordStrength.MEDIUM
                else -> PasswordStrength.WEAK
            }
        }

        /**
         * Resolves the OAuth 2.0 Web Client ID (client_type 3) from the build-generated
         * `google_web_client_id` resource (sourced from `app/google-services.json` or secure CI
         * configuration without colliding with Firebase's `default_web_client_id` resource).
         */
        fun resolveGoogleWebClientId(context: Context): String {
            return runCatching {
                context.getString(R.string.google_web_client_id).trim()
            }.getOrDefault("")
        }

        fun isGoogleSignInConfigured(context: Context): Boolean =
            resolveGoogleWebClientId(context).isNotBlank()

        /**
         * Interactive Google Sign-In using Jetpack Credential Manager (GetSignInWithGoogleOption)
         * and Firebase Authentication. Uses strictly one option per GetCredentialRequest.
         */
        suspend fun signInWithGoogleInteractive(
            context: Context,
            preferredLanguageCode: String,
            darkThemeEnabled: Boolean
        ): Result<Triple<String, String, String>> {
            val clientId = resolveGoogleWebClientId(context)
            if (clientId.isBlank()) {
                Log.e(TAG, "Google Sign-In Web Client ID (client_type 3) is not configured.")
                return Result.failure(
                    IllegalStateException("Google Sign-In is not configured on this build.")
                )
            }
            val activity = findActivity(context)
                ?: return Result.failure(IllegalStateException("Google Sign-In requires an active screen."))

            val credentialManager = CredentialManager.create(activity)
            val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(signInOption)
                .build()

            return try {
                val credential = credentialManager.getCredential(activity, request).credential
                if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
                    val firebaseAuthResult = Firebase.auth
                        .signInWithCredential(GoogleAuthProvider.getCredential(googleCred.idToken, null))
                        .await()
                    val firebaseUser = firebaseAuthResult.user
                        ?: return Result.failure(IllegalStateException("Firebase user was null after Google Sign-In."))
                    val uid = firebaseUser.uid
                    val displayName = firebaseUser.displayName ?: googleCred.displayName ?: "భక్తుడు"
                    val email = firebaseUser.email ?: googleCred.id

                    // Best-effort Firestore profile sync strictly matching firestore.rules
                    syncGoogleProfileToFirestore(
                        context = context,
                        uid = uid,
                        fullName = displayName,
                        email = email,
                        preferredLanguageCode = preferredLanguageCode,
                        darkThemeEnabled = darkThemeEnabled
                    )
                    Result.success(Triple(uid, displayName, email))
                } else {
                    Result.failure(IllegalStateException("Unexpected credential type received."))
                }
            } catch (e: GetCredentialCancellationException) {
                Log.w(TAG, "Google Sign-In cancelled or dismissed: ${e.message}", e)
                Result.failure(e)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Google Sign-In failed", e)
                Result.failure(e)
            }
        }

        private suspend fun syncGoogleProfileToFirestore(
            context: Context,
            uid: String,
            fullName: String,
            email: String,
            preferredLanguageCode: String,
            darkThemeEnabled: Boolean
        ) {
            try {
                val dbId = context.applicationContext.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                val docRef = db.collection("users").document(uid)
                val existing = docRef.get().await()
                if (existing.exists()) {
                    docRef.update(
                        mapOf(
                            "fullName" to fullName.take(100),
                            "email" to email.take(150),
                            "preferredLanguage" to preferredLanguageCode.take(10),
                            "theme" to if (darkThemeEnabled) "dark" else "light",
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    docRef.set(
                        mapOf(
                            "fullName" to fullName.take(100),
                            "email" to email.take(150),
                            "preferredLanguage" to preferredLanguageCode.take(10),
                            "favoriteDeities" to emptyList<String>(),
                            "favoriteCategories" to emptyList<String>(),
                            "notificationEnabled" to true,
                            "timezone" to (TimeZone.getDefault().id ?: "Asia/Kolkata").take(80),
                            "theme" to if (darkThemeEnabled) "dark" else "light",
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Firestore profile sync skipped/failed (offline or rules): ${e.message}")
            }
        }

        private tailrec fun findActivity(context: Context): Activity? = when (context) {
            is Activity -> context
            is ContextWrapper -> findActivity(context.baseContext)
            else -> null
        }

        suspend fun signOutGoogleSession(context: Context) {
            withContext(NonCancellable) {
                try {
                    val credentialManager = CredentialManager.create(context)
                    credentialManager.clearCredentialState(ClearCredentialStateRequest())
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to clear credential state: ${e.message}")
                } finally {
                    try {
                        Firebase.auth.signOut()
                    } catch (e: Exception) {
                        Log.w(TAG, "Firebase signOut warning: ${e.message}")
                    }
                }
            }
        }
    }
}
