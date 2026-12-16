package cl.duoc.gamelibrary.dao;

import cl.duoc.gamelibrary.conexion.ConexionBD;
import cl.duoc.gamelibrary.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JuegoDAOMySQL implements JuegoDAO {

    @Override
    public List<Juego> obtenerTodos() throws PersistenciaException {
        String sql = """
                SELECT j.codigo, t.descripcion AS tipo, j.titulo, j.anio_lanzamiento, j.estado,
                       j.consola, j.edicion_coleccionista, j.tienda, j.peso_gb,
                       jg.rut, jg.gamertag, jg.telefono
                FROM juego j
                INNER JOIN tipo_juego t ON j.id_tipo = t.id_tipo
                INNER JOIN jugador jg ON j.rut_jugador = jg.rut
                ORDER BY j.codigo
                """;
        List<Juego> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Jugador jugador = new Jugador(rs.getString("rut"), rs.getString("gamertag"), rs.getString("telefono"));
                String codigo = rs.getString("codigo");
                String titulo = rs.getString("titulo");
                int anio = rs.getInt("anio_lanzamiento");
                String estado = rs.getString("estado");
                String tipo = rs.getString("tipo");

                if (JuegoFisico.TIPO.equals(tipo)) {
                    lista.add(new JuegoFisico(codigo, titulo, anio, estado, jugador,
                            rs.getString("consola"), rs.getBoolean("edicion_coleccionista")));
                } else {
                    lista.add(new JuegoDigital(codigo, titulo, anio, estado, jugador,
                            rs.getString("tienda"), rs.getInt("peso_gb")));
                }
            }
        } catch (SQLException | ValidacionNegocioException e) {
            throw new PersistenciaException("Error al cargar juegos desde MySQL: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public List<Jugador> obtenerJugadores() throws PersistenciaException {
        String sql = "SELECT rut, gamertag, telefono FROM jugador ORDER BY gamertag";
        List<Jugador> jugadores = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                jugadores.add(new Jugador(rs.getString("rut"), rs.getString("gamertag"), rs.getString("telefono")));
            }
        } catch (SQLException | ValidacionNegocioException e) {
            throw new PersistenciaException("Error al listar jugadores: " + e.getMessage(), e);
        }
        return jugadores;
    }

    @Override
    public boolean existeCodigo(String codigo) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM juego WHERE codigo = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al verificar código: " + e.getMessage(), e);
        }
    }

    @Override
    public void guardarJugadorSiNoExiste(Jugador jugador) throws PersistenciaException {
        String sql = "INSERT IGNORE INTO jugador (rut, gamertag, telefono) VALUES (?, ?, ?)";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, jugador.getRut());
            ps.setString(2, jugador.getGamertag());
            ps.setString(3, jugador.getTelefono());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al registrar jugador: " + e.getMessage(), e);
        }
    }

    @Override
    public void insertar(Juego juego) throws PersistenciaException {
        String sql = """
                INSERT INTO juego (codigo, id_tipo, rut_jugador, titulo, anio_lanzamiento, estado,
                                   consola, edicion_coleccionista, tienda, peso_gb)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, juego.getCodigo());
            ps.setString(3, juego.getJugador().getRut());
            ps.setString(4, juego.getTitulo());
            ps.setInt(5, juego.getAnioLanzamiento());
            ps.setString(6, juego.getEstado());

            if (juego instanceof JuegoFisico f) {
                ps.setInt(2, 1);
                ps.setString(7, f.getConsola());
                ps.setBoolean(8, f.isEdicionColeccionista());
                ps.setNull(9, Types.VARCHAR);
                ps.setNull(10, Types.INTEGER);
            } else if (juego instanceof JuegoDigital d) {
                ps.setInt(2, 2);
                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.BOOLEAN);
                ps.setString(9, d.getTienda());
                ps.setInt(10, d.getPesoGb());
            }
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se pudo insertar el juego.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error SQL al insertar juego: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Juego juego) throws PersistenciaException {
        String sql = """
                UPDATE juego
                SET rut_jugador = ?, titulo = ?, anio_lanzamiento = ?, estado = ?,
                    consola = ?, edicion_coleccionista = ?, tienda = ?, peso_gb = ?
                WHERE codigo = ?
                """;
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, juego.getJugador().getRut());
            ps.setString(2, juego.getTitulo());
            ps.setInt(3, juego.getAnioLanzamiento());
            ps.setString(4, juego.getEstado());

            if (juego instanceof JuegoFisico f) {
                ps.setString(5, f.getConsola());
                ps.setBoolean(6, f.isEdicionColeccionista());
                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.INTEGER);
            } else if (juego instanceof JuegoDigital d) {
                ps.setNull(5, Types.VARCHAR);
                ps.setNull(6, Types.BOOLEAN);
                ps.setString(7, d.getTienda());
                ps.setInt(8, d.getPesoGb());
            }
            ps.setString(9, juego.getCodigo());
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se encontró el juego " + juego.getCodigo());
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error SQL al actualizar juego: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM juego WHERE codigo = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se encontró el juego " + codigo + " para eliminar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error SQL al eliminar juego: " + e.getMessage(), e);
        }
    }
}
