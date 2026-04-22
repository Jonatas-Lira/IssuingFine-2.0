@echo off
echo ===================================================
echo   INICIANDO BUILD E DEPLOY DO SMT PLATFORM
echo ===================================================

echo.
echo [1/4] Compilando o projeto com Maven...
call mvn clean package -DskipTests
if %errorlevel% neq 0 (
    echo Erro no build do Maven! Abortando...
    exit /b %errorlevel%
)

echo.
echo [2/4] Construindo as imagens Docker...
call docker build -t smt-api-gateway:latest services/api-gateway
call docker build -t smt-ingestion:latest services/ingestion-service
call docker build -t smt-trajectory:latest services/trajectory-service
call docker build -t smt-stream-processor:latest services/stream-processor
call docker build -t smt-alert:latest services/alert-service
call docker build -t smt-reporting:latest services/reporting-service

echo.
echo [3/4] Aplicando os arquivos YAML no Kubernetes...
kubectl apply -f infra/k8s/services/ --recursive

echo.
echo [4/4] Forcando os pods a usarem as imagens mais recentes...
kubectl rollout restart deployment -n smt

echo.
echo ===================================================
echo   DEPLOY CONCLUIDO COM SUCESSO!
echo ===================================================
pause