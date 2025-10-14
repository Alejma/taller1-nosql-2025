# Estructura de Desnormalización - Sistema de Biblioteca

## 📊 Entidad User con Datos Desnormalizados

```
User {
  id: String
  nombre: String
  email: String
  
  // DATOS DESNORMALIZADOS PARA CONSULTAS EFICIENTES
  ultimosPrestamos: List<PrestamoResumen>
  fechaRegistro: LocalDateTime
  
  // Estadísticas desnormalizadas
  totalPrestamos: Integer
  prestamosActivos: Integer
  prestamosVencidos: Integer
  ultimoPrestamo: LocalDateTime
  
  // Actividad reciente (últimos 30 días)
  actividadReciente: List<ActividadReciente>
  
  // Preferencias desnormalizadas
  generosFavoritos: List<String>
  autoresFavoritos: List<String>
}
```

## 🔄 Flujo de Desnormalización

### 1. Registro de Préstamo
```
POST /api/loans?userId=123&bookId=456
```
**Actualizaciones automáticas:**
- ✅ Loan creado con datos desnormalizados
- ✅ Book.isLoaned = true
- ✅ User.ultimosPrestamos += nuevo préstamo
- ✅ User.totalPrestamos += 1
- ✅ User.prestamosActivos += 1
- ✅ User.actividadReciente += "PRESTAMO"
- ✅ User.generosFavoritos += géneros del libro
- ✅ User.autoresFavoritos += autor del libro

### 2. Devolución de Préstamo
```
PUT /api/loans/{loanId}/return
```
**Actualizaciones automáticas:**
- ✅ Loan.status = RETURNED
- ✅ Book.isLoaned = false
- ✅ User.prestamosActivos -= 1
- ✅ User.ultimosPrestamos -= préstamo devuelto
- ✅ User.actividadReciente += "DEVOLUCION"

## 🚀 Endpoints Optimizados con Desnormalización

### Consultas Instantáneas (Sin JOINs)
```bash
# Últimos préstamos del usuario
GET /api/users/{id}/recent-loans

# Actividad reciente del usuario
GET /api/users/{id}/activity

# Estadísticas del usuario
GET /api/users/{id}/statistics

# Géneros favoritos del usuario
GET /api/users/{id}/favorite-genres

# Autores favoritos del usuario
GET /api/users/{id}/favorite-authors
```

## 📈 Beneficios de la Desnormalización

### ✅ Rendimiento
- **Consultas instantáneas**: Sin JOINs costosos
- **Datos pre-calculados**: Estadísticas siempre actualizadas
- **Acceso directo**: Información en un solo documento

### ✅ Escalabilidad
- **Consultas distribuidas**: Cada usuario es independiente
- **Caché eficiente**: Datos agrupados por usuario
- **Paralelización**: Múltiples usuarios simultáneos

### ✅ Consistencia
- **Actualización automática**: En cada operación
- **Transaccional**: Cambios atómicos
- **Validación**: Datos siempre coherentes

## 🎯 Casos de Uso Optimizados

### 1. Dashboard de Usuario
```json
GET /api/users/123/statistics
{
  "totalPrestamos": 15,
  "prestamosActivos": 2,
  "prestamosVencidos": 0,
  "ultimoPrestamo": "2025-01-15T10:30:00",
  "totalActividades": 8
}
```

### 2. Recomendaciones Personalizadas
```json
GET /api/users/123/favorite-genres
["Ficción", "Ciencia Ficción", "Misterio"]

GET /api/users/123/favorite-authors
["Isaac Asimov", "Agatha Christie", "J.K. Rowling"]
```

### 3. Historial de Actividad
```json
GET /api/users/123/activity
[
  {
    "tipoActividad": "PRESTAMO",
    "libroId": "456",
    "tituloLibro": "El Quijote",
    "fechaActividad": "2025-01-15T10:30:00",
    "descripcion": "Prestó el libro: El Quijote"
  }
]
```

## 🔧 Mantenimiento de Consistencia

### Reglas de Negocio
1. **Límites inteligentes**: Máximo 10 préstamos recientes
2. **Actividad reciente**: Máximo 20 actividades
3. **Actualización automática**: En cada operación CRUD
4. **Validación**: Datos siempre coherentes

### Patrones de Actualización
- **Préstamo**: +1 total, +1 activo, +actividad
- **Devolución**: -1 activo, +actividad
- **Reseña**: +actividad, +preferencias
- **Favorito**: +actividad, +preferencias

