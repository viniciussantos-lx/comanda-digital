#!/bin/bash
echo ""
echo "╔══════════════════════════════════════════╗"
echo "║       COMANDA DIGITAL — Iniciando        ║"
echo "╚══════════════════════════════════════════╝"
echo ""

if ! docker info > /dev/null 2>&1; then
    echo "❌ Docker não está rodando. Inicie o Docker Desktop e tente novamente."
    exit 1
fi

echo "✅ Docker detectado"
echo ""
echo "🔄 Parando containers anteriores..."
docker-compose down 2>/dev/null

echo ""
echo "🔨 Compilando e subindo containers..."
echo "   (primeira vez: 5-10 minutos)"
echo ""
docker-compose up -d --build

if [ $? -ne 0 ]; then
    echo "❌ Erro ao subir containers."
    echo "Execute: docker-compose logs"
    exit 1
fi

echo ""
echo "⏳ Aguardando API ficar pronta..."
for i in $(seq 1 24); do
    sleep 5
    if curl -s http://localhost/actuator/health 2>/dev/null | grep -q '"status":"UP"'; then
        break
    fi
    echo "   Aguardando... $((i*5))s"
done

echo ""
echo "╔══════════════════════════════════════════════════════╗"
echo "║                  SISTEMA NO AR! 🚀                   ║"
echo "╠══════════════════════════════════════════════════════╣"
echo "║                                                      ║"
echo "║  SISTEMA:  http://localhost                          ║"
echo "║  SWAGGER:  http://localhost/swagger-ui/swagger-ui.html║"
echo "║  BANCO:    http://localhost:8081                     ║"
echo "║                                                      ║"
echo "║  LOGIN: admin@email.com / senha123                   ║"
echo "║                                                      ║"
echo "║  OUTRA MÁQUINA NA MESMA REDE:                        ║"
echo "║  Descubra seu IP: hostname -I                        ║"
echo "║  Acesse: http://SEU_IP                               ║"
echo "║                                                      ║"
echo "╚══════════════════════════════════════════════════════╝"
echo ""
echo "📋 Comandos:"
echo "   Logs da API:   docker-compose logs -f api"
echo "   Parar tudo:    docker-compose down"
echo "   Apagar banco:  docker-compose down -v"
echo ""
