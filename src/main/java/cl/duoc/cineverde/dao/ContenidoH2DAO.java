package cl.duoc.cineverde.dao;

import cl.duoc.cineverde.model.Contenido;
import cl.duoc.cineverde.model.Pelicula;
import cl.duoc.cineverde.model.Serie;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación de {@link ContenidoDAO} sobre H2 en modo MySQL.
 * Todas las sentencias son parametrizadas y cada operación abre y cierra su conexión.
 */
public class ContenidoH2DAO implements ContenidoDAO {

    private static final int ID_PELICULA = 1;
    private static final int ID_SERIE = 2;

    private static final String SQL_TODOS =
            "SELECT c.id, c.titulo, c.copias, c.duracion, t.nombre AS tipo, "
            + "p.genero, p.estreno, p.en_promocion, s.pack_completo "
            + "FROM contenido c "
            + "JOIN tipo_contenido t ON t.id_tipo = c.id_tipo "
            + "LEFT JOIN pelicula p ON p.id_contenido = c.id "
            + "LEFT JOIN serie s ON s.id_contenido = c.id "
            + "ORDER BY c.id";
    private static final String SQL_INSERTAR_CONTENIDO =
            "INSERT INTO contenido (titulo, copias, duracion, id_tipo) VALUES (?, ?, ?, ?)";
    private static final String SQL_INSERTAR_PELICULA =
            "INSERT INTO pelicula (id_contenido, genero, estreno, en_promocion) VALUES (?, ?, ?, ?)";
    private static final String SQL_INSERTAR_SERIE =
            "INSERT INTO serie (id_contenido, pack_completo) VALUES (?, ?)";
    private static final String SQL_ACTUALIZAR_CONTENIDO =
            "UPDATE contenido SET titulo = ?, copias = ?, duracion = ? WHERE id = ?";
    private static final String SQL_ACTUALIZAR_PELICULA =
            "UPDATE pelicula SET genero = ?, estreno = ?, en_promocion = ? WHERE id_contenido = ?";
    private static final String SQL_ACTUALIZAR_SERIE =
            "UPDATE serie SET pack_completo = ? WHERE id_contenido = ?";
    private static final String SQL_ELIMINAR = "DELETE FROM contenido WHERE id = ?";

    @Override
    public List<Contenido> obtenerTodos() {
        List<Contenido> contenidos = new ArrayList<>();
        Connection conexion = null;
        try {
            conexion = ConexionBD.obtenerConexion();
            try (PreparedStatement ps = conexion.prepareStatement(SQL_TODOS);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    contenidos.add(construir(rs));
                }
            }
            return contenidos;
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No fue posible obtener los títulos de la base de datos. Causa: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrar(conexion);
        }
    }

    @Override
    public void insertar(Contenido contenido) {
        Connection conexion = null;
        try {
            conexion = ConexionBD.obtenerConexion();
            conexion.setAutoCommit(false);
            try {
                int id = insertarComunes(conexion, contenido);
                insertarEspecificos(conexion, id, contenido);
                conexion.commit();
                contenido.setId(id);
            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible insertar el título en la base de datos. Causa: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrar(conexion);
        }
    }

    @Override
    public void actualizar(Contenido contenido) {
        Connection conexion = null;
        try {
            conexion = ConexionBD.obtenerConexion();
            conexion.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conexion.prepareStatement(SQL_ACTUALIZAR_CONTENIDO)) {
                    ps.setString(1, contenido.getTitulo());
                    ps.setInt(2, contenido.getCopias());
                    ps.setDouble(3, contenido.getDuracion());
                    ps.setInt(4, contenido.getId());
                    if (ps.executeUpdate() == 0) {
                        throw new SQLException("No existe un título con id " + contenido.getId());
                    }
                }
                actualizarEspecificos(conexion, contenido);
                conexion.commit();
            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar el título en la base de datos. Causa: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrar(conexion);
        }
    }

    @Override
    public void eliminar(int id) {
        Connection conexion = null;
        try {
            conexion = ConexionBD.obtenerConexion();
            try (PreparedStatement ps = conexion.prepareStatement(SQL_ELIMINAR)) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar el título de la base de datos. Causa: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrar(conexion);
        }
    }

    private Contenido construir(ResultSet rs) throws SQLException {
        Contenido contenido;
        if ("Película".equals(rs.getString("tipo"))) {
            Pelicula pelicula = new Pelicula();
            pelicula.setGenero(rs.getString("genero"));
            pelicula.setEstreno(rs.getBoolean("estreno"));
            if (rs.getBoolean("en_promocion")) {
                pelicula.marcarEnPromocion();
            }
            contenido = pelicula;
        } else {
            Serie serie = new Serie();
            serie.setPackCompleto(rs.getBoolean("pack_completo"));
            contenido = serie;
        }
        contenido.setId(rs.getInt("id"));
        contenido.setTitulo(rs.getString("titulo"));
        contenido.setCopias(rs.getInt("copias"));
        contenido.setDuracion(rs.getDouble("duracion"));
        return contenido;
    }

    private int insertarComunes(Connection conexion, Contenido contenido) throws SQLException {
        try (PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR_CONTENIDO, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, contenido.getTitulo());
            ps.setInt(2, contenido.getCopias());
            ps.setDouble(3, contenido.getDuracion());
            ps.setInt(4, contenido instanceof Pelicula ? ID_PELICULA : ID_SERIE);
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (!claves.next()) {
                    throw new SQLException("La base de datos no entregó el identificador generado.");
                }
                return claves.getInt(1);
            }
        }
    }

    private void insertarEspecificos(Connection conexion, int id, Contenido contenido) throws SQLException {
        if (contenido instanceof Pelicula pelicula) {
            try (PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR_PELICULA)) {
                ps.setInt(1, id);
                ps.setString(2, pelicula.getGenero());
                ps.setBoolean(3, pelicula.isEstreno());
                ps.setBoolean(4, pelicula.estaEnPromocion());
                ps.executeUpdate();
            }
        } else if (contenido instanceof Serie serie) {
            try (PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR_SERIE)) {
                ps.setInt(1, id);
                ps.setBoolean(2, serie.isPackCompleto());
                ps.executeUpdate();
            }
        }
    }

    private void actualizarEspecificos(Connection conexion, Contenido contenido) throws SQLException {
        if (contenido instanceof Pelicula pelicula) {
            try (PreparedStatement ps = conexion.prepareStatement(SQL_ACTUALIZAR_PELICULA)) {
                ps.setString(1, pelicula.getGenero());
                ps.setBoolean(2, pelicula.isEstreno());
                ps.setBoolean(3, pelicula.estaEnPromocion());
                ps.setInt(4, pelicula.getId());
                ps.executeUpdate();
            }
        } else if (contenido instanceof Serie serie) {
            try (PreparedStatement ps = conexion.prepareStatement(SQL_ACTUALIZAR_SERIE)) {
                ps.setBoolean(1, serie.isPackCompleto());
                ps.setInt(2, serie.getId());
                ps.executeUpdate();
            }
        }
    }
}
