#!/bin/bash

# Скрипт для запуска Spring Boot приложения

cd "$(dirname "$0")"

# Функция для освобождения порта 8080
free_port() {
    echo "🔍 Проверка порта 8080..."
    
    # Находим процесс, занимающий порт 8080
    PORT_PID=$(lsof -ti :8080 2>/dev/null)
    
    if [ -n "$PORT_PID" ]; then
        echo "⚠️  Порт 8080 занят процессом $PORT_PID"
        echo "   Останавливаю процесс..."
        
        # Останавливаем все процессы smart-admission
        pkill -f "smart-admission" 2>/dev/null
        pkill -f "spring-boot:run" 2>/dev/null
        
        # Если порт все еще занят, убиваем процесс напрямую
        if lsof -ti :8080 > /dev/null 2>&1; then
            kill -9 $PORT_PID 2>/dev/null
            sleep 1
        fi
        
        # Проверяем еще раз
        if lsof -i :8080 > /dev/null 2>&1; then
            echo "❌ Не удалось освободить порт 8080"
            echo "   Попробуйте вручную: kill -9 $(lsof -ti :8080)"
            exit 1
        else
            echo "✅ Порт 8080 освобожден"
        fi
    else
        echo "✅ Порт 8080 свободен"
    fi
}

# Освобождаем порт перед запуском
free_port

# Небольшая задержка для полного освобождения порта
sleep 1

echo "🚀 Запуск приложения..."
./mvnw spring-boot:run

