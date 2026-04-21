package domain.entities;

import domain.exceptions.ValidationException;

import java.util.Objects;

/**
 * Clase que representa una dirección de entrega
 */
public class Direccion {
    private Integer idDireccion;
    private Integer idUsuario;
    private String direccion;
    private String ciudad;
    private String barrio;
    private String referencias;
    private Double latitud;
    private Double longitud;

    // Constructor vacío
    public Direccion() {
    }

    // Constructor completo
    public Direccion(Integer idDireccion, Integer idUsuario, String direccion, String ciudad, String barrio) 
            throws ValidationException {
        this.idDireccion = idDireccion;
        setIdUsuario(idUsuario);
        setDireccion(direccion);
        setCiudad(ciudad);
        setBarrio(barrio);
    }

    // Getters y Setters con validaciones
    public Integer getIdDireccion() {
        return idDireccion;
    }

    public void setIdDireccion(Integer idDireccion) throws ValidationException {
        if (idDireccion == null || idDireccion <= 0) {
            throw new ValidationException("El ID de la dirección debe ser un número positivo");
        }
        this.idDireccion = idDireccion;
    }

    public Integer getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Integer idUsuario) throws ValidationException {
        if (idUsuario == null || idUsuario <= 0) {
            throw new ValidationException("El ID del usuario debe ser un número positivo");
        }
        this.idUsuario = idUsuario;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) throws ValidationException {
        if (direccion == null || direccion.trim().isEmpty()) {
            throw new ValidationException("La dirección no puede estar vacía");
        }
        if (direccion.length() < 10) {
            throw new ValidationException("La dirección debe tener al menos 10 caracteres");
        }
        this.direccion = direccion.trim();
    }

    public String getCiudad() {
        return ciudad;
    }

    public void setCiudad(String ciudad) throws ValidationException {
        if (ciudad == null || ciudad.trim().isEmpty()) {
            throw new ValidationException("La ciudad no puede estar vacía");
        }
        this.ciudad = ciudad.trim();
    }

    public String getBarrio() {
        return barrio;
    }

    public void setBarrio(String barrio) throws ValidationException {
        if (barrio == null || barrio.trim().isEmpty()) {
            throw new ValidationException("El barrio no puede estar vacío");
        }
        this.barrio = barrio.trim();
    }

    public String getReferencias() {
        return referencias;
    }

    public void setReferencias(String referencias) {
        this.referencias = referencias != null ? referencias.trim() : null;
    }

    public Double getLatitud() {
        return latitud;
    }

    public void setLatitud(Double latitud) throws ValidationException {
        if (latitud != null && (latitud < -90 || latitud > 90)) {
            throw new ValidationException("La latitud debe estar entre -90 y 90");
        }
        this.latitud = latitud;
    }

    public Double getLongitud() {
        return longitud;
    }

    public void setLongitud(Double longitud) throws ValidationException {
        if (longitud != null && (longitud < -180 || longitud > 180)) {
            throw new ValidationException("La longitud debe estar entre -180 y 180");
        }
        this.longitud = longitud;
    }

    /**
     * Método para obtener la dirección completa formateada
     */
    public String getDireccionCompleta() {
        StringBuilder sb = new StringBuilder();
        sb.append(direccion);
        if (barrio != null) {
            sb.append(", ").append(barrio);
        }
        if (ciudad != null) {
            sb.append(", ").append(ciudad);
        }
        if (referencias != null && !referencias.isEmpty()) {
            sb.append(" (").append(referencias).append(")");
        }
        return sb.toString();
    }

    /**
     * Calcula la distancia aproximada entre dos direcciones usando coordenadas
     * Retorna la distancia en kilómetros usando la fórmula de Haversine
     */
    public double calcularDistancia(Direccion otraDireccion) {
        if (this.latitud == null || this.longitud == null || 
            otraDireccion.latitud == null || otraDireccion.longitud == null) {
            return 0.0;
        }

        final int RADIO_TIERRA_KM = 6371;
        
        double lat1Rad = Math.toRadians(this.latitud);
        double lat2Rad = Math.toRadians(otraDireccion.latitud);
        double deltaLat = Math.toRadians(otraDireccion.latitud - this.latitud);
        double deltaLon = Math.toRadians(otraDireccion.longitud - this.longitud);

        double a = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2) +
                   Math.cos(lat1Rad) * Math.cos(lat2Rad) *
                   Math.sin(deltaLon / 2) * Math.sin(deltaLon / 2);
        
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        return RADIO_TIERRA_KM * c;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Direccion direccion = (Direccion) o;
        return Objects.equals(idDireccion, direccion.idDireccion);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idDireccion);
    }

    @Override
    public String toString() {
        return "Direccion{" +
                "idDireccion=" + idDireccion +
                ", direccion='" + getDireccionCompleta() + '\'' +
                '}';
    }
}
