package duoc.hotelBuenDescanso.model;

public abstract class Reserva {

    private int fecha_inicio;
    private int cantidad_noches;
    private int cantidad_personas;


    //region CONSTRUCTOR
    public Reserva(int fecha_inicio, int cantidad_noches, int cantidad_personas) {
        this.fecha_inicio = fecha_inicio;
        this.cantidad_noches = cantidad_noches;
        this.cantidad_personas = cantidad_personas;
    }
    //endregion

    //region GETTERS
    public int getFecha_inicio() { return fecha_inicio; }

    public int getCantidad_noches() { return cantidad_noches; }

    public int getCantidad_personas() { return cantidad_personas; }
    //endregion

    //region SETTERS
    public void setFecha_inicio(int fecha_inicio) { this.fecha_inicio = fecha_inicio; }

    public void setCantidad_noches(int cantidad_noches) { this.cantidad_noches = cantidad_noches; }

    public void setCantidad_personas(int cantidad_personas) { this.cantidad_personas = cantidad_personas; }
    //endregion


}
