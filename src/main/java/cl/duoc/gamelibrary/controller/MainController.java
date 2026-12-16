package cl.duoc.gamelibrary.controller;

import cl.duoc.gamelibrary.dao.PersistenciaException;
import cl.duoc.gamelibrary.model.*;
import cl.duoc.gamelibrary.repository.JuegoRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class MainController {
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbFiltroTipo;
    @FXML private Label lblCantidad;
    @FXML private Label lblTotal;
    @FXML private TableView<Juego> tabla;
    @FXML private TableColumn<Juego, String> colCodigo;
    @FXML private TableColumn<Juego, String> colTipo;
    @FXML private TableColumn<Juego, String> colTitulo;
    @FXML private TableColumn<Juego, String> colJugador;
    @FXML private TableColumn<Juego, String> colDetalle;
    @FXML private TableColumn<Juego, String> colEstado;
    @FXML private TableColumn<Juego, String> colValor;
    @FXML private Label lblMensaje;

    private final JuegoRepository repository = new JuegoRepository();
    private final ObservableList<Juego> datosTabla = FXCollections.observableArrayList();
    private final Locale localeCl = Locale.forLanguageTag("es-CL");

    @FXML
    private void initialize() {
        cbFiltroTipo.setItems(FXCollections.observableArrayList("Todos", JuegoFisico.TIPO, JuegoDigital.TIPO));
        cbFiltroTipo.setValue("Todos");

        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colTitulo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitulo()));
        colJugador.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getJugador().getGamertag()));
        colDetalle.setCellValueFactory(c -> {
            if (c.getValue() instanceof JuegoFisico f) {
                return new SimpleStringProperty(f.getConsola() + (f.isEdicionColeccionista() ? " (Colecc.)" : ""));
            } else if (c.getValue() instanceof JuegoDigital d) {
                return new SimpleStringProperty(d.getTienda() + " (" + d.getPesoGb() + " GB)");
            }
            return new SimpleStringProperty("");
        });
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colEstado.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    String color = switch (item) {
                        case "Pendiente" -> "#fbbf24";
                        case "Jugando" -> "#38bdf8";
                        case "Completado" -> "#34d399";
                        case "Platinado" -> "#c084fc";
                        default -> "#f8fafc";
                    };
                    setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold;");
                }
            }
        });
        colValor.setCellValueFactory(c ->
                new SimpleStringProperty(String.format(localeCl, "$%,.0f", c.getValue().calcularTotalConBono())));

        tabla.setItems(datosTabla);
        tabla.setPlaceholder(new Label("No hay videojuegos registrados."));
        tabla.setRowFactory(tv -> {
            TableRow<Juego> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    onEditar();
                }
            });
            return row;
        });

        txtBuscar.textProperty().addListener((obs, ant, act) -> aplicarFiltros());
        cbFiltroTipo.valueProperty().addListener((obs, ant, act) -> aplicarFiltros());

        recargarDesdeBD();
    }

    @FXML
    private void onNuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        Juego sel = tabla.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrarMensaje("Selecciona un videojuego de la tabla para editar.", true);
            return;
        }
        if (sel.estaFinalizado()) {
            mostrarMensaje("Los juegos en estado 'Platinado' no pueden editarse (Regla R1).", true);
            return;
        }
        abrirFormulario(sel);
    }

    @FXML
    private void onAvanzarEstado() {
        Juego sel = tabla.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrarMensaje("Selecciona un videojuego para avanzar su estado.", true);
            return;
        }
        try {
            repository.avanzarEstado(sel);
            recargarDesdeBD();
            mostrarMensaje("Estado de " + sel.getCodigo() + " actualizado a '" + sel.getEstado() + "'.", false);
        } catch (ValidacionNegocioException | PersistenciaException e) {
            mostrarMensaje(e.getMessage(), true);
        }
    }

    @FXML
    private void onEliminar() {
        Juego sel = tabla.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrarMensaje("Selecciona un videojuego para eliminar.", true);
            return;
        }
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Seguro que deseas eliminar " + sel.getTitulo() + " (" + sel.getCodigo() + ")?",
                ButtonType.YES, ButtonType.NO);
        alerta.setTitle("Confirmar eliminación");
        if (alerta.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
            try {
                repository.eliminar(sel);
                recargarDesdeBD();
                mostrarMensaje("Videojuego " + sel.getCodigo() + " eliminado correctamente.", false);
            } catch (ValidacionNegocioException | PersistenciaException e) {
                mostrarMensaje(e.getMessage(), true);
            }
        }
    }

    private void abrirFormulario(Juego juegoEdicion) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/gamelibrary/view/formulario-view.fxml"));
            Scene scene = new Scene(loader.load());
            scene.getStylesheets().add(getClass().getResource("/cl/duoc/gamelibrary/view/estilos.css").toExternalForm());

            FormularioController ctrl = loader.getController();
            ctrl.inicializar(repository, juegoEdicion);

            Stage modal = new Stage();
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.setTitle(juegoEdicion == null ? "Nuevo Videojuego" : "Editar Videojuego");
            modal.setScene(scene);
            modal.showAndWait();

            if (ctrl.isGuardadoExitoso()) {
                recargarDesdeBD();
                mostrarMensaje("Operación guardada en MySQL correctamente.", false);
            }
        } catch (IOException e) {
            mostrarMensaje("Error al abrir el formulario: " + e.getMessage(), true);
        }
    }

    private void recargarDesdeBD() {
        try {
            repository.listarTodos();
            aplicarFiltros();
        } catch (PersistenciaException e) {
            datosTabla.clear();
            mostrarMensaje(e.getMessage(), true);
        }
    }

    private void aplicarFiltros() {
        List<Juego> filtrados = repository.buscar(txtBuscar.getText(), cbFiltroTipo.getValue());
        datosTabla.setAll(filtrados);
        lblCantidad.setText("Juegos: " + filtrados.size());
        lblTotal.setText(String.format(localeCl, "Valor Total: $%,.0f", repository.calcularValorTotal(filtrados)));
    }

    private void mostrarMensaje(String texto, boolean error) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + (error ? "#3b1d24" : "#18332c")
                + "; -fx-border-color: " + (error ? "#ff6b6b" : "#00b894")
                + "; -fx-text-fill: " + (error ? "#ffb3b3" : "#a8ffea") + "; -fx-border-radius: 5;");
        lblMensaje.setText(texto);
    }
}
