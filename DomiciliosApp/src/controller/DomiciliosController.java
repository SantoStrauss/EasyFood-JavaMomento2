package controller;

import domain.entities.*;
import domain.enums.*;
import domain.exceptions.*;
import service.*;
import utils.EntityFactory;
import utils.InputUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Controlador principal del sistema de domicilios
 * Maneja la interacción con el usuario y coordina los servicios
 */
public class DomiciliosController {
    
    private final UsuarioService usuarioService;
    private final ProductoService productoService;
    private final ProveedorService proveedorService;
    private final RepartidorService repartidorService;
    private final PedidoService pedidoService;
    private final EntityFactory entityFactory;
    
    // Sesión actual
    private Usuario usuarioActual;
    private Repartidor repartidorActual;
    private Pedido pedidoActual;

    public DomiciliosController() {
        this.usuarioService = new UsuarioService();
        this.productoService = new ProductoService();
        this.proveedorService = new ProveedorService();
        this.repartidorService = new RepartidorService();
        this.pedidoService = new PedidoService();
        this.entityFactory = EntityFactory.getInstance();
        
        // Inicializar con datos de prueba
        inicializarDatosPrueba();
    }

    /**
     * Inicia el sistema
     */
    public void iniciar() {
        boolean continuar = true;
        
        while (continuar) {
            try {
                InputUtils.limpiarPantalla();
                mostrarMenuPrincipal();
                int opcion = InputUtils.leerEnteroEnRango("Seleccione una opción: ", 0, 4);
                
                switch (opcion) {
                    case 1 -> menuCliente();
                    case 2 -> menuRepartidor();
                    case 3 -> menuAdministrador();
                    case 4 -> acercaDe();
                    case 0 -> {
                        continuar = false;
                        System.out.println("\n✓ Gracias por usar el Sistema de Domicilios. ¡Hasta pronto!");
                    }
                }
            } catch (Exception e) {
                System.out.println("❌ Error inesperado: " + e.getMessage());
                InputUtils.pausar();
            }
        }
    }

    private void mostrarMenuPrincipal() {
        InputUtils.mostrarTitulo("SISTEMA DE DOMICILIOS - MENÚ PRINCIPAL");
        System.out.println("1. 👤 Acceso Cliente");
        System.out.println("2. 🏍️  Acceso Repartidor");
        System.out.println("3. ⚙️  Acceso Administrador");
        System.out.println("4. ℹ️  Acerca de");
        System.out.println("0. 🚪 Salir");
        InputUtils.mostrarSeparador();
    }

    // ==================== MENÚ CLIENTE ====================
    
    private void menuCliente() {
        InputUtils.mostrarTitulo("ACCESO CLIENTE");
        System.out.println("1. Iniciar Sesión");
        System.out.println("2. Registrarse");
        System.out.println("0. Volver");
        
        int opcion = InputUtils.leerEnteroEnRango("Seleccione una opción: ", 0, 2);
        
        try {
            switch (opcion) {
                case 1 -> iniciarSesionCliente();
                case 2 -> registrarCliente();
            }
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
            InputUtils.pausar();
        }
    }

    private void iniciarSesionCliente() throws Exception {
        InputUtils.mostrarTitulo("INICIO DE SESIÓN - CLIENTE");
        String email = InputUtils.leerStringNoVacio("Email: ");
        String contrasena = InputUtils.leerStringNoVacio("Contraseña: ");
        
        try {
            usuarioActual = usuarioService.autenticar(email, contrasena);
            System.out.println("\n✓ Bienvenido, " + usuarioActual.getNombre() + "!");
            InputUtils.pausar();
            menuClienteAutenticado();
        } catch (BusinessException e) {
            System.out.println("\n❌ " + e.getMessage());
            InputUtils.pausar();
        }
    }

    private void registrarCliente() throws Exception {
        InputUtils.mostrarTitulo("REGISTRO DE NUEVO CLIENTE");
        String nombre = InputUtils.leerStringNoVacio("Nombre completo: ");
        String email = InputUtils.leerStringNoVacio("Email: ");
        String direccion = InputUtils.leerStringNoVacio("Dirección: ");
        String contrasena = InputUtils.leerStringNoVacio("Contraseña (mín. 6 caracteres): ");
        
        try {
            Usuario usuario = usuarioService.registrarUsuario(nombre, email, direccion, contrasena);
            System.out.println("\n✓ Usuario registrado exitosamente con ID: " + usuario.getUsuariosId());
            System.out.println("✓ Ya puede iniciar sesión");
            InputUtils.pausar();
        } catch (ValidationException e) {
            System.out.println("\n❌ Error de validación: " + e.getMessage());
            InputUtils.pausar();
        }
    }

