package duoc.hotel.model;

import java.time.LocalDate;

public class Superior extends Reserva{

    public static final String TIPO= "Superior";
    public static final String SOFA_CAMA= "Sofá cama";
    public static final String NORMAL= "Normal";
    private static final String PREFIJO= "SU";
    private static  final int CAPACIDAD= 2;
    private static final double PRECIO_NOCHE= 40000;
    private static final double RECARGO= 0.10;

    private boolean banera;
    private String salaEstar;

    public Superior(String codigo, String rutHuesped, LocalDate fechaInicio,
                    int noches, int personas, boolean banera, String salaEstar) {
        super(codigo, rutHuesped, fechaInicio, noches, personas);
        this.banera = banera;
        setSalaEstar(salaEstar);
    }
    public boolean isBanera() {
        return banera;
    }
    public void setBanera(boolean banera) {
        this.banera = banera;
    }
    public String getSalaEstar() {
        return salaEstar;
    }
    public void setSalaEstar(String salaEstar) {
        if (!SOFA_CAMA.equals(salaEstar) && !NORMAL.equals(salaEstar)) {
            throw new IllegalArgumentException("La sala de estar debe ser sofá cama o Normal");
        }
        this.salaEstar = salaEstar;
    }
    @Override
    public String getTipo() {
        return TIPO;
    }
    @Override
    public String getPrefijoCodigo() {
        return PREFIJO;
    }
    @Override
    public int getCapacidadMaxima(){
        return CAPACIDAD;
    }
    @Override
    public double calcularCostoEstadia(){
        double costo = PRECIO_NOCHE * getNoches();
        if (SOFA_CAMA.equals(salaEstar())){
            costo += costo * RECARGO;
        }
        return costo;
    }
}
