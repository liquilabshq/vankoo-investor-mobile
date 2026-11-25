import SwiftUI
import UserNotifications
import Shared

@main
struct iOSApp: App {
    @UIApplicationDelegateAdaptor(AppDelegate.self) private var appDelegate

    init() {
        KoinIosKt.startKoinIos()
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}

/// Avisos en iOS: pide permiso para mostrarlos y los muestra también con la app abierta.
///
/// Todavía no registra el dispositivo en APNs: para eso hace falta la cuenta de Apple
/// Developer (la clave de APNs que usa Firebase). Mientras tanto, el simulador recibe
/// pushes de prueba con `xcrun simctl push` (ver `iosApp/push/`).
final class AppDelegate: NSObject, UIApplicationDelegate, UNUserNotificationCenterDelegate {

    func application(
        _ application: UIApplication,
        didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]? = nil
    ) -> Bool {
        let center = UNUserNotificationCenter.current()
        center.delegate = self
        // iOS solo pregunta una vez; si el usuario dice que no, se cambia en Ajustes.
        center.requestAuthorization(options: [.alert, .sound, .badge]) { _, _ in }
        return true
    }

    /// Sin esto, iOS no muestra el aviso si llega con la app en primer plano.
    nonisolated func userNotificationCenter(
        _ center: UNUserNotificationCenter,
        willPresent notification: UNNotification,
        withCompletionHandler completionHandler: @escaping (UNNotificationPresentationOptions) -> Void
    ) {
        completionHandler([.banner, .list, .sound])
    }
}
