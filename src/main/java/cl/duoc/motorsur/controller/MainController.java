package cl.duoc.motorsur.controller;

import cl.duoc.motorsur.dao.PersistenciaException;
import cl.duoc.motorsur.dao.PropietarioDAO;
import cl.duoc.motorsur.dao.SQLPropietarioDAO;
import cl.duoc.motorsur.dao.SQLVehiculoDAO;
import cl.duoc.motorsur.dao.VehiculoDAO;
import cl.duoc.motorsur.model.Auto;
import cl.duoc.motorsur.model.Camion;
import cl.duoc.motorsur.model.Motocicleta;
import cl.duoc.motorsur.model.Propietario;
import cl.duoc.motorsur.model.Vehiculo;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;
import java.util.List;

public class MainController {

    // Controles Pestaña Vehículos
    @FXML private ComboBox<String> cbTipoVehiculo;
    @FXML private TextField txtPatente;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtAnio;
    @FXML private ComboBox<String> cbEstado;
    @FXML private ComboBox<Propietario> cbPropietario;
    @FXML private DatePicker dpFechaIngreso;

    // Campos específicos por subclase
    @FXML private TextField txtPuertas;
    @FXML private ComboBox<String> cbCombustible;
    @FXML private TextField txtCilindrada;
    @FXML private TextField txtTipoMoto;
    @FXML private TextField txtToneladas;
    @FXML private TextField txtEjes;

    @FXML private Button btnRegistrarVehiculo;
    @FXML private TextField txtBuscarVehiculo;
    @FXML private ComboBox<String> cbFiltroTipo;
    @FXML private ComboBox<String> cbFiltroEstado;

    @FXML private TableView<Vehiculo> tablaVehiculos;
    @FXML private TableColumn<Vehiculo, String> colPatente;
    @FXML private TableColumn<Vehiculo, String> colTipo;
    @FXML private TableColumn<Vehiculo, String> colMarca;
    @FXML private TableColumn<Vehiculo, String> colModelo;
    @FXML private TableColumn<Vehiculo, Integer> colAnio;
    @FXML private TableColumn<Vehiculo, String> colEstado;
    @FXML private TableColumn<Vehiculo, String> colPropietario;
    @FXML private TableColumn<Vehiculo, String> colDetalle;

    // Controles Pestaña Propietarios
    @FXML private TextField txtRut;
    @FXML private TextField txtNombreProp;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCorreo;
    @FXML private Button btnRegistrarProp;

    @FXML private TableView<Propietario> tablaPropietarios;
    @FXML private TableColumn<Propietario, String> colRut;
    @FXML private TableColumn<Propietario, String> colNombreProp;
    @FXML private TableColumn<Propietario, String> colTelefono;
    @FXML private TableColumn<Propietario, String> colCorreo;

    // Área de mensajes global
    @FXML private Label lblMensaje;

    private final VehiculoDAO vehiculoDAO = new SQLVehiculoDAO();
    private final PropietarioDAO propietarioDAO = new SQLPropietarioDAO();

    private boolean modoEdicionVehiculo = false;
    private boolean modoEdicionPropietario = false;

    @FXML
    public void initialize() {
        configurarCombos();
        configurarTablas();
        actualizarEstadoCamposEspecificos();
        dpFechaIngreso.setValue(LocalDate.now());
        cargarPropietarios();
        cargarVehiculos();
    }

    private void configurarCombos() {
        cbTipoVehiculo.setItems(FXCollections.observableArrayList("AUTO", "MOTOCICLETA", "CAMION"));
        cbEstado.setItems(FXCollections.observableArrayList(
                "INGRESADO", "EN_DIAGNOSTICO", "EN_REPARACION",
                "ESPERA_REPUESTOS", "LISTO_ENTREGA", "ENTREGADO"
        ));
        cbEstado.setValue("INGRESADO");
        cbCombustible.setItems(FXCollections.observableArrayList("Bencina", "Diésel", "Híbrido", "Eléctrico"));

        cbFiltroTipo.setItems(FXCollections.observableArrayList("TODOS", "AUTO", "MOTOCICLETA", "CAMION"));
        cbFiltroTipo.setValue("TODOS");

        cbFiltroEstado.setItems(FXCollections.observableArrayList(
                "TODOS", "INGRESADO", "EN_DIAGNOSTICO", "EN_REPARACION",
                "ESPERA_REPUESTOS", "LISTO_ENTREGA", "ENTREGADO"
        ));
        cbFiltroEstado.setValue("TODOS");
    }

