package cl.duoc.gamefix.controller;

import cl.duoc.gamefix.dao.ClienteDAOMySql;
import cl.duoc.gamefix.dao.DispositivoDAOMySql;
import cl.duoc.gamefix.exception.PersistenciaException;
import cl.duoc.gamefix.exception.ReglaNegocioException;
import cl.duoc.gamefix.exception.ValidacionException;
import cl.duoc.gamefix.model.Cliente;
import cl.duoc.gamefix.model.Consola;
import cl.duoc.gamefix.model.Dispositivo;
import cl.duoc.gamefix.model.EstadoReparacion;
import cl.duoc.gamefix.model.IGarantizable;
import cl.duoc.gamefix.model.PCGamer;
import cl.duoc.gamefix.model.TipoDispositivo;
import cl.duoc.gamefix.repository.RepositoryDispositivo;
import cl.duoc.gamefix.util.Formato;
import cl.duoc.gamefix.util.Validaciones;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

//Controlador de la ventana principal: coordina formularios, tablas y mensajes con RepositoryDispositivo.
public class MainController {

    private final RepositoryDispositivo repo = new RepositoryDispositivo(
            new ClienteDAOMySql(),
            new DispositivoDAOMySql()
    );

    // -------------------- Controles Pestaña 1: Dispositivos --------------------
    @FXML private ComboBox<TipoDispositivo> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<Cliente> cbCliente;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtAnioFabricacion;
    @FXML private TextField txtPeso;
    @FXML private ComboBox<EstadoReparacion> cbEstado;
    @FXML private CheckBox chkCoberturaAdicional;

    @FXML private TextField txtAlmacenamiento;
    @FXML private ComboBox<String> cbControlOriginal;

    @FXML private TextField txtRam;
    @FXML private TextField txtGpuRam;

    @FXML private Button btnRegistrarDispositivo;
    @FXML private Button btnCancelarDispositivo;

    @FXML private TableView<Dispositivo> tablaDispositivos;
    @FXML private TableColumn<Dispositivo, String> colCodigo;
    @FXML private TableColumn<Dispositivo, String> colTipo;
    @FXML private TableColumn<Dispositivo, String> colCliente;
    @FXML private TableColumn<Dispositivo, String> colEquipo;
    @FXML private TableColumn<Dispositivo, Integer> colAnio;
    @FXML private TableColumn<Dispositivo, String> colPeso;
    @FXML private TableColumn<Dispositivo, String> colDetalle;
    @FXML private TableColumn<Dispositivo, String> colEstado;
    @FXML private TableColumn<Dispositivo, String> colGarantia;
    @FXML private TableColumn<Dispositivo, String> colCostoEstimado;

    // -------------------- Controles Pestaña 2: Clientes --------------------
    @FXML private TextField txtRutCliente;
    @FXML private TextField txtNombreCliente;
    @FXML private TextField txtTelefonoCliente;
    @FXML private Button btnRegistrarCliente;
    @FXML private Button btnCancelarCliente;

    @FXML private TableView<Cliente> tablaClientes;
    @FXML private TableColumn<Cliente, String> colRutCliente;
    @FXML private TableColumn<Cliente, String> colNombreCliente;
    @FXML private TableColumn<Cliente, String> colTelefonoCliente;

    // -------------------- Barra de estado compartida --------------------
    @FXML private Label lblMensaje;

    /** Dispositivo actualmente en edición; null si se está creando uno nuevo. */
    private Dispositivo dispositivoEnEdicion;

    /** Cliente actualmente en edición; null si se está creando uno nuevo. */
    private Cliente clienteEnEdicion;

    @FXML
    private void initialize() {
        configurarCombos();
        configurarTablaDispositivos();
        configurarTablaClientes();

        limpiarFormularioDispositivo();
        limpiarFormularioCliente();

        cargarClientes();
        cargarDispositivos();
    }

    private void configurarCombos() {
        cbTipo.setItems(FXCollections.observableArrayList(TipoDispositivo.values()));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        cbControlOriginal.setItems(FXCollections.observableArrayList("Sí", "No"));
    }

