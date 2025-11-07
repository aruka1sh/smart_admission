#!/bin/bash

# Скрипт для остановки Spring Boot приложения

echo "🛑 Остановка приложения..."

# Ищем все процессы связанные с приложением
PIDS=$(pgrep -f "smart-admission" 2>/dev/null)
SPRING_PIDS=$(pgrep -f "spring-boot:run" 2>/dev/null)
PORT_PID=$(lsof -ti :8080 2>/dev/null)

ALL_PIDS="$PIDS $SPRING_PIDS $PORT_PID"

if [ -z "$ALL_PIDS" ]; then
    echo "ℹ️  Приложение не найдено"
    exit 0
fi

# Останавливаем все найденные процессы
for PID in $ALL_PIDS; do
    if [ -n "$PID" ] && ps -p $PID > /dev/null 2>&1; then
        echo "   Останавливаю процесс: $PID"
        kill $PID 2>/dev/null
    fi
done

# Ждем завершения
sleep 2

# Принудительно завершаем, если не остановилось
for PID in $ALL_PIDS; do
    if [ -n "$PID" ] && ps -p $PID > /dev/null 2>&1; then
        echo "⚠️  Процесс $PID не остановился, принудительное завершение..."
        kill -9 $PID 2>/dev/null
    fi
done

# Финальная проверка порта
sleep 1
if lsof -i :8080 > /dev/null 2>&1; then
    echo "⚠️  Порт 8080 все еще занят, принудительное освобождение..."
    FINAL_PID=$(lsof -ti :8080 2>/dev/null)
    if [ -n "$FINAL_PID" ]; then
        kill -9 $FINAL_PID 2>/dev/null
        sleep 1
    fi
fi

echo "✅ Приложение остановлено"

