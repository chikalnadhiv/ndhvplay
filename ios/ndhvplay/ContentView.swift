import SwiftUI

struct ContentView: View {
    @EnvironmentObject private var controller: PlaybackController
    @State private var selectedTab = 0
    @State private var showNowPlaying = false

    var body: some View {
        ZStack(alignment: .bottom) {
            TabView(selection: $selectedTab) {
                HomeView()
                    .tabItem { Label("Home", systemImage: "house.fill") }
                    .tag(0)

                ExploreView()
                    .tabItem { Label("Explore", systemImage: "safari.fill") }
                    .tag(1)

                SearchView()
                    .tabItem { Label("Search", systemImage: "magnifyingglass") }
                    .tag(2)

                QueueView()
                    .tabItem { Label("Queue", systemImage: "list.bullet") }
                    .tag(3)
            }
            .tint(.red)

            if controller.currentTrack != nil {
                MiniPlayerBar {
                    showNowPlaying = true
                }
                .padding(.bottom, 50)
            }
        }
        .sheet(isPresented: $showNowPlaying) {
            NowPlayingSheet()
                .environmentObject(controller)
        }
        .alert("Notice", isPresented: Binding(
            get: { controller.statusMessage != nil },
            set: { if !$0 { controller.statusMessage = nil } }
        )) {
            Button("OK", role: .cancel) { controller.statusMessage = nil }
        } message: {
            Text(controller.statusMessage ?? "")
        }
    }
}

// MARK: - Home

struct HomeView: View {
    @EnvironmentObject private var controller: PlaybackController

    var body: some View {
        NavigationStack {
            ScrollView {
                LazyVStack(alignment: .leading, spacing: 20) {
                    if controller.homeShelves.isEmpty {
                        ProgressView("Loading Home...")
                            .frame(maxWidth: .infinity, minHeight: 240)
                    } else {
                        ForEach(controller.homeShelves) { shelf in
                            ShelfView(shelf: shelf)
                        }
                    }
                }
                .padding(.vertical)
                .padding(.bottom, 76)
            }
            .navigationTitle("ndhvplay")
            .refreshable {
                controller.refreshHome()
            }
        }
    }
}

struct ShelfView: View {
    @EnvironmentObject private var controller: PlaybackController
    let shelf: Shelf

    var body: some View {
        VStack(alignment: .leading, spacing: 10) {
            if let strapline = shelf.strapline, !strapline.isEmpty {
                Text(strapline.uppercased())
                    .font(.caption2)
                    .foregroundStyle(.secondary)
                    .padding(.horizontal)
            }
            Text(shelf.title)
                .font(.title3.bold())
                .padding(.horizontal)

            switch shelf.kind {
            case .cards(let cards):
                ScrollView(.horizontal, showsIndicators: false) {
                    LazyHStack(spacing: 12) {
                        ForEach(cards) { card in
                            Button {
                                if case .song(let track) = card.target {
                                    controller.play(track: track)
                                }
                            } label: {
                                VStack(alignment: .leading, spacing: 6) {
                                    AsyncImage(url: card.bestThumbURL) { img in
                                        img.resizable().scaledToFill()
                                    } placeholder: {
                                        Color.secondary.opacity(0.2)
                                    }
                                    .frame(width: 140, height: 140)
                                    .clipShape(card.round ? AnyShape(Circle()) : AnyShape(RoundedRectangle(cornerRadius: 8)))

                                    Text(card.title)
                                        .font(.subheadline.weight(.semibold))
                                        .lineLimit(1)
                                        .foregroundStyle(.primary)
                                    Text(card.subtitle)
                                        .font(.caption)
                                        .lineLimit(1)
                                        .foregroundStyle(.secondary)
                                }
                                .frame(width: 140, alignment: .leading)
                            }
                            .buttonStyle(.plain)
                        }
                    }
                    .padding(.horizontal)
                }

            case .songs(let tracks, _, _):
                VStack(spacing: 4) {
                    ForEach(tracks) { track in
                        TrackRow(track: track) {
                            controller.play(track: track, inList: tracks)
                        }
                    }
                }
                .padding(.horizontal)
            }
        }
    }
}

// MARK: - Explore