    private void menuClienteAutenticado() {
        boolean continuar = true;
        
        while (continuar) {
            try {
                InputUtils.limpiarPantalla();
                InputUtils.mostrarTitulo("MENÚ CLIENTE - " + usuarioActual.getNombre());
                System.out.println("1. 🛒 Realizar Pedido");
                System.out.println("2. 📋 Mis Pedidos");
                System.out.println("3. 📍 Mis Direcciones");
                System.out.println("4. 👤 Mi Perfil");
                System.out.println("0. 🚪 Cerrar Sesión");
                InputUtils.mostrarSeparador();
                
                int opcion = InputUtils.leerEnteroEnRango("Seleccione una opción: ", 0, 4);
                
                switch (opcion) {
                    case 1 -> realizarPedido();
                    case 2 -> verMisPedidos();
                    case 3 -> gestionarDirecciones();
                    case 4 -> verMiPerfil();
                    case 0 -> {
                        usuarioActual = null;
                        continuar = false;
                        System.out.println("\n✓ Sesión cerrada");
                        InputUtils.pausar();
                    }
                }
            } catch (Exception e) {
                System.out.println("❌ Error: " + e.getMessage());
                InputUtils.pausar();
            }
        }
    }

    private void realizarPedido() throws Exception {
        InputUtils.mostrarTitulo("REALIZAR NUEVO PEDIDO");
        
        // Seleccionar proveedor
        List<Proveedor> proveedores = proveedorService.obtenerActivos();
        if (proveedores.isEmpty()) {
            System.out.println("❌ No hay proveedores disponibles");
            InputUtils.pausar();
            return;
        }
        
        System.out.println("\n📦 PROVEEDORES DISPONIBLES:");
        for (int i = 0; i < proveedores.size(); i++) {
            Proveedor p = proveedores.get(i);
            System.out.printf("%d. %s - %s\n", i + 1, p.getNombre(), p.getTelefono());
        }
        
        int indexProveedor = InputUtils.leerEnteroEnRango("\nSeleccione proveedor: ", 1, proveedores.size()) - 1;
        Proveedor proveedorSeleccionado = proveedores.get(indexProveedor);
        
        // Seleccionar dirección
        List<Direccion> direcciones = usuarioService.obtenerDirecciones(usuarioActual.getUsuariosId());
        if (direcciones.isEmpty()) {
            System.out.println("\n❌ No tiene direcciones registradas. Debe agregar una dirección primero.");
            InputUtils.pausar();
            return;
        }
        
        System.out.println("\n📍 SUS DIRECCIONES:");
        for (int i = 0; i < direcciones.size(); i++) {
            Direccion d = direcciones.get(i);
            System.out.printf("%d. %s\n", i + 1, d.getDireccionCompleta());
        }
        
        int indexDireccion = InputUtils.leerEnteroEnRango("\nSeleccione dirección de entrega: ", 1, direcciones.size()) - 1;
        Direccion direccionSeleccionada = direcciones.get(indexDireccion);
        
        // Crear el pedido
        Pedido pedido = pedidoService.crearPedido(
            usuarioActual.getUsuariosId(),
            proveedorSeleccionado.getProveedoresId(),
            direccionSeleccionada.getIdDireccion()
        );
        
        pedidoActual = pedido;
        System.out.println("\n✓ Pedido #" + pedido.getIdPedidos() + " creado");
        
        // Agregar productos
        agregarProductosAlPedido(proveedorSeleccionado);
    }

    private void agregarProductosAlPedido(Proveedor proveedor) throws Exception {
        boolean continuar = true;
        
        while (continuar) {
            InputUtils.limpiarPantalla();
            InputUtils.mostrarTitulo("AGREGAR PRODUCTOS - PEDIDO #" + pedidoActual.getIdPedidos());
            
            List<Producto> productos = productoService.buscarDisponiblesPorProveedor(proveedor.getProveedoresId());
            
            if (productos.isEmpty()) {
                System.out.println("❌ No hay productos disponibles");
                break;
            }
            
            System.out.println("\n🛍️ PRODUCTOS DISPONIBLES:");
            for (int i = 0; i < productos.size(); i++) {
                Producto p = productos.get(i);
                System.out.printf("%d. %s - $%.2f - Stock: %d\n", 
                    i + 1, p.getNombre(), p.getPrecio(), p.getStock());
                System.out.println("   📝 " + p.getDescripcion());
            }
            System.out.println("0. Finalizar pedido");
            
            int opcion = InputUtils.leerEnteroEnRango("\nSeleccione producto (0 para finalizar): ", 0, productos.size());
            
            if (opcion == 0) {
                if (pedidoActual.tieneProductos()) {
                    finalizarPedido();
                } else {
                    System.out.println("\n❌ Debe agregar al menos un producto");
                    InputUtils.pausar();
                }
                continuar = false;
            } else {
                Producto productoSeleccionado = productos.get(opcion - 1);
                int cantidad = InputUtils.leerEnteroEnRango("Cantidad: ", 1, productoSeleccionado.getStock());
                
                try {
                    pedidoService.agregarProducto(pedidoActual.getIdPedidos(), productoSeleccionado.getProductosId(), cantidad);
                    pedidoActual = pedidoService.buscarPorId(pedidoActual.getIdPedidos());
                    System.out.println("\n✓ Producto agregado. Total actual: $" + String.format("%.2f", pedidoActual.getSubtotal()));
                    InputUtils.pausar();
                } catch (BusinessException e) {
                    System.out.println("\n❌ " + e.getMessage());
                    InputUtils.pausar();
                }
            }
        }
    }

