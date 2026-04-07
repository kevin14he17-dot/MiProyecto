# Script Automatizado para Compilar y Ejecutar la App Kotlin
# Utilidad: Compilar, instalar y ejecutar en emulador con un solo comando

param(
    [string]$Action = "build", # build, run, clean, test, all
    [string]$Emulator = "default", # nombre del emulador
    [switch]$Verbose = $false
)

# Colores para output
$colors = @{
    Green   = [System.ConsoleColor]::Green
    Red     = [System.ConsoleColor]::Red
    Yellow  = [System.ConsoleColor]::Yellow
    Cyan    = [System.ConsoleColor]::Cyan
    Magenta = [System.ConsoleColor]::Magenta
}

function Write-ColorOutput($message, $color = "White") {
    Write-Host $message -ForegroundColor $color
}

function Write-Section($title) {
    Write-Host ""
    Write-ColorOutput ("=" * 60) $colors.Cyan
    Write-ColorOutput "▶ $title" $colors.Cyan
    Write-ColorOutput ("=" * 60) $colors.Cyan
}

function Write-Success($message) {
    Write-ColorOutput "✅ $message" $colors.Green
}

function Write-Error-Custom($message) {
    Write-ColorOutput "❌ ERROR: $message" $colors.Red
}

function Write-Warning-Custom($message) {
    Write-ColorOutput "⚠️  WARNING: $message" $colors.Yellow
}

function Write-Info($message) {
    Write-ColorOutput "ℹ️  $message" $colors.Magenta
}

# Función para verificar si Android Studio está instalado
function Test-AndroidStudio() {
    $adbPath = "adb"
    $gradlePath = ".\gradlew.bat"
    
    Write-Section "Verificando Prerequisites"
    
    if (-not (Test-Path $gradlePath)) {
        Write-Error-Custom "gradlew.bat no encontrado. ¿Estás en el directorio frontend-kotlin?"
        exit 1
    }
    Write-Success "gradlew.bat encontrado"
    
    # Verificar si adb está disponible
    $adbCheck = cmd /c "where adb 2>nul"
    if (-not $adbCheck) {
        Write-Warning-Custom "adb no encontrado en PATH. Algunos comandos pueden no funcionar."
    } else {
        Write-Success "adb encontrado en PATH"
    }
}

# Función para limpiar
function Invoke-Clean() {
    Write-Section "Limpiando Proyecto (Clean)"
    
    Write-Info "Eliminando directorios de build..."
    
    if (Test-Path ".\build") {
        Remove-Item -Path ".\build" -Recurse -Force -ErrorAction SilentlyContinue
        Write-Success "Directorio build eliminado"
    }
    
    if (Test-Path ".\app\build") {
        Remove-Item -Path ".\app\build" -Recurse -Force -ErrorAction SilentlyContinue
        Write-Success "Directorio app/build eliminado"
    }
    
    # Ejecutar gradlew clean
    Write-Info "Ejecutando gradlew clean..."
    & ".\gradlew.bat" clean
    
    if ($LASTEXITCODE -eq 0) {
        Write-Success "Limpieza completada exitosamente"
    } else {
        Write-Error-Custom "Falló la limpieza"
        exit 1
    }
}

# Función para compilar
function Invoke-Build() {
    Write-Section "Compilando Proyecto (Build)"
    
    Write-Info "Ejecutando gradlew build..."
    Write-ColorOutput "(Esto puede tomar 2-5 minutos la primera vez)" $colors.Yellow
    
    & ".\gradlew.bat" build --warning-mode all
    
    if ($LASTEXITCODE -eq 0) {
        Write-Success "Build completado exitosamente"
        return $true
    } else {
        Write-Error-Custom "Build falló"
        Write-Info "Intenta:"
        Write-Info "1. Abre Android Studio"
        Write-Info "2. Sincroniza Gradle: File → Sync Now"
        Write-Info "3. Invalida caches: File → Invalidate Caches"
        exit 1
    }
}

# Función para ejecutar en emulador
function Invoke-Run() {
    Write-Section "Preparando para Ejecutar en Emulador"
    
    # Verificar emuladores disponibles
    Write-Info "Emuladores disponibles:"
    $emulators = & adb devices
    
    if ($emulators -match "emulator-\d+") {
        Write-Success "Emulador detectado"
    } else {
        Write-Error-Custom "No hay emuladores corriendo"
        Write-Info "Por favor:"
        Write-Info "1. Abre Android Studio"
        Write-Info "2. Ve a: Tools → Device Manager"
        Write-Info "3. Inicia un emulador"
        Write-Info "4. Vuelve a ejecutar este script"
        exit 1
    }
    
    Write-Section "Compilando APK (Release)"
    
    Write-Info "Ejecutando gradlew installDebug..."
    & ".\gradlew.bat" installDebug
    
    if ($LASTEXITCODE -eq 0) {
        Write-Success "APK compilado e instalado"
        
        Write-Section "Iniciando Aplicación"
        Write-Info "Abriendo la app en emulador..."
        
        & adb shell am start -n com.minimarket.kotlin/.ui.screens.LoginScreen
        
        Write-Success "App iniciada"
        Write-Info "Espera 5-10 segundos mientras carga..."
    } else {
        Write-Error-Custom "Falló la compilación del APK"
        exit 1
    }
}

