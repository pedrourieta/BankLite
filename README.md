# BankLite

Aplicación Android de banca móvil (caso práctico AVS.03.07.01 Depuración y Seguridad, Desarrollo de Aplicaciones Móviles, UTEZ).

## Historial

1. Versión beta con los fallos reportados: cierre inesperado al ingresar contraseñas con caracteres especiales y datos de sesión guardados en texto plano.
2. Corrección del fallo, refactorización en capas y mecanismos de seguridad.
3. Pruebas unitarias de autenticación y hash de contraseñas.
4. Simplificación del código: objetos, funciones y arreglos sencillos.

## Estructura

```
app/src/main/java/com/banklite/app
├── datos       Usuarios, Sesion
├── logica      Autenticador (validación, intentos y bloqueo)
├── seguridad   HashContrasena (PBKDF2), CifradorSesion (AES-256-GCM + Android Keystore)
└── ui          LoginActivity, InicioActivity, Pantalla
```

## Seguridad aplicada

- Contraseña verificada con PBKDF2WithHmacSHA256 (120 000 iteraciones, sal aleatoria de 16 bytes) y comparación en tiempo constante.
- Sesión cifrada con AES-256-GCM; la llave se genera y resguarda en Android Keystore.
- Token de sesión aleatorio (SecureRandom) con expiración de 15 minutos.
- Bloqueo de 30 segundos después de 5 intentos fallidos.
- Respaldo deshabilitado, tráfico en texto claro prohibido y captura de pantalla bloqueada en la versión de lanzamiento.

## Prueba

- Usuario: `demo`
- Contraseña: `Banca2026`
- Pruebas unitarias: `./gradlew testDebugUnitTest`