    private void configurarTablaDispositivos() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo().getEtiqueta()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().toString()));
        colEquipo.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getMarca() + " " + c.getValue().getModelo()));
        colAnio.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getAnioFabricacion()));
        colPeso.setCellValueFactory(c -> new SimpleStringProperty(Formato.kilos(c.getValue().getPeso())));
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(resumirDetalle(c.getValue())));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().getEtiqueta()));
        colGarantia.setCellValueFactory(c -> new SimpleStringProperty(obtenerTextoGarantia(c.getValue())));
        colCostoEstimado.setCellValueFactory(c ->
                new SimpleStringProperty(Formato.pesos(c.getValue().calcularCostoReparacion())));

        tablaDispositivos.setPlaceholder(new Label("No hay dispositivos registrados en taller."));
    }

    private void configurarTablaClientes() {
        colRutCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRut()));
        colNombreCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colTelefonoCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTelefono()));

        tablaClientes.setPlaceholder(new Label("No hay clientes registrados."));
    }

    // =====================================================================
    // MÉTODOS DE DISPOSITIVOS
    // =====================================================================

    @FXML
    private void onRegistrarDispositivo() {
        Dispositivo dispositivo;
        try {
            dispositivo = construirDispositivoDesdeFormulario();
        } catch (ValidacionException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (dispositivoEnEdicion == null) {
                repo.registrarDispositivo(dispositivo);
                cargarDispositivos();
                limpiarFormularioDispositivo();
                mostrarExito("Dispositivo " + dispositivo.getCodigo() + " registrado en estado Recibido. Costo estimado: "
                        + Formato.pesos(dispositivo.calcularCostoReparacion()) + ".");
            } else {
                repo.actualizarDispositivo(dispositivo);
                cargarDispositivos();
                limpiarFormularioDispositivo();
                mostrarExito("Dispositivo " + dispositivo.getCodigo() + " actualizado correctamente.");
            }
        } catch (ReglaNegocioException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditarDispositivo() {
        Dispositivo seleccionado = tablaDispositivos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un dispositivo de la tabla para editar.");
            return;
        }

        dispositivoEnEdicion = seleccionado;
        cbTipo.setValue(seleccionado.getTipo());
        cbTipo.setDisable(true);
        txtCodigo.setText(seleccionado.getCodigo());
        txtCodigo.setDisable(true);
        //el código es inmodificable después del registro

        cbCliente.setValue(seleccionado.getCliente());
        txtMarca.setText(seleccionado.getMarca());
        txtModelo.setText(seleccionado.getModelo());
        txtAnioFabricacion.setText(String.valueOf(seleccionado.getAnioFabricacion()));
        txtPeso.setText(String.valueOf(seleccionado.getPeso()));

        // Habilita solo el estado actual y el siguiente válido.
        EstadoReparacion actual = seleccionado.getEstado();
        EstadoReparacion siguiente = actual.siguiente();
        if (siguiente != null) {
            cbEstado.setItems(FXCollections.observableArrayList(actual, siguiente));
            cbEstado.setDisable(false);
        } else {
            cbEstado.setItems(FXCollections.observableArrayList(actual));
            cbEstado.setDisable(true);
        }
        cbEstado.setValue(actual);

        if (seleccionado instanceof Consola consola) {
            txtAlmacenamiento.setText(String.valueOf(consola.getAlmacenamientoGb()));
            cbControlOriginal.setValue(consola.isControlOriginal() ? "Sí" : "No");
            chkCoberturaAdicional.setSelected(consola.isCoberturaAdicional());
        } else if (seleccionado instanceof PCGamer pc) {
            txtRam.setText(String.valueOf(pc.getRamGb()));
            txtGpuRam.setText(String.valueOf(pc.getGpuRamGb()));
            chkCoberturaAdicional.setSelected(pc.isCoberturaAdicional());
        }

        btnRegistrarDispositivo.setText("Guardar cambios");
        btnCancelarDispositivo.setDisable(false);
        mostrarInfo("Editando dispositivo " + seleccionado.getCodigo() + ". Modifique los datos y guarde.");
    }

    @FXML
    private void onAvanzarEstado() {
        Dispositivo seleccionado = tablaDispositivos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un dispositivo de la tabla para avanzar su estado.");
            return;
        }

        try {
            EstadoReparacion nuevoEstado = repo.avanzarEstado(seleccionado.getCodigo());
            if (dispositivoEnEdicion != null && dispositivoEnEdicion.getCodigo().equals(seleccionado.getCodigo())) {
                limpiarFormularioDispositivo();
            }
            cargarDispositivos();
            mostrarExito("Dispositivo " + seleccionado.getCodigo() + " avanzó a estado: " + nuevoEstado.getEtiqueta() + ".");
        } catch (ReglaNegocioException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onActivarGarantia() {
        Dispositivo seleccionado = tablaDispositivos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un dispositivo de la tabla para activar su garantía extendida.");
            return;
        }

        try {
            repo.activarGarantiaExtendida(seleccionado.getCodigo());
            if (dispositivoEnEdicion != null && dispositivoEnEdicion.getCodigo().equals(seleccionado.getCodigo())) {
                limpiarFormularioDispositivo();
            }
            cargarDispositivos();
            mostrarExito("Garantía extendida activada para el dispositivo " + seleccionado.getCodigo() + ".");
        } catch (ReglaNegocioException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEliminarDispositivo() {
        Dispositivo seleccionado = tablaDispositivos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un dispositivo de la tabla para eliminar.");
            return;
        }

        try {
            repo.eliminarDispositivo(seleccionado.getCodigo());
            if (dispositivoEnEdicion != null && dispositivoEnEdicion.getCodigo().equals(seleccionado.getCodigo())) {
                limpiarFormularioDispositivo();
            }
            cargarDispositivos();
            mostrarExito("Dispositivo " + seleccionado.getCodigo() + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCancelarDispositivo() {
        limpiarFormularioDispositivo();
        mostrarInfo("Edición de dispositivo cancelada.");
    }

    // =====================================================================
    // MÉTODOS DE CLIENTES
    // =====================================================================

    //Se recargan también los dispositivos para que se actualice el nombre del cliente en la tabla principal.
    @FXML
    private void onRegistrarCliente() {
        Cliente cliente;
        try {
            cliente = new Cliente(
                    txtRutCliente.getText(),
                    txtNombreCliente.getText(),
                    txtTelefonoCliente.getText()
            );
        } catch (ValidacionException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (clienteEnEdicion == null) {
                repo.registrarCliente(cliente);
                cargarClientes();
                limpiarFormularioCliente();
                mostrarExito("Cliente " + cliente.getNombre() + " (" + cliente.getRut() + ") registrado.");
            } else {
                repo.actualizarCliente(cliente);
                cargarClientes();
                cargarDispositivos();
                limpiarFormularioCliente();
                mostrarExito("Cliente " + cliente.getNombre() + " actualizado correctamente.");
            }
        } catch (ReglaNegocioException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditarCliente() {
        Cliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un cliente de la tabla para editar.");
            return;
        }

        clienteEnEdicion = seleccionado;
        txtRutCliente.setText(seleccionado.getRut());
        txtRutCliente.setDisable(true);
        txtNombreCliente.setText(seleccionado.getNombre());
        txtTelefonoCliente.setText(seleccionado.getTelefono());

        btnRegistrarCliente.setText("Guardar cambios");
        btnCancelarCliente.setDisable(false);
        mostrarInfo("Editando cliente " + seleccionado.getNombre() + ".");
    }

    @FXML
    private void onEliminarCliente() {
        Cliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un cliente de la tabla para eliminar.");
            return;
        }

        try {
            repo.eliminarCliente(seleccionado.getRut());
            if (clienteEnEdicion != null && clienteEnEdicion.getRut().equals(seleccionado.getRut())) {
                limpiarFormularioCliente();
            }
            cargarClientes();
            mostrarExito("Cliente " + seleccionado.getNombre() + " eliminado correctamente.");
        } catch (ReglaNegocioException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCancelarCliente() {
        limpiarFormularioCliente();
        mostrarInfo("Edición de cliente cancelada.");
    }

    // =====================================================================
    // MÉTODOS AUXILIARES
    // =====================================================================

    private Dispositivo construirDispositivoDesdeFormulario() {
        TipoDispositivo tipo = Validaciones.opcionObligatoria(cbTipo.getValue(), "Tipo de dispositivo");
        String codigo = txtCodigo.getText();
        Cliente cliente = Validaciones.opcionObligatoria(cbCliente.getValue(), "Cliente");
        String marca = txtMarca.getText();
        String modelo = txtModelo.getText();
        int anioFabricacion = Validaciones.parsearEntero(txtAnioFabricacion.getText(), "Año de fabricación");
        double peso = Validaciones.parsearDecimal(txtPeso.getText(), "Peso");
        boolean coberturaAdicional = chkCoberturaAdicional.isSelected();

        Dispositivo dispositivo = switch (tipo) {
            case CONSOLA -> {
                int almacenamiento = Validaciones.parsearEntero(txtAlmacenamiento.getText(), "Almacenamiento (GB)");
                String opcionControl = Validaciones.opcionObligatoria(cbControlOriginal.getValue(), "Control original");
                boolean controlOriginal = "Sí".equals(opcionControl);
                Consola consola = new Consola(
                        codigo, marca, modelo, anioFabricacion, peso, cliente,
                        almacenamiento, controlOriginal, coberturaAdicional
                );
                if (dispositivoEnEdicion instanceof Consola actual && coberturaAdicional) {
                    consola.setGarantiaExtendida(actual.tieneGarantiaExtendida());
                }
                yield consola;
            }
            case PC_GAMER -> {
                int ram = Validaciones.parsearEntero(txtRam.getText(), "Memoria RAM (GB)");
                int gpuRam = Validaciones.parsearEntero(txtGpuRam.getText(), "Tarjeta gráfica (GB)");
                PCGamer pc = new PCGamer(
                        codigo, marca, modelo, anioFabricacion, peso, cliente,
                        ram, gpuRam, coberturaAdicional
                );
                if (dispositivoEnEdicion instanceof PCGamer actual && coberturaAdicional) {
                    pc.setGarantiaExtendida(actual.tieneGarantiaExtendida());
                }
                yield pc;
            }
        };

        if (dispositivoEnEdicion != null && cbEstado.getValue() != null) {
            dispositivo.setEstado(cbEstado.getValue());
        }
        return dispositivo;
    }

    private void actualizarCamposPorTipo() {
        TipoDispositivo tipo = cbTipo.getValue();
        boolean esConsola = tipo == TipoDispositivo.CONSOLA;
        boolean esPcGamer = tipo == TipoDispositivo.PC_GAMER;

        if (dispositivoEnEdicion == null && tipo != null) {
            txtCodigo.setPromptText("Ej: " + tipo.getPrefijo() + "-0001");
        }

        txtAlmacenamiento.setDisable(!esConsola);
        cbControlOriginal.setDisable(!esConsola);

        txtRam.setDisable(!esPcGamer);
        txtGpuRam.setDisable(!esPcGamer);
    }

    private void limpiarFormularioDispositivo() {
        dispositivoEnEdicion = null;
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        txtCodigo.setDisable(false);
        txtCodigo.clear();
        txtCodigo.setPromptText("Ej: GF-C-0001");
        cbCliente.setValue(null);
        txtMarca.clear();
        txtModelo.clear();
        txtAnioFabricacion.clear();
        txtPeso.clear();
        chkCoberturaAdicional.setSelected(false);

        cbEstado.setItems(FXCollections.observableArrayList(EstadoReparacion.RECIBIDO));
        cbEstado.setValue(EstadoReparacion.RECIBIDO);
        cbEstado.setDisable(true);

        txtAlmacenamiento.clear();
        cbControlOriginal.setValue(null);
        txtRam.clear();
        txtGpuRam.clear();

        btnRegistrarDispositivo.setText("Registrar");
        btnCancelarDispositivo.setDisable(true);
        actualizarCamposPorTipo();
        tablaDispositivos.getSelectionModel().clearSelection();
    }

    private void limpiarFormularioCliente() {
        clienteEnEdicion = null;
        txtRutCliente.setDisable(false);
        txtRutCliente.clear();
        txtNombreCliente.clear();
        txtTelefonoCliente.clear();

        btnRegistrarCliente.setText("Registrar cliente");
        btnCancelarCliente.setDisable(true);
        tablaClientes.getSelectionModel().clearSelection();
    }

    private void cargarDispositivos() {
        try {
            tablaDispositivos.setItems(FXCollections.observableArrayList(repo.listarDispositivos()));
            tablaDispositivos.refresh();
        } catch (PersistenciaException e) {
            tablaDispositivos.getItems().clear();
            mostrarError("Error al cargar dispositivos: " + e.getMessage());
        }
    }

    private void cargarClientes() {
        try {
            var clientes = FXCollections.observableArrayList(repo.listarClientes());
            tablaClientes.setItems(clientes);
            tablaClientes.refresh();
            cbCliente.setItems(clientes);
        } catch (PersistenciaException e) {
            tablaClientes.getItems().clear();
            cbCliente.getItems().clear();
            mostrarError("Error al cargar clientes: " + e.getMessage());
        }
    }

    private String obtenerTextoGarantia(Dispositivo dispositivo) {
        if (dispositivo instanceof IGarantizable garantizable) {
            if (garantizable.tieneGarantiaExtendida()) {
                return "Activa";
            }
            boolean conCobertura = (dispositivo instanceof Consola c && c.isCoberturaAdicional())
                    || (dispositivo instanceof PCGamer p && p.isCoberturaAdicional());
            return conCobertura ? "Pendiente (con cob.)" : "No contratada";
        }
        return "No aplica";
    }

    private String resumirDetalle(Dispositivo dispositivo) {
        if (dispositivo instanceof Consola consola) {
            return consola.getAlmacenamientoGb() + " GB / Control orig.: "
                    + (consola.isControlOriginal() ? "Sí" : "No");
        }
        if (dispositivo instanceof PCGamer pc) {
            return pc.getRamGb() + " GB RAM / GPU " + pc.getGpuRamGb() + " GB";
        }
        return "";
    }

    private void mostrarExito(String mensaje) {
        aplicarEstiloMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String mensaje) {
        aplicarEstiloMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String mensaje) {
        aplicarEstiloMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void aplicarEstiloMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}