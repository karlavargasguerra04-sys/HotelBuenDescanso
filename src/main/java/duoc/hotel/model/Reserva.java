package duoc.hotel.model;

import java.time.LocalDate;

public abstract class Reserva {

    public static final String ESTADO_SOLICITADA ="Solicitada";
    public static final String ESTADO_EN_CURSO ="En curso";
    public static final String ESTADO_FINALIZADA ="Finalizada";

    private int id;
    private final String codigo;
    private Huesped huesped;
    private LocalDate fechaInicio;
    private int noches;
    private int personas;
    private String estado;

    protected Reserva(String codigo, Huesped huesped,
                      LocalDate fechaInicio, int noches, int personas) {
        this.codigo = validarCodigo(codigo);
        setHuesped(huesped);
        setFechaInicio(fechaInicio);
        setNoches(noches);
        setPersonas(personas);
        this.estado = ESTADO_SOLICITADA;
    }

    private String validarCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El codigo no puede estar vacio");
        }
        String limpio = codigo.trim().toUpperCase();
        if (!limpio.matches("[A-Z]{2}\\d{3}")) {
            throw new IllegalArgumentException("El codigo debe tener dos letras y 3 numeros(Ejemplo: " + getPrefijoCodigo() + "333)");
        }
        if (!limpio.startsWith(getPrefijoCodigo())) {
            throw new IllegalArgumentException("El codigo de una reserva " + getTipo() + " debe empezar con " + getPrefijoCodigo());
        }
        return limpio;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El id no puede ser un numero negativo");
        }
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public Huesped getHuesped() {
        return huesped;
    }

    public String getRutHuesped() {
        return huesped.getRut();
    }

    public void setHuesped(Huesped huesped) {
        if (huesped == null) {
            throw new IllegalArgumentException(
                    "Debe indicar un huésped");
        }
        this.huesped = huesped;
    }

    public void setHuesped(String rut, String nombreCompleto,
                           String nacionalidad) {
        setHuesped(new Huesped(rut, nombreCompleto, nacionalidad));
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        if(fechaInicio == null) {
            throw new IllegalArgumentException("La fecha de inicio no puede estar vacío");
        }
        this.fechaInicio = fechaInicio;
    }

    public int getNoches() {
        return noches;
    }

    public void setNoches(int noches) {
        if (noches < 1 || noches > 30) {
            throw new IllegalArgumentException("La cantidad de noches debe estar entre 1 y 30");
        }
        this.noches = noches;
    }

    public int getPersonas() {
        return personas;
    }

    public void setPersonas(int personas) {
        if (personas < 1 || personas > 4) {
            throw new IllegalArgumentException("La cantidad de personas debe estar entre 1 y 4");
        }
        this.personas = personas;
    }

    public String getEstado() {
        return estado;
    }
    public void setEstado(String estado) {
        if (!ESTADO_SOLICITADA.equals(estado) && !ESTADO_EN_CURSO.equals(estado) && !ESTADO_FINALIZADA.equals(estado)) {
            throw new IllegalArgumentException("Estado no válido: " + estado);
        }
        this.estado = estado;
    }
    public void avanzarEstado() {
        if (ESTADO_SOLICITADA.equals(estado)) {
            estado = ESTADO_EN_CURSO;
        }else if (ESTADO_EN_CURSO.equals(estado)) {
            estado = ESTADO_FINALIZADA;
        }else{
            throw new IllegalStateException("Reserva finalizada, fin del proceso");
        }
    }

    public abstract String getTipo();
    public abstract String getPrefijoCodigo();
    public abstract double calcularCostoEstadia();
}
