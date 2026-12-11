#!/bin/bash
# Con el proyecto encendido, guarda la documentacion de la API en docs/openapi.json
curl -s http://localhost:8080/v3/api-docs | python3 -m json.tool > "$(dirname "$0")/openapi.json" && echo "docs/openapi.json listo"
