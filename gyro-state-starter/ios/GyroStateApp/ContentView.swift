import SwiftUI

struct ContentView: View {
    @StateObject private var collector = MotionCollector()
    @State private var selectedLabel = "standing"
    @State private var statusText = "Ready"

    private let labels = ["standing", "walking", "running", "in_vehicle", "sitting"]

    var body: some View {
        NavigationView {
            VStack(spacing: 16) {
                Picker("Label", selection: $selectedLabel) {
                    ForEach(labels, id: \.self) { Text($0).tag($0) }
                }
                .pickerStyle(.segmented)
                .onChange(of: selectedLabel) { _, v in collector.setLabel(v) }

                HStack(spacing: 12) {
                    Button(collector.isCollecting ? "Stop" : "Start") {
                        if collector.isCollecting {
                            collector.stop()
                            statusText = "Stopped"
                        } else {
                            collector.setLabel(selectedLabel)
                            collector.start()
                            statusText = "Collecting..."
                        }
                    }
                    .buttonStyle(.borderedProminent)

                    Button("Export CSV") {
                        do {
                            let filename = "sensor_\(Int(Date().timeIntervalSince1970)).csv"
                            let url = FileManager.default.urls(for: .documentDirectory, in: .userDomainMask)[0]
                                .appendingPathComponent(filename)
                            try collector.exportCSV(to: url)
                            statusText = "Exported: \(filename)"
                            print("CSV: \(url.path)")
                        } catch {
                            statusText = "Export failed: \(error.localizedDescription)"
                        }
                    }
                    .buttonStyle(.bordered)
                }

                Text("Samples: \(collector.sampleCount)")
                    .font(.headline)

                Text(statusText)
                    .foregroundColor(.secondary)
                    .multilineTextAlignment(.center)

                Spacer()
            }
            .padding()
            .navigationTitle("Gyro Collector")
        }
    }
}

#Preview {
    ContentView()
}
