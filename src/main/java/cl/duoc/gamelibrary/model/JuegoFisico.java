package cl.duoc.gamelibrary.model;

import java.util.List;

public class JuegoFisico extends Juego {
    public static final String TIPO = "Físico";
    public static final List<String> CONSOLAS = List.of("PS4", "PS5", "Switch", "PS3 / Retro");

    private String consola;
    private boolean edicionColeccionista;

    public JuegoFisico(String codigo, String titulo, int anioLanzamiento, String estado, Jugador jugador,
                       String consola, boolean edicionColeccionista) throws ValidacionNegocioException {
        super(codigo, titulo, anioLanzamiento, estado, jugador);
        setConsola(consola);
        this.edicionColeccionista = edicionColeccionista;
    }

    @Override
    public String getTipo() { return TIPO; }

    @Override
    public double calcularValorEstimado() {
        double base = 30000;
        if (edicionColeccionista) base += 15000;
        if ("PS3 / Retro".equals(consola)) base += 8000;
        return base;
    }

    @Override
    public double calcularBonoRareza() {
        return (edicionColeccionista || getAnioLanzamiento() < 2010) ? 5000 : 0;
    }

    public String getConsola() { return consola; }
    public void setConsola(String consola) throws ValidacionNegocioException {
        if (consola == null || !CONSOLAS.contains(consola)) {
            throw new ValidacionNegocioException("Consola inválida. Elige entre: " + CONSOLAS);
        }
        this.consola = consola;
    }

    public boolean isEdicionColeccionista() { return edicionColeccionista; }
    public void setEdicionColeccionista(boolean edicionColeccionista) { this.edicionColeccionista = edicionColeccionista; }
}
