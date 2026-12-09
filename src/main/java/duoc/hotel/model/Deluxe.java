package duoc.hotel.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Locale;

public class Deluxe extends Reserva implements AccesoGimnasio{

    public static final String TIPO= "Deluxe";
    private static final String PREFIJO= "DE";
    private static  final int CAPACIDAD= 2;
    private static final double PRECIO_NOCHE= 50000;
    private static final double RECARGO= 0.20;

    private  static double MAX_HORAS= 2;
    private  static double MIN_HORAS_PEDIDO= 0.5;
    private  static Locale LOCALE_CL= Locale.forLanguageTag("es-CL");

    private boolean minibar;
    private boolean terrazaPrivada;
    private double horasGimnasio;

    public Deluxe(String codigo, String rutHuesped, LocalDate fechaInicio,
                    int noches, int personas, boolean minibar, boolean terrazaPrivada) {
        super(codigo, rutHuesped, fechaInicio, noches, personas);
        this.minibar = minibar;
        this.terrazaPrivada = terrazaPrivada;
        this.horasGimnasio = 0;
    }
    public boolean isMinibar() {
        return minibar;
    }
    public void setMinibar(boolean minibar) {
        this.minibar = minibar;
    }
    public boolean isTerrazaPrivada() {
        return terrazaPrivada;
    }
    public void setTerrazaPrivada(boolean terrazaPrivada) {
        this.terrazaPrivada = terrazaPrivada;
    }
    public double getHorasGimnasio() {
        return horasGimnasio;
    }
    public void setHorasGimnasio(double horasGimnasio) {
        if (horasGimnasio < 0 || horasGimnasio > MAX_HORAS) {
            throw new IllegalArgumentException("las horas de Gimnasio deben estar entre 0 y 2");
        }
        this.horasGimnasio = horasGimnasio;
    }
    @Override
    public void solicitarHoras(double horas){
        if (horas < MIN_HORAS_PEDIDO || horas > MAX_HORAS) {
            throw new IllegalArgumentException("Cada pedido de horas debe ser de 0.5 a 2 horas");
        }
        if (horasGimnasio + horas > MAX_HORAS) {
            throw new IllegalArgumentException("No se puede pedir esa cantidad: la reserva ya se usó"
                    + formatear(horasGimnasio) + "horas y el maximo es de 2 horas");
        }
        horasGimnasio += horas;
    }
    @Override
    public String consultarDisponibilidad() {
        double restantes = MAX_HORAS - horasGimnasio;
        if (restantes < 0) {
            return "Disponible: le quedan " + formatear(restantes) + "horas";
        }
        return "No disponible: ya uso sus 2 horas";
    }
    private String formatear(double horas) {
        return String.format(LOCALE_CL, "%.1f", horas);
    }
    @Override
    public String getTipo(){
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
        double costo = PRECIO_NOCHE * getNoches();
        if(terrazaPrivada){
            costo += costo * RECARGO;
        }
        return costo;
    }
}
