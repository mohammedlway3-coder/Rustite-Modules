package dev.rustite.companion.sdk

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import org.json.JSONObject
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.Signature
import java.security.spec.ECGenParameterSpec
import java.util.Base64

/** Per-installation P-256 request signing. Private keys never leave Android Keystore. */
internal object RustiteCompanionProof {
    private const val STORE = "AndroidKeyStore"
    private fun alias(context: Context) = "rustite.localapi.p256." + context.packageName

    fun attach(context: Context, request: JSONObject, componentId: String): JSONObject {
        val pair = keyPair(context)
        val service = request.getString("service")
        val requestId = request.getString("requestId")
        val params = request.optJSONObject("params") ?: JSONObject()
        val slot = System.currentTimeMillis() / 2_000L
        val canonical = canonical(request.getString("protocol"), componentId, requestId, service, params, slot)
        val signer = Signature.getInstance("SHA256withECDSA")
        signer.initSign(pair.private)
        signer.update(canonical.toByteArray(Charsets.UTF_8))
        val signature = signer.sign()
        request.put("componentId", componentId)
        request.put("auth", JSONObject()
            .put("publicKey", Base64.getUrlEncoder().withoutPadding().encodeToString(pair.public.encoded))
            .put("timeSlot", slot)
            .put("signature", Base64.getUrlEncoder().withoutPadding().encodeToString(signature)))
        return request
    }

    private fun keyPair(context: Context): java.security.KeyPair {
        val store = KeyStore.getInstance(STORE).apply { load(null) }
        val keyAlias = alias(context)
        val existing = store.getEntry(keyAlias, null) as? KeyStore.PrivateKeyEntry
        if (existing != null) return java.security.KeyPair(existing.certificate.publicKey, existing.privateKey)
        val generator = KeyPairGenerator.getInstance(KeyProperties.KEY_ALGORITHM_EC, STORE)
        generator.initialize(KeyGenParameterSpec.Builder(
            keyAlias, KeyProperties.PURPOSE_SIGN or KeyProperties.PURPOSE_VERIFY
        ).setAlgorithmParameterSpec(ECGenParameterSpec("secp256r1"))
            .setDigests(KeyProperties.DIGEST_SHA256)
            .setUserAuthenticationRequired(false)
            .build())
        return generator.generateKeyPair()
    }

    private fun canonical(protocol: String, componentId: String, requestId: String,
                          service: String, params: JSONObject, slot: Long): String =
        listOf(protocol, componentId, requestId, service, params.toString(), slot.toString()).joinToString("\n")
}
