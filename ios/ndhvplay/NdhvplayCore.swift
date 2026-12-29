import Foundation

// MARK: - Rust Data Models

struct Thumb: Codable, Hashable {
    let url: String
    let width: Int
    let height: Int
}

struct Link: Codable, Hashable {
    let name: String
    let id: String?
}

struct Track: Codable, Identifiable, Hashable {
    let id: String
    let title: String
    let artists: [Link]
    let album: Link?
    let duration: Int?
    let thumbs: [Thumb]
    let track_nr: Int?
    let plays: Int?
    let music_video: Bool?
    let video: Bool?
    let explicit: Bool?

    var artistLine: String {
        let names = artists.map(\.name).filter { !$0.isEmpty }
        return names.isEmpty ? "Unknown Artist" : names.joined(separator: ", ")
    }

    var bestThumbURL: URL? {
        guard let urlStr = thumbs.max(by: { $0.width < $1.width })?.url else { return nil }
        return URL(string: urlStr)
    }
}

enum Target: Codable, Hashable {
    case song(Track)
    case album(String)
    case playlist(String)
    case artist(String)

    private enum CodingKeys: String, CodingKey {
        case Song, Album, Playlist, Artist
    }

    init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let track = try container.decodeIfPresent(Track.self, forKey: .Song) {
            self = .song(track)
        } else if let id = try container.decodeIfPresent(String.self, forKey: .Album) {
            self = .album(id)
        } else if let id = try container.decodeIfPresent(String.self, forKey: .Playlist) {
            self = .playlist(id)
        } else if let id = try container.decodeIfPresent(String.self, forKey: .Artist) {
            self = .artist(id)
        } else {
            throw DecodingError.dataCorrupted(
                DecodingError.Context(codingPath: decoder.codingPath, debugDescription: "Unknown Target")
            )
        }
    }

    func encode(to encoder: Encoder) throws {
        var container = encoder.container(keyedBy: CodingKeys.self)
        switch self {
        case .song(let track): try container.encode(track, forKey: .Song)
        case .album(let id): try container.encode(id, forKey: .Album)
        case .playlist(let id): try container.encode(id, forKey: .Playlist)
        case .artist(let id): try container.encode(id, forKey: .Artist)
        }
    }
}

struct Card: Codable, Identifiable, Hashable {
    let title: String
    let subtitle: String
    let thumbs: [Thumb]
    let target: Target
    let round: Bool
    let links: [Link]
    let album: String?

    var id: String { "\(title)-\(subtitle)-\(thumbs.first?.url ?? "")" }

    var bestThumbURL: URL? {
        guard let urlStr = thumbs.max(by: { $0.width < $1.width })?.url else { return nil }
        return URL(string: urlStr)
    }
}

enum ShelfKind: Codable, Hashable {
    case cards([Card])
    case songs(tracks: [Track], rows: Int, episodes: Bool)

    private enum CodingKeys: String, CodingKey {
        case Cards, Songs
    }

    private struct SongsPayload: Codable {
        let tracks: [Track]
        let rows: Int
        let episodes: Bool?
    }

    init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let cards = try container.decodeIfPresent([Card].self, forKey: .Cards) {
            self = .cards(cards)
        } else if let songs = try container.decodeIfPresent(SongsPayload.self, forKey: .Songs) {
            self = .songs(tracks: songs.tracks, rows: songs.rows, episodes: songs.episodes ?? false)
        } else {
            throw DecodingError.dataCorrupted(
                DecodingError.Context(codingPath: decoder.codingPath, debugDescription: "Unknown ShelfKind")
            )
        }
    }

    func encode(to encoder: Encoder) throws {
        var container = encoder.container(keyedBy: CodingKeys.self)
        switch self {
        case .cards(let cards):
            try container.encode(cards, forKey: .Cards)
        case .songs(let tracks, let rows, let episodes):
            try container.encode(SongsPayload(tracks: tracks, rows: rows, episodes: episodes), forKey: .Songs)
        }
    }
}

struct Shelf: Codable, Identifiable, Hashable {
    let title: String
    let strapline: String?
    let strap_thumb: String?
    let own: Bool?
    let speed_dial: Bool?
    let kind: ShelfKind

    var id: String { title }
}

struct PlaybackSnapshot: Codable {
    let playing: Bool
    let position_ms: UInt64
    let duration_ms: UInt64?
    let volume: Float
}

struct LyricPartPayload: Codable, Hashable {
    let start_ms: Int32
    let dur_ms: Int32
    let text: String
}

struct LyricLinePayload: Codable, Identifiable, Hashable {
    let start_ms: Int32
    let text: String
    let parts: [LyricPartPayload]

    var id: String { "\(start_ms)-\(text)" }
}

struct LyricSourcePayload: Codable, Hashable {
    let provider: String
    let synced: Bool
    let word_synced: Bool
    let lines: [LyricLinePayload]
}

struct MoodPayload: Codable, Hashable {
    let title: String
    let params: String
    let color: UInt32
}

struct MoodGroupPayload: Codable, Hashable {
    let title: String
    let moods: [MoodPayload]
}

// MARK: - MobileEvent Envelope

struct RawMobileEvent: Decodable {
    let type: String
    let data: AnyDecodable?
}

struct AnyDecodable: Decodable {
    let rawData: Data

