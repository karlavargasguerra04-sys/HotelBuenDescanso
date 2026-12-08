package duoc.hotel.model;

public abstract class Reserva {
    private final String codigo;
    private final Huesped huesped;
    private int fechaInicio;
    private int noches;
    private int personas;

    protected Reserva(String codigo, Huesped huesped, int fechaInicio, int noches) {
        this.Huesped(huesped);
        setFechaInicio(fechaInicio);
        setNoches(noches);

    }
}
