import Foundation
import FirebaseAuth
import FirebaseFirestore
import ComposeApp

/// Kotlin tarafındaki `FirebaseBridge` arayüzünün Firebase iOS SDK ile uygulaması.
/// Firestore verisi JSON metni olarak gider gelir. Özel değerler: {"$ts":1}, {"$inc":n},
/// {"$union":[..]}, {"$remove":[..]}, {"$del":1}. Hata metni: "kod|açıklama".
final class FirebaseBridgeImpl: NSObject, FirebaseBridge {
    private var listeners: [String: ListenerRegistration] = [:]
    private var counter = 0
    private var db: Firestore { Firestore.firestore() }

    // MARK: JSON yardımcıları

    private func toJSON(_ obj: Any) -> String? {
        guard JSONSerialization.isValidJSONObject(obj),
              let d = try? JSONSerialization.data(withJSONObject: obj),
              let s = String(data: d, encoding: .utf8) else { return nil }
        return s
    }

    private func fromJSON(_ s: String) -> Any? {
        guard let d = s.data(using: .utf8) else { return nil }
        return try? JSONSerialization.jsonObject(with: d, options: [.fragmentsAllowed])
    }

    /// Kotlin'den gelen değeri Firestore değerine çevirir.
    private func decodeValue(_ v: Any) -> Any {
        if let d = v as? [String: Any] {
            if d["$ts"] != nil { return FieldValue.serverTimestamp() }
            if let n = d["$inc"] as? NSNumber { return FieldValue.increment(n.int64Value) }
            if let a = d["$union"] as? [Any] { return FieldValue.arrayUnion(a.map { decodeValue($0) }) }
            if let a = d["$remove"] as? [Any] { return FieldValue.arrayRemove(a.map { decodeValue($0) }) }
            if d["$del"] != nil { return FieldValue.delete() }
            return d.mapValues { decodeValue($0) }
        }
        if let a = v as? [Any] { return a.map { decodeValue($0) } }
        return v
    }

    private func dataFrom(_ v: Any?) -> [String: Any] {
        guard let d = v as? [String: Any] else { return [:] }
        return d.mapValues { decodeValue($0) }
    }

    /// Firestore değerini JSON'a uygun hale getirir (zaman damgası → ms).
    private func encodeValue(_ v: Any) -> Any {
        if let t = v as? Timestamp { return Int64(t.dateValue().timeIntervalSince1970 * 1000) }
        if let d = v as? [String: Any] { return d.mapValues { encodeValue($0) } }
        if let a = v as? [Any] { return a.map { encodeValue($0) } }
        return v
    }

    private func docJSON(_ snap: DocumentSnapshot) -> [String: Any] {
        return [
            "id": snap.documentID,
            "exists": snap.exists,
            "fromCache": snap.metadata.isFromCache,
            "data": encodeValue(snap.data() ?? [:])
        ]
    }

    private func errString(_ e: Error) -> String {
        let ns = e as NSError
        return "\(ns.code)|\(e.localizedDescription)"
    }

    // MARK: Firestore

    func fsGet(path: String, completion: @escaping (String?, String?) -> Void) {
        db.document(path).getDocument { snap, err in
            if let err = err { _ = completion(nil, self.errString(err)); return }
            guard let snap = snap, let j = self.toJSON(self.docJSON(snap)) else { _ = completion(nil, "0|bad"); return }
            _ = completion(j, nil)
        }
    }

    func fsList(path: String, completion: @escaping (String?, String?) -> Void) {
        db.collection(path).getDocuments { snap, err in
            if let err = err { _ = completion(nil, self.errString(err)); return }
            let arr = (snap?.documents ?? []).map { self.docJSON($0) }
            _ = completion(self.toJSON(arr) ?? "[]", nil)
        }
    }

    func fsSet(path: String, json: String, completion: @escaping (String?) -> Void) {
        db.document(path).setData(dataFrom(fromJSON(json))) { err in
            _ = completion(err.map { self.errString($0) })
        }
    }

    func fsUpdate(path: String, json: String, completion: @escaping (String?) -> Void) {
        db.document(path).updateData(dataFrom(fromJSON(json))) { err in
            _ = completion(err.map { self.errString($0) })
        }
    }

    func fsDelete(path: String, completion: @escaping (String?) -> Void) {
        db.document(path).delete { err in
            _ = completion(err.map { self.errString($0) })
        }
    }