    private void finalizarPedido() throws Exception {
        InputUtils.mostrarTitulo("FINALIZAR PEDIDO #" + pedidoActual.getIdPedidos());
        
        // Mostrar resumen
        System.out.println("\n📦 RESUMEN DEL PEDIDO:");
        List<DetallePedido> detalles = pedidoService.obtenerDetalles(pedidoActual.getIdPedidos());
        for (DetallePedido detalle : detalles) {
            System.out.printf("- %s x%d = $%.2f\n", 
                detalle.getNombreProducto(), detalle.getCantidad(), detalle.getSubtotal());
        }
        
        System.out.println("\nSubtotal: $" + String.format("%.2f", pedidoActual.getSubtotal()));
        
        // Costo de envío
        double costoEnvio = InputUtils.leerDoublePositivo("Costo de envío: $");
        pedidoService.establecerCostoEnvio(pedidoActual.getIdPedidos(), costoEnvio);
        
        // Propina (opcional)
        if (InputUtils.leerConfirmacion("¿Desea agregar propina?")) {
            double propina = InputUtils.leerDoublePositivo("Propina: $");
            pedidoService.establecerPropina(pedidoActual.getIdPedidos(), propina);
        }
        
        pedidoActual = pedidoService.buscarPorId(pedidoActual.getIdPedidos());
        System.out.println("\n💰 TOTAL A PAGAR: $" + String.format("%.2f", pedidoActual.getTotal()));
        
        if (InputUtils.leerConfirmacion("\n¿Confirmar pedido?")) {
            pedidoService.confirmarPedido(pedidoActual.getIdPedidos());
            System.out.println("\n✓ Pedido confirmado exitosamente!");
            System.out.println("✓ Su pedido será procesado pronto");
            pedidoActual = null;
        } else {
            pedidoService.cancelarPedido(pedidoActual.getIdPedidos());
            System.out.println("\n✓ Pedido cancelado");
            pedidoActual = null;
        }
        
        InputUtils.pausar();
    }

    private void verMisPedidos() throws Exception {
        InputUtils.mostrarTitulo("MIS PEDIDOS");
        
        List<Pedido> pedidos = pedidoService.obtenerPedidosUsuario(usuarioActual.getUsuariosId());
        
        if (pedidos.isEmpty()) {
            System.out.println("❌ No tiene pedidos registrados");
        } else {
            for (Pedido pedido : pedidos) {
                System.out.println("\n" + "─".repeat(60));
                System.out.println("📦 Pedido #" + pedido.getIdPedidos());
                System.out.println("📅 Fecha: " + pedido.getFechaFormateada());
                System.out.println("📊 Estado: " + pedido.getEstado());
                System.out.println("💰 Total: $" + String.format("%.2f", pedido.getTotal()));
                if (pedido.getRepartidorId() != null) {
                    System.out.println("🏍️  Repartidor asignado: ID " + pedido.getRepartidorId());
                }
            }
        }
        
        InputUtils.pausar();
    }

    private void gestionarDirecciones() throws Exception {
        InputUtils.mostrarTitulo("MIS DIRECCIONES");
        System.out.println("1. Ver mis direcciones");
        System.out.println("2. Agregar nueva dirección");
        System.out.println("0. Volver");
        
        int opcion = InputUtils.leerEnteroEnRango("Seleccione una opción: ", 0, 2);
        
        switch (opcion) {
            case 1 -> verMisDirecciones();
            case 2 -> agregarDireccion();
        }
    }

    private void verMisDirecciones() throws Exception {
        List<Direccion> direcciones = usuarioService.obtenerDirecciones(usuarioActual.getUsuariosId());
        
        if (direcciones.isEmpty()) {
            System.out.println("\n❌ No tiene direcciones registradas");
        } else {
            System.out.println("\n📍 SUS DIRECCIONES:");
            for (Direccion d : direcciones) {
                System.out.println("\n- " + d.getDireccionCompleta());
            }
        }
        
        InputUtils.pausar();
    }

    private void agregarDireccion() throws Exception {
        InputUtils.mostrarTitulo("AGREGAR NUEVA DIRECCIÓN");
        String direccion = InputUtils.leerStringNoVacio("Dirección completa: ");
        String ciudad = InputUtils.leerStringNoVacio("Ciudad: ");
        String barrio = InputUtils.leerStringNoVacio("Barrio: ");
        String referencias = InputUtils.leerString("Referencias (opcional): ");
        
        Direccion nuevaDireccion = entityFactory.crearDireccion(usuarioActual.getUsuariosId(), direccion, ciudad, barrio);
        if (!referencias.isEmpty()) {
            nuevaDireccion.setReferencias(referencias);
        }
        
        usuarioService.agregarDireccion(usuarioActual.getUsuariosId(), nuevaDireccion);
        System.out.println("\n✓ Dirección agregada exitosamente");
        InputUtils.pausar();
    }

    private void verMiPerfil() throws Exception {
        String stats = usuarioService.obtenerEstadisticas(usuarioActual.getUsuariosId());
        System.out.println("\n" + stats);
        InputUtils.pausar();
    }

    // ==================== MENÚ REPARTIDOR ====================
    
