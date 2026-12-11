package cl.duoc.motorsur.model;

import java.time.LocalDate;

public class Auto extends Vehiculo {

    private int cantidadPuertas;
    private String tipoCombustible;

    public Auto() {
        setTipoVehiculo("AUTO");
    }

    public Auto(String patente, String marca, String modelo, int anio,
                String estado, Propietario propietario, LocalDate fechaIngreso,
                int cantidadPuertas, String tipoCombustible) {
        super(patente, marca, modelo, anio, "AUTO", estado, propietario, fechaIngreso);
        this.cantidadPuertas = cantidadPuertas;
        this.tipoCombustible = tipoCombustible;
    }

    @Override
    public String getDetalleEspecifico() {
        return cantidadPuertas + " puertas | " + tipoCombustible;
    }

    public int getCantidadPuertas() {
        return cantidadPuertas;
    }

    public void setCantidadPuertas(int cantidadPuertas) {
        this.cantidadPuertas = cantidadPuertas;
    }

    public String getTipoCombustible() {
        return tipoCombustible;
    }

    public void setTipoCombustible(String tipoCombustible) {
        this.tipoCombustible = tipoCombustible;
    }
}