package duoc.hotel.model;

public class Huesped {
    private String rut;
    private String nombreCompleto;
    private String nacionalidad;

    public Huesped(String rut, String nombreCompleto, String nacionalidad) {
        if(rut==null || !rut.trim().matches("\\d{2}\\.\\d{3}\\d{3}")){
            throw new IllegalArgumentException("El Rut: debe tener 8 digitos con puntos y sin guión ni digito verificador.");
        }
        this.rut=rut.trim();
        setNombreCompleto(nombreCompleto);
        setNacionalidad(nacionalidad);
    }
}