struct ExploreView: View {
    @EnvironmentObject private var controller: PlaybackController

    var body: some View {
        NavigationStack {
            List {
                if let explore = controller.exploreData {
                    if !explore.top.isEmpty {
                        Section("Top Songs") {
                            ForEach(explore.top) { track in
                                TrackRow(track: track) {
                                    controller.play(track: track, inList: explore.top)
                                }
                            }
                        }
                    }
                } else {
                    ProgressView("Loading Explore...")
                }
            }
            .navigationTitle("Explore")
            .contentMargins(.bottom, 76, for: .scrollContent)
        }
    }
}

// MARK: - Search

struct SearchView: View {
    @EnvironmentObject private var controller: PlaybackController
    @State private var query = ""

    var body: some View {
        NavigationStack {
            List {
                if controller.isSearching {
                    HStack {
                        Spacer()
                        ProgressView()
                        Spacer()
                    }
                } else if let results = controller.searchResults {
                    if !results.tracks.isEmpty {
                        Section("Songs") {
                            ForEach(results.tracks) { track in
                                TrackRow(track: track) {
                                    controller.play(track: track, inList: results.tracks)
                                }
                            }
                        }
                    }
                    if !results.videos.isEmpty {
                        Section("Videos") {
                            ForEach(results.videos) { track in
                                TrackRow(track: track) {
                                    controller.play(track: track, inList: results.videos)
                                }
                            }
                        }
                    }
                } else {
                    Text("Search for songs, artists, or albums")
                        .foregroundStyle(.secondary)
                }
            }
            .navigationTitle("Search")
            .searchable(text: $query, prompt: "Songs, artists, albums")
            .onSubmit(of: .search) {
                controller.search(query)
            }
            .contentMargins(.bottom, 76, for: .scrollContent)
        }
    }
}

// MARK: - Queue

struct QueueView: View {
    @EnvironmentObject private var controller: PlaybackController

    var body: some View {
        NavigationStack {
            List {
                if controller.queue.isEmpty {
                    Text("Queue is empty")
                        .foregroundStyle(.secondary)
                } else {
                    ForEach(Array(controller.queue.enumerated()), id: \.offset) { idx, track in
                        TrackRow(track: track, isCurrent: idx == controller.currentIndex) {
                            controller.play(track: track, inList: controller.queue)
                        }
                    }
                }
            }
            .navigationTitle("Up Next")
            .contentMargins(.bottom, 76, for: .scrollContent)
        }
    }
}

// MARK: - Shared Rows & Mini Player

struct TrackRow: View {
    let track: Track
    var isCurrent: Bool = false
    let onTap: () -> Void

    var body: some View {
        Button(action: onTap) {
            HStack(spacing: 12) {
                AsyncImage(url: track.bestThumbURL) { img in
                    img.resizable().scaledToFill()
                } placeholder: {
                    Color.secondary.opacity(0.2)
                }
                .frame(width: 48, height: 48)
                .clipShape(RoundedRectangle(cornerRadius: 6))

                VStack(alignment: .leading, spacing: 2) {
                    Text(track.title)
                        .font(.body.weight(isCurrent ? .bold : .regular))
                        .foregroundStyle(isCurrent ? .red : .primary)
                        .lineLimit(1)
                    Text(track.artistLine)
                        .font(.caption)
                        .foregroundStyle(.secondary)
                        .lineLimit(1)
                }
                Spacer()
            }
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
    }
}

struct MiniPlayerBar: View {
    @EnvironmentObject private var controller: PlaybackController
    let onTap: () -> Void

