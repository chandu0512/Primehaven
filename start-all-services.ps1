# PrimeHaven Real Estate Platform - Startup Script
# Run this script from the project root: c:\Users\Admin\OneDrive\Desktop\chandu\

Write-Host "=========================================" -ForegroundColor Cyan
Write-Host "  PrimeHaven Real Estate Network" -ForegroundColor Cyan
Write-Host "  Microservices Platform Launcher" -ForegroundColor Cyan
Write-Host "=========================================" -ForegroundColor Cyan

$baseDir = $PSScriptRoot

Write-Host ""
Write-Host "STEP 1: Starting Eureka Server (port 8761)..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$baseDir\eureka-server'; mvn spring-boot:run"
Start-Sleep -Seconds 20

Write-Host "STEP 2: Starting Auth Service (port 8081)..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$baseDir\auth-service'; mvn spring-boot:run"
Start-Sleep -Seconds 15

Write-Host "STEP 3: Starting Property Service (port 8082)..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$baseDir\property-service'; mvn spring-boot:run"
Start-Sleep -Seconds 15

Write-Host "STEP 4: Starting Visit Service (port 8083)..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$baseDir\visit-service'; mvn spring-boot:run"
Start-Sleep -Seconds 15

Write-Host "STEP 5: Starting Inquiry Service (port 8084)..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$baseDir\inquiry-service'; mvn spring-boot:run"
Start-Sleep -Seconds 15

Write-Host "STEP 6: Starting API Gateway (port 8080)..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$baseDir\api-gateway'; mvn spring-boot:run"
Start-Sleep -Seconds 10

Write-Host ""
Write-Host "=========================================" -ForegroundColor Green
Write-Host "  All services started!" -ForegroundColor Green
Write-Host ""
Write-Host "  Service URLs:" -ForegroundColor Green
Write-Host "  Eureka Dashboard : http://localhost:8761" -ForegroundColor White
Write-Host "  API Gateway      : http://localhost:8080" -ForegroundColor White
Write-Host "  Auth Service     : http://localhost:8081" -ForegroundColor White
Write-Host "  Property Service : http://localhost:8082" -ForegroundColor White
Write-Host "  Visit Service    : http://localhost:8083" -ForegroundColor White
Write-Host "  Inquiry Service  : http://localhost:8084" -ForegroundColor White
Write-Host ""
Write-Host "  Quick Test via API Gateway:" -ForegroundColor Green
Write-Host '  POST http://localhost:8080/api/auth/login' -ForegroundColor White
Write-Host '  Body: { "usernameOrEmail": "admin", "password": "Admin@123" }' -ForegroundColor White
Write-Host "=========================================" -ForegroundColor Green
