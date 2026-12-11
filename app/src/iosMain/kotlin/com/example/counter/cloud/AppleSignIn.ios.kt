@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class, kotlinx.cinterop.BetaInteropApi::class)

package com.example.counter.cloud

import kotlinx.cinterop.ObjCSignatureOverride
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.AuthenticationServices.ASAuthorization
import platform.AuthenticationServices.ASAuthorizationAppleIDCredential
import platform.AuthenticationServices.ASAuthorizationAppleIDProvider
import platform.AuthenticationServices.ASAuthorizationController
import platform.AuthenticationServices.ASAuthorizationControllerDelegateProtocol
import platform.AuthenticationServices.ASAuthorizationControllerPresentationContextProvidingProtocol
import platform.AuthenticationServices.ASAuthorizationScopeEmail
import platform.AuthenticationServices.ASAuthorizationScopeFullName
import platform.AuthenticationServices.ASPresentationAnchor
import platform.Foundation.NSError
import platform.Foundation.NSString
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.NSUUID
import platform.Foundation.create
import platform.UIKit.UIApplication
import platform.UIKit.UIWindow
import platform.darwin.NSObject
import kotlin.coroutines.resume

/** Apple ile girişten dönen bilgi. [rawNonce] Firebase'e olduğu gibi verilir. */
class AppleIdentity(val idToken: String, val rawNonce: String, val givenName: String?, val authCode: String? = null)

sealed interface AppleOutcome {
    class Ok(val identity: AppleIdentity) : AppleOutcome
    data object Cancelled : AppleOutcome
    class Failed(val message: String) : AppleOutcome
}

/** Yetkilendirme sürerken delegeyi canlı tutar (aksi halde ObjC tarafı onu serbest bırakır). */
private var activeDelegate: AppleDelegate? = null

private class AppleDelegate(
    private val rawNonce: String,
    private val onDone: (AppleOutcome) -> Unit
) : NSObject(),
    ASAuthorizationControllerDelegateProtocol,
    ASAuthorizationControllerPresentationContextProvidingProtocol {

    @ObjCSignatureOverride
    override fun authorizationController(
        controller: ASAuthorizationController,
        didCompleteWithAuthorization: ASAuthorization
    ) {
        val cred = didCompleteWithAuthorization.credential as? ASAuthorizationAppleIDCredential
        val tokenData = cred?.identityToken
        val token = tokenData?.let { NSString.create(data = it, encoding = NSUTF8StringEncoding)?.toString() }
        val code = cred?.authorizationCode?.let { NSString.create(data = it, encoding = NSUTF8StringEncoding)?.toString() }
        activeDelegate = null
        if (cred == null || token.isNullOrEmpty()) {
            onDone(AppleOutcome.Failed("no token"))
        } else {
            onDone(AppleOutcome.Ok(AppleIdentity(token, rawNonce, cred.fullName?.givenName, code)))
        }
    }

    @ObjCSignatureOverride
    override fun authorizationController(
        controller: ASAuthorizationController,
        didCompleteWithError: NSError
    ) {
        activeDelegate = null
        // 1001 = kullanıcı vazgeçti
        if (didCompleteWithError.code == 1001L) onDone(AppleOutcome.Cancelled)
        else onDone(AppleOutcome.Failed(didCompleteWithError.localizedDescription))
    }

    override fun presentationAnchorForAuthorizationController(
        controller: ASAuthorizationController
    ): ASPresentationAnchor {
        val windows = UIApplication.sharedApplication.windows
        return (windows.firstOrNull { (it as? UIWindow)?.isKeyWindow() == true } ?: windows.firstOrNull()) as? UIWindow
            ?: UIWindow()
    }
}

/** iPhone'un kendi "Apple ile giriş" penceresini açar. */
suspend fun appleSignIn(): AppleOutcome = suspendCancellableCoroutine { cont ->
    val raw = (NSUUID().UUIDString + NSUUID().UUIDString).replace("-", "")
    val request = ASAuthorizationAppleIDProvider().createRequest()
    request.requestedScopes = listOf(ASAuthorizationScopeFullName, ASAuthorizationScopeEmail)
    request.nonce = sha256Hex(raw)

    val delegate = AppleDelegate(raw) { outcome -> if (cont.isActive) cont.resume(outcome) }
    activeDelegate = delegate
    val controller = ASAuthorizationController(authorizationRequests = listOf(request))
    controller.delegate = delegate
    controller.presentationContextProvider = delegate
    controller.performRequests()
}