    init(from decoder: Decoder) throws {
        let container = try decoder.singleValueContainer()
        let jsonValue = try container.decode(JSONValue.self)
        self.rawData = try JSONEncoder().encode(jsonValue)
    }

    func decode<T: Decodable>(_ type: T.Type) -> T? {
        try? JSONDecoder().decode(type, from: rawData)
    }
}

private enum JSONValue: Codable {
    case string(String)
    case number(Double)
    case bool(Bool)
    case object([String: JSONValue])
    case array([JSONValue])
    case null

    init(from decoder: Decoder) throws {
        let c = try decoder.singleValueContainer()
        if c.decodeNil() { self = .null }
        else if let b = try? c.decode(Bool.self) { self = .bool(b) }
        else if let n = try? c.decode(Double.self) { self = .number(n) }
        else if let s = try? c.decode(String.self) { self = .string(s) }
        else if let a = try? c.decode([JSONValue].self) { self = .array(a) }
        else if let o = try? c.decode([String: JSONValue].self) { self = .object(o) }
        else { throw DecodingError.dataCorruptedError(in: c, debugDescription: "Invalid JSON") }
    }

    func encode(to encoder: Encoder) throws {
        var c = encoder.singleValueContainer()
        switch self {
        case .string(let s): try c.encode(s)
        case .number(let n): try c.encode(n)
        case .bool(let b): try c.encode(b)
        case .object(let o): try c.encode(o)
        case .array(let a): try c.encode(a)
        case .null: try c.encodeNil()
        }
    }
}

// MARK: - Event Payloads

struct GenerationPayload: Decodable { let generation: UInt64 }

struct HomeLoadedPayload: Decodable {
    let shelves: [Shelf]
    let continuation: String?
}

struct ExploreLoadedPayload: Decodable {
    let new_albums: [Card]
    let charts: [Card]
    let top: [Track]
    let moods: [MoodGroupPayload]
}

struct SearchResultsPayload: Decodable {
    let query: String
    let tracks: [Track]
    let videos: [Track]
    let albums: [Card]
    let artists: [Card]
    let playlists: [Card]
}

struct LyricsLoadedPayload: Decodable {
    let video_id: String
    let synced: Bool
    let lines: [LyricLinePayload]
    let sources: [LyricSourcePayload]
}

// MARK: - C-ABI Session Wrapper

final class NdhvplayCore {
    private var session: OpaquePointer?

    init?(dataDir: String, language: String? = nil, volume: Float = 0.8) {
        let ptr = dataDir.withCString { dirPtr in
            if let language {
                return language.withCString { langPtr in
                    ndhvplay_start(dirPtr, langPtr, volume)
                }
            } else {
                return ndhvplay_start(dirPtr, nil, volume)
            }
        }
        guard let ptr else { return nil }
        self.session = ptr
    }

    deinit {
        if let session {
            ndhvplay_destroy(session)
        }
    }

    func play(videoId: String, generation: UInt64, positionMs: Int64 = -1) {
        guard let session else { return }
        videoId.withCString { ndhvplay_play(session, $0, generation, positionMs) }
    }

    func pause() {
        guard let session else { return }
        ndhvplay_pause(session)
    }

    func resume() {
        guard let session else { return }
        ndhvplay_resume(session)
    }

    func stop() {
        guard let session else { return }
        ndhvplay_stop(session)
    }

    func seek(positionMs: UInt64) {
        guard let session else { return }
        ndhvplay_seek(session, positionMs)
    }

    func setVolume(_ volume: Float) {
        guard let session else { return }
        ndhvplay_set_volume(session, volume)
    }

    func search(query: String) {
        guard let session else { return }
        query.withCString { ndhvplay_search(session, $0) }
    }

    func loadHome() {
        guard let session else { return }
        ndhvplay_load_home(session)
    }

    func loadHomeMore(token: String) {
        guard let session else { return }
        token.withCString { ndhvplay_load_home_more(session, $0) }
    }

    func loadExplore() {
        guard let session else { return }
        ndhvplay_load_explore(session)
    }

    func loadLyrics(videoId: String, title: String, artist: String?, durationSec: Int32?) {
        guard let session else { return }
        videoId.withCString { vidPtr in
            title.withCString { titlePtr in
                if let artist {
                    artist.withCString { artistPtr in
                        ndhvplay_load_lyrics(session, vidPtr, titlePtr, artistPtr, durationSec ?? -1)
                    }
                } else {
                    ndhvplay_load_lyrics(session, vidPtr, titlePtr, nil, durationSec ?? -1)
                }
            }
        }
    }

    func playbackSnapshot() -> PlaybackSnapshot? {
        guard let session, let ptr = ndhvplay_playback_snapshot_json(session) else { return nil }
        defer { ndhvplay_free_string(ptr) }
        let json = String(cString: ptr)
        return try? JSONDecoder().decode(PlaybackSnapshot.self, from: Data(json.utf8))
    }

    func pollEvents() -> [RawMobileEvent] {
        guard let session, let ptr = ndhvplay_poll_events_json(session) else { return [] }
        defer { ndhvplay_free_string(ptr) }
        let json = String(cString: ptr)
        return (try? JSONDecoder().decode([RawMobileEvent].self, from: Data(json.utf8))) ?? []
    }
}
