# 🚀 Guía de Ejecución Local - API Comparador de Productos

## Prerrequisitos

- **Java 17+**: `java -version` (debe mostrar versión 17 o superior)
- **Maven 3.6+**: `mvn -version`

## 🏃‍♂️ Ejecución Rápida

```bash
# 1. Navegar al directorio del proyecto
cd prueba-tecnica

# 2. Ejecutar la aplicación
mvn spring-boot:run

# 3. Verificar que funciona
curl http://localhost:8080/actuator/health
```

## 📝 Opciones de Ejecución

### Opción 1: Maven (Recomendado para desarrollo)
```bash
mvn spring-boot:run
```

### Opción 2: JAR ejecutable
```bash
# Compilar JAR
mvn clean package -DskipTests

# Ejecutar JAR
java -jar target/prueba-tecnica-0.0.1-SNAPSHOT.jar
```

### Opción 3: Con perfil específico
```bash
# Desarrollo
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Producción  
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

## ✅ Verificación

### Health Check
```bash
curl http://localhost:8080/actuator/health
# Respuesta: {"status":"UP"}

curl http://localhost:8080/actuator/info
# Info de la aplicación
```

### Test de Endpoints
```bash
# Listar productos
curl http://localhost:8080/api/products

# Obtener producto específico
curl http://localhost:8080/api/products/p1

# Comparar productos
curl "http://localhost:8080/api/products/compare?ids=p1,p2"

# Obtener marcas disponibles
curl "http://localhost:8080/api/products/attributes?attribute=marca"
```

## 🐛 Solución de Problemas

### Puerto ocupado
```bash
# Windows
netstat -ano | findstr :8080
taskkill /PID <PID> /F

# Linux/Mac
lsof -ti:8080 | xargs kill -9

# O cambiar puerto
mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8082
```

### Java no encontrado
```bash
# Verificar JAVA_HOME
echo $JAVA_HOME

# Instalar Java 17
# Windows: https://adoptium.net/
# Ubuntu: sudo apt install openjdk-17-jdk
# Mac: brew install openjdk@17
```

### Maven no encontrado
```bash
# Instalar Maven
# Windows: https://maven.apache.org/download.cgi
# Ubuntu: sudo apt install maven
# Mac: brew install maven
```

### Archivo products.json no encontrado
```bash
# Verificar que existe
ls src/main/resources/data/products.json

# Si no existe, crear directorio
mkdir -p src/main/resources/data
```

## 🔧 Configuración Personalizada

### Variables de entorno
```bash
export SERVER_PORT=8082
export SPRING_PROFILES_ACTIVE=dev
mvn spring-boot:run
```

### Logging nivel debug
```bash
mvn spring-boot:run -Dspring-boot.run.arguments=--logging.level.com.meli.prueba_tecnica=DEBUG
```

## 📊 URLs de la Aplicación

Una vez ejecutando, la aplicación estará disponible en:

- **Health Check**: http://localhost:8080/actuator/health
- **App Info**: http://localhost:8080/actuator/info
- **API Products**: http://localhost:8080/api/products
- **API Compare**: http://localhost:8080/api/products/compare?ids=p1,p2

---

Para más detalles sobre la arquitectura y endpoints, consulta el **README.md** principal.
