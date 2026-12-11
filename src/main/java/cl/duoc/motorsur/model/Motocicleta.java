package cl.duoc.motorsur.model;

import java.time.LocalDate;

public class Motocicleta extends Vehiculo {

    private int cilindrada;
    private String tipoMoto;

    public Motocicleta() {
        setTipoVehiculo("MOTOCICLETA");
    }

    public Motocicleta(String patente, String marca, String modelo, int anio,
                       String estado, Propietario propietario, LocalDate fechaIngreso,
                       int cilindrada, String tipoMoto) {
        super(patente, marca, modelo, anio, "MOTOCICLETA", estado, propietario, fechaIngreso);
        this.cilindrada = cilindrada;
        this.tipoMoto = tipoMoto;
    }

    @Override
    public String getDetalleEspecifico() {
        return cilindrada + " cc | " + tipoMoto;
    }

    public int getCilindrada() {
        return cilindrada;
    }

    public void setCilindrada(int cilindrada) {
        this.cilindrada = cilindrada;
    }

    public String getTipoMoto() {
        return tipoMoto;
    }

    public void setTipoMoto(String tipoMoto) {
        this.tipoMoto = tipoMoto;
    }
}