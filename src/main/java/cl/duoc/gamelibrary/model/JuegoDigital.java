package cl.duoc.gamelibrary.model;

import java.util.List;

public class JuegoDigital extends Juego {
    public static final String TIPO = "Digital";
    public static final List<String> TIENDAS = List.of("PS Store", "Steam", "Nintendo eShop");

    private String tienda;
    private int pesoGb;

    public JuegoDigital(String codigo, String titulo, int anioLanzamiento, String estado, Jugador jugador,
                        String tienda, int pesoGb) throws ValidacionNegocioException {
        super(codigo, titulo, anioLanzamiento, estado, jugador);
        setTienda(tienda);
        setPesoGb(pesoGb);
    }

    @Override
    public String getTipo() { return TIPO; }

    @Override
    public double calcularValorEstimado() {
        double base = 20000;
        if (pesoGb > 80) base += 5000;
        return base;
    }

    @Override
    public double calcularBonoRareza() {
        return (getAnioLanzamiento() < 2010) ? 5000 : 0;
    }

    public String getTienda() { return tienda; }
    public void setTienda(String tienda) throws ValidacionNegocioException {
        if (tienda == null || !TIENDAS.contains(tienda)) {
            throw new ValidacionNegocioException("Tienda digital inválida. Elige entre: " + TIENDAS);
        }
        this.tienda = tienda;
    }

    public int getPesoGb() { return pesoGb; }
    public void setPesoGb(int pesoGb) throws ValidacionNegocioException {
        if (pesoGb < 1 || pesoGb > 250) {
            throw new ValidacionNegocioException("El peso en GB debe estar entre 1 y 250.");
        }
        this.pesoGb = pesoGb;
    }
}