    private void menuRepartidor() {
        InputUtils.mostrarTitulo("ACCESO REPARTIDOR");
        System.out.println("1. Iniciar Sesión");
        System.out.println("2. Registrarse");
        System.out.println("0. Volver");
        
        int opcion = InputUtils.leerEnteroEnRango("Seleccione una opción: ", 0, 2);
        
        try {
            switch (opcion) {
                case 1 -> iniciarSesionRepartidor();
                case 2 -> registrarRepartidor();
            }
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
            InputUtils.pausar();
        }
    }

    private void iniciarSesionRepartidor() throws Exception {
        InputUtils.mostrarTitulo("INICIO DE SESIÓN - REPARTIDOR");
        String numeroPase = InputUtils.leerStringNoVacio("Número de pase: ");
        String contrasena = InputUtils.leerStringNoVacio("Contraseña: ");
        
        try {
            repartidorActual = repartidorService.autenticar(numeroPase, contrasena);
            System.out.println("\n✓ Bienvenido, " + repartidorActual.getNombre() + "!");
            InputUtils.pausar();
            menuRepartidorAutenticado();
        } catch (BusinessException e) {
            System.out.println("\n❌ " + e.getMessage());
            InputUtils.pausar();
        }
    }

    private void registrarRepartidor() throws Exception {
        InputUtils.mostrarTitulo("REGISTRO DE NUEVO REPARTIDOR");
        String nombre = InputUtils.leerStringNoVacio("Nombre completo: ");
        String placa = InputUtils.leerStringNoVacio("Placa del vehículo: ");
        String contrasena = InputUtils.leerStringNoVacio("Contraseña (mín. 6 caracteres): ");
        String numeroPase = InputUtils.leerStringNoVacio("Número de pase: ");
        String telefono = InputUtils.leerStringNoVacio("Teléfono: ");
        
        System.out.println("\nTipo de vehículo:");
        System.out.println("1. BICICLETA");
        System.out.println("2. MOTO");
        System.out.println("3. CARRO");
        System.out.println("4. A_PIE");
        int tipoVeh = InputUtils.leerEnteroEnRango("Seleccione: ", 1, 4);
        
        TipoVehiculo tipoVehiculo = switch (tipoVeh) {
            case 1 -> TipoVehiculo.BICICLETA;
            case 2 -> TipoVehiculo.MOTO;
            case 3 -> TipoVehiculo.CARRO;
            default -> TipoVehiculo.A_PIE;
        };
        
        try {
            Repartidor repartidor = entityFactory.crearRepartidorConTelefono(
                nombre, placa, contrasena, numeroPase, tipoVehiculo, telefono
            );
            repartidorService.registrarRepartidor(nombre, placa, contrasena, numeroPase, tipoVehiculo);
            System.out.println("\n✓ Repartidor registrado exitosamente");
            System.out.println("✓ Ya puede iniciar sesión");
            InputUtils.pausar();
        } catch (ValidationException e) {
            System.out.println("\n❌ Error de validación: " + e.getMessage());
            InputUtils.pausar();
        }
    }

    private void menuRepartidorAutenticado() {
        boolean continuar = true;
        
        while (continuar) {
            try {
                InputUtils.limpiarPantalla();
                InputUtils.mostrarTitulo("MENÚ REPARTIDOR - " + repartidorActual.getNombre());
                System.out.println("Estado: " + repartidorActual.getEstado());
                System.out.println("Pedidos activos: " + repartidorActual.getCantidadPedidosActivos());
                InputUtils.mostrarSeparador();
                System.out.println("1. 🟢 Conectarse");
                System.out.println("2. 🔴 Desconectarse");
                System.out.println("3. 📦 Ver pedidos asignados");
                System.out.println("4. 📊 Mis estadísticas");
                System.out.println("0. 🚪 Cerrar Sesión");
                InputUtils.mostrarSeparador();
                
                int opcion = InputUtils.leerEnteroEnRango("Seleccione una opción: ", 0, 4);
                
                switch (opcion) {
                    case 1 -> conectarRepartidor();
                    case 2 -> desconectarRepartidor();
                    case 3 -> verPedidosAsignados();
                    case 4 -> verEstadisticasRepartidor();
                    case 0 -> {
                        repartidorActual = null;
                        continuar = false;
                        System.out.println("\n✓ Sesión cerrada");
                        InputUtils.pausar();
                    }
                }
            } catch (Exception e) {
                System.out.println("❌ Error: " + e.getMessage());
                InputUtils.pausar();
            }
        }
    }

    private void conectarRepartidor() throws Exception {
        repartidorService.conectar(repartidorActual.getRepartidorId());
        repartidorActual = repartidorService.buscarPorId(repartidorActual.getRepartidorId());
        System.out.println("\n✓ Estado cambiado a: " + repartidorActual.getEstado());
        InputUtils.pausar();
    }

    private void desconectarRepartidor() throws Exception {
        if (repartidorActual.getCantidadPedidosActivos() > 0) {
            System.out.println("\n❌ No puede desconectarse con pedidos activos");
        } else {
            repartidorService.desconectar(repartidorActual.getRepartidorId());
            repartidorActual = repartidorService.buscarPorId(repartidorActual.getRepartidorId());
            System.out.println("\n✓ Estado cambiado a: " + repartidorActual.getEstado());
        }
        InputUtils.pausar();
    }

