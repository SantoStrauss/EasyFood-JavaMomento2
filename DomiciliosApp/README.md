# 🛵 Sistema de Gestión de Domicilios

Sistema de gestión de pedidos y entregas tipo Rappi, desarrollado en Java con arquitectura por capas orientada al dominio.

## 📋 Descripción

Sistema completo de domicilios que permite a usuarios realizar pedidos, a repartidores gestionar entregas y a administradores supervisar todo el negocio.

## 🏗️ Arquitectura

### Capas del Sistema

```
DomiciliosApp/
├── src/
│   ├── domain/              # Capa de Dominio
│   │   ├── entities/        # Entidades del negocio
│   │   ├── enums/          # Enumeraciones
│   │   └── exceptions/     # Excepciones personalizadas
│   ├── repository/         # Capa de Repositorio (Singleton)
│   ├── service/           # Capa de Servicio (Lógica de negocio)
│   ├── controller/        # Capa de Controlador
│   ├── utils/            # Utilidades (Factory, InputUtils)
│   └── Main.java         # Punto de entrada
```

### Patrones de Diseño Implementados

- **Singleton**: Todos los repositorios
- **Factory**: EntityFactory para creación de entidades
- **Repository Pattern**: Abstracción de persistencia
- **Service Layer**: Lógica de negocio separada

## 🎯 Principios SOLID

- **S**ingle Responsibility: Cada clase tiene una única responsabilidad
- **O**pen/Closed: Abierto para extensión, cerrado para modificación
- **L**iskov Substitution: Las interfaces son sustituibles
- **I**nterface Segregation: Interfaces específicas por cliente
- **D**ependency Inversion: Dependencias sobre abstracciones

## 📊 Modelo de Datos

### Entidades Principales

1. **Usuario**
   - Información personal
   - Direcciones de entrega
   - Historial de pedidos

2. **Producto**
   - Información del producto
   - Categoría (ENUM)
   - Stock y disponibilidad

3. **Proveedor**
   - Datos del negocio
   - Catálogo de productos
   - Estado activo/inactivo

4. **Repartidor**
   - Información personal
   - Tipo de vehículo (ENUM)
   - Estado (ENUM)
   - Calificación

5. **Pedido**
   - Usuario y dirección
   - Productos (DetallePedido)
   - Estado (ENUM)
   - Repartidor asignado

6. **Direccion**
   - Datos de ubicación
   - Coordenadas GPS
   - Referencias

## 🔧 Tecnologías

- **Java 21** (Amazon Corretto JDK)
- **IntelliJ IDEA** (Entorno de desarrollo)
- Programación Orientada a Objetos
- Collections Framework (ArrayList)

## ✨ Características Principales

### CRUD Completo
✅ Create (Crear)
✅ Read (Leer)
✅ Update (Actualizar)
✅ Delete (Eliminar)

Para todas las entidades: Usuario, Producto, Proveedor, Repartidor, Pedido, Dirección

### Validaciones
- Validación de tipos de datos
- Validación de reglas de negocio
- Validación de estados
- Manejo de excepciones personalizadas

### Enumeraciones (ENUMs)
- `EstadoPedido`: PENDIENTE, CONFIRMADO, EN_PREPARACION, EN_CAMINO, ENTREGADO, CANCELADO
- `EstadoRepartidor`: DISPONIBLE, OCUPADO, DESCONECTADO, EN_PAUSA
- `CategoriaProducto`: COMIDA, BEBIDA, POSTRE, FARMACIA, SUPERMERCADO, TECNOLOGIA, OTROS
- `TipoVehiculo`: BICICLETA, MOTO, CARRO, A_PIE

### Relaciones entre Clases
- Usuario → Direcciones (1:N)
- Usuario → Pedidos (1:N)
- Proveedor → Productos (1:N)
- Pedido → DetallePedidos (1:N)
- Repartidor → Pedidos (1:N)

