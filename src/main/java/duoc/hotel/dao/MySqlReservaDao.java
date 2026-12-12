package duoc.hotel.dao;

import duoc.hotel.conexion.ConexionBD;
import duoc.hotel.model.*;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MySqlReservaDao implements ReservaDao {

    private static final int ERROR_DUPLICADO = 1062;

    private static final String SQL_OBTENER_TODOS = """
        SELECT codigo, r.rut_huesped, h.nombre_huesped,
               h.nacionalidad, tipo_habitacion, fecha_inicio,
               noches, personas, estado, wifi, televisor,
               banera, sofa_cama, minibar, terraza_privada,
               horas_gimnasio
        FROM reservas r
        JOIN huespedes h ON h.rut_huesped = r.rut_huesped
        ORDER BY codigo
        """;

    private static final String SQL_INSERTAR = """
        INSERT INTO reservas
            (rut_huesped, fecha_inicio, noches, personas,
             estado, wifi, televisor, banera, sofa_cama,
             minibar, terraza_privada, horas_gimnasio,
             tipo_habitacion, codigo)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

    private static final String SQL_ACTUALIZAR = """
        UPDATE reservas
        SET rut_huesped = ?, fecha_inicio = ?, noches = ?,
            personas = ?, estado = ?, wifi = ?, televisor = ?,
            banera = ?, sofa_cama = ?, minibar = ?,
            terraza_privada = ?, horas_gimnasio = ?,
            tipo_habitacion = ?
        WHERE codigo = ?
        """;

    private static final String SQL_ELIMINAR= "DELETE FROM reservas WHERE codigo= ?";

    private static final String SQL_CONTAR_POR_HUESPED= "SELECT COUNT(*) FROM reservas WHERE rut_huesped= ?";

    private static final String SQL_OBTENER_HUESPEDES = """
        SELECT rut_huesped, nombre_huesped, nacionalidad
        FROM huespedes
        ORDER BY nombre_huesped
        """;

    private static final String SQL_BUSCAR_HUESPED =
            "SELECT rut_huesped FROM huespedes WHERE rut_huesped = ?";

    private static final String SQL_REGISTRAR_HUESPED = """
        INSERT INTO huespedes
            (rut_huesped, nombre_huesped, nacionalidad)
        VALUES (?, ?, ?)
        """;

    private static final String SQL_EDITAR_HUESPED = """
        UPDATE huespedes
        SET nombre_huesped = ?, nacionalidad = ?
        WHERE rut_huesped = ?
        """;

    @Override
    public List<Reserva> obtenerTodos() throws PersistenciaException {
        List<Reserva> reservas = new ArrayList<>();
        
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_OBTENER_TODOS);
             ResultSet resultados = sentencia.executeQuery()) {

            while (resultados.next()) {
                String codigo = resultados.getString("codigo");
                Huesped huesped = new Huesped(
                        resultados.getString("rut_huesped"),
                        resultados.getString("nombre_huesped"),
                        resultados.getString("nacionalidad")
                );
                String tipo = resultados.getString("tipo_habitacion");
                LocalDate fechaInicio = resultados.getDate("fecha_inicio").toLocalDate();
                int noches = resultados.getInt("noches");
                int personas = resultados.getInt("personas");
                String estado = resultados.getString("estado");
                Reserva reserva;
                
                if (Standard.TIPO.equals(tipo)) {
                    boolean wifi = resultados.getBoolean("wifi");
                    boolean televisor = resultados.getBoolean("televisor");
                    reserva = new Standard(codigo, huesped, fechaInicio,
                            noches, personas, wifi, televisor);

                } else if (Superior.TIPO.equals(tipo)) {
                    boolean banera = resultados.getBoolean("banera");
                    String salaEstar = resultados.getBoolean("sofa_cama")
                            ? Superior.SOFA_CAMA : Superior.NORMAL;
                    reserva = new Superior(codigo, huesped, fechaInicio,
                            noches, personas, banera, salaEstar);

                } else if (Deluxe.TIPO.equals(tipo)) {
                    boolean minibar = resultados.getBoolean("minibar");
                    boolean terraza = resultados.getBoolean("terraza_privada");
                    Deluxe deluxe = new Deluxe(codigo, huesped, fechaInicio,
                            noches, personas, minibar, terraza);
                    deluxe.setHorasGimnasio(resultados.getDouble("horas_gimnasio"));
                    reserva = deluxe;

                } else {
                    throw new SQLException("Tipo de habitación desconocido: " + tipo);
                }
                reserva.setEstado(estado);
                reservas.add(reserva);
            }

            return reservas;

        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException(
                    "No fue posible obtener las reservas desde la base de datos.", e);
        }
    }

    @Override
    public void insertar(Reserva reserva, Huesped huesped)
            throws PersistenciaException {
        verificarDatos(reserva, huesped, "insertar");
        try (Connection conexion = ConexionBD.getConnection()) {
            conexion.setAutoCommit(false);
            try {
                sincronizarHuesped(conexion, huesped);
                try (PreparedStatement sentencia =
                             conexion.prepareStatement(SQL_INSERTAR)) {

                    asignarParametrosReserva(sentencia, reserva, huesped);

                    if (sentencia.executeUpdate() != 1) {
                        throw new SQLException(
                                "La inserción no guardó exactamente una fila.");
                    }
                }
                conexion.commit();
            } catch (SQLException | PersistenciaException e) {
                try {
                    conexion.rollback();
                } catch (SQLException errorDeReversion) {
                    e.addSuppressed(errorDeReversion);
                }
                throw e;
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == ERROR_DUPLICADO) {
                throw new PersistenciaException(
                        "Ya existe una reserva con el código "
                                + reserva.getCodigo(), e);
            }
            throw new PersistenciaException(
                    "No fue posible insertar la reserva.", e);
        }
    }

    @Override
    public void actualizar(Reserva reserva, Huesped huesped)
            throws PersistenciaException {
        verificarDatos(reserva, huesped, "actualizar");
        try (Connection conexion = ConexionBD.getConnection()) {
            conexion.setAutoCommit(false);
            try (PreparedStatement datos =
                         conexion.prepareStatement(SQL_EDITAR_HUESPED);
                 PreparedStatement sentencia =
                         conexion.prepareStatement(SQL_ACTUALIZAR)) {
                sincronizarHuesped(conexion, huesped);
                datos.setString(1, huesped.getNombreCompleto());
                datos.setString(2, huesped.getNacionalidad());
                datos.setString(3, huesped.getRut());
                datos.executeUpdate();
                asignarParametrosReserva(sentencia, reserva, huesped);
                if (sentencia.executeUpdate() != 1) {
                    throw new PersistenciaException(
                            "No se pudo actualizar la reserva.");
                }
                conexion.commit();
            } catch (SQLException | PersistenciaException e) {
                conexion.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo actualizar la reserva.", e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        if (codigo == null || codigo.isBlank()) {
            throw new PersistenciaException("No se pudo eliminar: código de reserva inválido.");
        }

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ELIMINAR)) {

            sentencia.setString(1, codigo);
            if (sentencia.executeUpdate() != 1) {
                throw new PersistenciaException(
                        "No se pudo eliminar: la reserva ya no existe en la base de datos.");
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No fue posible eliminar la reserva en la base de datos.", e);
        }
    }

    @Override
    public int contarPorHuesped(String rutHuesped) throws PersistenciaException {
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_CONTAR_POR_HUESPED)) {

            sentencia.setString(1, rutHuesped);

            try (ResultSet resultados = sentencia.executeQuery()) {
                resultados.next();
                return resultados.getInt(1);
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No fue posible consultar las reservas del huésped en la base de datos.", e);
        }
    }

    @Override
    public List<Huesped> obtenerHuespedes() throws PersistenciaException {
        List<Huesped> huespedes = new ArrayList<>();

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_OBTENER_HUESPEDES);
             ResultSet resultados = sentencia.executeQuery()) {

            while (resultados.next()) {
                huespedes.add(new Huesped(
                        resultados.getString("rut_huesped"),
                        resultados.getString("nombre_huesped"),
                        resultados.getString("nacionalidad")));
            }

            return huespedes;

        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException(
                    "No fue posible obtener los huéspedes desde la base de datos.", e);
        }
    }

    private void asignarParametrosReserva(PreparedStatement sentencia, Reserva reserva, Huesped huesped)
            throws SQLException, PersistenciaException {

        boolean wifi = false;
        boolean televisor = false;
        boolean banera = false;
        boolean sofaCama = false;
        boolean minibar = false;
        boolean terraza = false;
        double horasGimnasio = 0;

        if (reserva instanceof Standard standard) {
            wifi = standard.isWifi();
            televisor = standard.isTelevisor();

        } else if (reserva instanceof Superior superior) {
            banera = superior.isBanera();
            sofaCama = Superior.SOFA_CAMA.equals(superior.getSalaEstar());

        } else if (reserva instanceof Deluxe deluxe) {
            minibar = deluxe.isMinibar();
            terraza = deluxe.isTerrazaPrivada();
            horasGimnasio = deluxe.getHorasGimnasio();

        } else {
            throw new PersistenciaException("No se pudo guardar: tipo de reserva no reconocido.");
        }

        sentencia.setString(1, huesped.getRut());
        sentencia.setDate(2, Date.valueOf(reserva.getFechaInicio()));
        sentencia.setInt(3, reserva.getNoches());
        sentencia.setInt(4, reserva.getPersonas());
        sentencia.setString(5, reserva.getEstado());
        sentencia.setBoolean(6, wifi);
        sentencia.setBoolean(7, televisor);
        sentencia.setBoolean(8, banera);
        sentencia.setBoolean(9, sofaCama);
        sentencia.setBoolean(10, minibar);
        sentencia.setBoolean(11, terraza);
        sentencia.setDouble(12, horasGimnasio);
        sentencia.setString(13, reserva.getTipo());
        sentencia.setString(14, reserva.getCodigo());
    }

    private void sincronizarHuesped(Connection conexion, Huesped huesped)
            throws SQLException {
        try (PreparedStatement buscar =
                     conexion.prepareStatement(SQL_BUSCAR_HUESPED)) {
            buscar.setString(1, huesped.getRut());
            try (ResultSet resultados = buscar.executeQuery()) {
                if (resultados.next()) {
                    return;
                }
            }
        }
        try (PreparedStatement datos =
                     conexion.prepareStatement(SQL_REGISTRAR_HUESPED)) {
            datos.setString(1, huesped.getRut());
            datos.setString(2, huesped.getNombreCompleto());
            datos.setString(3, huesped.getNacionalidad());
            datos.executeUpdate();
        }
    }

    private void verificarDatos(Reserva reserva, Huesped huesped, String operacion)
            throws PersistenciaException {
        if (reserva == null || huesped == null) {
            throw new PersistenciaException(
                    "No se pudo " + operacion + ": reserva o huésped no informados.");
        }
        if (!reserva.getRutHuesped().equals(huesped.getRut())) {
            throw new PersistenciaException(
                    "No se pudo " + operacion + ": el huésped no corresponde a la reserva.");
        }
    }

}