    var body: some View {
        if let track = controller.currentTrack {
            Button(action: onTap) {
                HStack(spacing: 12) {
                    AsyncImage(url: track.bestThumbURL) { img in
                        img.resizable().scaledToFill()
                    } placeholder: {
                        Color.secondary.opacity(0.2)
                    }
                    .frame(width: 42, height: 42)
                    .clipShape(RoundedRectangle(cornerRadius: 6))

                    VStack(alignment: .leading, spacing: 2) {
                        Text(track.title)
                            .font(.subheadline.weight(.semibold))
                            .lineLimit(1)
                        Text(track.artistLine)
                            .font(.caption)
                            .foregroundStyle(.secondary)
                            .lineLimit(1)
                    }

                    Spacer()

                    Button {
                        controller.togglePlayPause()
                    } label: {
                        Image(systemName: controller.isPlaying ? "pause.fill" : "play.fill")
                            .font(.title3)
                            .padding(8)
                    }
                    .buttonStyle(.plain)

                    Button {
                        controller.playNext()
                    } label: {
                        Image(systemName: "forward.fill")
                            .font(.body)
                            .padding(8)
                    }
                    .buttonStyle(.plain)
                }
                .padding(.horizontal, 12)
                .padding(.vertical, 8)
                .background(.ultraThinMaterial, in: RoundedRectangle(cornerRadius: 14))
                .padding(.horizontal, 8)
            }
            .buttonStyle(.plain)
        }
    }
}

// MARK: - Now Playing Sheet

struct NowPlayingSheet: View {
    @EnvironmentObject private var controller: PlaybackController
    @State private var isDragging = false
    @State private var dragPositionSec: Double = 0

    var body: some View {
        VStack(spacing: 20) {
            Capsule()
                .fill(Color.secondary.opacity(0.4))
                .frame(width: 40, height: 5)
                .padding(.top, 10)

            if let track = controller.currentTrack {
                AsyncImage(url: track.bestThumbURL) { img in
                    img.resizable().scaledToFill()
                } placeholder: {
                    Color.secondary.opacity(0.2)
                }
                .frame(width: 260, height: 260)
                .clipShape(RoundedRectangle(cornerRadius: 16))
                .shadow(radius: 12)

                VStack(spacing: 4) {
                    Text(track.title)
                        .font(.title2.bold())
                        .multilineTextAlignment(.center)
                        .lineLimit(2)
                    Text(track.artistLine)
                        .font(.subheadline)
                        .foregroundStyle(.secondary)
                        .lineLimit(1)
                }
                .padding(.horizontal)

                let totalSec = max(1.0, Double(controller.durationMs) / 1000.0)
                let currentSec = isDragging ? dragPositionSec : Double(controller.positionMs) / 1000.0

                VStack(spacing: 4) {
                    Slider(
                        value: Binding(
                            get: { min(currentSec, totalSec) },
                            set: { dragPositionSec = $0 }
                        ),
                        in: 0...totalSec,
                        onEditingChanged: { editing in
                            isDragging = editing
                            if !editing {
                                controller.seek(toMs: UInt64(dragPositionSec * 1000.0))
                            }
                        }
                    )
                    .tint(.red)

                    HStack {
                        Text(formatTime(currentSec))
                        Spacer()
                        Text(formatTime(totalSec))
                    }
                    .font(.caption.monospacedDigit())
                    .foregroundStyle(.secondary)
                }
                .padding(.horizontal, 24)

                HStack(spacing: 40) {
                    Button { controller.playPrevious() } label: {
                        Image(systemName: "backward.fill").font(.title)
                    }
                    Button { controller.togglePlayPause() } label: {
                        Image(systemName: controller.isPlaying ? "pause.circle.fill" : "play.circle.fill")
                            .font(.system(size: 64))
                    }
                    Button { controller.playNext() } label: {
                        Image(systemName: "forward.fill").font(.title)
                    }
                }
                .foregroundStyle(.primary)

                if !controller.lyrics.isEmpty {
                    ScrollView {
                        LazyVStack(alignment: .leading, spacing: 8) {
                            ForEach(controller.lyrics) { line in
                                let active = controller.lyricsSynced &&
                                    Int32(controller.positionMs) >= line.start_ms
                                Text(line.text)
                                    .font(.body.weight(active ? .semibold : .regular))
                                    .foregroundStyle(active ? .primary : .secondary)
                            }
                        }
                        .padding()
                    }
                    .frame(maxHeight: 200)
                    .background(Color.secondary.opacity(0.1), in: RoundedRectangle(cornerRadius: 12))
                    .padding(.horizontal)
                }
            }

            Spacer()
        }
    }

    private func formatTime(_ seconds: Double) -> String {
        let total = Int(seconds)
        return String(format: "%d:%02d", total / 60, total % 60)
    }
}