    func fsBatch(json: String, completion: @escaping (String?) -> Void) {
        guard let ops = fromJSON(json) as? [[String: Any]] else { _ = completion("0|bad"); return }
        let batch = db.batch()
        for op in ops {
            guard let kind = op["op"] as? String, let path = op["path"] as? String else { continue }
            let ref = db.document(path)
            switch kind {
            case "set": batch.setData(dataFrom(op["data"]), forDocument: ref)
            case "update": batch.updateData(dataFrom(op["data"]), forDocument: ref)
            default: batch.deleteDocument(ref)
            }
        }
        batch.commit { err in
            _ = completion(err.map { self.errString($0) })
        }
    }

    func fsListenDoc(path: String, onChange: @escaping (String) -> Void) -> String {
        counter += 1
        let id = "l\(counter)"
        listeners[id] = db.document(path).addSnapshotListener { snap, err in
            guard err == nil, let snap = snap, let j = self.toJSON(self.docJSON(snap)) else { return }
            _ = onChange(j)
        }
        return id
    }

    func fsListenCollection(path: String, onChange: @escaping (String) -> Void) -> String {
        counter += 1
        let id = "l\(counter)"
        listeners[id] = db.collection(path).addSnapshotListener { snap, err in
            guard err == nil, let snap = snap else { return }
            let arr = snap.documents.map { self.docJSON($0) }
            if let j = self.toJSON(arr) { _ = onChange(j) }
        }
        return id
    }

    func fsRemoveListener(id: String) {
        listeners.removeValue(forKey: id)?.remove()
    }

    // MARK: Hesap

    func authUid() -> String? { Auth.auth().currentUser?.uid }
    func authIsAnonymous() -> Bool { Auth.auth().currentUser?.isAnonymous ?? true }
    func authEmail() -> String? { Auth.auth().currentUser?.email }
    func authDisplayName() -> String? { Auth.auth().currentUser?.displayName }

    func authSignInAnonymously(completion: @escaping (String?, String?) -> Void) {
        Auth.auth().signInAnonymously { res, err in
            if let err = err { _ = completion(nil, self.errString(err)); return }
            _ = completion(res?.user.uid, nil)
        }
    }

    func authSignOut() -> String? {
        do { try Auth.auth().signOut(); return nil } catch { return errString(error) }
    }

    func authDelete(completion: @escaping (String?) -> Void) {
        guard let u = Auth.auth().currentUser else { _ = completion(nil); return }
        u.delete { err in _ = completion(err.map { self.errString($0) }) }
    }

    func authIsApple() -> Bool {
        return Auth.auth().currentUser?.providerData.contains { $0.providerID == "apple.com" } ?? false
    }

    func authDeleteApple(idToken: String, rawNonce: String, authCode: String, completion: @escaping (String?) -> Void) {
        guard let u = Auth.auth().currentUser else { completion(nil); return }
        let cred = OAuthProvider.appleCredential(withIDToken: idToken, rawNonce: rawNonce, fullName: nil)
        u.reauthenticate(with: cred) { _, err in
            if let err = err { completion(self.errString(err)); return }
            // Apple'daki yetkiyi iptal et (App Store kuralı); başarısız olsa da hesabı silmeye devam et
            Auth.auth().revokeToken(withAuthorizationCode: authCode) { _ in
                u.delete { err in completion(err.map { self.errString($0) }) }
            }
        }
    }

    func authApple(idToken: String, rawNonce: String, link: Bool, completion: @escaping (String?) -> Void) {
        let cred = OAuthProvider.appleCredential(withIDToken: idToken, rawNonce: rawNonce, fullName: nil)
        if link, let u = Auth.auth().currentUser {
            u.link(with: cred) { _, err in _ = completion(err.map { self.errString($0) }) }
        } else {
            Auth.auth().signIn(with: cred) { _, err in _ = completion(err.map { self.errString($0) }) }
        }
    }

    func authEmailRegister(email: String, password: String, link: Bool, completion: @escaping (String?) -> Void) {
        if link, let u = Auth.auth().currentUser {
            let cred = EmailAuthProvider.credential(withEmail: email, password: password)
            u.link(with: cred) { _, err in _ = completion(err.map { self.errString($0) }) }
        } else {
            Auth.auth().createUser(withEmail: email, password: password) { _, err in
                _ = completion(err.map { self.errString($0) })
            }
        }
    }

    func authEmailSignIn(email: String, password: String, completion: @escaping (String?) -> Void) {
        Auth.auth().signIn(withEmail: email, password: password) { _, err in
            _ = completion(err.map { self.errString($0) })
        }
    }

    func authPasswordReset(email: String, completion: @escaping (String?) -> Void) {
        Auth.auth().sendPasswordReset(withEmail: email) { err in
            _ = completion(err.map { self.errString($0) })
        }
    }
}
