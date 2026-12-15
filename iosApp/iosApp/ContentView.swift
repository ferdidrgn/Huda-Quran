import UIKit
import SwiftUI
import Shared
import PhotosUI
import Vision
import ImageIO

struct ComposeView: UIViewControllerRepresentable {
    func makeCoordinator() -> BarcodePhotoCoordinator {
        BarcodePhotoCoordinator()
    }

    func makeUIViewController(context: Self.Context) -> UIViewController {
        let controller = MainViewControllerKt.MainViewController()
        context.coordinator.presenter = controller
        IosBarcodeBridge.shared.install(picker: context.coordinator)
        return controller
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Self.Context) {}

    static func dismantleUIViewController(_ controller: UIViewController, coordinator: BarcodePhotoCoordinator) {
        IosBarcodeBridge.shared.uninstall(picker: coordinator)
        coordinator.presenter = nil
    }
}

final class BarcodePhotoCoordinator: NSObject, IosBarcodePhotoPicker, PHPickerViewControllerDelegate, UIAdaptivePresentationControllerDelegate {
    weak var presenter: UIViewController?
    weak var activePicker: PHPickerViewController?
    private var activeRequest: Int32?

    func presentBarcodePhotoPicker(requestId: Int32) {
        guard activeRequest == nil, let presenter,
              presenter.viewIfLoaded?.window != nil, presenter.presentedViewController == nil else {
            IosBarcodeBridge.shared.finish(requestId: requestId, rawValue: nil)
            return
        }
        var configuration = PHPickerConfiguration()
        configuration.filter = .images
        configuration.selectionLimit = 1
        let picker = PHPickerViewController(configuration: configuration)
        picker.delegate = self
        activeRequest = requestId
        activePicker = picker
        presenter.present(picker, animated: true) { [weak self, weak picker] in
            picker?.presentationController?.delegate = self
        }
    }

    func dismissBarcodePhotoPicker(requestId: Int32) {
        guard activeRequest == requestId else { return }
        activeRequest = nil
        activePicker?.dismiss(animated: true)
        activePicker = nil
    }

    func presentationControllerDidDismiss(_ presentationController: UIPresentationController) {
        guard let request = activeRequest else { return }
        activeRequest = nil
        activePicker = nil
        IosBarcodeBridge.shared.finish(requestId: request, rawValue: nil)
    }

    func picker(_ picker: PHPickerViewController, didFinishPicking results: [PHPickerResult]) {
        let request = activeRequest
        activeRequest = nil
        activePicker = nil
        picker.dismiss(animated: true)
        guard let request else { return }
        guard let item = results.first?.itemProvider, item.canLoadObject(ofClass: UIImage.self) else {
            IosBarcodeBridge.shared.finish(requestId: request, rawValue: nil)
            return
        }
        item.loadObject(ofClass: UIImage.self) { object, _ in
            let image = object as? UIImage
            let code = image.flatMap(Self.readBarcode)
            DispatchQueue.main.async {
                IosBarcodeBridge.shared.finish(requestId: request, rawValue: code)
            }
        }
    }

    private static func readBarcode(_ image: UIImage) -> String? {
        guard let cgImage = image.cgImage else { return nil }
        let request = VNDetectBarcodesRequest()
        request.symbologies = [.ean13, .ean8, .upce, .itf14]
        let handler = VNImageRequestHandler(
            cgImage: cgImage, orientation: visionOrientation(image.imageOrientation), options: [:]
        )
        do {
            try handler.perform([request])
            return request.results?.compactMap(\.payloadStringValue).first { value in
                (8...14).contains(value.utf8.count) && value.utf8.allSatisfy { (48...57).contains($0) }
            }
        } catch {
            return nil
        }
    }

    private static func visionOrientation(_ orientation: UIImage.Orientation) -> CGImagePropertyOrientation {
        switch orientation {
        case .up: return .up
        case .upMirrored: return .upMirrored
        case .down: return .down
        case .downMirrored: return .downMirrored
        case .left: return .left
        case .leftMirrored: return .leftMirrored
        case .right: return .right
        case .rightMirrored: return .rightMirrored
        @unknown default: return .up
        }
    }
}

struct ContentView: View {
    var body: some View {
        ComposeView()
            .ignoresSafeArea()
    }
}
