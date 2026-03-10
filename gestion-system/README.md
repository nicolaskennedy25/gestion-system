# NK Sistema de Gestión
## Nicolas Kennedy — Ingeniero en Software

Sistema de gestión web con backend Java (Servlets) + MySQL y frontend HTML/CSS/JS.

---

## 📁 Estructura del Proyecto

```
gestion-system/
├── frontend/               ← Páginas HTML (abrir en navegador)
│   ├── index.html          → Inventario de productos
│   ├── ventas.html         → Registro y historial de ventas
│   ├── clientes.html       → Gestión de clientes
│   ├── roles.html          → Usuarios y roles
│   └── style.css           → Estilos compartidos
│
├── backend/                ← Proyecto Maven (Java)
│   ├── pom.xml
│   └── src/main/java/com/nk/gestion/
│       ├── model/          → Clases POJO (Usuario, Producto, Cliente, Venta)
│       ├── dao/            → Acceso a base de datos (JDBC + PDO)
│       ├── servlet/        → API REST (Servlets Jakarta)
│       └── util/           → DBConnection, JsonUtil, CORSFilter
│
└── sql/
    └── database.sql        → Script completo de base de datos
```

---

## 🚀 Instalación

### 1. Base de Datos
```bash
mysql -u root -p < sql/database.sql
```
Crea la base `gestion_nk` con tablas, datos de ejemplo y 2 usuarios.

### 2. Configurar conexión
Editar `backend/src/main/java/com/nk/gestion/util/DBConnection.java`:
```java
private static final String DB_USER = "root";     // tu usuario MySQL
private static final String DB_PASS = "";          // tu contraseña
```

### 3. Compilar y desplegar
Requiere: **Java 11+**, **Maven 3.6+**, **Apache Tomcat 10+**
```bash
cd backend
mvn clean package
# Copiar gestion.war a la carpeta webapps/ de Tomcat
cp target/gestion.war /ruta/a/tomcat/webapps/
# Iniciar Tomcat
```

### 4. Abrir el frontend
Abre `frontend/index.html` en tu navegador.
El frontend se conecta automáticamente a `http://localhost:8080/gestion/api/`.

> **Modo demo**: Si Tomcat no está activo, el frontend carga datos de ejemplo
> para que puedas ver la interfaz funcionando igual.

---

## 🔐 Usuarios por defecto
| Email | Contraseña | Rol |
|-------|-----------|-----|
| admin@gestion.com | admin123 | Administrador |
| empleado@gestion.com | admin123 | Empleado |

---

## 🛠️ API REST Endpoints

| Método | Ruta | Descripción |
|--------|------|-------------|
| GET | `/api/productos` | Listar productos |
| POST | `/api/productos` | Crear producto |
| PUT | `/api/productos` | Actualizar producto |
| DELETE | `/api/productos/{id}` | Desactivar producto |
| GET | `/api/clientes` | Listar clientes |
| POST | `/api/clientes` | Crear cliente |
| GET | `/api/ventas` | Listar ventas |
| POST | `/api/ventas` | Registrar venta (con detalle y descuento de stock) |
| DELETE | `/api/ventas/{id}` | Anular venta |
| GET | `/api/usuarios` | Listar usuarios |
| POST | `/api/usuarios` | Crear usuario |
| POST | `/api/usuarios/login` | Autenticación |

---

## 📦 Dependencias (pom.xml)
- `jakarta.servlet-api 5.0` — Servlets
- `mysql-connector-java 8.0.33` — JDBC MySQL
- `jbcrypt 0.4` — Hash de contraseñas
- `gson 2.10.1` — Serialización JSON

---

© 2026 Nicolas Kennedy — Ingeniero en Software
