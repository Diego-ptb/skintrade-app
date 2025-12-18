# Solución para el problema "no puedo ejecutar el proyecto"

## Problema Detectado
El SDK de Android tiene herramientas de línea de comandos antiguas que no pueden leer los archivos XML del SDK versión 4.

## Soluciones Disponibles

### Opción 1: Usar el Script Automático (Bash)
Abre tu terminal bash.exe en el directorio del proyecto y ejecuta:
```bash
bash fix-android-sdk.sh
```

### Opción 2: Usar el Script Automático (PowerShell)
Abre PowerShell como **Administrador** y ejecuta:
```powershell
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass
cd "C:\Users\Diego\Downloads\Skintrades\Skintrades"
.\fix-android-sdk.ps1
```

### Opción 3: Solución Manual con Android Studio (MÁS FÁCIL)
1. Abre **Android Studio**
2. Ve a **File → Settings** (o **Ctrl+Alt+S**)
3. Navega a **Appearance & Behavior → System Settings → Android SDK**
4. En la pestaña **SDK Platforms**:
   - Marca **Android 14.0 (API 34)** (o la versión que usa tu proyecto)
   - Click en **Apply**
5. En la pestaña **SDK Tools**:
   - Marca **Android SDK Command-line Tools (latest)**
   - Marca **Android SDK Build-Tools 34**
   - Marca **Android SDK Platform-Tools**
   - Click en **Apply**
6. Acepta las licencias cuando se solicite
7. Espera a que se descarguen e instalen los componentes
8. Cierra y reinicia Android Studio
9. Haz **Build → Clean Project**
10. Haz **Build → Rebuild Project**

### Opción 4: Comandos Manuales
Si ninguna de las anteriores funciona, ejecuta estos comandos en PowerShell como Administrador:

```powershell
# Configurar variable de entorno
$env:ANDROID_SDK_ROOT = "C:\Users\Diego\AppData\Local\Android\Sdk"
[Environment]::SetEnvironmentVariable("ANDROID_SDK_ROOT", $env:ANDROID_SDK_ROOT, "User")

# Buscar y usar sdkmanager (ajusta la ruta según tu instalación)
cd "$env:ANDROID_SDK_ROOT\cmdline-tools\latest\bin"

# Actualizar SDK Manager
.\sdkmanager.bat --update

# Instalar componentes
.\sdkmanager.bat "cmdline-tools;latest"
.\sdkmanager.bat "platform-tools"
.\sdkmanager.bat "platforms;android-34"
.\sdkmanager.bat "build-tools;34.0.0"

# Aceptar licencias
.\sdkmanager.bat --licenses
```

## Si sdkmanager no existe
Si no encuentras `sdkmanager.bat`, debes descargar las Command Line Tools:

1. Ve a: https://developer.android.com/studio#command-tools
2. Descarga **Command line tools only** para Windows
3. Extrae el archivo ZIP
4. Copia la carpeta extraída a: `C:\Users\Diego\AppData\Local\Android\Sdk\cmdline-tools\`
5. Renombra la carpeta a `latest`
6. Ejecuta nuevamente los scripts

## Después de la Solución
1. **Reinicia Android Studio** completamente
2. En Android Studio: **File → Invalidate Caches → Invalidate and Restart**
3. Espera a que se reconstruya el proyecto
4. Haz **Build → Clean Project**
5. Haz **Build → Rebuild Project**
6. Intenta ejecutar el proyecto nuevamente

## Verificar que funcionó
Después de aplicar la solución, verifica en Android Studio:
- **File → Project Structure → SDK Location**: debe mostrar la ruta correcta del SDK
- El proyecto debe compilar sin errores relacionados con "package.xml parsing problem"

## ¿Sigue sin funcionar?
Si después de todo esto sigue fallando, proporciona:
1. El error exacto que aparece en el Build Output de Android Studio
2. La salida de ejecutar uno de los scripts
3. Captura de pantalla del SDK Manager (Settings → Android SDK)

