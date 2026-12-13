package duoc.hotel.controller;

import duoc.hotel.dao.MySqlReservaDao;
import duoc.hotel.dao.PersistenciaException;
import duoc.hotel.model.Reserva;
import duoc.hotel.repository.ReservaRepository;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class MainController {

    //region @FXML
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
    //endregion

    private final ObservableList<Reserva> filas =
            FXCollections.observableArrayList();

    private final ReservaRepository repository =
            new ReservaRepository(
                    new MySqlReservaDao()
            );

    private Reserva enEdicion;
    private int cantidadReservas;
    private double totalReservas;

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
        btnEditar.setDisable(true);
        btnEliminar.setDisable(true);
        tabla.getSelectionModel().selectedItemProperty().addListener(
                (obs, anterior, actual) -> {
                    btnEditar.setDisable(actual == null);
                    btnEliminar.setDisable(actual == null);
                });

        btnEliminar.setOnAction(evento -> eliminar());

        cargarTabla();
    }


    private void cargarTabla() {
        try {
            repository.cargar();
            actualizarTabla();
            tabla.setPlaceholder(new Label("No hay reservas registradas."));
        } catch (PersistenciaException e) {
            tabla.setPlaceholder(new Label(e.getMessage()));
        }
    }

    private void actualizarTabla() {
        List<Reserva> reservas = repository.listar();

        filas.setAll(reservas);
        calcularIndicadores(reservas);
    }

    private void calcularIndicadores(List<Reserva> reservas) {
        cantidadReservas = reservas.size();
        totalReservas = 0;

        for (Reserva reserva : reservas) {
            totalReservas += reserva.calcularCostoEstadia();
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
