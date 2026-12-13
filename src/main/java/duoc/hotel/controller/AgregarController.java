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

import java.time.LocalDate;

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

        private Reserva crearDesdeFormulario(){
            Huesped huesped = new Huesped(txtRut.getText(), txtNombre.getText(), cbNacionalidad.getValue());
            String codigo = txtCodigo.getText();
            String tipo = cbTipo.getValue();
            LocalDate fechaInicio = dpInicial.getValue();
            int noches = leerEntero(txtNoches.getText(), "Ingresa las noches en números");
            int personas = leerEntero(txtPersonas.getText(), "Ingresa a las personas en números");
            Reserva reserva;

            if (Standard.TIPO.equals(tipo)) {
                reserva = new Standard(codigo, huesped, fechaInicio, noches, personas, chkWifi.isSelected(), chkTelevisor.isSelected());
            }else if (Superior.TIPO.equals(tipo)) {
                String salaEstar;
                if(chkSofa.isSelected()){
                    salaEstar = Superior.SOFA_CAMA;
                }else{
                    salaEstar = Superior.NORMAL;
                }
                reserva = new Superior(codigo, huesped, fechaInicio, noches, personas, chkBanera.isSelected(), salaEstar);
            }else if (Deluxe.TIPO.equals(tipo)) {
                Deluxe deluxe = new Deluxe(codigo, huesped, fechaInicio, noches, personas, chkMinibar.isSelected(), chkTerraza.isSelected());
                deluxe.setHorasGimnasio(horasGimnasio);
                reserva = deluxe;
            }else{
                throw new IllegalArgumentException("Selecciona un tipo de habitación");
            }
            if (enEdicion != null) {
                reserva.setEstado(enEdicion.getEstado());
                if (!reserva.getEstado().equals(cbEstado.getValue())) {
                    reserva.avanzarEstado();
                }
            }
            return reserva;
        }

        @FXML
        private void solicitarHoras(){
            lblMensaje.setText("");
            try {
                if (crearDesdeFormulario() instanceof  Deluxe deluxe) {
                    deluxe.solicitarHoras(leerDecimal(txtHoras.getText()));
                    horasGimnasio = deluxe.getHorasGimnasio();
                    txtEstado.setText(deluxe.consultarDisponibilidad());
                    txtHoras.clear();
                }
            }catch (IllegalArgumentException e){
                mostrarError(e.getMessage());
            }
        }

        @FXML
        private void consultarDisponibilidad(){
            lblMensaje.setText("");
            try {
                if (crearDesdeFormulario() instanceof  Deluxe deluxe) {
                    txtEstado.setText(deluxe.consultarDisponibilidad());
                }
            }catch (IllegalArgumentException e){
                mostrarError(e.getMessage());
            }
        }

        public void configurar(ReservaRepository repository, Reserva reserva){
            this.repository = repository;
            enEdicion = reserva;
            if (reserva != null) {
                cargarDatos(reserva);
            }
        }

        private void  mostrarError(String mensaje){
            lblMensaje.setText(mensaje);
        }

        @FXML
        private void onRegistrar(){
            if (repository == null) {
                mostrarError("conectar el formulario con la ventana principal");
                return;
            }
            try{
                Reserva reserva = crearDesdeFormulario();
                if (reserva instanceof Deluxe && !txtHoras.getText().isBlank()) {
                    mostrarError("Presiona solicitar o borra las horas antes de guardar");
                    return;
                }
                if (enEdicion == null) {
                    repository.registrar(reserva);
                }else{
                    repository.actualizar(enEdicion, reserva);
                }
                limpiarFormulario();
                lblMensaje.setText("Reserva guardada correctamente");
            }catch (IllegalArgumentException | IllegalStateException | PersistenciaException e){
                mostrarError(e.getMessage());
            }
        }

        @FXML
        private void onCancelar(){
            limpiarFormulario();
            lblMensaje.setText("");
        }

        private void limpiarFormulario() {
            enEdicion = null;
            txtRut.clear();
            txtNombre.clear();
            cbNacionalidad.setValue(null);
            txtCodigo.clear();
            txtCodigo.setDisable(false);
            cbTipo.setValue(null);
            cbTipo.setDisable(false);
            dpInicial.setValue(null);
            txtNoches.clear();
            txtPersonas.clear();
            cbEstado.getItems().setAll(Reserva.ESTADO_SOLICITADA);
            cbEstado.setValue(Reserva.ESTADO_SOLICITADA);
            cbEstado.setDisable(true);
            chkWifi.setSelected(false);
            chkTelevisor.setSelected(false);
            chkBanera.setSelected(false);
            chkSofa.setSelected(false);
            chkMinibar.setSelected(false);
            chkTerraza.setSelected(false);
            horasGimnasio = 0;
            txtHoras.clear();
            txtEstado.setText("");
            actualizarCamposPorTipo();
            btnAgregar.setText("Agregar");
        }

}
