# Script de Inicialização Rápida do SaúdeID Backend
# Execute: .\start-backend.ps1

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   SaúdeID - Iniciando Backend" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Verificar se está na pasta correta
if (-Not (Test-Path "pom.xml")) {
    Write-Host "❌ Erro: Execute este script da pasta 'backend'" -ForegroundColor Red
    exit 1
}

# Verificar Java
Write-Host "🔍 Verificando Java..." -ForegroundColor Yellow
try {
    $javaVersion = java -version 2>&1 | Select-String "version"
    Write-Host "✓ Java encontrado: $javaVersion" -ForegroundColor Green
} catch {
    Write-Host "❌ Java não encontrado. Instale Java 17 ou superior." -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "📦 Compilando projeto..." -ForegroundColor Yellow
Write-Host ""

# Compilar
& .\mvnw clean install -DskipTests

if ($LASTEXITCODE -ne 0) {
    Write-Host ""
    Write-Host "❌ Erro ao compilar o projeto" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "✓ Compilação concluída com sucesso!" -ForegroundColor Green
Write-Host ""
Write-Host "🚀 Iniciando servidor..." -ForegroundColor Yellow
Write-Host ""
Write-Host "Backend estará disponível em: http://localhost:8080" -ForegroundColor Cyan
Write-Host "H2 Console: http://localhost:8080/h2-console" -ForegroundColor Cyan
Write-Host ""
Write-Host "Pressione Ctrl+C para parar o servidor" -ForegroundColor Gray
Write-Host ""

# Iniciar
& .\mvnw spring-boot:run
