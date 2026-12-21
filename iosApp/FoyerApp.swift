import SwiftUI
import FoyerKit

struct FilmLibrary: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        PlatformKt.MainViewController()
    }

    func updateUIViewController(_ controller: UIViewController, context: Context) {}
}

@main
struct FoyerApp: App {
    var body: some Scene {
        WindowGroup {
            FilmLibrary().ignoresSafeArea()
        }
    }
}