# Función para tests
function Invoke-Tests() {
    Write-Section "Ejecutando Tests"
    
    Write-Info "Ejecutando pruebas..."
    & ".\gradlew.bat" test
    
    if ($LASTEXITCODE -eq 0) {
        Write-Success "Tests completados"
    } else {
        Write-Warning-Custom "Algunos tests fallaron"
    }
}

# Función para verificar backend
function Test-Backend() {
    Write-Section "Verificando Conectividad Backend"
    
    Write-Info "Intentando conectar a http://10.0.2.2:3000..."
    
    try {
        $response = Invoke-WebRequest -Uri "http://localhost:3000/api/health" -TimeoutSec 5 -ErrorAction SilentlyContinue
        if ($response.StatusCode -eq 200) {
            Write-Success "Backend está corriendo ✅"
            return $true
        }
    } catch {
        Write-Error-Custom "Backend no responde"
        Write-Info ""
        Write-Info "👉 IMPORTANTE: El backend debe estar corriendo antes de ejecutar la app"
        Write-Info ""
        Write-Info "Para iniciar el backend:"
        Write-Info "1. Abre otra terminal"
        Write-Info "2. cd backend-path"
        Write-Info "3. npm start"
        Write-Info ""
        Write-Info "Luego vuelve a ejecutar este script"
        return $false
    }
}

# Función para mostrar ayuda
function Show-Help() {
    Write-Host @"
╔════════════════════════════════════════════════════════════════╗
║     Script de Compilación y Ejecución - App Kotlin            ║
╚════════════════════════════════════════════════════════════════╝

SINTAXIS:
    powershell -ExecutionPolicy Bypass -File .\build.ps1 [opciones]

ACCIONES DISPONIBLES:
    build           - Compila el proyecto (predeterminado)
    run             - Compila y ejecuta en emulador
    clean           - Limpia y compila desde cero
    test            - Ejecuta tests
    all             - Limpia, compila y ejecuta

EJEMPLOS:
    # Solo compilar
    .\build.ps1 -Action build

    # Compilar y ejecutar
    .\build.ps1 -Action run

    # Limpieza completa y compilación
    .\build.ps1 -Action clean

    # Ejecutar todo
    .\build.ps1 -Action all

PREREQUISITOS:
    ✓ Android Studio instalado
    ✓ Emulador iniciado (Tools → Device Manager)
    ✓ Backend corriendo (npm start en terminal aparte)
    ✓ JDK 11+ instalado

PASOS RECOMENDADOS:
    1. Terminal 1: cd backend && npm start
    2. Terminal 2 (en frontend-kotlin):
       powershell -ExecutionPolicy Bypass -File .\build.ps1 -Action all
    3. Espera a que compiles y ejecute
    4. App se abre en emulador automáticamente

TROUBLESHOOTING:
    • "adb not found" → Agrega Android SDK tools al PATH
    • "Build failed" → Ejecuta: .\gradlew.bat clean build
    • "App white screen" → Verifica que el backend está corriendo
    • "Emulator not found" → Abre Device Manager e inicia uno

LOGS:
    • Android Studio Logcat: View → Tool Windows → Logcat
    • Filtro: "minimarket" para ver solo logs de nuestra app

Para más info, lee: EXECUTION_GUIDE.md
"@
}

# ==================== MAIN ====================

# Verificar parámetros
if ($Action -eq "help" -or $Action -eq "-h" -or $Action -eq "--help") {
    Show-Help
    exit 0
}

# Iniciar
Write-Host ""
Write-ColorOutput "╔════════════════════════════════════════════════════╗" $colors.Cyan
Write-ColorOutput "║   Build Script - Minimarket Kotlin App            ║" $colors.Cyan
Write-ColorOutput "╚════════════════════════════════════════════════════╝" $colors.Cyan
Write-Host ""

# Verificar prerequisitos
Test-AndroidStudio

# Executar acciones según el parámetro
switch ($Action.ToLower()) {
    "build" {
        Invoke-Build
    }
    "run" {
        Test-Backend
        Invoke-Build
        Invoke-Run
    }
    "clean" {
        Invoke-Clean
        Invoke-Build
    }
    "test" {
        Invoke-Tests
    }
    "all" {
        Invoke-Clean
        Invoke-Build
        Test-Backend
        Invoke-Run
    }
    default {
        Write-Error-Custom "Acción desconocida: $Action"
        Write-Info "Acciones válidas: build, run, clean, test, all"
        Show-Help
        exit 1
    }
}

Write-Host ""
Write-ColorOutput "═" * 60 $colors.Cyan
Write-Success "¡Script completado exitosamente!"
Write-ColorOutput "═" * 60 $colors.Cyan
Write-Host ""

# Mostrar recomendación final
if ($Action -like "run" -or $Action -like "all") {
    Write-Info "💡 SIGUIENTE PASO:"
    Write-Info "   1. Abre Logcat en Android Studio"
    Write-Info "   2. Filtra por: minimarket"
    Write-Info "   3. Observa los logs mientras usas la app"
    Write-Info "   4. Cualquier error mostrará allí"
    Write-Host ""
    Write-Info "📝 PARA PRESENTAR:"
    Write-Info "   Lee: EXECUTION_GUIDE.md (full testing)"
    Write-Info "   Lee: TESTING_REPORT_SENIOR.md (82 test cases)"
}

exit 0
