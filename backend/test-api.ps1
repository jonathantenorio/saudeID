# Script de Teste da API - SaúdeID
# Execute: .\test-api.ps1

$baseUrl = "http://localhost:8080"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   SaúdeID - Testando API" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Testar se o servidor está rodando
Write-Host "🔍 Verificando se o servidor está rodando..." -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "$baseUrl/verify/test" -Method GET -TimeoutSec 5 -ErrorAction Stop
    Write-Host "✓ Servidor está rodando!" -ForegroundColor Green
} catch {
    Write-Host "❌ Servidor não está respondendo. Inicie o backend primeiro." -ForegroundColor Red
    Write-Host "   Execute: cd backend ; .\start-backend.ps1" -ForegroundColor Yellow
    exit 1
}

Write-Host ""
Write-Host "📝 Registrando novo paciente..." -ForegroundColor Yellow

$registerBody = @{
    nomeCompleto = "João da Silva Teste"
    cpf = "12345678901"
    dataNascimento = "1990-05-15"
    email = "joao.teste@example.com"
    password = "senha123"
    operadora = "Unimed"
    numeroPlano = "123456789"
} | ConvertTo-Json

try {
    $registerResponse = Invoke-RestMethod -Uri "$baseUrl/auth/register" -Method POST -Body $registerBody -ContentType "application/json"
    Write-Host "✓ Paciente registrado com sucesso!" -ForegroundColor Green
    Write-Host "   ID: $($registerResponse.patientId)" -ForegroundColor Gray
    Write-Host "   Token: $($registerResponse.token.Substring(0, 20))..." -ForegroundColor Gray
    
    $token = $registerResponse.token
    
    Write-Host ""
    Write-Host "📋 Buscando carteirinha..." -ForegroundColor Yellow
    
    $headers = @{
        "Authorization" = "Bearer $token"
    }
    
    $cardResponse = Invoke-RestMethod -Uri "$baseUrl/card" -Method GET -Headers $headers
    Write-Host "✓ Carteirinha obtida com sucesso!" -ForegroundColor Green
    Write-Host "   Nome: $($cardResponse.nomeCompleto)" -ForegroundColor Gray
    Write-Host "   Operadora: $($cardResponse.operadora)" -ForegroundColor Gray
    Write-Host "   Status: $($cardResponse.status)" -ForegroundColor Gray
    Write-Host "   Código SaúdeID: $($cardResponse.saudeIdCode)" -ForegroundColor Gray
    
    $saudeIdCode = $cardResponse.saudeIdCode
    
    Write-Host ""
    Write-Host "🔍 Verificando código (endpoint público)..." -ForegroundColor Yellow
    
    $verifyResponse = Invoke-RestMethod -Uri "$baseUrl/verify/$saudeIdCode" -Method GET
    Write-Host "✓ Verificação concluída!" -ForegroundColor Green
    Write-Host "   Válido: $($verifyResponse.valid)" -ForegroundColor Gray
    Write-Host "   Mensagem: $($verifyResponse.message)" -ForegroundColor Gray
    
    Write-Host ""
    Write-Host "========================================" -ForegroundColor Cyan
    Write-Host "✓ Todos os testes passaram!" -ForegroundColor Green
    Write-Host "========================================" -ForegroundColor Cyan
    
} catch {
    Write-Host "❌ Erro ao testar API: $($_.Exception.Message)" -ForegroundColor Red
    if ($_.ErrorDetails) {
        Write-Host "   Detalhes: $($_.ErrorDetails.Message)" -ForegroundColor Yellow
    }
}

Write-Host ""
Write-Host "💡 Use este email para testar no app:" -ForegroundColor Cyan
Write-Host "   Email: joao.teste@example.com" -ForegroundColor White
Write-Host "   Senha: senha123" -ForegroundColor White
Write-Host ""