    private void verPedidosAsignados() throws Exception {
        List<Pedido> pedidos = pedidoService.obtenerPedidosRepartidor(repartidorActual.getRepartidorId());
        
        if (pedidos.isEmpty()) {
            System.out.println("\n❌ No tiene pedidos asignados");
        } else {
            System.out.println("\n📦 PEDIDOS ASIGNADOS:");
            for (Pedido p : pedidos) {
                System.out.println("\n" + "─".repeat(60));
                System.out.println("Pedido #" + p.getIdPedidos());
                System.out.println("Estado: " + p.getEstado());
                System.out.println("Total: $" + String.format("%.2f", p.getTotal()));
            }
        }
        
        InputUtils.pausar();
    }

    private void verEstadisticasRepartidor() throws Exception {
        String stats = repartidorService.obtenerEstadisticas(repartidorActual.getRepartidorId());
        System.out.println("\n" + stats);
        InputUtils.pausar();
    }

    // ==================== MENÚ ADMINISTRADOR ====================
    
    private void menuAdministrador() {
        InputUtils.mostrarTitulo("PANEL DE ADMINISTRACIÓN");
        System.out.println("⚠️  Contraseña por defecto: admin123");
        String password = InputUtils.leerStringNoVacio("Contraseña: ");
        
        if (!password.equals("admin123")) {
            System.out.println("\n❌ Contraseña incorrecta");
            InputUtils.pausar();
            return;
        }
        
        boolean continuar = true;
        while (continuar) {
            try {
                InputUtils.limpiarPantalla();
                InputUtils.mostrarTitulo("PANEL DE ADMINISTRACIÓN");
                System.out.println("1. 👥 Gestionar Usuarios");
                System.out.println("2. 📦 Gestionar Productos");
                System.out.println("3. 🏪 Gestionar Proveedores");
                System.out.println("4. 🏍️  Gestionar Repartidores");
                System.out.println("5. 📋 Gestionar Pedidos");
                System.out.println("6. 📊 Reportes y Estadísticas");
                System.out.println("0. 🚪 Salir");
                InputUtils.mostrarSeparador();
                
                int opcion = InputUtils.leerEnteroEnRango("Seleccione una opción: ", 0, 6);
                
                switch (opcion) {
                    case 1 -> gestionarUsuarios();
                    case 2 -> gestionarProductos();
                    case 3 -> gestionarProveedores();
                    case 4 -> gestionarRepartidores();
                    case 5 -> gestionarPedidos();
                    case 6 -> mostrarReportes();
                    case 0 -> continuar = false;
                }
            } catch (Exception e) {
                System.out.println("❌ Error: " + e.getMessage());
                InputUtils.pausar();
            }
        }
    }

    private void gestionarUsuarios() throws Exception {
        InputUtils.mostrarTitulo("GESTIÓN DE USUARIOS");
        System.out.println("1. Listar todos los usuarios");
        System.out.println("2. Buscar usuario por ID");
        System.out.println("3. Buscar usuario por email");
        System.out.println("0. Volver");
        
        int opcion = InputUtils.leerEnteroEnRango("Seleccione una opción: ", 0, 3);
        
        switch (opcion) {
            case 1 -> listarUsuarios();
            case 2 -> buscarUsuarioPorId();
            case 3 -> buscarUsuarioPorEmail();
        }
    }

    private void listarUsuarios() {
        List<Usuario> usuarios = usuarioService.obtenerTodos();
        System.out.println("\n👥 USUARIOS REGISTRADOS: " + usuarios.size());
        for (Usuario u : usuarios) {
            System.out.println(u);
        }
        InputUtils.pausar();
    }

    private void buscarUsuarioPorId() throws Exception {
        int id = InputUtils.leerEntero("ID del usuario: ");
        try {
            Usuario usuario = usuarioService.buscarPorId(id);
            System.out.println("\n" + usuario);
            System.out.println(usuarioService.obtenerEstadisticas(id));
        } catch (EntityNotFoundException e) {
            System.out.println("\n❌ " + e.getMessage());
        }
        InputUtils.pausar();
    }

    private void buscarUsuarioPorEmail() throws Exception {
        String email = InputUtils.leerStringNoVacio("Email: ");
        try {
            Usuario usuario = usuarioService.buscarPorEmail(email);
            System.out.println("\n" + usuario);
        } catch (EntityNotFoundException e) {
            System.out.println("\n❌ " + e.getMessage());
        }
        InputUtils.pausar();
    }

    private void gestionarProductos() throws Exception {
        InputUtils.mostrarTitulo("GESTIÓN DE PRODUCTOS");
        System.out.println("1. Listar todos los productos");
        System.out.println("2. Crear nuevo producto");
        System.out.println("3. Buscar producto por ID");
        System.out.println("4. Agregar stock");
        System.out.println("0. Volver");
        
        int opcion = InputUtils.leerEnteroEnRango("Seleccione una opción: ", 0, 4);
        
        switch (opcion) {
            case 1 -> listarProductos();
            case 2 -> crearProducto();
            case 3 -> buscarProductoPorId();
            case 4 -> agregarStockProducto();
        }
    }

