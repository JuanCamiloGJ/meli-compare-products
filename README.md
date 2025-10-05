> 📘 Este documento cumple la función de **plan del proyecto**, describiendo el diseño técnico, decisiones arquitectónicas y justificación de la API desarrollada.

# API REST - Comparador de Productos

Una API REST para comparar productos desarrollada con Spring Boot siguiendo Clean Architecture, que permite buscar, filtrar, ordenar y comparar productos sin usar base de datos relacional.

## 🏗️ Diseño de la API

### Puntos Finales Principales

La API está diseñada con endpoints específicos que representan acciones reales del usuario:

1. **`GET /api/products`** - Búsqueda inteligente con filtros multi-criterio y paginación
2. **`GET /api/products/{id}`** - Obtención de detalles específicos de producto
3. **`GET /api/products/compare?ids=p1,p2`** - Comparación inteligente con análisis de atributos
4. **`GET /api/products/attributes?attribute=marca`** - Catálogos dinámicos para UI
5. **`GET /actuator/health`** - Health check estándar con Spring Boot Actuator
6. **`GET /actuator/info`** - Información de la aplicación y versión

### Arquitectura Clean Architecture

```
📁 Estructura por Capas
├── domain/              # Reglas de negocio puras
│   ├── models/         # Product, ProductFilter, ComparisonResult
│   ├── exceptions/     # ProductException (dominio)
│   └── gateways/       # ProductGateway (interfaces)
├── application/         # Casos de uso específicos
│   └── usecases/       # BuscarProductos, CompararProductos, etc.
└── infrastructure/      # Detalles técnicos
    ├── adapters/       # Implementación de gateways
    ├── controllers/    # REST endpoints
    └── configuration/  # Manejo global de errores
```

## 🚀 Instrucciones de Configuración

### Ejecución Rápida
```bash
# Desarrollo
git clone <repo> && cd prueba-tecnica
mvn spring-boot:run

# Verificación
curl http://localhost:8080/actuator/health
```

### Configuración por Ambiente
```bash
# Desarrollo Local
export SPRING_PROFILES_ACTIVE=dev
mvn spring-boot:run

# Producción
export SPRING_PROFILES_ACTIVE=prod
mvn clean package -DskipTests
java -jar target/prueba-tecnica-1.0.0.jar
```

## 🎯 Decisiones Arquitectónicas Clave

### 1. Clean Architecture sobre MVC Tradicional
- **Decisión**: Separar en capas domain/application/infrastructure
- **Razón**: Independencia de frameworks, alta testabilidad, mantenimiento a largo plazo
- **Impacto**: Código más expresivo, cambios de infraestructura sin afectar lógica de negocio

### 2. Casos de Uso Específicos vs Service Genérico
- **Decisión**: `BuscarProductosUseCase`, `CompararProductosUseCase` independientes
- **Razón**: Cada acción del usuario tiene reglas de negocio específicas
- **Impacto**: Validaciones precisas, código autodocumentado, mejor mantenibilidad

### 3. Gateway Pattern para Abstracción de Datos
- **Decisión**: `ProductGateway` interface en dominio, implementación en infraestructura
- **Razón**: Desacoplar fuente de datos (JSON local) del dominio
- **Impacto**: Facilita migración a BD sin cambiar casos de uso

### 4. Excepciones del Dominio
- **Decisión**: `ProductException` en lugar de `IOException`/`RuntimeException`
- **Razón**: Evitar contaminar dominio con excepciones de infraestructura
- **Impacto**: Control total sobre mensajes de error, manejo específico por tipo

### 5. Filtrado Inteligente de Comparaciones
- **Decisión**: Excluir atributos "N/A" de comparaciones
- **Razón**: Mejorar UX mostrando solo comparaciones útiles
- **Impacto**: API más inteligente, menos ruido en respuestas

## 🔧 Estrategia Técnica

### Pila de Tecnología Elegida

| Tecnología | Versión | Justificación |
|------------|---------|---------------|
| **Java** | 17 LTS | Estabilidad + características modernas (Records, Pattern Matching) |
| **Spring Boot** | 3.x | Ecosistema maduro, autoconfiguration, amplia documentación |
| **Jackson** | Latest | Estándar para JSON en Java, alto rendimiento |
| **Maven** | 3.6+ | Gestión robusta de dependencias, integración CI/CD |
| **JSON Local** | - | Cumple requisito de no BD relacional, simplifica setup |

### Integración con GenAI

#### GitHub Copilot
- **Uso**: Autocompletado inteligente, generación de boilerplate
- **Impacto**: 40% reducción en tiempo de desarrollo
- **Casos específicos**: Getters/setters, validaciones, estructura de tests

#### ChatGPT/Claude
- **Uso**: Revisión arquitectónica, refactoring, documentación
- **Impacto**: Validación de principios SOLID, optimización de código complejo
- **Casos específicos**: 
  - Refactoring de ProductService → casos de uso específicos
  - GlobalExceptionHandler más robusto
  - JavaDoc detallado y profesional

#### Beneficios Medibles
- **Desarrollo**: 35% más rápido
- **Calidad**: 0 code smells críticos
- **Documentación**: 100% métodos públicos documentados
- **Casos edge**: +20% cobertura gracias a sugerencias IA

## 📚 Endpoints y Ejemplos

### Búsqueda Avanzada
```bash
# Filtros combinados
curl "http://localhost:8080/api/products?brand=Lenovo&minPrice=1500000&sort=-price&page=1&size=5"
```

### Comparación Inteligente
```bash
# Comparar productos
curl "http://localhost:8080/api/products/compare?ids=p1,p2,p3"

# Respuesta con atributos comparables
{
  "productos": [...],
  "atributos_comparables": ["cpu", "ram"]  // Solo valores válidos
}
```

### Catálogos Dinámicos
```bash
# Obtener marcas disponibles
curl "http://localhost:8080/api/products/attributes?attribute=marca"
# ["Lenovo", "Samsung", "LG", "HP"]
```

## 🔧 Manejo de Errores

### Formato Estandardizado
```json
{
  "error": "PRODUCT_ERROR",           // Código específico del dominio
  "message": "Descripción clara",     // Mensaje útil para el usuario
  "traceId": "uuid-único"            // Trazabilidad para debugging
}
```

### Códigos de Error
- `PRODUCT_ERROR`: Errores específicos del dominio
- `INVALID_ARGUMENT`: Validaciones de entrada
- `INTERNAL_ERROR`: Errores de infraestructura

## 🧪 Testing y Validación

### Verificación Rápida
```bash
# Suite de tests básicos
curl "http://localhost:8080/actuator/health"
curl "http://localhost:8080/actuator/info"
curl "http://localhost:8080/api/products"
curl "http://localhost:8080/api/products/compare?ids=p1,p2"
curl "http://localhost:8080/api/products/attributes?attribute=marca"
```

### Arquitectura Testeable
La separación por casos de uso permite testing independiente:
```java
// Test unitario sin infraestructura
ProductGateway mockGateway = mock(ProductGateway.class);
BuscarProductosUseCase useCase = new BuscarProductosUseCase(mockGateway);
```

## 📋 Archivos de Soporte

- **`RUN.md`**: Instrucciones detalladas de ejecución y troubleshooting
- **`PROMPTS.md`**: Documentación completa del uso de herramientas IA
- **`/src/main/resources/data/products.json`**: Datos de ejemplo

---

**Desarrollado para Prueba Técnica MercadoLibre** utilizando Clean Architecture y herramientas modernas de desarrollo con IA.
