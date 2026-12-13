package duoc.hotel.controller;

import duoc.hotel.dao.PersistenciaException;
import duoc.hotel.model.*;
import duoc.hotel.repository.ReservaRepository;
import javafx.fxml.FXML;
import javafx.scene.text.Text;
import javafx.scene.control.ComboBox;
import javafx.scene.control.CheckBox;
import javafx.scene.control.DatePicker;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

import javafx.scene.control.TextField;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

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
        private Stage ventana;

        public void configurar(ReservaRepository repository, Reserva reserva, Stage ventana) {
                this.repository = repository;
                this.enEdicion = reserva;
                this.ventana = ventana;
                if (reserva != null) {
                        cargarDatos(reserva);
                }
        }

        @FXML
        private void initialize() {
            cbNacionalidad.getItems().addAll(Huesped.NACIONALIDADES);
            cbTipo.getItems().addAll(Standard.TIPO, Superior.TIPO, Deluxe.TIPO);
            cbEstado.getItems().add(Reserva.ESTADO_SOLICITADA);
            cbEstado.setValue(Reserva.ESTADO_SOLICITADA);
            cbEstado.setDisable(true);
            cbTipo.valueProperty().addListener((observable, anterior, actual) -> actualizarCamposPorTipo());
            actualizarCamposPorTipo();
        }

        private void actualizarCamposPorTipo() {
            String tipo = cbTipo.getValue();
            gpStandard.setDisable(!Standard.TIPO.equals(tipo));
            gpSuperior.setDisable(!Superior.TIPO.equals(tipo));
            gpDeluxe.setDisable(!Deluxe.TIPO.equals(tipo));
            vbxGimnasio.setDisable(!Deluxe.TIPO.equals(tipo));
            if (!Deluxe.TIPO.equals(tipo)) {
                horasGimnasio = 0;
                txtHoras.clear();
                txtEstado.setText("");
            }
        }

        private void cargarDatos(Reserva reserva) {
              txtCodigo.setText(reserva.getCodigo());
              txtCodigo.setDisable(true);
              cbTipo.setValue(reserva.getTipo());
              cbTipo.setDisable(true);
              txtRut.setText(reserva.getRutHuesped());
              txtNombre.setText(reserva.getHuesped().getNombreCompleto());
              cbNacionalidad.setValue(reserva.getHuesped().getNacionalidad());
              dpInicial.setValue(reserva.getFechaInicio());
              txtNoches.setText(String.valueOf(reserva.getNoches()));
              txtPersonas.setText(String.valueOf(reserva.getPersonas()));
              btnAgregar.setText("Guardar");

              cbEstado.getItems().setAll(reserva.getEstado());
              if (Reserva.ESTADO_SOLICITADA.equals(reserva.getEstado())) {
                cbEstado.getItems().add(Reserva.ESTADO_EN_CURSO);
              } else if (Reserva.ESTADO_EN_CURSO.equals(reserva.getEstado())) {
                cbEstado.getItems().add(Reserva.ESTADO_FINALIZADA);
              }

              cbEstado.setValue(reserva.getEstado());
              cbEstado.setDisable(Reserva.ESTADO_FINALIZADA.equals(reserva.getEstado()));

              if (reserva instanceof Standard standard) {
                    chkWifi.setSelected(standard.isWifi());
                    chkTelevisor.setSelected(standard.isTelevisor());
              } else if (reserva instanceof Superior superior) {
                    chkBanera.setSelected(superior.isBanera());
                    chkSofa.setSelected(Superior.SOFA_CAMA.equals(superior.getSalaEstar()));
              } else if (reserva instanceof Deluxe deluxe) {
                    chkMinibar.setSelected(deluxe.isMinibar());
                    chkTerraza.setSelected(deluxe.isTerrazaPrivada());
                    horasGimnasio = deluxe.getHorasGimnasio();
                    txtEstado.setText(deluxe.consultarDisponibilidad());
              }
        }

        private int leerEntero(String texto, String mensaje){
            try{
                return Integer.parseInt(texto.trim());
            }catch(NumberFormatException e){
                throw new IllegalArgumentException(mensaje);
            }
        }

        private double leerDecimal(String texto){
            try{
                double horas= Double.parseDouble(texto.trim().replace(",", "."));
                if(!(horas >=0.5 && horas <=2)){
                    throw new IllegalArgumentException("Solicita horas entre 0.5 y 2");
                }
                return horas;
            }catch(NumberFormatException e){
                throw new IllegalArgumentException("Ingresa las horas en números");
            }
        }


}
