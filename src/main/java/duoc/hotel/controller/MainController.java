package duoc.hotel.controller;

import duoc.hotel.App;
import duoc.hotel.dao.MySqlReservaDao;
import duoc.hotel.dao.PersistenciaException;
import duoc.hotel.model.Reserva;
import duoc.hotel.repository.ReservaRepository;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class MainController {

    //region @FXML
    @FXML private TextField txtBuscar;
    @FXML private TableView<Reserva> tabla;
    @FXML private TableColumn<Reserva, String> colCodigo;
    @FXML private TableColumn<Reserva, String> colRut;
    @FXML private TableColumn<Reserva, String> colNombre;
    @FXML private TableColumn<Reserva, String> colNacionalidad;
    @FXML private TableColumn<Reserva, String> colTipo;
    @FXML private TableColumn<Reserva, String> colFecha;
    @FXML private TableColumn<Reserva, Integer> colNoches;
    @FXML private TableColumn<Reserva, Integer> colPersonas;
    @FXML private TableColumn<Reserva, String> colEstado;
    @FXML private TableColumn<Reserva, String> colTotal;
    @FXML private Button btnRegistrar;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Label lblCantidadReservas;
    @FXML private Label lblTotalReservas;
    //endregion

    private final ObservableList<Reserva> filas =
            FXCollections.observableArrayList();

    private final ReservaRepository repository =
            new ReservaRepository(
                    new MySqlReservaDao()
            );

    private int cantidadReservas;
    private double totalReservas;
    private String criterio = "";

    @FXML
    private void initialize() {

        colCodigo.setCellValueFactory(dato -> new ReadOnlyStringWrapper(dato.getValue().getCodigo()));
        colRut.setCellValueFactory(dato -> new ReadOnlyStringWrapper(dato.getValue().getRutHuesped()));
        colNombre.setCellValueFactory(dato -> new ReadOnlyStringWrapper(dato.getValue().getHuesped().getNombreCompleto()));
        colNacionalidad.setCellValueFactory(dato -> new ReadOnlyStringWrapper(dato.getValue().getHuesped().getNacionalidad()));
        colTipo.setCellValueFactory(dato -> new ReadOnlyStringWrapper(dato.getValue().getTipo()));
        colFecha.setCellValueFactory(dato -> new ReadOnlyStringWrapper(String.format("%1$td/%1$tm/%1$tY", dato.getValue().getFechaInicio())));
        colNoches.setCellValueFactory(dato -> new SimpleObjectProperty<>(dato.getValue().getNoches()));
        colPersonas.setCellValueFactory(dato -> new SimpleObjectProperty<>(dato.getValue().getPersonas()));
        colEstado.setCellValueFactory(dato -> new ReadOnlyStringWrapper(dato.getValue().getEstado()));
        colTotal.setCellValueFactory(dato -> new ReadOnlyStringWrapper(String.format(Locale.forLanguageTag("es-CL"), "$%,.0f", dato.getValue().calcularCostoEstadia())));

        tabla.setItems(filas);
        txtBuscar.textProperty().addListener((obs, anterior, actual) -> filtrarReservas(actual));
        btnEditar.setDisable(true);
        btnEliminar.setDisable(true);
        tabla.getSelectionModel().selectedItemProperty().addListener(
                (obs, anterior, actual) -> {
                    btnEditar.setDisable(actual == null);
                    btnEliminar.setDisable(actual == null);
                });

        btnRegistrar.setOnAction(evento -> abrirFormulario(null));
        btnEditar.setOnAction(evento -> onEditar());
        btnEliminar.setOnAction(evento -> eliminar());

        cargarTabla();
    }

    private void cargarTabla() {
        try {
            repository.cargar();
            actualizarTabla();
        } catch (PersistenciaException e) {
            tabla.setPlaceholder(new Label(e.getMessage()));
        }
    }

    private void actualizarTabla() {
        List<Reserva> reservas = repository.listar();
        filas.clear();

        for (Reserva reserva : reservas) {
            if (reserva.getCodigo().contains(criterio) || reserva.getRutHuesped().contains(criterio)
                    || reserva.getHuesped().getNombreCompleto().toUpperCase().contains(criterio)) {
                filas.add(reserva);
            }
        }

        if (reservas.isEmpty()) {
            tabla.setPlaceholder(new Label("No hay reservas registradas.")
            );
        } else if (filas.isEmpty()) {
            tabla.setPlaceholder(new Label("No se encontraron reservas con esa búsqueda.")
            );
        }

        calcularIndicadores(reservas);
    }

    private void calcularIndicadores(List<Reserva> reservas) {
        cantidadReservas = reservas.size();
        totalReservas = 0;

        for (Reserva reserva : reservas) {
            totalReservas += reserva.calcularCostoEstadia();
        }
        lblCantidadReservas.setText("Cantidad de reservas: " + cantidadReservas);
        lblTotalReservas.setText(String.format(Locale.forLanguageTag("es-CL"), "Total: $%,.0f", totalReservas));
    }

    @FXML
    private void buscarReservas() {
        filtrarReservas(txtBuscar.getText());
    }

    private void filtrarReservas(String texto) {
        criterio = texto.trim().toUpperCase();
        actualizarTabla();
    }

    private void onEditar() {
        Reserva seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            return;
        }
        abrirFormulario(seleccionada);
    }

    private void abrirFormulario(Reserva reserva) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/agregar-view.fxml"));
            Scene escena = new Scene(loader.load());
            URL urlCss = App.class.getResource("view/hotel.css");

            if (urlCss != null) {
                escena.getStylesheets().add(urlCss.toExternalForm());
            }

            Stage ventana = new Stage();
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.setScene(escena);

            if (reserva == null) {
                ventana.setTitle("Registrar reserva");
            } else {
                ventana.setTitle("Editar reserva");
            }

            AgregarController controlador = loader.getController();
            controlador.configurar(repository, reserva, ventana);
            ventana.showAndWait();
            actualizarTabla();
        } catch (IOException e) {
            Alert error = new Alert(
                    Alert.AlertType.ERROR,
                    "No se pudo abrir el formulario. " + e.getMessage()
            );

            error.showAndWait();
        }
    }

    private void eliminar() {
        Reserva seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION, "¿Deseas eliminar la reserva " + seleccionada.getCodigo() + "?");
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (!respuesta.equals(Optional.of(ButtonType.OK))) {
            return;
        }
        try {
            repository.eliminar(seleccionada);
            actualizarTabla();

        } catch (IllegalArgumentException | PersistenciaException e) {
            Alert error = new Alert(Alert.AlertType.ERROR, e.getMessage());
            error.showAndWait();
        }
    }
}