package domain.entities;

import domain.enums.EstadoRepartidor;
import domain.enums.TipoVehiculo;
import domain.exceptions.ValidationException;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Clase que representa un repartidor
 */
public class Repartidor {
    private Integer repartidorId;
    private String nombre;
    private String placa;
    private String contrasena;
    private String numeroPase;
    private String telefono;
    private TipoVehiculo tipoVehiculo;
    private EstadoRepartidor estado;
    private List<Pedido> pedidosAsignados;
    private List<Pedido> historialPedidos;
    private double calificacionPromedio;
    private int totalCalificaciones;

    // Constructor vacío
    public Repartidor() {
        this.pedidosAsignados = new ArrayList<>();
        this.historialPedidos = new ArrayList<>();
        this.estado = EstadoRepartidor.DESCONECTADO;
        this.calificacionPromedio = 0.0;
        this.totalCalificaciones = 0;
    }

    // Constructor completo
    public Repartidor(Integer repartidorId, String nombre, String placa, String contrasena, String numeroPase) 
            throws ValidationException {
        this();
        this.repartidorId = repartidorId;
        setNombre(nombre);
        setPlaca(placa);
        setContrasena(contrasena);
        setNumeroPase(numeroPase);
    }

    // Getters y Setters con validaciones
    public Integer getRepartidorId() {
        return repartidorId;
    }

    public void setRepartidorId(Integer repartidorId) throws ValidationException {
        if (repartidorId == null || repartidorId <= 0) {
            throw new ValidationException("El ID del repartidor debe ser un número positivo");
        }
        this.repartidorId = repartidorId;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) throws ValidationException {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new ValidationException("El nombre del repartidor no puede estar vacío");
        }
        if (nombre.length() < 3) {
            throw new ValidationException("El nombre debe tener al menos 3 caracteres");
        }
        this.nombre = nombre.trim();
    }

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) throws ValidationException {
        if (placa == null || placa.trim().isEmpty()) {
            throw new ValidationException("La placa no puede estar vacía");
        }
        // Validación básica de placa (letras y números)
        if (!placa.matches("[A-Z0-9]+")) {
            throw new ValidationException("La placa solo puede contener letras mayúsculas y números");
        }
        this.placa = placa.trim().toUpperCase();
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

    public String getNumeroPase() {
        return numeroPase;
    }

    public void setNumeroPase(String numeroPase) throws ValidationException {
        if (numeroPase == null || numeroPase.trim().isEmpty()) {
            throw new ValidationException("El número de pase no puede estar vacío");
        }
        this.numeroPase = numeroPase.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) throws ValidationException {
        if (telefono != null && !telefono.trim().isEmpty()) {
            if (!telefono.matches("[0-9\\s\\-()]+")) {
                throw new ValidationException("El formato del teléfono no es válido");
            }
            this.telefono = telefono.trim();
        } else {
            this.telefono = null;
        }
    }

    public TipoVehiculo getTipoVehiculo() {
        return tipoVehiculo;
    }

    public void setTipoVehiculo(TipoVehiculo tipoVehiculo) {
        this.tipoVehiculo = tipoVehiculo;
    }

    public EstadoRepartidor getEstado() {
        return estado;
    }

    public void setEstado(EstadoRepartidor estado) {
        this.estado = estado;
    }

    public List<Pedido> getPedidosAsignados() {
        return new ArrayList<>(pedidosAsignados);
    }

    public void asignarPedido(Pedido pedido) throws ValidationException {
        if (pedido == null) {
            throw new ValidationException("El pedido no puede ser nulo");
        }
        if (this.estado != EstadoRepartidor.DISPONIBLE) {
            throw new ValidationException("El repartidor no está disponible para asignación");
        }
        this.pedidosAsignados.add(pedido);
        this.estado = EstadoRepartidor.OCUPADO;
    }

    public void completarPedido(Pedido pedido) throws ValidationException {
        if (pedido == null) {
            throw new ValidationException("El pedido no puede ser nulo");
        }
        if (!this.pedidosAsignados.contains(pedido)) {
            throw new ValidationException("El pedido no está asignado a este repartidor");
        }
        this.pedidosAsignados.remove(pedido);
        this.historialPedidos.add(pedido);
        
        // Si no tiene más pedidos, cambiar a disponible
        if (this.pedidosAsignados.isEmpty()) {
            this.estado = EstadoRepartidor.DISPONIBLE;
        }
    }

    public List<Pedido> getHistorialPedidos() {
        return new ArrayList<>(historialPedidos);
    }

    public int getCantidadPedidosCompletados() {
        return historialPedidos.size();
    }

    public int getCantidadPedidosActivos() {
        return pedidosAsignados.size();
    }

    public double getCalificacionPromedio() {
        return calificacionPromedio;
    }

    public int getTotalCalificaciones() {
        return totalCalificaciones;
    }

    /**
     * Agrega una calificación y recalcula el promedio
     */
    public void agregarCalificacion(double calificacion) throws ValidationException {
        if (calificacion < 1 || calificacion > 5) {
            throw new ValidationException("La calificación debe estar entre 1 y 5");
        }
        double totalPuntos = this.calificacionPromedio * this.totalCalificaciones;
        this.totalCalificaciones++;
        this.calificacionPromedio = (totalPuntos + calificacion) / this.totalCalificaciones;
        this.calificacionPromedio = Math.round(this.calificacionPromedio * 10.0) / 10.0;
    }

    /**
     * Calcula el tiempo estimado de entrega en minutos basado en la distancia y tipo de vehículo
     */
    public int calcularTiempoEstimado(double distanciaKm) throws ValidationException {
        if (this.tipoVehiculo == null) {
            throw new ValidationException("El repartidor no tiene un vehículo asignado");
        }
        if (distanciaKm < 0) {
            throw new ValidationException("La distancia no puede ser negativa");
        }
        
        double velocidad = this.tipoVehiculo.getVelocidadPromedio();
        double tiempoHoras = distanciaKm / velocidad;
        int tiempoMinutos = (int) Math.ceil(tiempoHoras * 60);
        
        // Agregar tiempo base de preparación (5 minutos)
        return tiempoMinutos + 5;
    }

    /**
     * Métodos para cambiar el estado del repartidor
     */
    public void conectar() {
        this.estado = EstadoRepartidor.DISPONIBLE;
    }

    public void desconectar() {
        this.estado = EstadoRepartidor.DESCONECTADO;
    }

    public void tomarPausa() {
        if (this.pedidosAsignados.isEmpty()) {
            this.estado = EstadoRepartidor.EN_PAUSA;
        }
    }

    public void reanudar() {
        if (this.estado == EstadoRepartidor.EN_PAUSA) {
            this.estado = EstadoRepartidor.DISPONIBLE;
        }
    }

    /**
     * Verifica si el repartidor está disponible
     */
    public boolean estaDisponible() {
        return this.estado == EstadoRepartidor.DISPONIBLE;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Repartidor that = (Repartidor) o;
        return Objects.equals(repartidorId, that.repartidorId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(repartidorId);
    }

    @Override
    public String toString() {
        return "Repartidor{" +
                "repartidorId=" + repartidorId +
                ", nombre='" + nombre + '\'' +
                ", placa='" + placa + '\'' +
                ", estado=" + estado +
                ", vehiculo=" + (tipoVehiculo != null ? tipoVehiculo.name() : "SIN_ASIGNAR") +
                ", calificacion=" + calificacionPromedio +
                ", pedidosActivos=" + pedidosAsignados.size() +
                ", pedidosCompletados=" + historialPedidos.size() +
                '}';
    }
}