    private void listarProductos() {
        List<Producto> productos = productoService.obtenerTodos();
        System.out.println("\n🛍️ PRODUCTOS REGISTRADOS: " + productos.size());
        for (Producto p : productos) {
            System.out.println(p);
        }
        InputUtils.pausar();
    }

    private void crearProducto() throws Exception {
        InputUtils.mostrarTitulo("CREAR NUEVO PRODUCTO");
        
        // Listar proveedores
        List<Proveedor> proveedores = proveedorService.obtenerActivos();
        if (proveedores.isEmpty()) {
            System.out.println("❌ No hay proveedores activos");
            InputUtils.pausar();
            return;
        }
        
        System.out.println("\nPROVEEDORES DISPONIBLES:");
        for (int i = 0; i < proveedores.size(); i++) {
            System.out.printf("%d. %s\n", i + 1, proveedores.get(i).getNombre());
        }
        
        int indexProveedor = InputUtils.leerEnteroEnRango("Seleccione proveedor: ", 1, proveedores.size()) - 1;
        Integer proveedorId = proveedores.get(indexProveedor).getProveedoresId();
        
        String nombre = InputUtils.leerStringNoVacio("Nombre del producto: ");
        double precio = InputUtils.leerDoublePositivo("Precio: $");
        String descripcion = InputUtils.leerStringNoVacio("Descripción: ");
        
        System.out.println("\nCategoría:");
        CategoriaProducto[] categorias = CategoriaProducto.values();
        for (int i = 0; i < categorias.length; i++) {
            System.out.printf("%d. %s\n", i + 1, categorias[i]);
        }
        int indexCategoria = InputUtils.leerEnteroEnRango("Seleccione: ", 1, categorias.length) - 1;
        CategoriaProducto categoria = categorias[indexCategoria];
        
        int stock = InputUtils.leerEntero("Stock inicial: ");
        
        try {
            Producto producto = productoService.crearProducto(nombre, precio, descripcion, proveedorId, categoria);
            if (stock > 0) {
                productoService.agregarStock(producto.getProductosId(), stock);
            }
            System.out.println("\n✓ Producto creado exitosamente con ID: " + producto.getProductosId());
        } catch (ValidationException | EntityNotFoundException e) {
            System.out.println("\n❌ Error: " + e.getMessage());
        }
        
        InputUtils.pausar();
    }

    private void buscarProductoPorId() throws Exception {
        int id = InputUtils.leerEntero("ID del producto: ");
        try {
            Producto producto = productoService.buscarPorId(id);
            System.out.println("\n" + producto);
        } catch (EntityNotFoundException e) {
            System.out.println("\n❌ " + e.getMessage());
        }
        InputUtils.pausar();
    }

    private void agregarStockProducto() throws Exception {
        int id = InputUtils.leerEntero("ID del producto: ");
        int cantidad = InputUtils.leerEntero("Cantidad a agregar: ");
        
        try {
            productoService.agregarStock(id, cantidad);
            System.out.println("\n✓ Stock actualizado exitosamente");
        } catch (EntityNotFoundException | ValidationException e) {
            System.out.println("\n❌ Error: " + e.getMessage());
        }
        
        InputUtils.pausar();
    }

    private void gestionarProveedores() throws Exception {
        InputUtils.mostrarTitulo("GESTIÓN DE PROVEEDORES");
        System.out.println("1. Listar todos los proveedores");
        System.out.println("2. Crear nuevo proveedor");
        System.out.println("3. Buscar proveedor por ID");
        System.out.println("0. Volver");
        
        int opcion = InputUtils.leerEnteroEnRango("Seleccione una opción: ", 0, 3);
        
        switch (opcion) {
            case 1 -> listarProveedores();
            case 2 -> crearProveedor();
            case 3 -> buscarProveedorPorId();
        }
    }

    private void listarProveedores() {
        List<Proveedor> proveedores = proveedorService.obtenerTodos();
        System.out.println("\n🏪 PROVEEDORES REGISTRADOS: " + proveedores.size());
        for (Proveedor p : proveedores) {
            System.out.println(p);
        }
        InputUtils.pausar();
    }

    private void crearProveedor() throws Exception {
        InputUtils.mostrarTitulo("CREAR NUEVO PROVEEDOR");
        String nombre = InputUtils.leerStringNoVacio("Nombre del proveedor: ");
        String contacto = InputUtils.leerStringNoVacio("Nombre de contacto: ");
        String telefono = InputUtils.leerStringNoVacio("Teléfono: ");
        String direccion = InputUtils.leerString("Dirección (opcional): ");
        String email = InputUtils.leerString("Email (opcional): ");
        
        try {
            Proveedor proveedor = proveedorService.registrarProveedor(nombre, contacto, telefono, 
                direccion.isEmpty() ? null : direccion, 
                email.isEmpty() ? null : email);
            System.out.println("\n✓ Proveedor creado exitosamente con ID: " + proveedor.getProveedoresId());
        } catch (ValidationException e) {
            System.out.println("\n❌ Error: " + e.getMessage());
        }
        
        InputUtils.pausar();
    }

