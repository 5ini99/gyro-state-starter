import Foundation
import CoreMotion

struct MotionSample: Codable {
    let timestamp: TimeInterval
    let ax: Double
    let ay: Double
    let az: Double
    let gx: Double
    let gy: Double
    let gz: Double
    let label: String
}

final class MotionCollector: ObservableObject {
    private let motion = CMMotionManager()
    private let queue = OperationQueue()

    @Published var isCollecting = false
    @Published var sampleCount = 0

    private(set) var currentLabel: String = "standing"
    private(set) var samples: [MotionSample] = []

    // 25Hz
    private let interval = 1.0 / 25.0

    func setLabel(_ label: String) {
        currentLabel = label
    }

    func start() {
        guard motion.isDeviceMotionAvailable else {
            print("Device motion unavailable")
            return
        }
        guard !isCollecting else { return }

        samples.removeAll()
        sampleCount = 0

        motion.deviceMotionUpdateInterval = interval
        motion.startDeviceMotionUpdates(to: queue) { [weak self] dm, err in
            guard let self, let dm else { return }
            if let err { print("Motion error: \(err)") }

            let s = MotionSample(
                timestamp: Date().timeIntervalSince1970,
                ax: dm.userAcceleration.x,
                ay: dm.userAcceleration.y,
                az: dm.userAcceleration.z,
                gx: dm.rotationRate.x,
                gy: dm.rotationRate.y,
                gz: dm.rotationRate.z,
                label: self.currentLabel
            )

            DispatchQueue.main.async {
                self.samples.append(s)
                self.sampleCount = self.samples.count
            }
        }

        DispatchQueue.main.async { self.isCollecting = true }
    }

    func stop() {
        guard isCollecting else { return }
        motion.stopDeviceMotionUpdates()
        isCollecting = false
    }

    func exportCSV(to url: URL) throws {
        let header = "timestamp,ax,ay,az,gx,gy,gz,label\n"
        let body = samples.map {
            "\($0.timestamp),\($0.ax),\($0.ay),\($0.az),\($0.gx),\($0.gy),\($0.gz),\($0.label)"
        }.joined(separator: "\n")

        try (header + body + "\n").write(to: url, atomically: true, encoding: .utf8)
    }
}