/** Saf Kotlin SHA-256 (Apple, nonce'un SHA-256 özetini ister). */
internal fun sha256Hex(input: String): String {
    val k = intArrayOf(
        0x428a2f98, 0x71374491, -0x4a3f0431, -0x164a245b, 0x3956c25b, 0x59f111f1, -0x6dc07d5c, -0x54e3a12b,
        -0x27f85568, 0x12835b01, 0x243185be, 0x550c7dc3, 0x72be5d74, -0x7f214e02, -0x6423f959, -0x3e640e8c,
        -0x1b64963f, -0x1041b87a, 0x0fc19dc6, 0x240ca1cc, 0x2de92c6f, 0x4a7484aa, 0x5cb0a9dc, 0x76f988da,
        -0x67c1aeae, -0x57ce3993, -0x4ffcd838, -0x40a68039, -0x391ff40d, -0x2a586eb9, 0x06ca6351, 0x14292967,
        0x27b70a85, 0x2e1b2138, 0x4d2c6dfc, 0x53380d13, 0x650a7354, 0x766a0abb, -0x7e3d36d2, -0x6d8dd37b,
        -0x5d40175f, -0x57e599b5, -0x3db47490, -0x3893ae5d, -0x2e6d17e7, -0x2966f9dc, -0xbf1ca7b, 0x106aa070,
        0x19a4c116, 0x1e376c08, 0x2748774c, 0x34b0bcb5, 0x391c0cb3, 0x4ed8aa4a, 0x5b9cca4f, 0x682e6ff3,
        0x748f82ee, 0x78a5636f, -0x7b3787ec, -0x7338fdf8, -0x6f410006, -0x5baf9315, -0x41065c09, -0x398e870e
    )
    val msg = input.encodeToByteArray()
    val bitLen = msg.size.toLong() * 8
    val padLen = ((msg.size + 9 + 63) / 64) * 64
    val data = ByteArray(padLen)
    msg.copyInto(data)
    data[msg.size] = 0x80.toByte()
    for (i in 0 until 8) data[padLen - 1 - i] = ((bitLen ushr (8 * i)) and 0xff).toByte()

    var h0 = 0x6a09e667; var h1 = -0x4498517b; var h2 = 0x3c6ef372; var h3 = -0x5ab00ac6
    var h4 = 0x510e527f; var h5 = -0x64fa9774; var h6 = 0x1f83d9ab; var h7 = 0x5be0cd19
    val w = IntArray(64)
    for (chunk in 0 until padLen / 64) {
        for (i in 0 until 16) {
            val o = chunk * 64 + i * 4
            w[i] = ((data[o].toInt() and 0xff) shl 24) or ((data[o + 1].toInt() and 0xff) shl 16) or
                ((data[o + 2].toInt() and 0xff) shl 8) or (data[o + 3].toInt() and 0xff)
        }
        for (i in 16 until 64) {
            val s0 = w[i - 15].rotateRight(7) xor w[i - 15].rotateRight(18) xor (w[i - 15] ushr 3)
            val s1 = w[i - 2].rotateRight(17) xor w[i - 2].rotateRight(19) xor (w[i - 2] ushr 10)
            w[i] = w[i - 16] + s0 + w[i - 7] + s1
        }
        var a = h0; var b = h1; var c = h2; var d = h3; var e = h4; var f = h5; var g = h6; var h = h7
        for (i in 0 until 64) {
            val s1 = e.rotateRight(6) xor e.rotateRight(11) xor e.rotateRight(25)
            val ch = (e and f) xor (e.inv() and g)
            val t1 = h + s1 + ch + k[i] + w[i]
            val s0 = a.rotateRight(2) xor a.rotateRight(13) xor a.rotateRight(22)
            val maj = (a and b) xor (a and c) xor (b and c)
            val t2 = s0 + maj
            h = g; g = f; f = e; e = d + t1; d = c; c = b; b = a; a = t1 + t2
        }
        h0 += a; h1 += b; h2 += c; h3 += d; h4 += e; h5 += f; h6 += g; h7 += h
    }
    val sb = StringBuilder()
    for (v in intArrayOf(h0, h1, h2, h3, h4, h5, h6, h7)) {
        for (s in 28 downTo 0 step 4) sb.append("0123456789abcdef"[(v ushr s) and 0xf])
    }
    return sb.toString()
}

private fun Int.rotateRight(n: Int): Int = (this ushr n) or (this shl (32 - n))
