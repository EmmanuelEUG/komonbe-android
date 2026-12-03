# KomonBe Android (Jetpack Compose + Hilt + Clean Architecture)

Cliente Android nativo para la plataforma de movilidad colaborativa **KomonBe**.

## Arquitectura y Stack
- **UI:** Jetpack Compose + Material 3 con identidad visual Tzotzil (`#3730A3` Añil Maya, `#0F766E` Turquesa Quetzal, `#7E22CE` Morado Textil, `#F5F7FC` Niebla de los Altos) y fondos geométricos vectoriales (`Canvas`).
- **Patrón:** Clean Architecture por feature + MVVM + `StateFlow` (`*UIState`) + `Result` + Dagger Hilt (KSP).
- **Red y tiempo real:** Retrofit 3 + OkHttp (`AuthInterceptor` JWT) + Gson + Jetpack DataStore Preferences + OpenStreetMap (`osmdroid`) + **Firebase Cloud Messaging (Push FCM)** + **Firebase Realtime Database (`live_routes/{routeId}` para monitoreo GPS en vivo)**.
  - *(Nota: `KomonBeWebSocketClient` permanece desacoplado y deshabilitado en tiempo de ejecución como módulo "por implementar").*

## Pantallas implementadas (MVP Completo)
- `SplashScreen`: verifica sesión JWT guardada en DataStore.
- `LoginScreen`: inicio de sesión contra `POST /api/v1/auth/login` con validaciones locales y de servidor.
- `RegisterScreen`: registro de cuentas **Pasajero** o **Conductor** (con formulario condicional de vehículo y capacidad `1..4`) contra `POST /api/v1/auth/register`.
- `DriverMapScreen`: publicación de rutas para conductores con selección Origen (A) / Destino (B) sobre OpenStreetMap, previsualización de trayectoria y prorrateo (`POST /api/v1/routes/preview` / `POST /api/v1/routes`).
- `PassengerMapScreen` + `TripDetailSheet`: mapa interactivo OpenStreetMap con buscador flotante, filtros (`GET /api/v1/routes/search`), `BottomSheetScaffold` deslizable y hoja modal de detalle para reservar asiento (`POST /api/v1/bookings`) sin cobro anticipado.
- `PassengerActiveTripScreen`: vista del pasajero con reserva activa, seguimiento GPS del vehículo en vivo desde Firebase Realtime Database y cancelación instantánea (`PATCH /api/v1/bookings/{id}/cancel`).
- `DriverBookingsScreen` & `DriverInProgressTripScreen`: gestión de pasajeros reservados, inicio de viaje con notificaciones Push FCM (`PATCH /api/v1/routes/{id}/status`), emisión periódica de GPS a Firebase Realtime Database y acceso directo a cobro CoDi.
- `DriverCheckoutQrScreen`: generación del código QR CoDi (`POST /api/v1/bookings/{id}/codi-order` + ZXing) en la pantalla del conductor y verificación bajo demanda (`GET /api/v1/bookings/{id}/payment-status`).
- `ProfileScreen`: sección Mi Cuenta con avatar, edición de vehículo (`PUT /api/v1/users/vehicle`), preferencias de avisos (`PUT /api/v1/users/fcm-token`) y barra de navegación inferior (`Explorar`, `Mis Viajes`, `Mi Cuenta`).
- `KomonBeMessagingService` + `FirebaseLiveGpsRepository`: recepción de notificaciones Push FCM y sincronización GPS en vivo en Firebase Realtime Database (con guardado automático para operar incluso si aún no se agrega `google-services.json`).
- `KomonBeWebSocketClient`: *Por implementar / deshabilitado* — cliente WebSocket heredado conservado en código fuente sin conexión activa.

## Configuración local de URL del Backend
Por defecto en emulador apunta a `http://10.0.2.2:8080/`.  
Para apuntar a tu servidor (local o remoto HTTPS), agrega en `local.properties` (ignorado por Git):

```properties
KOMONBE_BASE_URL=https://tu-servidor-api/
```

## Pruebas unitarias
```bash
./gradlew testDebugUnitTest --no-daemon
```
