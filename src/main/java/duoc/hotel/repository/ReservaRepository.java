package duoc.hotel.repository;

import duoc.hotel.dao.PersistenciaException;
import duoc.hotel.dao.ReservaDao;
import duoc.hotel.model.Huesped;
import duoc.hotel.model.Reserva;

import java.util.ArrayList;
import java.util.List;

public class ReservaRepository {

    private final ReservaDao dao;
    private final List<Reserva> reservas = new ArrayList<>();

    public ReservaRepository(ReservaDao dao) {
        this.dao = dao;
    }

    public void cargar() throws PersistenciaException {
        List<Reserva> recuperadas = dao.obtenerTodos();
        reservas.clear();
        reservas.addAll(recuperadas);
    }

    public List<Reserva> listar() {
        return List.copyOf(reservas);
    }

    public void registrar(Reserva reserva) throws PersistenciaException {
        if (reserva == null) {
            throw new IllegalArgumentException("Debe indicar una reserva válida.");
        }
        for (Reserva existente : reservas) {
            if (existente.getCodigo().equalsIgnoreCase(reserva.getCodigo())) {
                throw new IllegalArgumentException("El código " + reserva.getCodigo()
                        + " ya está registrado.");
            }
        }

        int cantidad = dao.contarPorHuesped(reserva.getRutHuesped());

        if (cantidad >= Huesped.MAX_RESERVAS) {
            throw new IllegalArgumentException("El huésped no puede tener más de 6 reservas.");
        }

        dao.insertar(reserva, reserva.getHuesped());
        reservas.add(reserva);
    }

    public void eliminar(Reserva reserva) throws PersistenciaException {
        if (reserva == null) {
            throw new IllegalArgumentException("Seleccione una reserva para eliminar.");
        }
        if (!reservas.contains(reserva)) {
            throw new IllegalArgumentException("La reserva ya no existe en la lista.");
        }
        dao.eliminar(reserva.getCodigo());
        reservas.remove(reserva);
    }

    public void actualizar(Reserva seleccionada, Reserva editada) throws PersistenciaException {
        if (seleccionada == null || !reservas.contains(seleccionada)) {
            throw new IllegalArgumentException("Seleccione una reserva para actualizar.");
        }
        if (editada == null) {
            throw new IllegalArgumentException("Debe de indicar los datos de la reserva.");
        }

        if(!seleccionada.getCodigo().equals(editada.getCodigo())){
            throw new IllegalArgumentException("No se puede modificar el código.");
        }

        if(!seleccionada.getRutHuesped().equals(editada.getRutHuesped())) {
            int cantidad = dao.contarPorHuesped(editada.getRutHuesped());
            if (cantidad >= Huesped.MAX_RESERVAS){
                throw new IllegalArgumentException("El huésped alcanzo el límite de reservas (6).");
            }
        }
        dao.actualizar(editada,editada.getHuesped());
        cargar();
    }
}
