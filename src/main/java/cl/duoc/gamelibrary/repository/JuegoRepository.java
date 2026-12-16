package cl.duoc.gamelibrary.repository;

import cl.duoc.gamelibrary.dao.JuegoDAO;
import cl.duoc.gamelibrary.dao.JuegoDAOMySQL;
import cl.duoc.gamelibrary.dao.PersistenciaException;
import cl.duoc.gamelibrary.model.Juego;
import cl.duoc.gamelibrary.model.Jugador;
import cl.duoc.gamelibrary.model.ValidacionNegocioException;

import java.util.ArrayList;
import java.util.List;

public class JuegoRepository {
    private final JuegoDAO dao;
    private final List<Juego> cacheJuegos = new ArrayList<>();

    public JuegoRepository() {
        this.dao = new JuegoDAOMySQL();
    }

    public List<Juego> listarTodos() throws PersistenciaException {
        cacheJuegos.clear();
        cacheJuegos.addAll(dao.obtenerTodos());
        return new ArrayList<>(cacheJuegos);
    }

    public List<Jugador> listarJugadores() throws PersistenciaException {
        return dao.obtenerJugadores();
    }

    // Sobrecarga 1 (IE 1.2.1): búsqueda exacta por código
    public Juego buscar(String codigo) {
        if (codigo == null) return null;
        for (Juego j : cacheJuegos) {
            if (j.getCodigo().equalsIgnoreCase(codigo.trim())) {
                return j;
            }
        }
        return null;
    }

    // Sobrecarga 2 (IE 1.2.1): búsqueda combinada en tiempo real por código/gamertag y tipo (RF3 + I3)
    public List<Juego> buscar(String textoFiltro, String tipoSeleccionado) {
        String criterio = (textoFiltro == null) ? "" : textoFiltro.trim().toLowerCase();
        String tipo = (tipoSeleccionado == null) ? "Todos" : tipoSeleccionado;

        List<Juego> resultado = new ArrayList<>();
        for (Juego j : cacheJuegos) {
            boolean coincideTipo = "Todos".equals(tipo) || j.getTipo().equalsIgnoreCase(tipo);
            boolean coincideTexto = criterio.isEmpty()
                    || j.getCodigo().toLowerCase().contains(criterio)
                    || j.getJugador().getGamertag().toLowerCase().contains(criterio)
                    || j.getTitulo().toLowerCase().contains(criterio);
            if (coincideTipo && coincideTexto) {
                resultado.add(j);
            }
        }
        return resultado;
    }

    public void registrar(Juego juego, boolean esNuevoJugador) throws ValidacionNegocioException, PersistenciaException {
        if (dao.existeCodigo(juego.getCodigo())) {
            throw new ValidacionNegocioException("El código " + juego.getCodigo() + " ya está registrado.");
        }
        if (esNuevoJugador) {
            dao.guardarJugadorSiNoExiste(juego.getJugador());
        }
        dao.insertar(juego);
    }

    public void actualizar(Juego juego, boolean esNuevoJugador) throws ValidacionNegocioException, PersistenciaException {
        if (juego.estaFinalizado()) {
            throw new ValidacionNegocioException("Un juego en estado 'Platinado' no puede modificarse (Regla R1).");
        }
        if (esNuevoJugador) {
            dao.guardarJugadorSiNoExiste(juego.getJugador());
        }
        dao.actualizar(juego);
    }

    public void avanzarEstado(Juego juego) throws ValidacionNegocioException, PersistenciaException {
        String siguiente = juego.obtenerSiguienteEstado();
        juego.setEstado(siguiente);
        dao.actualizar(juego);
    }

    public void eliminar(Juego juego) throws ValidacionNegocioException, PersistenciaException {
        if (juego.estaFinalizado()) {
            throw new ValidacionNegocioException("Un juego en estado 'Platinado' no puede eliminarse (Regla R1).");
        }
        dao.eliminar(juego.getCodigo());
    }

    public double calcularValorTotal(List<Juego> juegos) {
        double suma = 0;
        for (Juego j : juegos) {
            suma += j.calcularTotalConBono();
        }
        return suma;
    }
}
