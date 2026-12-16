package cl.duoc.gamelibrary.controller;

import cl.duoc.gamelibrary.dao.PersistenciaException;
import cl.duoc.gamelibrary.model.*;
import cl.duoc.gamelibrary.repository.JuegoRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class FormularioController {
    @FXML private Label lblTituloForm;
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtTitulo;
    @FXML private TextField txtAnio;
    @FXML private ComboBox<String> cbEstado;
    @FXML private ComboBox<String> cbConsola;
    @FXML private CheckBox chkColeccionista;
    @FXML private ComboBox<String> cbTienda;
    @FXML private TextField txtPesoGb;
    @FXML private CheckBox chkNuevoJugador;
    @FXML private ComboBox<Jugador> cbJugador;
    @FXML private TextField txtRut;
    @FXML private TextField txtGamertag;
    @FXML private TextField txtTelefono;
    @FXML private Label lblError;

    private JuegoRepository repository;
    private Juego juegoEnEdicion;
    private boolean guardadoExitoso = false;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(JuegoFisico.TIPO, JuegoDigital.TIPO));
        cbEstado.setItems(FXCollections.observableArrayList(Juego.ESTADOS));
        cbConsola.setItems(FXCollections.observableArrayList(JuegoFisico.CONSOLAS));
        cbTienda.setItems(FXCollections.observableArrayList(JuegoDigital.TIENDAS));

        cbTipo.setValue(JuegoFisico.TIPO);
        cbEstado.setValue(Juego.ESTADOS.get(0));
        cbEstado.setDisable(true);

        cbTipo.valueProperty().addListener((obs, ant, act) -> actualizarCamposTipo());
        chkNuevoJugador.selectedProperty().addListener((obs, ant, act) -> actualizarCamposJugador());

        actualizarCamposTipo();
        actualizarCamposJugador();
    }

    public void inicializar(JuegoRepository repository, Juego juegoEdicion) {
        this.repository = repository;
        this.juegoEnEdicion = juegoEdicion;
        try {
            cbJugador.setItems(FXCollections.observableArrayList(repository.listarJugadores()));
            if (!cbJugador.getItems().isEmpty()) {
                cbJugador.setValue(cbJugador.getItems().get(0));
            }
        } catch (PersistenciaException e) {
            lblError.setText(e.getMessage());
        }

        if (juegoEdicion != null) {
            lblTituloForm.setText("Editar Videojuego (" + juegoEdicion.getCodigo() + ")");
            cbTipo.setValue(juegoEdicion.getTipo());
            cbTipo.setDisable(true);
            txtCodigo.setText(juegoEdicion.getCodigo());
            txtCodigo.setDisable(true);
            txtTitulo.setText(juegoEdicion.getTitulo());
            txtAnio.setText(String.valueOf(juegoEdicion.getAnioLanzamiento()));
            cbEstado.setValue(juegoEdicion.getEstado());

            for (Jugador j : cbJugador.getItems()) {
                if (j.getRut().equals(juegoEdicion.getJugador().getRut())) {
                    cbJugador.setValue(j);
                    break;
                }
            }
            if (juegoEdicion instanceof JuegoFisico f) {
                cbConsola.setValue(f.getConsola());
                chkColeccionista.setSelected(f.isEdicionColeccionista());
            } else if (juegoEdicion instanceof JuegoDigital d) {
                cbTienda.setValue(d.getTienda());
                txtPesoGb.setText(String.valueOf(d.getPesoGb()));
            }
        }
    }

    private void actualizarCamposTipo() {
        boolean esFisico = JuegoFisico.TIPO.equals(cbTipo.getValue());
        cbConsola.setDisable(!esFisico);
        chkColeccionista.setDisable(!esFisico);
        cbTienda.setDisable(esFisico);
        txtPesoGb.setDisable(esFisico);
    }

    private void actualizarCamposJugador() {
        boolean nuevo = chkNuevoJugador.isSelected();
        cbJugador.setDisable(nuevo);
        txtRut.setDisable(!nuevo);
        txtGamertag.setDisable(!nuevo);
        txtTelefono.setDisable(!nuevo);
    }

    @FXML
    private void onGuardar() {
        try {
            Jugador jugador = chkNuevoJugador.isSelected()
                    ? new Jugador(txtRut.getText(), txtGamertag.getText(), txtTelefono.getText())
                    : cbJugador.getValue();

            int anio;
            try {
                anio = Integer.parseInt(txtAnio.getText().trim());
            } catch (NumberFormatException e) {
                throw new ValidacionNegocioException("El año de lanzamiento debe ser un número entero.");
            }

            Juego juego;
            if (JuegoFisico.TIPO.equals(cbTipo.getValue())) {
                juego = new JuegoFisico(txtCodigo.getText(), txtTitulo.getText(), anio,
                        cbEstado.getValue(), jugador, cbConsola.getValue(), chkColeccionista.isSelected());
            } else {
                int peso;
                try {
                    peso = Integer.parseInt(txtPesoGb.getText().trim());
                } catch (NumberFormatException e) {
                    throw new ValidacionNegocioException("El peso en GB debe ser un número entero.");
                }
                juego = new JuegoDigital(txtCodigo.getText(), txtTitulo.getText(), anio,
                        cbEstado.getValue(), jugador, cbTienda.getValue(), peso);
            }

            if (juegoEnEdicion == null) {
                repository.registrar(juego, chkNuevoJugador.isSelected());
            } else {
                repository.actualizar(juego, chkNuevoJugador.isSelected());
            }
            guardadoExitoso = true;
            cerrar();
        } catch (ValidacionNegocioException | PersistenciaException e) {
            lblError.setText(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    private void cerrar() {
        ((Stage) txtCodigo.getScene().getWindow()).close();
    }
}
