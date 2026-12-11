package cl.duoc.motorsur.model;

import java.time.LocalDate;

public class Camion extends Vehiculo {

    private double capacidadToneladas;
    private int cantidadEjes;

    public Camion() {
        setTipoVehiculo("CAMION");
    }

    public Camion(String patente, String marca, String modelo, int anio,
                  String estado, Propietario propietario, LocalDate fechaIngreso,
                  double capacidadToneladas, int cantidadEjes) {
        super(patente, marca, modelo, anio, "CAMION", estado, propietario, fechaIngreso);
        this.capacidadToneladas = capacidadToneladas;
        this.cantidadEjes = cantidadEjes;
    }

    @Override
    public String getDetalleEspecifico() {
        return capacidadToneladas + " ton | " + cantidadEjes + " ejes";
    }

    public double getCapacidadToneladas() {
        return capacidadToneladas;
    }

    public void setCapacidadToneladas(double capacidadToneladas) {
        this.capacidadToneladas = capacidadToneladas;
    }

    public int getCantidadEjes() {
        return cantidadEjes;
    }

    public void setCantidadEjes(int cantidadEjes) {
        this.cantidadEjes = cantidadEjes;
    }
}