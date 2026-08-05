package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ReservaDAO {

    private final HabitacionDAO habitacionDAO = new HabitacionDAO();

    public boolean reservar(int idHabitacion, int idHuesped, String fechaEntrada, String fechaSalida) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion()) {
            con.setAutoCommit(false);
            try {
                boolean ocupada = habitacionDAO.marcarOcupada(con, idHabitacion);
                if (!ocupada) {
                    con.rollback();
                    return false;
                }

                String sql = "INSERT INTO RESERVAS (IdHabitacion, IdHuesped, FechaEntrada, FechaSalida) "
                        + "VALUES (?, ?, ?, ?)";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, idHabitacion);
                    ps.setInt(2, idHuesped);
                    ps.setString(3, fechaEntrada);
                    ps.setString(4, fechaSalida);
                    ps.executeUpdate();
                }

                con.commit();
                return true;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    public boolean finalizarEstancia(int idReserva) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion()) {
            con.setAutoCommit(false);
            try {
                int idHabitacion = obtenerHabitacionDeReservaActiva(con, idReserva);
                if (idHabitacion == -1) {
                    con.rollback();
                    return false;
                }

                String sql = "UPDATE RESERVAS SET Estado = 'FINALIZADA' WHERE IdReserva = ?";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, idReserva);
                    ps.executeUpdate();
                }

                habitacionDAO.marcarDisponible(con, idHabitacion);
                con.commit();
                return true;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    private int obtenerHabitacionDeReservaActiva(Connection con, int idReserva) throws SQLException {
        String sql = "SELECT IdHabitacion FROM RESERVAS WHERE IdReserva = ? AND Estado = 'ACTIVA'";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idReserva);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("IdHabitacion") : -1;
            }
        }
    }

    public void listarActivas() throws SQLException {
        String sql = "SELECT r.IdReserva, h.Numero, hu.Nombre, r.FechaEntrada, r.FechaSalida "
                + "FROM RESERVAS r "
                + "INNER JOIN HABITACIONES h ON r.IdHabitacion = h.IdHabitacion "
                + "INNER JOIN HUESPEDES hu ON r.IdHuesped = hu.IdHuesped "
                + "WHERE r.Estado = 'ACTIVA' ORDER BY r.FechaEntrada";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            boolean hayDatos = false;
            while (rs.next()) {
                hayDatos = true;
                System.out.printf("[%d] Hab. %-6s | %-20s | %s a %s%n",
                        rs.getInt("IdReserva"), rs.getString("Numero"), rs.getString("Nombre"),
                        rs.getDate("FechaEntrada"), rs.getDate("FechaSalida"));
            }
            if (!hayDatos) {
                System.out.println("No hay reservas activas.");
            }
        }
    }
}
