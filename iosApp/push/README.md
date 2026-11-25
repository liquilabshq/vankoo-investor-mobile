# Pushes de prueba en el simulador de iOS

El push real en iOS necesita APNs, y APNs necesita la cuenta de Apple Developer.
Sin ella, el simulador acepta pushes locales con `simctl`, y la app los muestra
igual que uno real (con permiso concedido, en primer y segundo plano).

1. Abrir la app en el simulador y aceptar el permiso de notificaciones.
2. Enviar el aviso, con el mismo texto que genera notification-service para
   `INVESTMENT_CONFIRMED`:

```bash
xcrun simctl push booted iosApp/push/inversion-realizada.apns
```

El `.apns` lleva el bundle id de la app (`Simulator Target Bundle`), así que no hace falta
pasarlo. Si `TEAM_ID` en `Configuration/Config.xcconfig` no está vacío, el bundle id
termina en ese valor: hay que cambiarlo también en el archivo.
