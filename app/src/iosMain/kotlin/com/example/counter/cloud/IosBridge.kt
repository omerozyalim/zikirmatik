package com.example.counter.cloud

/**
 * Swift tarafı (FirebaseBridge.swift) bu arayüzü uygular ve açılışta [IosBridge.impl] alanına koyar.
 * Firestore verisi JSON metni olarak gider gelir (özel değerler için aşağıdaki işaretler kullanılır).
 * Hata metinleri "kod" ya da "kod|açıklama" biçimindedir; null = başarılı.
 */
interface FirebaseBridge {
    // Firestore. Sonuç: (json, hata)
    fun fsGet(path: String, completion: (String?, String?) -> Unit)
    fun fsList(path: String, completion: (String?, String?) -> Unit)
    fun fsSet(path: String, json: String, completion: (String?) -> Unit)
    fun fsUpdate(path: String, json: String, completion: (String?) -> Unit)
    fun fsDelete(path: String, completion: (String?) -> Unit)
    /** ops: [{"op":"set|update|delete","path":"...","data":{...}}] */
    fun fsBatch(json: String, completion: (String?) -> Unit)
    /** Dinleyici kimliğini döndürür; her değişimde belge/liste JSON'u callback'e gelir. */
    fun fsListenDoc(path: String, onChange: (String) -> Unit): String
    fun fsListenCollection(path: String, onChange: (String) -> Unit): String
    fun fsRemoveListener(id: String)

    // Hesap
    fun authUid(): String?
    fun authIsAnonymous(): Boolean
    fun authEmail(): String?
    fun authDisplayName(): String?
    fun authSignInAnonymously(completion: (String?, String?) -> Unit)
    fun authSignOut(): String?
    fun authDelete(completion: (String?) -> Unit)
    fun authIsApple(): Boolean
    /** Apple hesabı: yeniden doğrula, Apple'daki yetkiyi iptal et, sonra hesabı sil. */
    fun authDeleteApple(idToken: String, rawNonce: String, authCode: String, completion: (String?) -> Unit)
    /** link=true: oturum açık misafir hesabına bağlar. */
    fun authApple(idToken: String, rawNonce: String, link: Boolean, completion: (String?) -> Unit)
    fun authEmailRegister(email: String, password: String, link: Boolean, completion: (String?) -> Unit)
    fun authEmailSignIn(email: String, password: String, completion: (String?) -> Unit)
    fun authPasswordReset(email: String, completion: (String?) -> Unit)
}

object IosBridge {
    var impl: FirebaseBridge? = null
}

internal fun bridge(): FirebaseBridge = IosBridge.impl ?: error("Firebase köprüsü hazır değil")
