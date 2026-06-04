@echo off
echo.
echo ==========================================
echo    COMANDA DIGITAL — Iniciando...
echo ==========================================
echo.

docker info > nul 2>&1
if %errorlevel% neq 0 (
    echo [ERRO] Docker Desktop nao esta rodando.
    echo Abra o Docker Desktop, aguarde o icone ficar estavel e tente novamente.
    pause
    exit /b 1
)

echo [OK] Docker detectado
echo.
echo Parando containers anteriores...
docker-compose down 2>nul
echo.
echo Compilando e subindo todos os containers...
echo (primeira vez: 5-10 minutos para baixar e compilar)
echo.
docker-compose up -d --build

if %errorlevel% neq 0 (
    echo.
    echo [ERRO] Falha ao subir containers.
    echo Veja os logs: docker-compose logs
    pause
    exit /b 1
)

echo.
echo Aguardando sistema iniciar (aproximadamente 2 minutos)...
echo Nao feche esta janela...
timeout /t 120 /nobreak > nul

echo.
echo ==========================================
echo          SISTEMA NO AR!
echo ==========================================
echo.
echo  SISTEMA:  http://localhost
echo  API:      http://localhost/swagger-ui/swagger-ui.html
echo  BANCO:    http://localhost:8081
echo.
echo  LOGIN: admin@email.com / senha123
echo.
echo  OUTRA MAQUINA NA MESMA REDE:
echo  Descubra seu IP: ipconfig
echo  Acesse: http://SEU_IP
echo.
echo ==========================================
echo.
echo Para parar: docker-compose down
echo Para ver logs: docker-compose logs -f api
echo.
pause