    private void configurarTablas() {
        colPatente.setCellValueFactory(new PropertyValueFactory<>("patente"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipoVehiculo"));
        colMarca.setCellValueFactory(new PropertyValueFactory<>("marca"));
        colModelo.setCellValueFactory(new PropertyValueFactory<>("modelo"));
        colAnio.setCellValueFactory(new PropertyValueFactory<>("anio"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colPropietario.setCellValueFactory(new PropertyValueFactory<>("nombrePropietario"));
        colDetalle.setCellValueFactory(new PropertyValueFactory<>("detalleEspecifico"));

        colRut.setCellValueFactory(new PropertyValueFactory<>("rut"));
        colNombreProp.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        colCorreo.setCellValueFactory(new PropertyValueFactory<>("correo"));
    }

    @FXML
    public void onCambioTipoVehiculo() {
        actualizarEstadoCamposEspecificos();
    }

    private void actualizarEstadoCamposEspecificos() {
        String tipo = cbTipoVehiculo.getValue();
        boolean esAuto = "AUTO".equals(tipo);
        boolean esMoto = "MOTOCICLETA".equals(tipo);
        boolean esCamion = "CAMION".equals(tipo);

        txtPuertas.setDisable(!esAuto);
        cbCombustible.setDisable(!esAuto);

        txtCilindrada.setDisable(!esMoto);
        txtTipoMoto.setDisable(!esMoto);

        txtToneladas.setDisable(!esCamion);
        txtEjes.setDisable(!esCamion);
    }

    private void cargarPropietarios() {
        try {
            List<Propietario> lista = propietarioDAO.obtenerTodos();
            tablaPropietarios.setItems(FXCollections.observableArrayList(lista));
            cbPropietario.setItems(FXCollections.observableArrayList(lista));
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void cargarVehiculos() {
        try {
            String texto = txtBuscarVehiculo.getText();
            String tipo = cbFiltroTipo.getValue();
            String estado = cbFiltroEstado.getValue();
            List<Vehiculo> lista = vehiculoDAO.obtenerFiltrados(texto, tipo, estado);
            tablaVehiculos.setItems(FXCollections.observableArrayList(lista));
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    // ==================== CRUD VEHÍCULOS ====================

    @FXML
    public void onRegistrarVehiculo() {
        try {
            String tipo = cbTipoVehiculo.getValue();
            String patente = txtPatente.getText().trim().toUpperCase();
            String marca = txtMarca.getText().trim();
            String modelo = txtModelo.getText().trim();
            String anioTexto = txtAnio.getText().trim();
            String estado = cbEstado.getValue();
            Propietario propietario = cbPropietario.getValue();
            LocalDate fecha = dpFechaIngreso.getValue();

            if (tipo == null || patente.isEmpty() || marca.isEmpty() || modelo.isEmpty()
                    || anioTexto.isEmpty() || estado == null || propietario == null || fecha == null) {
                mostrarError("Complete todos los campos obligatorios del vehículo.");
                return;
            }

            int anio;
            try {
                anio = Integer.parseInt(anioTexto);
                if (anio < 1950 || anio > LocalDate.now().getYear() + 1) {
                    mostrarError("Ingrese un año válido para el vehículo.");
                    return;
                }
            } catch (NumberFormatException ex) {
                mostrarError("El año debe ser un número entero.");
                return;
            }

            Vehiculo vehiculo;
            if ("AUTO".equals(tipo)) {
                if (txtPuertas.getText().trim().isEmpty() || cbCombustible.getValue() == null) {
                    mostrarError("Ingrese la cantidad de puertas y el combustible del auto.");
                    return;
                }
                int puertas = Integer.parseInt(txtPuertas.getText().trim());
                vehiculo = new Auto(patente, marca, modelo, anio, estado, propietario, fecha,
                        puertas, cbCombustible.getValue());
            } else if ("MOTOCICLETA".equals(tipo)) {
                if (txtCilindrada.getText().trim().isEmpty() || txtTipoMoto.getText().trim().isEmpty()) {
                    mostrarError("Ingrese la cilindrada y el tipo de motocicleta.");
                    return;
                }
                int cilindrada = Integer.parseInt(txtCilindrada.getText().trim());
                vehiculo = new Motocicleta(patente, marca, modelo, anio, estado, propietario, fecha,
                        cilindrada, txtTipoMoto.getText().trim());
            } else {
                if (txtToneladas.getText().trim().isEmpty() || txtEjes.getText().trim().isEmpty()) {
                    mostrarError("Ingrese la capacidad en toneladas y cantidad de ejes del camión.");
                    return;
                }
                double toneladas = Double.parseDouble(txtToneladas.getText().trim());
                int ejes = Integer.parseInt(txtEjes.getText().trim());
                vehiculo = new Camion(patente, marca, modelo, anio, estado, propietario, fecha,
                        toneladas, ejes);
            }

            if (!modoEdicionVehiculo) {
                if (vehiculoDAO.existePatente(patente)) {
                    mostrarError("Ya existe un vehículo registrado con la patente " + patente + ".");
                    return;
                }
                // Regla de negocio: máximo 3 vehículos activos por propietario
                int activos = vehiculoDAO.contarActivosPorPropietario(propietario.getRut());
                if (activos >= 3 && !"ENTREGADO".equals(estado)) {
                    mostrarError("El propietario " + propietario.getNombre() + " ya tiene 3 vehículos activos en el taller.");
                    return;
                }
                vehiculoDAO.insertar(vehiculo);
                mostrarExito("Vehículo " + patente + " registrado correctamente.");
            } else {
                vehiculoDAO.actualizar(vehiculo);
                mostrarExito("Vehículo " + patente + " actualizado correctamente.");
            }

            limpiarFormularioVehiculo();
            cargarVehiculos();

        } catch (NumberFormatException ex) {
            mostrarError("Verifique que puertas, cilindrada, ejes y toneladas sean valores numéricos válidos.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    public void onEditarVehiculo() {
        Vehiculo seleccionado = tablaVehiculos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un vehículo de la tabla para editar.");
            return;
        }

        modoEdicionVehiculo = true;
        btnRegistrarVehiculo.setText("Guardar cambios");
        txtPatente.setDisable(true);
        cbTipoVehiculo.setDisable(true);

        cbTipoVehiculo.setValue(seleccionado.getTipoVehiculo());
        actualizarEstadoCamposEspecificos();

        txtPatente.setText(seleccionado.getPatente());
        txtMarca.setText(seleccionado.getMarca());
        txtModelo.setText(seleccionado.getModelo());
        txtAnio.setText(String.valueOf(seleccionado.getAnio()));
        cbEstado.setValue(seleccionado.getEstado());
        dpFechaIngreso.setValue(seleccionado.getFechaIngreso());

        for (Propietario p : cbPropietario.getItems()) {
            if (p.getRut().equals(seleccionado.getPropietario().getRut())) {
                cbPropietario.setValue(p);
                break;
            }
        }

        if (seleccionado instanceof Auto) {
            Auto a = (Auto) seleccionado;
            txtPuertas.setText(String.valueOf(a.getCantidadPuertas()));
            cbCombustible.setValue(a.getTipoCombustible());
        } else if (seleccionado instanceof Motocicleta) {
            Motocicleta m = (Motocicleta) seleccionado;
            txtCilindrada.setText(String.valueOf(m.getCilindrada()));
            txtTipoMoto.setText(m.getTipoMoto());
        } else if (seleccionado instanceof Camion) {
            Camion c = (Camion) seleccionado;
            txtToneladas.setText(String.valueOf(c.getCapacidadToneladas()));
            txtEjes.setText(String.valueOf(c.getCantidadEjes()));
        }

        mostrarExito("Editando vehículo " + seleccionado.getPatente() + ".");
    }

    @FXML
    public void onEliminarVehiculo() {
        Vehiculo seleccionado = tablaVehiculos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un vehículo de la tabla para eliminar.");
            return;
        }
        try {
            vehiculoDAO.eliminar(seleccionado.getPatente());
            mostrarExito("Vehículo " + seleccionado.getPatente() + " eliminado.");
            limpiarFormularioVehiculo();
            cargarVehiculos();
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    public void onCancelarVehiculo() {
        limpiarFormularioVehiculo();
        lblMensaje.setText("");
    }

    private void limpiarFormularioVehiculo() {
        modoEdicionVehiculo = false;
        btnRegistrarVehiculo.setText("Registrar");
        txtPatente.setDisable(false);
        cbTipoVehiculo.setDisable(false);

        cbTipoVehiculo.setValue(null);
        txtPatente.clear();
        txtMarca.clear();
        txtModelo.clear();
        txtAnio.clear();
        cbEstado.setValue("INGRESADO");
        cbPropietario.setValue(null);
        dpFechaIngreso.setValue(LocalDate.now());

        txtPuertas.clear();
        cbCombustible.setValue(null);
        txtCilindrada.clear();
        txtTipoMoto.clear();
        txtToneladas.clear();
        txtEjes.clear();
        actualizarEstadoCamposEspecificos();
    }

    @FXML
    public void onFiltrarVehiculos() {
        cargarVehiculos();
    }

    @FXML
    public void onLimpiarFiltros() {
        txtBuscarVehiculo.clear();
        cbFiltroTipo.setValue("TODOS");
        cbFiltroEstado.setValue("TODOS");
        cargarVehiculos();
    }

    // ==================== CRUD PROPIETARIOS ====================

    @FXML
    public void onRegistrarPropietario() {
        String rut = txtRut.getText().trim();
        String nombre = txtNombreProp.getText().trim();
        String telefono = txtTelefono.getText().trim();
        String correo = txtCorreo.getText().trim();

        if (rut.isEmpty() || nombre.isEmpty() || telefono.isEmpty() || correo.isEmpty()) {
            mostrarError("Complete todos los datos del propietario.");
            return;
        }

        Propietario prop = new Propietario(rut, nombre, telefono, correo);
        try {
            if (!modoEdicionPropietario) {
                propietarioDAO.insertar(prop);
                mostrarExito("Propietario " + nombre + " registrado correctamente.");
            } else {
                propietarioDAO.actualizar(prop);
                mostrarExito("Propietario " + nombre + " actualizado correctamente.");
            }
            limpiarFormularioPropietario();
            cargarPropietarios();
            cargarVehiculos();
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    public void onEditarPropietario() {
        Propietario seleccionado = tablaPropietarios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un propietario de la tabla para editar.");
            return;
        }
        modoEdicionPropietario = true;
        btnRegistrarProp.setText("Guardar cambios");
        txtRut.setDisable(true);

        txtRut.setText(seleccionado.getRut());
        txtNombreProp.setText(seleccionado.getNombre());
        txtTelefono.setText(seleccionado.getTelefono());
        txtCorreo.setText(seleccionado.getCorreo());
        mostrarExito("Editando propietario " + seleccionado.getNombre() + ".");
    }

    @FXML
    public void onEliminarPropietario() {
        Propietario seleccionado = tablaPropietarios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un propietario de la tabla para eliminar.");
            return;
        }
        try {
            propietarioDAO.eliminar(seleccionado.getRut());
            mostrarExito("Propietario eliminado correctamente.");
            limpiarFormularioPropietario();
            cargarPropietarios();
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    public void onCancelarPropietario() {
        limpiarFormularioPropietario();
        lblMensaje.setText("");
    }

    private void limpiarFormularioPropietario() {
        modoEdicionPropietario = false;
        btnRegistrarProp.setText("Registrar");
        txtRut.setDisable(false);
        txtRut.clear();
        txtNombreProp.clear();
        txtTelefono.clear();
        txtCorreo.clear();
    }

    // ==================== MENSAJES ====================

    private void mostrarError(String mensaje) {
        lblMensaje.setStyle("-fx-padding: 6; -fx-background-color: #fdecea; -fx-border-color: #f5c2c7; -fx-text-fill: #842029;");
        lblMensaje.setText(mensaje);
    }

    private void mostrarExito(String mensaje) {
        lblMensaje.setStyle("-fx-padding: 6; -fx-background-color: #d1e7dd; -fx-border-color: #badbcc; -fx-text-fill: #0f5132;");
        lblMensaje.setText(mensaje);
    }
}