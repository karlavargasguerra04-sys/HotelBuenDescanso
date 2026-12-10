package duoc.hotel.model;

import java.util.List;

public class Huesped {

    public static final int MAX_RESERVAS=6;

    public static final List<String> NACIONALIDADES= List.of(
            "Chilena","Argentina","Peruana","Boliviana","Colombiana","Brasileña",
            "Uruguaya","Paraguaya","Ecuatoriana","Venezolana");

    private final String rut;
    private String nombreCompleto;
    private String nacionalidad;

    public Huesped(String rut, String nombreCompleto, String nacionalidad) {
        this.rut=validarRut(rut);
        setNombreCompleto(nombreCompleto);
        setNacionalidad(nacionalidad);
    }

    public static String validarRut(String rut){
        if (rut == null || rut.isBlank()){
            throw new IllegalArgumentException("El rut no puede estar vacio");
        }
        String limpio = rut.trim();
        if(!limpio.matches("\\d{2}\\.\\d{3}\\.\\d{3}")){
            throw new IllegalArgumentException("El rut debe tener 8 digitos con puntos, sin guion ni digito verificador.");
        }
        return limpio;
    }
    public String getRut() {
        return rut;
    }
    public String getNombreCompleto() {
        return nombreCompleto;
    }
    public void setNombreCompleto(String nombreCompleto) {
        if(nombreCompleto==null || nombreCompleto.isBlank()){
            throw new IllegalArgumentException("El nombre no puede estar vacio");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }
    public String getNacionalidad() {
        return nacionalidad;
    }
    public void setNacionalidad(String nacionalidad) {
        if (nacionalidad==null || !NACIONALIDADES.contains(nacionalidad)){
            throw new IllegalArgumentException("La nacionalidad debe ser una de la lista de los 10 paises");
        }
        this.nacionalidad = nacionalidad;
    }
}
