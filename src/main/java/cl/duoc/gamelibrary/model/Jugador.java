package cl.duoc.gamelibrary.model;

public class Jugador {
    private String rut;
    private String gamertag;
    private String telefono;

    public Jugador(String rut, String gamertag, String telefono) throws ValidacionNegocioException {
        setRut(rut);
        setGamertag(gamertag);
        setTelefono(telefono);
    }

    public String getRut() { return rut; }
    public void setRut(String rut) throws ValidacionNegocioException {
        if (rut == null || !rut.trim().matches("^\\d{1,2}\\.\\d{3}\\.\\d{3}-[\\dkK]$")) {
            throw new ValidacionNegocioException("RUT inválido. Usa formato XX.XXX.XXX-X (ej: 19.456.789-2).");
        }
        this.rut = rut.trim().toUpperCase();
    }

    public String getGamertag() { return gamertag; }
    public void setGamertag(String gamertag) throws ValidacionNegocioException {
        if (gamertag == null || gamertag.trim().length() < 3) {
            throw new ValidacionNegocioException("El Gamertag debe tener al menos 3 caracteres.");
        }
        this.gamertag = gamertag.trim();
    }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) throws ValidacionNegocioException {
        if (telefono == null || !telefono.trim().matches("^\\d{9}$")) {
            throw new ValidacionNegocioException("El teléfono debe tener exactamente 9 dígitos numéricos.");
        }
        this.telefono = telefono.trim();
    }

    @Override
    public String toString() {
        return gamertag + " (" + rut + ")";
    }
}
