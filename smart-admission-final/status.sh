#!/bin/bash

# Скрипт для проверки статуса приложения

echo "📊 Статус приложения Smart Admission"
echo ""

# Проверяем процесс
PID=$(pgrep -f "smart-admission" | head -1)
if [ -n "$PID" ]; then
    echo "✅ Процесс запущен (PID: $PID)"
    echo "   Команда: $(ps -p $PID -o command= | head -1)"
    echo "   Время запуска: $(ps -p $PID -o lstart=)"
else
    echo "❌ Процесс не найден"
fi

echo ""

# Проверяем порт
if lsof -i :8080 > /dev/null 2>&1; then
    echo "✅ Порт 8080 открыт"
    echo "   URL: http://localhost:8080"
else
    echo "❌ Порт 8080 закрыт"
fi

echo ""

# Проверяем доступность API
HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8080/api/enrollees/ranking 2>/dev/null)
if [ "$HTTP_CODE" = "200" ] || [ "$HTTP_CODE" = "403" ]; then
    echo "✅ API доступен (HTTP $HTTP_CODE)"
else
    echo "❌ API недоступен (HTTP $HTTP_CODE)"
fi

