package duoc.hotel.dao;

import duoc.hotel.model.Huesped;
import duoc.hotel.model.Reserva;

import java.util.List;

public interface ReservaDao {

    List<Reserva> obtenerTodos() throws PersistenciaException;

    void insertar(Reserva reserva, Huesped huesped) throws PersistenciaException;

    void actualizar(Reserva reserva, Huesped huesped) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;

    int contarPorHuesped(String rutHuesped) throws PersistenciaException;

    List<Huesped> obtenerHuespedes() throws PersistenciaException;

}
