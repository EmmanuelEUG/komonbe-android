# KomonBe Android (Jetpack Compose + Hilt + Clean Architecture)

Cliente Android nativo para la plataforma de movilidad colaborativa **KomonBe**.

## Arquitectura y Stack
- **UI:** Jetpack Compose + Material 3 con identidad visual Tzotzil (`#3730A3` Añil Maya, `#0F766E` Turquesa Quetzal, `#7E22CE` Morado Textil, `#F5F7FC` Niebla de los Altos) y fondos geométricos vectoriales (`Canvas`).
- **Patrón:** Clean Architecture por feature + MVVM + `StateFlow` (`*UIState`) + `Result` + Dagger Hilt (KSP).
- **Red y tiempo real:** Retrofit 3 + OkHttp (`AuthInterceptor` JWT + WebSocket `WSS /ws/komonbe` para avisos push y GPS en vivo) + Gson + Jetpack DataStore Preferences + OpenStreetMap (`osmdroid`).

## Pantallas implementadas en el avance actual
- `SplashScreen`: verifica sesión JWT guardada en DataStore.
- `LoginScreen`: inicio de sesión contra `POST /api/v1/auth/login` con validaciones locales y de servidor.
- `RegisterScreen`: registro de cuentas **Pasajero** o **Conductor** (con formulario condicional de vehículo y capacidad `1..4`) contra `POST /api/v1/auth/register`.
- `PassengerMapScreen`: mapa interactivo OpenStreetMap con buscador flotante, filtros de horario/caminata/asientos (`GET /api/v1/routes/search`) y hoja inferior deslizable (`BottomSheetScaffold`).
- `ProfileScreen`: sección Mi Cuenta con avatar, edición de vehículo (`PUT /api/v1/users/vehicle`), preferencias de avisos (`PUT /api/v1/users/fcm-token`) y barra de navegación inferior (`Explorar`, `Mis Viajes`, `Mi Cuenta`).
- `KomonBeWebSocketClient`: cliente WebSocket persistente autenticado con JWT para recibir alertas `NOTIFICATION_EVENT` en vivo y transmitir/escuchar telemetría GPS (`GPS_LOCATION_UPDATE` / `GPS_LOCATION_BROADCAST`).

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
