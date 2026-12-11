#!/bin/bash
# Escenario 13: dos solicitudes simultaneas para la misma sala y horario.
# Resultado esperado: una responde 201 y la otra 409.
URL=http://localhost:8080
TOKEN=$(curl -s -X POST $URL/auth/login -H 'Content-Type: application/json' \
  -d '{"username":"recepcion","password":"recep123"}' | python3 -c "import sys,json;print(json.load(sys.stdin)['token'])")
DAY=$(date -d '+30 days' +%F)
BODY="{\"roomId\":5,\"memberId\":3,\"attendees\":2,\"startTime\":\"${DAY}T10:00:00\",\"endTime\":\"${DAY}T12:00:00\"}"
for i in 1 2; do
  curl -s -o /dev/null -w "solicitud $i: %{http_code}\n" -X POST $URL/api/reservas \
    -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' -d "$BODY" &
done
wait