    private void buscarProveedorPorId() throws Exception {
        int id = InputUtils.leerEntero("ID del proveedor: ");
        try {
            Proveedor proveedor = proveedorService.buscarPorId(id);
            System.out.println("\n" + proveedor);
            System.out.println(proveedorService.obtenerEstadisticas(id));
        } catch (EntityNotFoundException e) {
            System.out.println("\n❌ " + e.getMessage());
        }
        InputUtils.pausar();
    }

    private void gestionarRepartidores() throws Exception {
        InputUtils.mostrarTitulo("GESTIÓN DE REPARTIDORES");
        System.out.println("1. Listar todos los repartidores");
        System.out.println("2. Buscar repartidor por ID");
        System.out.println("3. Ver repartidores disponibles");
        System.out.println("0. Volver");
        
        int opcion = InputUtils.leerEnteroEnRango("Seleccione una opción: ", 0, 3);
        
        switch (opcion) {
            case 1 -> listarRepartidores();
            case 2 -> buscarRepartidorPorId();
            case 3 -> listarRepartidoresDisponibles();
        }
    }

    private void listarRepartidores() {
        List<Repartidor> repartidores = repartidorService.obtenerTodos();
        System.out.println("\n🏍️  REPARTIDORES REGISTRADOS: " + repartidores.size());
        for (Repartidor r : repartidores) {
            System.out.println(r);
        }
        InputUtils.pausar();
    }

    private void buscarRepartidorPorId() throws Exception {
        int id = InputUtils.leerEntero("ID del repartidor: ");
        try {
            Repartidor repartidor = repartidorService.buscarPorId(id);
            System.out.println("\n" + repartidor);
            System.out.println(repartidorService.obtenerEstadisticas(id));
        } catch (EntityNotFoundException e) {
            System.out.println("\n❌ " + e.getMessage());
        }
        InputUtils.pausar();
    }

    private void listarRepartidoresDisponibles() {
        List<Repartidor> repartidores = repartidorService.obtenerDisponibles();
        System.out.println("\n🟢 REPARTIDORES DISPONIBLES: " + repartidores.size());
        for (Repartidor r : repartidores) {
            System.out.println(r);
        }
        InputUtils.pausar();
    }

    private void gestionarPedidos() throws Exception {
        InputUtils.mostrarTitulo("GESTIÓN DE PEDIDOS");
        System.out.println("1. Listar todos los pedidos");
        System.out.println("2. Buscar pedido por ID");
        System.out.println("3. Ver pedidos por estado");
        System.out.println("4. Asignar repartidor a pedido");
        System.out.println("0. Volver");
        
        int opcion = InputUtils.leerEnteroEnRango("Seleccione una opción: ", 0, 4);
        
        switch (opcion) {
            case 1 -> listarPedidos();
            case 2 -> buscarPedidoPorId();
            case 3 -> listarPedidosPorEstado();
            case 4 -> asignarRepartidorAPedido();
        }
    }

    private void listarPedidos() {
        List<Pedido> pedidos = pedidoService.obtenerTodos();
        System.out.println("\n📦 PEDIDOS REGISTRADOS: " + pedidos.size());
        for (Pedido p : pedidos) {
            System.out.println(p);
        }
        InputUtils.pausar();
    }

    private void buscarPedidoPorId() throws Exception {
        int id = InputUtils.leerEntero("ID del pedido: ");
        try {
            Pedido pedido = pedidoService.buscarPorId(id);
            System.out.println("\n" + pedido);
            
            List<DetallePedido> detalles = pedidoService.obtenerDetalles(id);
            System.out.println("\nDETALLES:");
            for (DetallePedido d : detalles) {
                System.out.println("  " + d);
            }
        } catch (EntityNotFoundException e) {
            System.out.println("\n❌ " + e.getMessage());
        }
        InputUtils.pausar();
    }

    private void listarPedidosPorEstado() {
        System.out.println("\nSeleccione estado:");
        EstadoPedido[] estados = EstadoPedido.values();
        for (int i = 0; i < estados.length; i++) {
            System.out.printf("%d. %s\n", i + 1, estados[i]);
        }
        
        int index = InputUtils.leerEnteroEnRango("Estado: ", 1, estados.length) - 1;
        EstadoPedido estado = estados[index];
        
        List<Pedido> pedidos = pedidoService.obtenerPorEstado(estado);
        System.out.println("\n📦 PEDIDOS EN ESTADO " + estado + ": " + pedidos.size());
        for (Pedido p : pedidos) {
            System.out.println(p);
        }
        
        InputUtils.pausar();
    }

