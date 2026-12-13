package com.himma.app.core.ai

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.himma.app.domain.model.AiProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

/**
 * Encrypts and stores the user's BYOK AI API keys locally per provider using Android Keystore AES-GCM.
 * Keys never leave the device except when explicitly sent to the user's chosen AI endpoint.
 */
@Singleton
class AiCryptoStorage @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _configuredProviders = MutableStateFlow(computeConfiguredProviders())
    val configuredProvidersFlow: Flow<Set<AiProvider>> = _configuredProviders.asStateFlow()

    private fun computeConfiguredProviders(): Set<AiProvider> {
        val hasLegacy = prefs.contains(LEGACY_KEY_ENCRYPTED_API_KEY)
        return AiProvider.entries.filter { provider ->
            prefs.contains(prefKeyFor(provider)) || (hasLegacy && provider == AiProvider.GEMINI)
        }.toSet()
    }

    fun hasApiKey(provider: AiProvider): Boolean = provider in _configuredProviders.value

    suspend fun saveApiKey(provider: AiProvider, rawKey: String) = withContext(Dispatchers.IO) {
        val trimmed = rawKey.trim()
        if (trimmed.isEmpty()) {
            clearApiKey(provider)
            return@withContext
        }
        val secretKey = getOrCreateSecretKey()
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, secretKey)
        val iv = cipher.iv
        val encryptedBytes = cipher.doFinal(trimmed.toByteArray(Charsets.UTF_8))

        val ivBase64 = Base64.encodeToString(iv, Base64.NO_WRAP)
        val cipherBase64 = Base64.encodeToString(encryptedBytes, Base64.NO_WRAP)
        prefs.edit()
            .putString(prefKeyFor(provider), "$ivBase64:$cipherBase64")
            .remove(LEGACY_KEY_ENCRYPTED_API_KEY)
            .apply()
        _configuredProviders.value = computeConfiguredProviders()
    }

    suspend fun getApiKey(provider: AiProvider): String? = withContext(Dispatchers.IO) {
        var stored = prefs.getString(prefKeyFor(provider), null)
        if (stored == null) {
            val legacy = prefs.getString(LEGACY_KEY_ENCRYPTED_API_KEY, null)
            if (legacy != null) {
                // One-time migration from single-key storage to per-provider slot
                prefs.edit()
                    .putString(prefKeyFor(provider), legacy)
                    .remove(LEGACY_KEY_ENCRYPTED_API_KEY)
                    .apply()
                _configuredProviders.value = computeConfiguredProviders()
                stored = legacy
            }
        }
        if (stored == null) return@withContext null

        val parts = stored.split(":", limit = 2)
        if (parts.size != 2) return@withContext null

        runCatching {
            val iv = Base64.decode(parts[0], Base64.NO_WRAP)
            val cipherBytes = Base64.decode(parts[1], Base64.NO_WRAP)
            val secretKey = getOrCreateSecretKey()
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv))
            String(cipher.doFinal(cipherBytes), Charsets.UTF_8)
        }.getOrNull()
    }

    suspend fun clearApiKey(provider: AiProvider) = withContext(Dispatchers.IO) {
        prefs.edit()
            .remove(prefKeyFor(provider))
            .apply()
        _configuredProviders.value = computeConfiguredProviders()
    }

    private fun prefKeyFor(provider: AiProvider): String = "${KEY_PREFIX}${provider.key}"

    private fun getOrCreateSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val existing = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return existing

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        generator.init(spec)
        return generator.generateKey()
    }

    private companion object {
        const val ANDROID_KEYSTORE = "AndroidKeyStore"
        const val KEY_ALIAS = "himma_ai_api_key_v1"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val GCM_TAG_LENGTH_BITS = 128
        const val PREFS_NAME = "himma_ai_secure_prefs"
        const val LEGACY_KEY_ENCRYPTED_API_KEY = "encrypted_api_key"
        const val KEY_PREFIX = "encrypted_api_key_"
    }
}
