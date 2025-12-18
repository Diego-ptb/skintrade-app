#!/bin/bash
# Script para solucionar problemas del Android SDK
# Ejecutar en bash

echo "=== Solucionando problemas del Android SDK ==="

# Configurar la variable ANDROID_SDK_ROOT
SDK_PATH="/c/Users/Diego/AppData/Local/Android/Sdk"
export ANDROID_SDK_ROOT="$SDK_PATH"

echo ""
echo "ANDROID_SDK_ROOT configurado en: $SDK_PATH"

# Verificar si existe el SDK
if [ ! -d "$SDK_PATH" ]; then
    echo "ERROR: No se encuentra el SDK en $SDK_PATH"
    echo "Por favor, instala Android Studio primero o verifica la ruta del SDK"
    exit 1
fi

# Buscar sdkmanager
SDKMANAGER=""
POSSIBLE_PATHS=(
    "$SDK_PATH/cmdline-tools/latest/bin/sdkmanager.bat"
    "$SDK_PATH/cmdline-tools/10.0/bin/sdkmanager.bat"
    "$SDK_PATH/cmdline-tools/9.0/bin/sdkmanager.bat"
    "$SDK_PATH/cmdline-tools/8.0/bin/sdkmanager.bat"
    "$SDK_PATH/tools/bin/sdkmanager.bat"
)

for path in "${POSSIBLE_PATHS[@]}"; do
    if [ -f "$path" ]; then
        SDKMANAGER="$path"
        echo ""
        echo "Encontrado sdkmanager en: $path"
        break
    fi
done

if [ -z "$SDKMANAGER" ]; then
    echo ""
    echo "ERROR: No se encuentra sdkmanager.bat"
    echo "Descargando cmdline-tools manualmente..."
    echo ""
    echo "Por favor, sigue estos pasos:"
    echo "1. Ve a: https://developer.android.com/studio#command-tools"
    echo "2. Descarga 'Command line tools only' para Windows"
    echo "3. Extrae el ZIP en: $SDK_PATH/cmdline-tools/"
    echo "4. Renombra la carpeta extraída a 'latest'"
    echo "5. Ejecuta este script nuevamente"
    exit 1
fi

echo ""
echo "=== Actualizando SDK Manager ==="
"$SDKMANAGER" --sdk_root="$SDK_PATH" --update

echo ""
echo "=== Instalando componentes necesarios ==="
COMPONENTS=(
    "cmdline-tools;latest"
    "platform-tools"
    "platforms;android-34"
    "build-tools;34.0.0"
    "extras;android;m2repository"
    "extras;google;m2repository"
)

for component in "${COMPONENTS[@]}"; do
    echo ""
    echo "Instalando: $component"
    "$SDKMANAGER" --sdk_root="$SDK_PATH" --install "$component"
done

echo ""
echo "=== Aceptando licencias ==="
echo "Presiona 'y' y ENTER para cada licencia..."
yes | "$SDKMANAGER" --sdk_root="$SDK_PATH" --licenses

echo ""
echo "=== Proceso completado ==="
echo "Ahora puedes:"
echo "1. Reiniciar Android Studio"
echo "2. Hacer Build -> Clean Project"
echo "3. Hacer Build -> Rebuild Project"
echo ""
echo "Presiona ENTER para salir"
read

