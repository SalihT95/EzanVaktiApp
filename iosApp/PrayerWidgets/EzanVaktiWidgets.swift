import SwiftUI
import WidgetKit

// MARK: - Shared Snapshot (Synced from KMP IosWidgetAndNotificationBridge via App Group)

private let appGroupID = "group.com.turkoglu.ezanvaktikuran"
private let snapshotKey = "ezan_vakti_widget_snapshot_json"

struct PrayerWidgetSnapshot: Codable {
    let displayLocation: String
    let dateIso: String
    let fajr: String
    let sun: String
    let dhuhr: String
    let asr: String
    let maghrib: String
    let isha: String
    let dailyVerseText: String
    let dailyVerseRef: String
    let dailyVerseSurahNumber: Int

    static let placeholder = PrayerWidgetSnapshot(
        displayLocation: "İstanbul, TR",
        dateIso: "2026-12-26",
        fajr: "06:48",
        sun: "08:26",
        dhuhr: "13:09",
        asr: "15:24",
        maghrib: "17:42",
        isha: "19:13",
        dailyVerseText: "Bilesiniz ki, kalpler ancak Allah'ı anmakla huzur bulur.",
        dailyVerseRef: "Ra'd Suresi, 28",
        dailyVerseSurahNumber: 13
    )

    static func load() -> PrayerWidgetSnapshot {
        let defaults = UserDefaults(suiteName: appGroupID) ?? .standard
        guard let json = defaults.string(forKey: snapshotKey),
              let data = json.data(using: .utf8),
              let decoded = try? JSONDecoder().decode(PrayerWidgetSnapshot.self, from: data) else {
            return .placeholder
        }
        return decoded
    }

    func nextPrayer(from now: Date = Date()) -> (name: String, timeText: String, targetDate: Date) {
        let items: [(String, String)] = [
            ("İmsak", fajr), ("Güneş", sun), ("Öğle", dhuhr),
            ("İkindi", asr), ("Akşam", maghrib), ("Yatsı", isha)
        ]
        let cal = Calendar.current
        for (name, str) in items {
            if let date = parseTime(str, on: now, calendar: cal), date > now {
                return (name, str, date)
            }
        }
        let tomorrow = cal.date(byAdding: .day, value: 1, to: now) ?? now
        let fajrDate = parseTime(fajr, on: tomorrow, calendar: cal) ?? tomorrow
        return ("İmsak", fajr, fajrDate)
    }

    private func parseTime(_ hhMm: String, on day: Date, calendar: Calendar) -> Date? {
        let parts = hhMm.split(separator: ":")
        guard parts.count >= 2, let h = Int(parts[0]), let m = Int(parts[1]) else { return nil }
        return calendar.date(bySettingHour: h, minute: m, second: 0, of: day)
    }
}

struct PrayerTimelineEntry: TimelineEntry {
    let date: Date
    let snapshot: PrayerWidgetSnapshot
}

struct PrayerTimelineProvider: TimelineProvider {
    func placeholder(in context: Context) -> PrayerTimelineEntry {
        PrayerTimelineEntry(date: Date(), snapshot: .placeholder)
    }

    func getSnapshot(in context: Context, completion: @escaping (PrayerTimelineEntry) -> Void) {
        completion(PrayerTimelineEntry(date: Date(), snapshot: .load()))
    }

    func getTimeline(in context: Context, completion: @escaping (Timeline<PrayerTimelineEntry>) -> Void) {
        let snapshot = PrayerWidgetSnapshot.load()
        let now = Date()
        let next = snapshot.nextPrayer(from: now)
        let entry = PrayerTimelineEntry(date: now, snapshot: snapshot)
        let nextRefresh = min(next.targetDate.addingTimeInterval(5), now.addingTimeInterval(3600))
        completion(Timeline(entries: [entry], policy: .after(nextRefresh)))
    }
}

// MARK: - 1. Lock Screen & Home Screen: Günün Ayeti Widget'ı

struct DailyVerseWidgetView: View {
    let entry: PrayerTimelineEntry
    @Environment(\.widgetFamily) var family

