import SwiftUI
import WidgetKit

// MARK: - Shared Snapshot (Synced from KMP IosWidgetAndNotificationBridge via App Group)

private let appGroupID = "group.com.turkoglu.ezanvaktikuran"
private let snapshotKey = "ezan_vakti_widget_snapshot_json"

private let emeraldGradient = LinearGradient(
    colors: [
        Color(red: 0.035, green: 0.19, blue: 0.145),
        Color(red: 0.059, green: 0.30, blue: 0.227),
        Color(red: 0.082, green: 0.365, blue: 0.278)
    ],
    startPoint: .topLeading,
    endPoint: .bottomTrailing
)
private let goldAccent = Color(red: 0.95, green: 0.82, blue: 0.42)
private let mintSoft = Color(red: 0.79, green: 0.94, blue: 0.88)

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

    var allPrayers: [(shortName: String, fullName: String, time: String)] {
        [
            ("İmsak", "İmsak", fajr),
            ("Güneş", "Güneş", sun),
            ("Öğle", "Öğle", dhuhr),
            ("İkindi", "İkindi", asr),
            ("Akşam", "Akşam", maghrib),
            ("Yatsı", "Yatsı", isha)
        ]
    }

    func nextPrayer(from now: Date = Date()) -> (name: String, timeText: String, targetDate: Date) {
        let cal = Calendar.current
        for item in allPrayers {
            if let date = parseTime(item.time, on: now, calendar: cal), date > now {
                return (item.fullName, item.time, date)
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
                Text("✦ \(entry.snapshot.dailyVerseRef)")
                    .font(.system(size: 9.5, weight: .bold))
                    .lineLimit(1)
                Text("\"\(entry.snapshot.dailyVerseText)\"")
                    .font(.system(size: 11, weight: .medium))
                    .lineLimit(3)
            }
            .containerBackground(.clear, for: .widget)
        default:
            VStack(alignment: .leading, spacing: 8) {
                HStack(alignment: .center) {
                    Text("✦ GÜNÜN AYETİ")
                        .font(.system(size: 10, weight: .bold))
                        .tracking(0.6)
                        .foregroundColor(goldAccent)
                    Spacer()
                    Text("\(next.name) • \(next.timeText)")
                        .font(.system(size: 10.5, weight: .bold, design: .monospaced))
                        .padding(.horizontal, 8)
                        .padding(.vertical, 3)
                        .background(Color.white.opacity(0.14))
                        .overlay(
                            RoundedRectangle(cornerRadius: 8)
                                .stroke(goldAccent.opacity(0.35), lineWidth: 0.75)
                        )
                        .cornerRadius(8)
                        .foregroundColor(.white)
                }

                HStack(spacing: 8) {
                    RoundedRectangle(cornerRadius: 2)
                        .fill(goldAccent)
                        .frame(width: 3)
                    Text("\"\(entry.snapshot.dailyVerseText)\"")
                        .font(.system(size: 13, weight: .medium))
                        .italic()
                        .foregroundColor(.white)
                        .lineLimit(3)
                        .frame(maxWidth: .infinity, alignment: .leading)
                }
                .padding(.horizontal, 9)
                .padding(.vertical, 7)
                .frame(maxHeight: .infinity)
                .background(Color.white.opacity(0.09))
                .overlay(
                    RoundedRectangle(cornerRadius: 12)
                        .stroke(Color.white.opacity(0.16), lineWidth: 0.75)
                )
                .cornerRadius(12)

                HStack {
                    Text(entry.snapshot.dailyVerseRef)
                        .font(.system(size: 10.5, weight: .bold))
                        .foregroundColor(mintSoft)
                        .lineLimit(1)
                    Spacer()
                    Text("Tefsiri oku →")
                        .font(.system(size: 10, weight: .bold))
                        .foregroundColor(goldAccent)
                }
            }
            .padding(12)
            .containerBackground(emeraldGradient, for: .widget)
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
                    .font(.system(size: 9.5, weight: .bold))
                Text(next.timeText)
                    .font(.system(size: 12.5, weight: .heavy, design: .monospaced))
            }
            .containerBackground(.clear, for: .widget)
        case .accessoryRectangular:
            VStack(alignment: .leading, spacing: 2) {
                Text("\(next.name) • \(next.timeText)")
                    .font(.system(size: 12, weight: .bold))
                Text(next.targetDate, style: .timer)
                    .font(.system(size: 17, weight: .heavy, design: .monospaced))
                Text(entry.snapshot.displayLocation)
                    .font(.system(size: 9.5))
                    .lineLimit(1)
            }
            .containerBackground(.clear, for: .widget)
        case .systemMedium:
            VStack(spacing: 8) {
                HStack(alignment: .center) {
                    VStack(alignment: .leading, spacing: 1) {
                        Text("\(next.name) • \(next.timeText)")
                            .font(.system(size: 14, weight: .bold))
                            .foregroundColor(.white)
                        Text(entry.snapshot.displayLocation)
                            .font(.system(size: 10.5, weight: .medium))
                            .foregroundColor(mintSoft)
                            .lineLimit(1)
                    }
                    Spacer()
                    Text(next.targetDate, style: .timer)
                        .font(.system(size: 13, weight: .bold, design: .monospaced))
                        .foregroundColor(goldAccent)
                        .padding(.horizontal, 9)
                        .padding(.vertical, 4)
                        .background(Color.white.opacity(0.14))
                        .overlay(
                            RoundedRectangle(cornerRadius: 9)
                                .stroke(goldAccent.opacity(0.4), lineWidth: 0.75)
                        )
                        .cornerRadius(9)
                        .multilineTextAlignment(.trailing)
                }

                Rectangle()
                    .fill(goldAccent.opacity(0.25))
                    .frame(height: 1)

                HStack(spacing: 5) {
                    ForEach(entry.snapshot.allPrayers, id: \.fullName) { item in
                        let isNext = item.fullName == next.name
                        VStack(spacing: 3) {
                            Text(item.shortName)
                                .font(.system(size: 9.5, weight: isNext ? .bold : .medium))
                                .foregroundColor(isNext ? goldAccent : mintSoft)
                                .lineLimit(1)
                            Text(item.time)
                                .font(.system(size: 11.5, weight: .bold, design: .monospaced))
                                .foregroundColor(isNext ? goldAccent : .white)
                                .lineLimit(1)
                        }
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 7)
                        .background(isNext ? goldAccent.opacity(0.22) : Color.white.opacity(0.09))
                        .overlay(
                            RoundedRectangle(cornerRadius: 10)
                                .stroke(isNext ? goldAccent.opacity(0.85) : Color.clear, lineWidth: 1)
                        )
                        .cornerRadius(10)
                    }
                }
            }
            .padding(12)
            .containerBackground(emeraldGradient, for: .widget)
        default:
            VStack(alignment: .leading, spacing: 0) {
                HStack {
                    Text(entry.snapshot.displayLocation)
                        .font(.system(size: 10.5, weight: .bold))
                        .foregroundColor(mintSoft)
                        .lineLimit(1)
                    Spacer()
                    Text("SIRADAKİ")
                        .font(.system(size: 8, weight: .bold))
                        .foregroundColor(goldAccent)
                }

                Spacer(minLength: 4)

                Text(next.name)
                    .font(.system(size: 22, weight: .heavy))
                    .foregroundColor(.white)
                    .lineLimit(1)
                Text(next.timeText)
                    .font(.system(size: 15, weight: .bold, design: .monospaced))
                    .foregroundColor(goldAccent)

                Spacer(minLength: 6)

                HStack {
                    Text("Kalan")
                        .font(.system(size: 10, weight: .bold))
                        .foregroundColor(mintSoft)
                    Spacer()
                    Text(next.targetDate, style: .timer)
                        .font(.system(size: 13, weight: .bold, design: .monospaced))
                        .foregroundColor(.white)
                        .multilineTextAlignment(.trailing)
                }
                .padding(.horizontal, 9)
                .padding(.vertical, 5)
                .background(Color.white.opacity(0.14))
                .overlay(
                    RoundedRectangle(cornerRadius: 10)
                        .stroke(goldAccent.opacity(0.4), lineWidth: 0.75)
                )
                .cornerRadius(10)
            }
            .padding(12)
            .containerBackground(emeraldGradient, for: .widget)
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
        .contentMarginsDisabled()
    }
}

struct PrayerCountdownWidget: Widget {
    let kind = "PrayerCountdownWidget"
    var body: some WidgetConfiguration {
        StaticConfiguration(kind: kind, provider: PrayerTimelineProvider()) { entry in
            PrayerCountdownWidgetView(entry: entry)
        }
        .configurationDisplayName("Namaz Vakti & Sayaç")
        .description("Kilit ekranı ve ana ekranda sıradaki vakit, 6 vakit şeridi ve canlı geri sayım.")
        .supportedFamilies([.accessoryInline, .accessoryCircular, .accessoryRectangular, .systemSmall, .systemMedium])
        .contentMarginsDisabled()
    }
}

@main
struct EzanVaktiWidgetBundle: WidgetBundle {
    var body: some Widget {
        DailyVerseWidget()
        PrayerCountdownWidget()
    }
}
