package cl.duoc.motorsur.model;

import java.time.LocalDate;

public abstract class Vehiculo {

    private String patente;
    private String marca;
    private String modelo;
    private int anio;
    private String tipoVehiculo;
    private String estado;
    private Propietario propietario;
    private LocalDate fechaIngreso;

    public Vehiculo() {
    }

    public Vehiculo(String patente, String marca, String modelo, int anio,
                    String tipoVehiculo, String estado,
                    Propietario propietario, LocalDate fechaIngreso) {
        this.patente = patente;
        this.marca = marca;
        this.modelo = modelo;
        this.anio = anio;
        this.tipoVehiculo = tipoVehiculo;
        this.estado = estado;
        this.propietario = propietario;
        this.fechaIngreso = fechaIngreso;
    }

    public abstract String getDetalleEspecifico();

    public String getPatente() {
        return patente;
    }

    public void setPatente(String patente) {
        this.patente = patente;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public int getAnio() {
        return anio;
    }

    public void setAnio(int anio) {
        this.anio = anio;
    }

    public String getTipoVehiculo() {
        return tipoVehiculo;
    }

    public void setTipoVehiculo(String tipoVehiculo) {
        this.tipoVehiculo = tipoVehiculo;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Propietario getPropietario() {
        return propietario;
    }

    public void setPropietario(Propietario propietario) {
        this.propietario = propietario;
    }

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    public void setFechaIngreso(LocalDate fechaIngreso) {
        this.fechaIngreso = fechaIngreso;
    }

    public String getNombrePropietario() {
        return propietario != null ? propietario.getNombre() : "";
    }

    public String getRutPropietario() {
        return propietario != null ? propietario.getRut() : "";
    }
}