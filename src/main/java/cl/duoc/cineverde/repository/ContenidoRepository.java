package cl.duoc.cineverde.repository;

import cl.duoc.cineverde.dao.ContenidoDAO;
import cl.duoc.cineverde.model.Contenido;

import java.util.List;

/**
 * Repository que centraliza las operaciones de acceso a datos de CineVerde.
 * El controlador interactúa únicamente con esta clase y no con el DAO concreto.
 */
public class ContenidoRepository {

    private final ContenidoDAO dao;

    public ContenidoRepository(ContenidoDAO dao) {
        this.dao = dao;
    }

    public List<Contenido> obtenerTodos() {
        return dao.obtenerTodos();
    }

    public void registrar(Contenido contenido) {
        dao.insertar(contenido);
    }

    public void actualizar(Contenido contenido) {
        dao.actualizar(contenido);
    }

    public void eliminar(int id) {
        dao.eliminar(id);
    }
}
