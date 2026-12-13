package duoc.hotel.controller;

import duoc.hotel.model.Reserva;
import duoc.hotel.repository.ReservaRepository;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

import java.awt.*;

public class AgregarController {
    public class AgregarController {
        @FXML private TextField txtRut;
        @FXML private TextField txtNombre;
        @FXML private TextField txtCodigo;
        @FXML private TextField txtNoches;
        @FXML private TextField txtPersonas;
        @FXML private TextField txtHoras;
        @FXML private ComboBox<String> cbNacionalidad;
        @FXML private ComboBox<String> cbTipo;
        @FXML private ComboBox<String> cbEstado;
        @FXML private DatePicker dpInicial;
        @FXML private GridPane gpStandard;
        @FXML private GridPane gpSuperior;
        @FXML private GridPane gpDeluxe;
        @FXML private CheckBox chkWifi;
        @FXML private CheckBox chkTelevisor;
        @FXML private CheckBox chkBanera;
        @FXML private CheckBox chkSofa;
        @FXML private CheckBox chkMinibar;
        @FXML private CheckBox chkTerraza;
        @FXML private VBox vbxGimnasio;
        @FXML private Text txtEstado;
        @FXML private Button btnSolicitar;
        @FXML private Button btnDisponibilidad;
        @FXML private Button btnAgregar;
        @FXML private Button btnCancelar;
        @FXML private Label lblMensaje;

        private ReservaRepository repository;
        private Reserva enEdicion;
        private double horasGimnasio;
}
