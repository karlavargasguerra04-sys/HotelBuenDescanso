package duoc.hotel.model;

import java.time.LocalDate;

public class Standard extends Reserva {

    public static final String TIPO= "Standard";
    private static final String PREFIJO= "ST";
    private static final int CAPACIDAD = 2;
    private static final double PRECIO_NOCHE= 30000;
    private static final double RECARGO= 0.15;

    private boolean wifi;
    private boolean televisor;

    public Standard(String codigo, String rutHuesped, LocalDate fechaInicio,
                    int noches, int personas, boolean wifi, boolean televisor) {
        super(codigo, rutHuesped, fechaInicio, noches, personas);
        this.wifi = wifi;
        this.televisor = televisor;
    }
    public boolean isWifi() {
        return wifi;
    }
    public void setWifi(boolean wifi) {
        this.wifi = wifi;
    }
    public boolean isTelevisor() {
        return televisor;
    }
    public void setTelevisor(boolean televisor) {
        this.televisor = televisor;
    }
    @Override
    public String getTipo() {
        return TIPO;
    }
    @Override
    public String getPrefijoCodigo(){
        return PREFIJO;
    }
    @Override
    public int getCapacidadMaxima(){
        return CAPACIDAD;
    }
    @Override
    public double calcularCostoEstadia(){
        double costo= PRECIO_NOCHE * getNoches();
        if (wifi){
            costo += costo * RECARGO;
        }
        return costo;
    }
}
