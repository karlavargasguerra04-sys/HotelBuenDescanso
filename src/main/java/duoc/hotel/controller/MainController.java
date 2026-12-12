package duoc.hotel.controller;

import duoc.hotel.dao.MySqlReservaDao;
import duoc.hotel.model.Reserva;
import duoc.hotel.repository.ReservaRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

public class MainController {

    //region @FXML
    // DATOS HUESPED
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private ComboBox<String> cbNacionalidad;

    // DATOS DE LA RESERVA
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cbTipo;
    @FXML private DatePicker dpInicial;
    @FXML private TextField txtNoches;
    @FXML private TextField txtPersonas;
    @FXML private ComboBox<String> cbEstado;

    // DATOS RESERVA STANDARD
    @FXML private GridPane gpStandard;
    @FXML private CheckBox chkWifi;
    @FXML private CheckBox chkTelevisor;

    // DATOS RESERVA SUPERIOR
    @FXML private GridPane gpSuperior;
    @FXML private CheckBox chkBanera;
    @FXML private CheckBox chkSofa;

    // DATOS RESERVA DELUXE
    @FXML private GridPane gpDeluxe;
    @FXML private CheckBox chkMinibar;
    @FXML private CheckBox chkTerraza;

    // DATOS GIMNASIO
    @FXML private VBox vbxGimnasio;
    @FXML private TextField txtHoras;
    @FXML private Button btnSolicitar;
    @FXML private Button btnDisponibilidad;
    @FXML private Text txtEstado;

    // RESERVAS
    @FXML private TableView<Reserva> tabla;
    @FXML private TableColumn<Reserva, String> colCodigo;
    @FXML private TableColumn<Reserva, String> colRut;
    @FXML private TableColumn<Reserva, String> colNombre;
    @FXML private TableColumn<Reserva, String> colNacionalidad;
    @FXML private TableColumn<Reserva, String> colTipo;
    @FXML private TableColumn<Reserva, String> colFecha;
    @FXML private TableColumn<Reserva, Integer> colNoches;
    @FXML private TableColumn<Reserva, Integer> colPersonas;
    @FXML private TableColumn<Reserva, String> colTotal;

    // BOTONES
    @FXML private Button btnRegistrar;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Button btnLimpiar;
    //endregion

    private final ObservableList<Reserva> filas =
            FXCollections.observableArrayList();

    private final ReservaRepository repository =
            new ReservaRepository(
                    new MySqlReservaDao()
            );

    private Reserva enEdicion;

}
