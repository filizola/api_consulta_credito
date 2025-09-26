Write-Host "=== Teste de Integração Kafka ===" -ForegroundColor Green

function Test-ApiEndpoint {
    param(
        [string]$Url,
        [string]$Description
    )
    
    Write-Host "`nTestando: $Description" -ForegroundColor Yellow
    Write-Host "URL: $Url" -ForegroundColor Cyan
    
    try {
        $response = Invoke-WebRequest -Uri $Url -Method GET -UseBasicParsing
        Write-Host "Status: $($response.StatusCode)" -ForegroundColor Green
        Write-Host "Resposta: $($response.Content)" -ForegroundColor White
        return $true
    }
    catch {
        Write-Host "Erro: $($_.Exception.Message)" -ForegroundColor Red
        return $false
    }
}

Write-Host "Aguardando aplicação estar pronta..." -ForegroundColor Yellow
Start-Sleep -Seconds 5

$baseUrl = "http://localhost:8080/api/creditos"

Test-ApiEndpoint -Url "$baseUrl/7891011" -Description "Buscar por NFSE 7891011"
Test-ApiEndpoint -Url "$baseUrl/credito/123456" -Description "Buscar por número de crédito 123456"
Test-ApiEndpoint -Url "$baseUrl/tipo/ISSQN" -Description "Buscar por tipo ISSQN"
Test-ApiEndpoint -Url "$baseUrl/999999" -Description "Buscar NFSE inexistente (teste de erro)"
Test-ApiEndpoint -Url "$baseUrl/credito/999999" -Description "Buscar crédito inexistente (teste de erro)"

Write-Host "`n=== Teste Concluído ===" -ForegroundColor Green
Write-Host "Verifique os logs da aplicação para ver os eventos Kafka sendo enviados." -ForegroundColor Cyan
Write-Host "Nota: Como o Kafka não está rodando, os eventos serão logados mas não enviados." -ForegroundColor Yellow