package cl.duoc.gamelibrary.dao;

import cl.duoc.gamelibrary.model.Juego;
import cl.duoc.gamelibrary.model.Jugador;
import java.util.List;

public interface JuegoDAO {
    List<Juego> obtenerTodos() throws PersistenciaException;
    List<Jugador> obtenerJugadores() throws PersistenciaException;
    boolean existeCodigo(String codigo) throws PersistenciaException;
    void guardarJugadorSiNoExiste(Jugador jugador) throws PersistenciaException;
    void insertar(Juego juego) throws PersistenciaException;
    void actualizar(Juego juego) throws PersistenciaException;
    void eliminar(String codigo) throws PersistenciaException;
}
