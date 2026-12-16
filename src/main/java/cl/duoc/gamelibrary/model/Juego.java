package cl.duoc.gamelibrary.model;

import java.util.List;

public abstract class Juego implements Valorable {
    public static final List<String> ESTADOS = List.of("Pendiente", "Jugando", "Completado", "Platinado");

    private String codigo;
    private String titulo;
    private int anioLanzamiento;
    private String estado;
    private Jugador jugador;

    public Juego(String codigo, String titulo, int anioLanzamiento, String estado, Jugador jugador)
            throws ValidacionNegocioException {
        if (codigo == null || !codigo.trim().toUpperCase().matches("^GAM-\\d{3}$")) {
            throw new ValidacionNegocioException("El código debe tener formato GAM-000 (ej: GAM-104).");
        }
        this.codigo = codigo.trim().toUpperCase();
        setTitulo(titulo);
        setAnioLanzamiento(anioLanzamiento);
        setEstado(estado);
        setJugador(jugador);
    }

    public abstract String getTipo();
    public abstract double calcularValorEstimado();

    public double calcularTotalConBono() {
        return calcularValorEstimado() + calcularBonoRareza();
    }

    public boolean estaFinalizado() {
        return "Platinado".equals(estado);
    }

    public String obtenerSiguienteEstado() throws ValidacionNegocioException {
        int idx = ESTADOS.indexOf(estado);
        if (idx < 0 || idx >= ESTADOS.size() - 1) {
            throw new ValidacionNegocioException("El juego ya está en su estado final (Platinado).");
        }
        return ESTADOS.get(idx + 1);
    }

    public String getCodigo() { return codigo; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) throws ValidacionNegocioException {
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new ValidacionNegocioException("El título del videojuego es obligatorio.");
        }
        this.titulo = titulo.trim();
    }

    public int getAnioLanzamiento() { return anioLanzamiento; }
    public void setAnioLanzamiento(int anioLanzamiento) throws ValidacionNegocioException {
        if (anioLanzamiento < 1980 || anioLanzamiento > 2026) {
            throw new ValidacionNegocioException("El año de lanzamiento debe estar entre 1980 y 2026.");
        }
        this.anioLanzamiento = anioLanzamiento;
    }

    public String getEstado() { return estado; }
    public void setEstado(String estado) throws ValidacionNegocioException {
        if (estado == null || !ESTADOS.contains(estado)) {
            throw new ValidacionNegocioException("Estado inválido. Valores permitidos: " + ESTADOS);
        }
        this.estado = estado;
    }

    public Jugador getJugador() { return jugador; }
    public void setJugador(Jugador jugador) throws ValidacionNegocioException {
        if (jugador == null) {
            throw new ValidacionNegocioException("Debe asociar un jugador al videojuego.");
        }
        this.jugador = jugador;
    }
}
