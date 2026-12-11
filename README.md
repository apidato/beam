\# Beam



Aplicación Android desarrollada en Kotlin con Jetpack Compose y Media3 (ExoPlayer) para explorar, buscar y reproducir emisoras de radio en vivo, con favoritos sincronizados en la nube y autenticación mediante Firebase.



\## Características principales



\- \*\*Reproductor de radio en vivo:\*\* Reproducción de flujos de audio mediante ExoPlayer con indicadores de estado (`Live`, `Paused`, cargando y control play/pause).

\- \*\*Mapa interactivo de emisión:\*\* Visualización estilizada sobre mapa con marcador y ondas según la ubicación de la emisora activa.

\- \*\*Favoritos:\*\* Acceso rápido a tus emisoras guardadas, persistidas por usuario en Cloud Firestore.

\- \*\*Búsqueda:\*\* Filtrado en tiempo real por nombre, género, categoría, ubicación o país, con opción para marcar o quitar favoritos.

\- \*\*Autenticación:\*\* Inicio de sesión y registro con correo y contraseña, recuperación de contraseña y acceso con Google.



\## Estructura del proyecto



\- `app/src/main/java/com/ilmer/beam/MainActivity.kt`: Pantalla de inicio de sesión (`LoginScreen`), pantalla principal (`MainEmisorasScreen`), reproductor, mapa, favoritos y búsqueda.

\- `app/src/main/java/com/ilmer/beam/GoogleAuthManager.kt`: Gestión de autenticación con Google y sesión actual de Firebase.

\- `app/src/main/res/`: Recursos gráficos, íconos y temas de la aplicación.



\## Configuración previa



1\. Abre el proyecto en \*\*Android Studio\*\*.

2\. Configura tu proyecto en \*\*Firebase Console\*\* (Authentication con Email/Password y Google, más Cloud Firestore con las colecciones `emisoras` y `usuarios`) y asegúrate de tener `google-services.json` en `app/`.

3\. Sincroniza Gradle y ejecuta la aplicación en un emulador o dispositivo físico Android.

