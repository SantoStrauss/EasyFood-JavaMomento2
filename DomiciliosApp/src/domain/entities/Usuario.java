package domain.entities;

import domain.exceptions.ValidationException;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Clase que representa un usuario del sistema
 */
public class Usuario {
    private Integer usuariosId;
    private String nombre;
    private String email;
    private String direccion;
    private String contrasena;
    private List<Direccion> direcciones;
    private List<Pedido> historialPedidos;

    // Constructor vacío
    public Usuario() {
        this.direcciones = new ArrayList<>();
        this.historialPedidos = new ArrayList<>();
    }

    // Constructor completo
    public Usuario(Integer usuariosId, String nombre, String email, String direccion, String contrasena) 
            throws ValidationException {
        this();
        this.usuariosId = usuariosId;
        setNombre(nombre);
        setEmail(email);
        setDireccion(direccion);
        setContrasena(contrasena);
    }

    // Getters y Setters con validaciones
    public Integer getUsuariosId() {
        return usuariosId;
    }

    public void setUsuariosId(Integer usuariosId) throws ValidationException {
        if (usuariosId == null || usuariosId <= 0) {
            throw new ValidationException("El ID del usuario debe ser un número positivo");
        }
        this.usuariosId = usuariosId;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) throws ValidationException {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new ValidationException("El nombre del usuario no puede estar vacío");
        }
        if (nombre.length() < 3) {
            throw new ValidationException("El nombre debe tener al menos 3 caracteres");
        }
        this.nombre = nombre.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) throws ValidationException {
        if (email == null || email.trim().isEmpty()) {
            throw new ValidationException("El email no puede estar vacío");
        }
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new ValidationException("El formato del email no es válido");
        }
        this.email = email.trim().toLowerCase();
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) throws ValidationException {
        if (direccion == null || direccion.trim().isEmpty()) {
            throw new ValidationException("La dirección no puede estar vacía");
        }
        this.direccion = direccion.trim();
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) throws ValidationException {
        if (contrasena == null || contrasena.isEmpty()) {
            throw new ValidationException("La contraseña no puede estar vacía");
        }
        if (contrasena.length() < 6) {
            throw new ValidationException("La contraseña debe tener al menos 6 caracteres");
        }
        this.contrasena = contrasena;
    }

    public List<Direccion> getDirecciones() {
        return new ArrayList<>(direcciones);
    }

    public void agregarDireccion(Direccion direccion) throws ValidationException {
        if (direccion == null) {
            throw new ValidationException("La dirección no puede ser nula");
        }
        this.direcciones.add(direccion);
    }

    public void eliminarDireccion(Direccion direccion) {
        this.direcciones.remove(direccion);
    }

    public List<Pedido> getHistorialPedidos() {
        return new ArrayList<>(historialPedidos);
    }

    public void agregarPedido(Pedido pedido) throws ValidationException {
        if (pedido == null) {
            throw new ValidationException("El pedido no puede ser nulo");
        }
        this.historialPedidos.add(pedido);
    }

    public int getCantidadPedidos() {
        return historialPedidos.size();
    }

    public double getGastoTotal() {
        return historialPedidos.stream()
                .mapToDouble(Pedido::getTotal)
                .sum();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Usuario usuario = (Usuario) o;
        return Objects.equals(usuariosId, usuario.usuariosId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(usuariosId);
    }

    @Override
    public String toString() {
        return "Usuario{" +
                "usuariosId=" + usuariosId +
                ", nombre='" + nombre + '\'' +
                ", email='" + email + '\'' +
                ", direccion='" + direccion + '\'' +
                ", totalPedidos=" + historialPedidos.size() +
                '}';
    }
}
