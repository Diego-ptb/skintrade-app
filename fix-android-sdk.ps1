# Script para solucionar problemas del Android SDK
# Ejecutar como Administrador

Write-Host "=== Solucionando problemas del Android SDK ===" -ForegroundColor Green

# Configurar la variable ANDROID_SDK_ROOT
$SDK_PATH = "C:\Users\Diego\AppData\Local\Android\Sdk"
Write-Host "`nConfigurando ANDROID_SDK_ROOT..." -ForegroundColor Yellow
[Environment]::SetEnvironmentVariable("ANDROID_SDK_ROOT", $SDK_PATH, "User")
$env:ANDROID_SDK_ROOT = $SDK_PATH

Write-Host "ANDROID_SDK_ROOT configurado en: $SDK_PATH" -ForegroundColor Green

# Verificar si existe el SDK
if (-Not (Test-Path $SDK_PATH)) {
    Write-Host "ERROR: No se encuentra el SDK en $SDK_PATH" -ForegroundColor Red
    Write-Host "Por favor, instala Android Studio primero o verifica la ruta del SDK" -ForegroundColor Red
    exit 1
}

# Buscar sdkmanager
$sdkmanager = $null
$possiblePaths = @(
    "$SDK_PATH\cmdline-tools\latest\bin\sdkmanager.bat",
    "$SDK_PATH\cmdline-tools\10.0\bin\sdkmanager.bat",
    "$SDK_PATH\cmdline-tools\9.0\bin\sdkmanager.bat",
    "$SDK_PATH\cmdline-tools\8.0\bin\sdkmanager.bat",
    "$SDK_PATH\tools\bin\sdkmanager.bat"
)

foreach ($path in $possiblePaths) {
    if (Test-Path $path) {
        $sdkmanager = $path
        Write-Host "`nEncontrado sdkmanager en: $path" -ForegroundColor Green
        break
    }
}

if ($null -eq $sdkmanager) {
    Write-Host "`nERROR: No se encuentra sdkmanager.bat" -ForegroundColor Red
    Write-Host "Descargando cmdline-tools manualmente..." -ForegroundColor Yellow
    Write-Host "`nPor favor, sigue estos pasos:" -ForegroundColor Cyan
    Write-Host "1. Ve a: https://developer.android.com/studio#command-tools" -ForegroundColor White
    Write-Host "2. Descarga 'Command line tools only' para Windows" -ForegroundColor White
    Write-Host "3. Extrae el ZIP en: $SDK_PATH\cmdline-tools\" -ForegroundColor White
    Write-Host "4. Renombra la carpeta extraída a 'latest'" -ForegroundColor White
    Write-Host "5. Ejecuta este script nuevamente" -ForegroundColor White
    exit 1
}

Write-Host "`n=== Actualizando SDK Manager ===" -ForegroundColor Yellow
& $sdkmanager --sdk_root="$SDK_PATH" --update

Write-Host "`n=== Instalando componentes necesarios ===" -ForegroundColor Yellow
$components = @(
    "cmdline-tools;latest",
    "platform-tools",
    "platforms;android-34",
    "build-tools;34.0.0",
    "extras;android;m2repository",
    "extras;google;m2repository"
)

foreach ($component in $components) {
    Write-Host "`nInstalando: $component" -ForegroundColor Cyan
    & $sdkmanager --sdk_root="$SDK_PATH" --install $component
}

Write-Host "`n=== Aceptando licencias ===" -ForegroundColor Yellow
Write-Host "Presiona 'y' y ENTER para cada licencia..." -ForegroundColor Cyan
& $sdkmanager --sdk_root="$SDK_PATH" --licenses

Write-Host "`n=== Proceso completado ===" -ForegroundColor Green
Write-Host "Ahora puedes:" -ForegroundColor Yellow
Write-Host "1. Reiniciar Android Studio" -ForegroundColor White
Write-Host "2. Hacer Build -> Clean Project" -ForegroundColor White
Write-Host "3. Hacer Build -> Rebuild Project" -ForegroundColor White

Read-Host "`nPresiona ENTER para salir"

