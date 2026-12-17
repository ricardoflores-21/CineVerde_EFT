package cl.duoc.cineverde.dao;

import cl.duoc.cineverde.model.Contenido;
import java.util.List;

public interface ContenidoDAO {
    List<Contenido> obtenerTodos();
    void insertar(Contenido contenido);
    void actualizar(Contenido contenido);
    void eliminar(int id);
}
