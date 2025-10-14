# Estados de Libros - Sistema de Biblioteca

## 📚 Estados de un Libro (Una Sola Copia Física)

### **Estados Disponibles:**
```
AVAILABLE    → Disponible para préstamo
LOANED       → Prestado actualmente  
MAINTENANCE  → En mantenimiento
LOST         → Perdido
DAMAGED      → Dañado
```

## 🔄 Flujo de Estados

### **1. Libro Nuevo**
```
Crear Libro → AVAILABLE (automático)
```

### **2. Préstamo de Libro**
```
AVAILABLE → LOANED
- Se actualiza: currentLoanId, lastLoanDate
- Se valida: solo libros AVAILABLE pueden prestarse
```

### **3. Devolución de Libro**
```
LOANED → AVAILABLE
- Se limpia: currentLoanId = null
- Se actualiza: lastReturnDate
```

### **4. Cambio Manual de Estado**
```
Cualquier estado → Cualquier estado (vía PUT /api/books/{id}/status)
```

## 🎯 Campos de Estado en Book

```java
public class Book {
    // Estado actual del libro
    private BookStatus status;
    
    // Información del préstamo activo
    private String currentLoanId;     // ID del préstamo si está prestado
    private LocalDateTime lastLoanDate;    // Fecha del último préstamo
    private LocalDateTime lastReturnDate;  // Fecha de la última devolución
}
```

## 🚀 Endpoints de Estado

### **Consultas por Estado:**
```bash
# Libros disponibles
GET /api/books/available

# Libros prestados
GET /api/books/loaned

# Libros en mantenimiento
GET /api/books/maintenance

# Libros perdidos
GET /api/books/lost

# Libros dañados
GET /api/books/damaged

# Libros por estado específico
GET /api/books/status/{status}
```

### **Cambio de Estado:**
```bash
# Cambiar estado de un libro
PUT /api/books/{id}/status?status=MAINTENANCE
PUT /api/books/{id}/status?status=LOST
PUT /api/books/{id}/status?status=DAMAGED
PUT /api/books/{id}/status?status=AVAILABLE
```

## 📊 Validaciones de Negocio

### **Reglas de Préstamo:**
1. **Solo libros AVAILABLE** pueden prestarse
2. **Libros LOANED** no pueden prestarse nuevamente
3. **Libros en MAINTENANCE** no están disponibles
4. **Libros LOST/DAMAGED** no pueden prestarse

### **Reglas de Devolución:**
1. **Solo libros LOANED** pueden devolverse
2. **Devolución automática** cambia estado a AVAILABLE
3. **Limpieza automática** de currentLoanId

## 🔧 Casos de Uso

### **1. Préstamo Normal:**
```bash
POST /api/loans?userId=123&bookId=456
# Validación: book.status == AVAILABLE
# Resultado: book.status = LOANED, currentLoanId = loanId
```

### **2. Devolución Normal:**
```bash
PUT /api/loans/{loanId}/return
# Resultado: book.status = AVAILABLE, currentLoanId = null
```

### **3. Libro Dañado:**
```bash
PUT /api/books/456/status?status=DAMAGED
# Resultado: book.status = DAMAGED, currentLoanId = null
```

### **4. Libro Perdido:**
```bash
PUT /api/books/456/status?status=LOST
# Resultado: book.status = LOST, currentLoanId = null
```

### **5. Reparación de Libro:**
```bash
PUT /api/books/456/status?status=AVAILABLE
# Resultado: book.status = AVAILABLE (listo para préstamo)
```

## 📈 Beneficios del Sistema de Estados

### ✅ **Control Total**
- **Trazabilidad**: Saber exactamente dónde está cada libro
- **Prevención**: Evitar préstamos de libros no disponibles
- **Gestión**: Manejar mantenimiento, pérdidas, daños

### ✅ **Consultas Eficientes**
- **Filtrado rápido**: Por estado sin JOINs
- **Estadísticas**: Conteos por estado
- **Reportes**: Libros perdidos, dañados, etc.

### ✅ **Integridad de Datos**
- **Validaciones**: Solo estados válidos
- **Consistencia**: Estado coherente con préstamos
- **Auditoría**: Historial de cambios de estado

## 🎯 Ejemplos de Respuesta

### **Libro Disponible:**
```json
{
  "id": "456",
  "title": "El Quijote",
  "status": "AVAILABLE",
  "currentLoanId": null,
  "lastLoanDate": "2025-01-10T10:30:00",
  "lastReturnDate": "2025-01-15T14:20:00"
}
```

### **Libro Prestado:**
```json
{
  "id": "456", 
  "title": "El Quijote",
  "status": "LOANED",
  "currentLoanId": "loan123",
  "lastLoanDate": "2025-01-15T10:30:00",
  "lastReturnDate": null
}
```

### **Libro en Mantenimiento:**
```json
{
  "id": "456",
  "title": "El Quijote", 
  "status": "MAINTENANCE",
  "currentLoanId": null,
  "lastLoanDate": "2025-01-10T10:30:00",
  "lastReturnDate": "2025-01-15T14:20:00"
}
```
