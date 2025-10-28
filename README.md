# 🚀 Prueba Sonda - Guía Rápida

## 🧩 Requisitos
- Java 8 o superior
- Maven 3.6+
- Archivo `OperacionesBinarias.bin` en `src/main/resources/`

## ⚙️ Compilación y Ejecución
```bash
mvn clean spring-boot:run
```
La aplicación inicia en:
```
http://localhost:8081
```

## 📡 Endpoint
**POST** `/api/busqueda/operacion`

### Request
```json
{ "numeroRegistro": 200 }
```

### Response
```json
{ "numeroRegistro": 200, "numeroOperacion": 1571 }
```

## 🧪 Pruebas Unitarias
Ejecutar:
```bash
mvn test
```

Salida esperada:
```
BUILD SUCCESS
```

## 🧰 Swagger
Acceso:
```
http://localhost:8081/swagger-ui/
```

---
✍️ Desarrollado por **Roberto Villalobos** — 2025