    var body: some View {
        let next = entry.snapshot.nextPrayer(from: entry.date)
        switch family {
        case .accessoryRectangular:
            VStack(alignment: .leading, spacing: 2) {
                Text("GÜNÜN AYETİ • \(entry.snapshot.dailyVerseRef)")
                    .font(.system(size: 9, weight: .bold))
                    .lineLimit(1)
                Text("\"\(entry.snapshot.dailyVerseText)\"")
                    .font(.system(size: 11, weight: .medium))
                    .lineLimit(3)
            }
            .containerBackground(.clear, for: .widget)
        default:
            VStack(alignment: .leading, spacing: 8) {
                HStack {
                    Text("GÜNÜN AYETİ")
                        .font(.caption2.bold())
                        .foregroundColor(Color(red: 0.96, green: 0.89, blue: 0.63))
                    Spacer()
                    Text("\(next.name) \(next.timeText)")
                        .font(.caption2.bold())
                        .padding(.horizontal, 8)
                        .padding(.vertical, 3)
                        .background(Color.white.opacity(0.15))
                        .cornerRadius(8)
                        .foregroundColor(.white)
                }
                Text("\"\(entry.snapshot.dailyVerseText)\"")
                    .font(.subheadline)
                    .italic()
                    .foregroundColor(.white)
                    .lineLimit(4)
                Spacer()
                Text(entry.snapshot.dailyVerseRef)
                    .font(.caption2.bold())
                    .foregroundColor(Color(red: 0.79, green: 0.94, blue: 0.88))
            }
            .padding()
            .containerBackground(
                LinearGradient(
                    colors: [Color(red: 0.04, green: 0.23, blue: 0.18), Color(red: 0.06, green: 0.30, blue: 0.23)],
                    startPoint: .topLeading,
                    endPoint: .bottomTrailing
                ),
                for: .widget
            )
        }
    }
}

// MARK: - 2. Lock Screen & Home Screen: Vakit & Canlı Sayaç Widget'ı

struct PrayerCountdownWidgetView: View {
    let entry: PrayerTimelineEntry
    @Environment(\.widgetFamily) var family

    var body: some View {
        let next = entry.snapshot.nextPrayer(from: entry.date)
        switch family {
        case .accessoryInline:
            Text("\(next.name) \(next.timeText) • \(next.targetDate, style: .timer)")
                .containerBackground(.clear, for: .widget)
        case .accessoryCircular:
            VStack(spacing: 1) {
                Text(next.name)
                    .font(.system(size: 10, weight: .bold))
                Text(next.timeText)
                    .font(.system(size: 13, weight: .heavy, design: .monospaced))
            }
            .containerBackground(.clear, for: .widget)
        case .accessoryRectangular:
            VStack(alignment: .leading, spacing: 2) {
                Text("\(next.name) • \(next.timeText)")
                    .font(.headline)
                Text(next.targetDate, style: .timer)
                    .font(.system(.title3, design: .monospaced).bold())
                Text(entry.snapshot.displayLocation)
                    .font(.caption2)
                    .lineLimit(1)
            }
            .containerBackground(.clear, for: .widget)
        default:
            VStack(alignment: .leading, spacing: 6) {
                Text(entry.snapshot.displayLocation)
                    .font(.caption2.bold())
                    .foregroundColor(Color(red: 0.79, green: 0.94, blue: 0.88))
                    .lineLimit(1)
                Text(next.name)
                    .font(.title2.bold())
                    .foregroundColor(.white)
                Text(next.timeText)
                    .font(.subheadline.bold())
                    .foregroundColor(Color(red: 0.96, green: 0.89, blue: 0.63))
                Spacer()
                Text(next.targetDate, style: .timer)
                    .font(.system(.headline, design: .monospaced).bold())
                    .foregroundColor(.white)
            }
            .padding()
            .containerBackground(
                LinearGradient(
                    colors: [Color(red: 0.04, green: 0.23, blue: 0.18), Color(red: 0.06, green: 0.30, blue: 0.23)],
                    startPoint: .topLeading,
                    endPoint: .bottomTrailing
                ),
                for: .widget
            )
        }
    }
}

struct DailyVerseWidget: Widget {
    let kind = "DailyVerseWidget"
    var body: some WidgetConfiguration {
        StaticConfiguration(kind: kind, provider: PrayerTimelineProvider()) { entry in
            DailyVerseWidgetView(entry: entry)
        }
        .configurationDisplayName("Günün Ayeti")
        .description("Kilit ekranında ve ana ekranda Günün Ayeti ve sıradaki vakti gösterir.")
        .supportedFamilies([.accessoryRectangular, .systemMedium])
    }
}

struct PrayerCountdownWidget: Widget {
    let kind = "PrayerCountdownWidget"
    var body: some WidgetConfiguration {
        StaticConfiguration(kind: kind, provider: PrayerTimelineProvider()) { entry in
            PrayerCountdownWidgetView(entry: entry)
        }
        .configurationDisplayName("Namaz Vakti & Sayaç")
        .description("Kilit ekranı ve ana ekranda sıradaki vakit ve canlı geri sayım.")
        .supportedFamilies([.accessoryInline, .accessoryCircular, .accessoryRectangular, .systemSmall, .systemMedium])
    }
}

@main
struct EzanVaktiWidgetBundle: WidgetBundle {
    var body: some Widget {
        DailyVerseWidget()
        PrayerCountdownWidget()
    }
}
