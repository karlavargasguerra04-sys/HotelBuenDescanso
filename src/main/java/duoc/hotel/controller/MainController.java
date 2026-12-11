package duoc.hotel.controller;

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
    @FXML private ComboBox cbNacionalidad;

    // DATOS DE LA RESERVA
    @FXML private TextField txtCodigo;
    @FXML private ComboBox cbTipo;
    @FXML private DatePicker dpInicial;
    @FXML private TextField txtNoches;
    @FXML private TextField txtPersonas;
    @FXML private ComboBox cbEstado;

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
    @FXML private TableView tabla;
    @FXML private TableColumn colCodigo;
    @FXML private TableColumn colRut;
    @FXML private TableColumn colNombre;
    @FXML private TableColumn colNacionalidad;
    @FXML private TableColumn colTipo;
    @FXML private TableColumn colFecha;
    @FXML private TableColumn colNoches;
    @FXML private TableColumn colPersonas;
    @FXML private TableColumn colTotal;

    // BOTONES
    @FXML private Button btnRegistrar;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Button btnLimpiar;
    //endregion


}
