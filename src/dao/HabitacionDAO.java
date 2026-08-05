package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class HabitacionDAO {

    public void listarDisponibles() throws SQLException {
        String sql = "SELECT IdHabitacion, Numero, Tipo, PrecioNoche FROM HABITACIONES "
                + "WHERE Estado = 'DISPONIBLE' ORDER BY Numero";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                System.out.printf("[%d] Hab. %-6s %-10s $%.2f/noche%n",
                        rs.getInt("IdHabitacion"), rs.getString("Numero"),
                        rs.getString("Tipo"), rs.getDouble("PrecioNoche"));
            }
        }
    }

    public boolean marcarOcupada(Connection con, int idHabitacion) throws SQLException {
        String sql = "UPDATE HABITACIONES SET Estado = 'OCUPADA' WHERE IdHabitacion = ? AND Estado = 'DISPONIBLE'";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idHabitacion);
            return ps.executeUpdate() > 0;
        }
    }

    public void marcarDisponible(Connection con, int idHabitacion) throws SQLException {
        String sql = "UPDATE HABITACIONES SET Estado = 'DISPONIBLE' WHERE IdHabitacion = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idHabitacion);
            ps.executeUpdate();
        }
    }
}
