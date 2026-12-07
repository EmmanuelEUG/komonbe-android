# KomonBe Android (Jetpack Compose + Hilt + Clean Architecture)

Cliente Android nativo para la plataforma de movilidad colaborativa **KomonBe**.

## Arquitectura y Stack
- **UI:** Jetpack Compose + Material 3 con identidad visual Tzotzil (`#3730A3` Añil Maya, `#0F766E` Turquesa Quetzal, `#7E22CE` Morado Textil, `#F5F7FC` Niebla de los Altos) y fondos geométricos vectoriales (`Canvas`).
- **Patrón:** Clean Architecture por feature + MVVM + `StateFlow` (`*UIState`) + `Result` + Dagger Hilt (KSP).
- **Red, serialización y persistencia offline:** Retrofit 3 + `kotlinx-serialization-json` (`@Serializable`, sin Gson) + OkHttp (`AuthInterceptor` con auto-redirección `401` a Login) + **Room (`KomonBeDatabase` SQLite)** para caché offline de reservas y rutas + Jetpack DataStore Preferences para sesión JWT.
- **Hardware integrado (3 capacidades en `core/hardware/` con patrón Clean `domain`/`data`/`di`):**
  1. **GPS (`LocationManager`):** ubicación actual y seguimiento en vivo publicado a Firebase Realtime Database (`live_routes/{routeId}`).
  2. **Cámara (`CameraX` + ZXing):** escaneo en vivo de códigos QR CoDi desde `PassengerActiveTripScreen` con liberación explícita de recursos (`unbindAll`).
  3. **Háptica (`VibratorManager`):** retroalimentación táctil en reserva, inicio de viaje, confirmación de pago CoDi y errores.
- **Notificaciones Push (FCM):** registro en `POST /api/v1/devices` / desvinculación en `DELETE /api/v1/devices`, deep link desde `KomonBeMessagingService` hacia el viaje/QR correspondiente (`singleTop`), y diálogo completo de permisos con redirección a Ajustes del sistema (`PermissionHelper`).
  - *(Nota: `KomonBeWebSocketClient` permanece desacoplado y deshabilitado en tiempo de ejecución como módulo "por implementar").*

## Pantallas implementadas (MVP Completo)
- `SplashScreen`: verifica sesión JWT guardada en DataStore y redirige según rol (`DRIVER` / `PASSENGER`).
- `LoginScreen` & `RegisterScreen`: autenticación (`POST /api/v1/auth/login`, `/register`) con validaciones locales/servidor y acceso directo a **Contáctame**.
- `DriverMapScreen`: publicación de rutas (`POST /api/v1/routes/preview`, `POST /api/v1/routes`) con OpenStreetMap (`osmdroid`) y GPS.
- `PassengerMapScreen` + `TripDetailSheet`: búsqueda espacial (`GET /api/v1/routes/search`), `BottomSheetScaffold` deslizable y reserva gratuita (`POST /api/v1/bookings`).
- `PassengerActiveTripScreen`: vista del pasajero con seguimiento GPS en vivo (Firebase), caché offline Room, cancelación (`PATCH /api/v1/bookings/{id}/cancel`) y botón **"Escanear QR CoDi"** (`CameraX` -> `POST /api/v1/bookings/codi-pay`).
- `DriverTripsScreen` & `DriverCheckoutQrScreen`: control de pasajeros, inicio/fin de viaje con GPS en vivo y QR CoDi firmado (`POST /api/v1/bookings/{id}/codi-order`) con actualización automática vía polling silencioso y Push FCM.
- `ProfileScreen`: sección Mi Cuenta con edición de vehículo (`PUT /api/v1/users/vehicle`), preferencias Push, acceso a `Contáctame` y cierre de sesión con limpieza de Room + `DELETE /api/v1/devices`.
- `ContactScreen`: pantalla **Contáctame** accesible desde Login y Mi Cuenta con formulario conectado al backend (`POST /api/v1/contact`, `/contact/authenticated`, `GET /api/v1/contact/mine`) + Intents nativos (Email, Llamada y WhatsApp).

## Configuración del Backend y Cómo Ejecutar
URL base por defecto configurable vía `local.properties` (ignorado por Git):

```properties
KOMONBE_BASE_URL=https://komonbe.52.207.159.193.sslip.io/
```
*(Para probar un servidor local en emulador Android Studio usa `http://10.0.2.2:8080/`).*

### Requisitos para ejecutar
1. Android Studio (Ladybug+ / AGP 8.x) con **JDK 21** y Android SDK API 35 (mínimo API 26).
2. Abrir la carpeta `KomonBe/`, sincronizar Gradle y ejecutar la app en emulador o dispositivo físico.

## Compilación y Pruebas Unitarias
```bash
JAVA_HOME=/path/to/jdk-21 ./gradlew testDebugUnitTest assembleDebug --no-daemon
```
