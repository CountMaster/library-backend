# 📚 Library Manager

Sistema web para gestionar libros y préstamos de una biblioteca, desarrollado con Spring Boot y Angular.

---

## 🛠️ Tecnologías

### Backend
- Java 21
- Spring Boot 3.5.11
- PostgreSQL 16
- Gradle
- Lombok
- Docker

### Frontend
- Angular 21
- Bootstrap 5
- SweetAlert2
- TypeScript

---

## ✅ Requisitos previos

- Java 21
- Node.js 18+
- Docker y Docker Compose
- Angular CLI (`npm install -g @angular/cli`)

---

## ⚙️ Configuración y ejecución

### 1. Clonar el repositorio
```bash
git clone https://github.com/tu-usuario/library-manager.git
cd library-manager
```

### 2. Levantar la base de datos
```bash
docker-compose up -d
```

### 3. Ejecutar el backend
```bash
cd library-backend
./gradlew bootRun
```

El backend estará disponible en: `http://localhost:8080`

### 4. Ejecutar el frontend
```bash
cd library-frontend
npm install
ng serve
```

El frontend estará disponible en: `http://localhost:4200`

---

## 🗄️ Base de datos
```properties
Host:     localhost
Puerto:   5432
BD:       library_db
Usuario:  postgres
Password: postgres
```

Crear manualmente si no usas Docker:
```sql
CREATE DATABASE library_db;
```

---

## 🔌 API Endpoints

### Books

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| `GET` | `/api/books` | Listar todos los libros |
| `GET` | `/api/books/{id}` | Obtener libro por ID |
| `GET` | `/api/books/search?q=keyword` | Buscar por título o autor |
| `GET` | `/api/books/stats` | Estadísticas de la biblioteca |
| `POST` | `/api/books` | Crear nuevo libro |
| `DELETE` | `/api/books/{id}` | Eliminar libro (solo si disponible) |

### Loans

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| `GET` | `/api/loans/active` | Préstamos activos |
| `GET` | `/api/loans/overdue` | Préstamos vencidos |
| `POST` | `/api/loans` | Realizar préstamo |
| `PUT` | `/api/loans/{id}/return` | Devolver libro |

---

## 📋 Ejemplos de uso

### Crear libro
```json
POST /api/books
{
  "title": "Clean Code",
  "author": "Robert C. Martin",
  "isbn": "9780132350884",
  "publicationYear": 2008
}
```

### Realizar préstamo
```json
POST /api/loans
{
  "bookId": 1,
  "borrowerName": "Carlos Pérez",
  "borrowerEmail": "carlos@example.com"
}
```

### Devolver libro
```bash
PUT /api/loans/1/return
```

---

## 🧪 Ejecutar tests
```bash
cd library-backend

# Correr todos los tests
./gradlew test

# Ver reporte detallado
./gradlew test --info

# Reporte HTML
# build/reports/tests/test/index.html
```

### Cobertura de tests

| Clase | Tests | Tipo |
|-------|-------|------|
| `LibraryServiceTest` | 9 tests | Unitario |
| `BookControllerTest` | 3 tests | Integración |
| `LoanControllerTest` | 6 tests | Integración |

---

## 📁 Estructura del proyecto
```
library-manager/
├── docker-compose.yml
├── README.md
├── library-backend/
│   ├── src/
│   │   ├── main/java/com/library/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── entity/
│   │   │   ├── exception/
│   │   │   ├── mapper/
│   │   │   ├── repository/
│   │   │   └── service/
│   │   └── resources/
│   │       └── application.properties
│   └── build.gradle
└── library-frontend/
    └── src/app/
        ├── components/
        │   ├── book-list/
        │   ├── book-form/
        │   └── loan-management/
        ├── models/
        ├── services/
        └── app.routes.ts
```

---

## 🚀 Funcionalidades implementadas

### Gestión de libros
- ✅ Registrar nuevos libros con validaciones
- ✅ Listar todos los libros con indicador de estado
- ✅ Buscar libros por título o autor
- ✅ Eliminar libros (solo si están disponibles)
- ✅ Estados: AVAILABLE, BORROWED, RESERVED

### Gestión de préstamos
- ✅ Realizar préstamos con validación de disponibilidad
- ✅ Devolver libros
- ✅ Ver préstamos activos
- ✅ Ver préstamos vencidos con días de retraso
- ✅ Fecha de devolución automática (14 días)

### UX / UI
- ✅ Diseño responsive con Bootstrap 5
- ✅ Confirmaciones con SweetAlert2
- ✅ Estadísticas en tiempo real
- ✅ Indicadores visuales de estado
- ✅ Mensajes de error descriptivos
- ✅ Iconos SVG

 