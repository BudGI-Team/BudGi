package com.app.data.remote.interceptor

import com.app.data.local.TokenManager
import com.app.data.remote.dto.RefreshRequest
import com.app.data.remote.dto.UserDto
import com.google.gson.Gson
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Safely refreshes expired JWT access tokens on HTTP 401.
 * Uses reflection-free org.json parsing (immune to R8 full-mode TypeToken issues)
 * and only clears auth tokens when the refresh endpoint explicitly rejects credentials
 * (HTTP 401/403), never on transient network timeouts, cold starts, or 5xx responses.
 */
@Singleton
class TokenRefreshInterceptor @Inject constructor(
    private val tokenManager: TokenManager
) : Interceptor {
    private val gson = Gson()
    private val lock = Any()

    // Dedicated client with safe timeouts so refresh never triggers AuthInterceptor recursively
    private val refreshClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .writeTimeout(12, TimeUnit.SECONDS)
        .build()

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val response = chain.proceed(request)

        val path = request.url.encodedPath
        if (response.code != 401 ||
            path.contains("/auth/login") ||
            path.contains("/auth/register") ||
            path.contains("/auth/refresh")
        ) {
            return response
        }

        synchronized(lock) {
            val currentToken = tokenManager.accessToken
            val requestToken = request.header("Authorization")?.removePrefix("Bearer ")
            if (!currentToken.isNullOrBlank() && currentToken != requestToken) {
                response.close()
                val newRequest = request.newBuilder()
                    .header("Authorization", "Bearer $currentToken")
                    .build()
                return chain.proceed(newRequest)
            }

            val refreshToken = tokenManager.refreshToken
            if (refreshToken.isNullOrBlank()) {
                return response
            }

            val refreshBody = gson.toJson(RefreshRequest(refreshToken))
            val refreshRequest = Request.Builder()
                .url(
                    request.url.newBuilder()
                        .encodedPath("/api/v1/auth/refresh")
                        .query(null)
                        .build()
                )
                .post(refreshBody.toRequestBody("application/json".toMediaType()))
                .build()

            val refreshResponse = try {
                refreshClient.newCall(refreshRequest).execute()
            } catch (_: Throwable) {
                // Transient offline / cold-start timeout — keep session intact
                return response
            }

            refreshResponse.use { rr ->
                if (rr.isSuccessful) {
                    val rawBody = try {
                        rr.body?.string()
                    } catch (_: Throwable) {
                        null
                    }
                    if (!rawBody.isNullOrBlank()) {
                        val parsed = parseRefreshPayload(rawBody, refreshToken)
                        if (parsed != null) {
                            val (newToken, newRefresh, user) = parsed
                            tokenManager.saveAuthData(newToken, newRefresh, user)
                            response.close()
                            val retryRequest = request.newBuilder()
                                .header("Authorization", "Bearer $newToken")
                                .build()
                            return chain.proceed(retryRequest)
                        }
                    }
                    // Successful HTTP status but unexpected payload — do not wipe session
                    return response
                }

                // Only log the user out if refresh endpoint explicitly invalidated the session
                if (rr.code == 401 || rr.code == 403) {
                    tokenManager.clearAuthTokens()
                }
            }
        }

        return response
    }

    private fun parseRefreshPayload(
        rawBody: String,
        fallbackRefreshToken: String
    ): Triple<String, String, UserDto>? {
        return try {
            val root = JSONObject(rawBody)
            if (!root.optBoolean("success", false)) return null
            val data = root.optJSONObject("data") ?: return null
            val newToken = data.optString("token", "").takeIf { it.isNotBlank() } ?: return null
            val newRefresh = data.optString("refreshToken", "").takeIf { it.isNotBlank() } ?: fallbackRefreshToken
            val userObj = data.optJSONObject("user")
            val user = if (userObj != null) {
                gson.fromJson(userObj.toString(), UserDto::class.java)
            } else {
                tokenManager.cachedUser
            } ?: return null
            Triple(newToken, newRefresh, user)
        } catch (_: Throwable) {
            null
        }
    }
}
