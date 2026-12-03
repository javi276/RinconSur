# Rincón Sur

App móvil para registrar y contar los accesos de clientes a una tienda departamental, distinguiendo si la persona solo transita o realiza una compra. Proyecto de la asignatura **DSY1105 Desarrollo de Aplicaciones Móviles** (Duoc UC), Evaluación Parcial 4.

Repositorios:
- App móvil: https://github.com/javi276/RinconSur
- Microservicio (backend): https://github.com/javi276/RinconSur-Backend

## 1. Nombre del proyecto

**Rincón Sur** (conteo de accesos: tránsito vs compra).

## 2. Integrantes

- Deiver
- Francisco Sánchez

## 3. Funcionalidades

- Inicio de sesión y creación de cuenta de usuarios.
- Pantalla de inicio con acceso a todas las secciones.
- **Check-in**: registra el ingreso de una persona (acceso, sexo, rango etario, si viene acompañada, encargado, tienda, turno), con captura de foto y vibración como respuesta.
- **Check-out**: registra la salida y si la persona compró.
- **Historial** de registros, con opción de editar y eliminar.
- **Parámetros** de la tienda.
- **Comunicados**: lista de avisos obtenida desde una API externa con Retrofit.
- Los registros y usuarios se guardan en el microservicio propio (Spring Boot) y en la base local de la app (Room).
- Pruebas unitarias del ViewModel y del flujo con el microservicio.
- APK firmado con `.jks`.

Tecnologías: Kotlin, Jetpack Compose, MVVM, Room, Retrofit + Gson, Coroutines. Backend: Java 17, Spring Boot 3.3.5, Spring Data JPA, base H2.

## 4. Endpoints utilizados

### API externa (JSONPlaceholder) — `https://jsonplaceholder.typicode.com/`

| Método | Ruta | Uso |
|---|---|---|
| GET | `/posts` | Lista de comunicados |
| POST | `/posts` | Crear comunicado |
| PUT | `/posts/{id}` | Actualizar comunicado |
| DELETE | `/posts/{id}` | Eliminar comunicado |

Archivos: `ApiService.kt`, `RetrofitInstance.kt`.

### Microservicio propio — `https://rinconsur-backend.onrender.com/api/`

| Método | Ruta | Uso |
|---|---|---|
| GET | `/registros` | Listar registros |
| POST | `/registros` | Crear registro |
| PUT | `/registros/{id}` | Actualizar registro |
| DELETE | `/registros/{id}` | Eliminar registro |
| GET | `/users` | Listar usuarios |
| POST | `/users` | Crear usuario |

Archivos: `MicroservicioApiService.kt`, `MicroservicioRetrofit.kt`.

## 5. Pasos para ejecutar

**Backend** (carpeta `RinconSur-Backend`)
1. Tener Java 17 instalado.
2. Abrir el proyecto en IntelliJ y ejecutar `RinconSurBackendApplication`, o desde la carpeta: `mvn spring-boot:run`.
3. Queda disponible en `http://localhost:8080/api/registros`.

**App** (carpeta `RinconSur`)
1. Abrir la carpeta con Android Studio y esperar el *Gradle Sync*.
2. Elegir un emulador o un celular y presionar *Run*.
3. Por defecto la app usa el microservicio publicado en Render. Para usar el backend local, cambiar `BASE_URL` en `MicroservicioRetrofit.kt` por `http://10.0.2.2:8080/api/` y permitir tráfico http en el manifest.

**Pruebas unitarias**
- Clic derecho en `com.rinconsur.app (test)` → *Run 'Tests in com.rinconsur.app'*.

## 6. APK firmado y .jks

- APK firmado (variante release): `app/release/app-release.apk`
- Llave de firma: `rinconsur.jks` (alias `key0`)


Cómo se generó: *Build → Generate Signed App Bundle / APK → APK*, se creó el keystore `rinconsur.jks`, se eligió la variante **release** con firmas V1 y V2.