    private void asignarRepartidorAPedido() throws Exception {
        int pedidoId = InputUtils.leerEntero("ID del pedido: ");
        
        try {
            Pedido pedido = pedidoService.buscarPorId(pedidoId);
            
            if (pedido.getRepartidorId() != null) {
                System.out.println("\n⚠️  Este pedido ya tiene un repartidor asignado: ID " + pedido.getRepartidorId());
                if (!InputUtils.leerConfirmacion("¿Reasignar?")) {
                    return;
                }
            }
            
            List<Repartidor> disponibles = repartidorService.obtenerDisponibles();
            if (disponibles.isEmpty()) {
                System.out.println("\n❌ No hay repartidores disponibles");
                InputUtils.pausar();
                return;
            }
            
            System.out.println("\nREPARTIDORES DISPONIBLES:");
            for (int i = 0; i < disponibles.size(); i++) {
                Repartidor r = disponibles.get(i);
                System.out.printf("%d. %s - %s - Calificación: %.1f\n", 
                    i + 1, r.getNombre(), r.getTipoVehiculo(), r.getCalificacionPromedio());
            }
            
            int index = InputUtils.leerEnteroEnRango("Seleccione repartidor: ", 1, disponibles.size()) - 1;
            Repartidor repartidor = disponibles.get(index);
            
            pedidoService.asignarRepartidor(pedidoId, repartidor.getRepartidorId());
            System.out.println("\n✓ Repartidor asignado exitosamente");
            
        } catch (EntityNotFoundException | ValidationException | BusinessException e) {
            System.out.println("\n❌ Error: " + e.getMessage());
        }
        
        InputUtils.pausar();
    }

    private void mostrarReportes() {
        InputUtils.mostrarTitulo("REPORTES Y ESTADÍSTICAS");
        
        System.out.println("\n📊 ESTADÍSTICAS GENERALES:");
        System.out.println("Total usuarios: " + usuarioService.contarUsuarios());
        System.out.println("Total productos: " + productoService.contarProductos());
        System.out.println("Total proveedores: " + proveedorService.contarProveedores());
        System.out.println("Total repartidores: " + repartidorService.contarRepartidores());
        System.out.println("Total pedidos: " + pedidoService.contarPedidos());
        
        System.out.println("\n📦 PEDIDOS POR ESTADO:");
        for (EstadoPedido estado : EstadoPedido.values()) {
            System.out.printf("  %s: %d\n", estado, pedidoService.contarPorEstado(estado));
        }
        
        System.out.println("\n🏍️  REPARTIDORES POR ESTADO:");
        for (EstadoRepartidor estado : EstadoRepartidor.values()) {
            System.out.printf("  %s: %d\n", estado, repartidorService.contarPorEstado(estado));
        }
        
        System.out.println("\n💰 VENTAS:");
        double totalEntregados = pedidoService.calcularTotalVentasPorEstado(EstadoPedido.ENTREGADO);
        System.out.printf("  Total entregados: $%.2f\n", totalEntregados);
        
        InputUtils.pausar();
    }

    private void acercaDe() {
        InputUtils.mostrarTitulo("ACERCA DEL SISTEMA");
        System.out.println("Sistema de Gestión de Domicilios");
        System.out.println("Versión: 1.0.0");
        System.out.println("Desarrollado con Java 21");
        System.out.println("\n🏗️  ARQUITECTURA:");
        System.out.println("  - Arquitectura por capas orientada al dominio");
        System.out.println("  - Patrones: Singleton, Factory");
        System.out.println("  - Principios SOLID");
        System.out.println("\n✨ CARACTERÍSTICAS:");
        System.out.println("  - CRUD completo de todas las entidades");
        System.out.println("  - Validaciones de tipo");
        System.out.println("  - Enums para estados y categorías");
        System.out.println("  - ArrayList para relaciones entre clases");
        System.out.println("  - Persistencia en memoria mediante Repository Pattern");
        System.out.println("  - Manejo de excepciones personalizadas");
        InputUtils.pausar();
    }

    /**
     * Inicializa datos de prueba
     */
    private void inicializarDatosPrueba() {
        try {
            // Crear proveedores
            Proveedor p1 = proveedorService.registrarProveedor("McDonald's", "Juan Pérez", "3001234567", 
                "Calle 10 #20-30", "contacto@mcdonalds.com");
            Proveedor p2 = proveedorService.registrarProveedor("Domino's Pizza", "María García", "3007654321", 
                "Av. 5 #15-20", "info@dominos.com");
            
            // Crear productos
            productoService.crearProducto("Big Mac", 25000.0, "Hamburguesa doble con queso", 
                p1.getProveedoresId(), CategoriaProducto.COMIDA);
            productoService.crearProducto("Papas Fritas", 8000.0, "Papas fritas medianas", 
                p1.getProveedoresId(), CategoriaProducto.COMIDA);
            productoService.crearProducto("Pizza Pepperoni", 35000.0, "Pizza grande de pepperoni", 
                p2.getProveedoresId(), CategoriaProducto.COMIDA);
            productoService.crearProducto("Coca-Cola", 5000.0, "Gaseosa 500ml", 
                p1.getProveedoresId(), CategoriaProducto.BEBIDA);
            
            // Agregar stock a productos
            productoService.agregarStock(1, 50);
            productoService.agregarStock(2, 100);
            productoService.agregarStock(3, 30);
            productoService.agregarStock(4, 80);
            
            // Crear repartidores
            repartidorService.registrarRepartidor("Carlos Rodríguez", "ABC123", "pass123", 
                "RP001", TipoVehiculo.MOTO);
            repartidorService.registrarRepartidor("Ana Martínez", "XYZ789", "pass456", 
                "RP002", TipoVehiculo.BICICLETA);
            
            System.out.println("✓ Datos de prueba inicializados correctamente");
            
        } catch (Exception e) {
            System.out.println("⚠️  Error inicializando datos de prueba: " + e.getMessage());
        }
    }
}
