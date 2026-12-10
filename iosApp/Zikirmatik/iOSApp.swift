import SwiftUI
import ComposeApp
import FirebaseCore

/// Uygulamanın iPhone tarafı: ekranı Kotlin tarafındaki Compose arayüzü çizer.
struct ComposeView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController()
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}

/// Önceki açılışta Kotlin tarafı çöktüyse sebebini gösterir (hata ayıklama için).
struct RootView: View {
    @State private var crash: String? = RootView.readCrash()

    static func crashURL() -> URL? {
        FileManager.default.urls(for: .documentDirectory, in: .userDomainMask).first?
            .appendingPathComponent("last_crash.txt")
    }

    static func readCrash() -> String? {
        guard let url = crashURL(), let text = try? String(contentsOf: url, encoding: .utf8), !text.isEmpty else { return nil }
        return text
    }

    var body: some View {
        if let text = crash {
            VStack(spacing: 12) {
                Text("Onceki acilista hata olustu").font(.headline)
                ScrollView { Text(text).font(.system(size: 10, design: .monospaced)).textSelection(.enabled) }
                HStack(spacing: 16) {
                    Button("Kopyala") { UIPasteboard.general.string = text }
                    Button("Devam et") {
                        if let url = RootView.crashURL() { try? FileManager.default.removeItem(at: url) }
                        crash = nil
                    }
                }
            }
            .padding()
        } else {
            ComposeView()
                .ignoresSafeArea(.all)
        }
    }
}

@main
struct ZikirmatikApp: App {
    init() {
        // Firebase yapılandırma dosyası pakette varsa başlat (grup/hesap özellikleri için)
        if Bundle.main.path(forResource: "GoogleService-Info", ofType: "plist") != nil {
            FirebaseApp.configure()
            // Kotlin tarafı Firestore ve hesap işleri için bu köprüyü kullanır
            IosBridge.shared.impl = FirebaseBridgeImpl()
        }
    }

    var body: some Scene {
        WindowGroup {
            RootView()
        }
    }
}
