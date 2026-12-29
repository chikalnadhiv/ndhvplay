import SwiftUI

@main
struct NdhvplayApp: App {
    @StateObject private var controller = PlaybackController()

    var body: some Scene {
        WindowGroup {
            ContentView()
                .environmentObject(controller)
                .preferredColorScheme(.dark)
        }
    }
}
