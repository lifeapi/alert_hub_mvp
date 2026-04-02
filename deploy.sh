#!/bin/bash

# Конфигурация
APP_NAME="alert-hub"
JAR_NAME="${APP_NAME}-0.0.1-SNAPSHOT.jar"
PID_FILE="${APP_NAME}.pid"
LOG_FILE="logs/application.log"
REMOTE_USER="ubuntu"
REMOTE_SERVER="192.168.67.4"
REMOTE_PATH="/home/${REMOTE_USER}/alert-hub"
LOCAL_JAR="/Users/lebedevs/src/alert-hub_old/build/libs/${JAR_NAME}"
DEBUG_MODE="${1:-false}"  # Параметр для включения debug режима
DEBUG_PORT="5005"

echo "=== 1. Сборка приложения ==="
./gradlew clean bootJar

echo "=== 2. Остановка предыдущей версии (через PID файл) ==="
ssh ${REMOTE_USER}@${REMOTE_SERVER} "
  cd ${REMOTE_PATH}

  if [ -f \"${PID_FILE}\" ]; then
    PID=\$(cat ${PID_FILE})
    echo 'Найден PID файл, останавливаем процесс: '\$PID

    if kill \$PID > /dev/null 2>&1; then
      echo 'Сигнал остановки отправлен'
      # Ждем graceful shutdown
      for i in {1..10}; do
        if ! ps -p \$PID > /dev/null 2>&1; then
          echo 'Процесс успешно остановлен'
          break
        fi
        echo 'Ждем завершения... ('\$i' сек)'
        sleep 1
      done

      # Если процесс еще жив - kill -9
      if ps -p \$PID > /dev/null 2>&1; then
        echo 'Принудительное завершение...'
        kill -9 \$PID
        sleep 2
      fi
    else
      echo 'Процесс уже завершен'
    fi

    # Удаляем PID файл
    rm -f ${PID_FILE}
    echo 'PID файл удален'
  else
    echo 'PID файл не найден, ищем процесс вручную...'
    PID=\$(ps aux | grep ${JAR_NAME} | grep -v grep | awk '{print \$2}')
    if [ ! -z \"\$PID\" ]; then
      echo 'Найден процесс: '\$PID' - завершаем'
      kill -9 \$PID
    fi
  fi

  # Архивация старого лога
  if [ -f \"${LOG_FILE}\" ]; then
    mv \"${LOG_FILE}\" \"${LOG_FILE}.\$(date +%Y%m%d_%H%M%S).bak\"
  fi
"

echo "=== 3. Копирование новой версии ==="
scp ${LOCAL_JAR} ${REMOTE_USER}@${REMOTE_SERVER}:${REMOTE_PATH}

echo "=== 4. Запуск новой версии ==="
ssh ${REMOTE_USER}@${REMOTE_SERVER} "
  cd ${REMOTE_PATH}

  if [ \"${DEBUG_MODE}\" = \"true\" ]; then
    echo '🔧 Запуск в DEBUG режиме на порту ${DEBUG_PORT}'
    JAVA_OPTS=\"-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=${DEBUG_PORT}\"
    echo 'Запускаем: java \${JAVA_OPTS} -jar ${JAR_NAME}'
    nohup java \${JAVA_OPTS} -jar ${JAR_NAME} > ${LOG_FILE} 2>&1 &
  else
    echo '▶️  Запуск в обычном режиме'
    echo 'Запускаем: java -jar ${JAR_NAME}'
    nohup java -jar ${JAR_NAME} > ${LOG_FILE} 2>&1 &
  fi

  # Сохраняем PID в файл
  echo \$! > ${PID_FILE}
  echo 'Приложение запущено с PID:' \$!
  echo 'PID сохранен в файл: ${PID_FILE}'
  echo 'Логи пишутся в: ${LOG_FILE}'

  if [ \"${DEBUG_MODE}\" = \"true\" ]; then
    echo 'Debug доступен по адресу: localhost:${DEBUG_PORT}'
  fi

  # Быстрая проверка, что процесс жив
  sleep 2
  if ps -p \$! > /dev/null 2>&1; then
    echo '✓ Процесс успешно запущен'
  else
    echo '✗ Ошибка: процесс не запустился'
    echo 'Последние строки лога:'
    tail -20 ${LOG_FILE}
  fi
"

echo "=== Готово! ==="