## 🚀 Compilación y Ejecución

### Compilar el proyecto

```bash
cd DomiciliosApp/src
javac -d ../bin Main.java domain/**/*.java repository/*.java service/*.java controller/*.java utils/*.java
```

### Ejecutar el proyecto

```bash
cd ../bin
java Main
```

## 👥 Roles del Sistema

### 1. Cliente
- Registrarse e iniciar sesión
- Realizar pedidos
- Agregar direcciones
- Ver historial de pedidos
- Ver perfil

### 2. Repartidor
- Registrarse e iniciar sesión
- Conectarse/Desconectarse
- Ver pedidos asignados
- Cambiar estado
- Ver estadísticas

### 3. Administrador
- Gestionar usuarios
- Gestionar productos
- Gestionar proveedores
- Gestionar repartidores
- Gestionar pedidos
- Asignar repartidores
- Ver reportes y estadísticas

**Contraseña Admin por defecto:** `admin123`

## 📦 Estructura de Repositorios

Todos los repositorios implementan el patrón Singleton y la interfaz `IRepository<T, ID>`:

- `UsuarioRepository`
- `DireccionRepository`
- `ProveedorRepository`
- `ProductoRepository`
- `RepartidorRepository`
- `PedidoRepository`
- `DetallePedidoRepository`

## 🎨 Servicios Disponibles

- `UsuarioService`: Gestión de usuarios y autenticación
- `ProductoService`: Gestión de productos y stock
- `ProveedorService`: Gestión de proveedores
- `RepartidorService`: Gestión de repartidores y asignaciones
- `PedidoService`: Gestión completa del ciclo de vida de pedidos

## 🧪 Datos de Prueba

El sistema incluye datos de prueba inicializados automáticamente:

### Proveedores
- McDonald's
- Domino's Pizza

### Productos
- Big Mac ($25,000)
- Papas Fritas ($8,000)
- Pizza Pepperoni ($35,000)
- Coca-Cola ($5,000)

### Repartidores
- Carlos Rodríguez (Moto)
- Ana Martínez (Bicicleta)

## 🔒 Manejo de Excepciones

### Excepciones Personalizadas

- `DomiciliosException`: Base de todas las excepciones
- `ValidationException`: Errores de validación
- `EntityNotFoundException`: Entidad no encontrada
- `BusinessException`: Reglas de negocio

## 📈 Funcionalidades Avanzadas

- Cálculo de distancias entre direcciones (Fórmula de Haversine)
- Cálculo de tiempo estimado de entrega
- Sistema de calificaciones para repartidores
- Gestión de stock automática
- Validación de estados en flujo de pedidos
- Estadísticas por usuario, repartidor y proveedor

## 🎓 Conceptos Implementados

- ✅ Abstracción
- ✅ Herencia
- ✅ Polimorfismo
- ✅ Encapsulamiento
- ✅ Interfaces
- ✅ Clases Abstractas
- ✅ Excepciones (Checked/Unchecked)
- ✅ Validaciones
- ✅ Enums
- ✅ Colecciones (ArrayList)
- ✅ Relaciones entre clases
- ✅ Modificadores de acceso

## 📝 Notas Importantes

1. Los datos se almacenan en memoria (no persisten entre ejecuciones)
2. El sistema utiliza validaciones exhaustivas
3. Todos los IDs son autogenerados
4. Las contraseñas se almacenan en texto plano (solo para fines educativos)

## 🤝 Contribución

Este proyecto fue desarrollado como parte de un curso de Programación Orientada a Objetos y Backend con Java.

## 📄 Licencia

Proyecto educativo - Libre para uso académico

## 👨‍💻 Equipo de Desarrollo

Desarrollado siguiendo las mejores prácticas de Java y arquitectura de software.

---

**Versión:** 1.0.0  
**Java:** 21 (Amazon Corretto JDK)  
**IDE:** IntelliJ IDEA
