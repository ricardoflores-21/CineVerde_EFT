package cl.duoc.cineverde.controller;

import cl.duoc.cineverde.dao.ContenidoH2DAO;
import cl.duoc.cineverde.dao.PersistenciaException;
import cl.duoc.cineverde.model.Contenido;
import cl.duoc.cineverde.model.Pelicula;
import cl.duoc.cineverde.model.Serie;
import cl.duoc.cineverde.repository.ContenidoRepository;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;

public class MainController {

    private static final String TIPO_PELICULA = "Película";
    private static final String TIPO_SERIE = "Serie";
    private static final String TEXTO_REGISTRAR = "Registrar";
    private static final String TEXTO_GUARDAR = "Guardar cambios";

    // --- Formulario ---
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtTitulo;
    @FXML private TextField txtCopias;
    @FXML private TextField txtDuracion;
    @FXML private TextField txtGenero;
    @FXML private CheckBox chkEstreno;
    @FXML private CheckBox chkPromocion;
    @FXML private CheckBox chkPackCompleto;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    // --- Búsqueda y filtro ---
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;

    // --- Tabla ---
    @FXML private TableView<Contenido> tablaContenidos;
    @FXML private TableColumn<Contenido, Number> colId;
    @FXML private TableColumn<Contenido, String> colTipo;
    @FXML private TableColumn<Contenido, String> colTitulo;
    @FXML private TableColumn<Contenido, Number> colCopias;
    @FXML private TableColumn<Contenido, Number> colDuracion;
    @FXML private TableColumn<Contenido, Number> colCosto;

    // --- Indicadores y mensajes ---
    @FXML private Label lblTotalTitulos;
    @FXML private Label lblSumaCostos;
    @FXML private Label lblMensaje;

    private final ObservableList<Contenido> contenidos = FXCollections.observableArrayList();
    private FilteredList<Contenido> contenidosFiltrados;
    private final ContenidoRepository repository = new ContenidoRepository(new ContenidoH2DAO());
    private final NumberFormat formatoPesos = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL"));

    private Contenido contenidoEnEdicion;

    @FXML
    private void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(TIPO_PELICULA, TIPO_SERIE));
        cmbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        cmbFiltroTipo.setItems(FXCollections.observableArrayList("Todos", TIPO_PELICULA, TIPO_SERIE));
        cmbFiltroTipo.setValue("Todos");

        configurarTabla();

        contenidosFiltrados = new FilteredList<>(contenidos, c -> true);
        tablaContenidos.setItems(contenidosFiltrados);

        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());
        cmbFiltroTipo.valueProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());

        actualizarCamposPorTipo();
        btnCancelar.setDisable(true);
        cargarContenidos();
    }

    private void configurarTabla() {
        colId.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getId()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipo()));
        colTitulo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTitulo()));
        colCopias.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getCopias()));
        colDuracion.setCellValueFactory(d -> new SimpleDoubleProperty(d.getValue().getDuracion()));
        colCosto.setCellValueFactory(d -> new SimpleDoubleProperty(d.getValue().calcularCostoArriendo()));

        colCosto.setCellFactory(columna -> new TableCell<>() {
            @Override
            protected void updateItem(Number valor, boolean vacia) {
                super.updateItem(valor, vacia);
                setText(vacia || valor == null ? null : "$" + formatoPesos.format(valor.doubleValue()));
            }
        });
    }

    private void aplicarFiltros() {
        String texto = (txtBuscar.getText() == null) ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipoFiltro = cmbFiltroTipo.getValue();

        contenidosFiltrados.setPredicate(c -> {
            boolean coincideTipo = "Todos".equals(tipoFiltro) || tipoFiltro == null || c.getTipo().equals(tipoFiltro);
            boolean coincideTexto = texto.isEmpty()
                    || c.getTitulo().toLowerCase().contains(texto)
                    || String.valueOf(c.getId()).contains(texto);
            return coincideTipo && coincideTexto;
        });
        actualizarIndicadores();
    }

    private void actualizarIndicadores() {
        double suma = 0;
        for (Contenido c : contenidosFiltrados) {
            suma += c.calcularCostoArriendo();
        }
        lblTotalTitulos.setText(String.valueOf(contenidosFiltrados.size()));
        lblSumaCostos.setText("$" + formatoPesos.format(suma));
    }

    @FXML
    private void onRegistrar() {
        Contenido contenido;
        try {
            contenido = crearContenidoDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarMensaje(e.getMessage());
            return;
        }

        try {
            if (contenidoEnEdicion == null) {
                repository.registrar(contenido);
                mostrarMensaje(contenido.getTitulo() + " (" + contenido.getTipo() + ") registrado correctamente.");
            } else {
                contenido.setId(contenidoEnEdicion.getId());
                repository.actualizar(contenido);
                mostrarMensaje(contenido.getTitulo() + " (" + contenido.getTipo() + ") actualizado correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarMensaje("Error al guardar la información: " + e.getMessage());
            return;
        }

        recargarTabla();
        limpiarFormulario();
    }

    @FXML
    private void onEditar() {
        Contenido seleccionado = tablaContenidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Debe seleccionar un título de la tabla para editarlo.");
            return;
        }

        contenidoEnEdicion = seleccionado;
        cmbTipo.setValue(seleccionado.getTipo());
        cmbTipo.setDisable(true);
        txtTitulo.setText(seleccionado.getTitulo());
        txtCopias.setText(String.valueOf(seleccionado.getCopias()));
        txtDuracion.setText(String.valueOf(seleccionado.getDuracion()));
        if (seleccionado instanceof Pelicula pelicula) {
            txtGenero.setText(pelicula.getGenero());
            chkEstreno.setSelected(pelicula.isEstreno());
            chkPromocion.setSelected(pelicula.estaEnPromocion());
        } else if (seleccionado instanceof Serie serie) {
            chkPackCompleto.setSelected(serie.isPackCompleto());
        }

        btnRegistrar.setText(TEXTO_GUARDAR);
        btnCancelar.setDisable(false);
        mostrarMensaje("Editando " + seleccionado.getTitulo() + " (" + seleccionado.getTipo()
                + "). Modifica los datos y presiona " + TEXTO_GUARDAR + ".");
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarMensaje("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        Contenido seleccionado = tablaContenidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Debe seleccionar un título de la tabla para eliminarlo.");
            return;
        }

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Confirmar eliminación");
        alerta.setHeaderText("¿Eliminar " + seleccionado.getTitulo() + "?");
        alerta.setContentText("Esta acción no se puede deshacer.");
        Optional<ButtonType> resultado = alerta.showAndWait();

        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                repository.eliminar(seleccionado.getId());
            } catch (PersistenciaException e) {
                mostrarMensaje("Error al eliminar la información: " + e.getMessage());
                return;
            }

            if (seleccionado == contenidoEnEdicion) {
                limpiarFormulario();
            }
            recargarTabla();
            mostrarMensaje(seleccionado.getTitulo() + " (" + seleccionado.getTipo() + ") eliminado.");
        }
    }

    private void cargarContenidos() {
        if (recargarTabla()) {
            mostrarMensaje(contenidos.isEmpty()
                    ? "No hay títulos registrados."
                    : contenidos.size() + " título(s) cargado(s) desde H2.");
        }
    }

    private boolean recargarTabla() {
        try {
            contenidos.setAll(repository.obtenerTodos());
            aplicarFiltros();
            return true;
        } catch (PersistenciaException e) {
            contenidos.clear();
            aplicarFiltros();
            mostrarMensaje("Error al leer la información: " + e.getMessage());
            return false;
        }
    }

    private Contenido crearContenidoDesdeFormulario() {
        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Tipo: debe seleccionar Película o Serie.");
        }
        if (txtTitulo.getText().trim().isEmpty()) {
            throw new IllegalArgumentException("Título: no puede estar vacío.");
        }
        String titulo = txtTitulo.getText().trim();
        int copias = leerCopias();
        double duracion = leerDuracion();

        if (TIPO_PELICULA.equals(tipo)) {
            String genero = txtGenero.getText().trim();
            if (genero.isEmpty()) {
                throw new IllegalArgumentException("Género: no puede estar vacío.");
            }
            Pelicula pelicula = new Pelicula(titulo, copias, duracion, genero, chkEstreno.isSelected());
            if (chkPromocion.isSelected()) {
                pelicula.marcarEnPromocion();
            }
            return pelicula;
        }
        return new Serie(titulo, copias, duracion, chkPackCompleto.isSelected());
    }

    private int leerCopias() {
        int copias;
        try {
            copias = Integer.parseInt(txtCopias.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Copias: debe ser un número entero entre 0 y 30.");
        }
        if (copias < 0 || copias > 30) {
            throw new IllegalArgumentException("Copias: debe estar entre 0 y 30.");
        }
        return copias;
    }

    private double leerDuracion() {
        double duracion;
        try {
            duracion = Double.parseDouble(txtDuracion.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Duración: debe ser un número mayor que cero.");
        }
        if (duracion <= 0) {
            throw new IllegalArgumentException("Duración: debe ser mayor que cero.");
        }
        return duracion;
    }

    private void actualizarCamposPorTipo() {
        boolean esPelicula = TIPO_PELICULA.equals(cmbTipo.getValue());
        boolean esSerie = TIPO_SERIE.equals(cmbTipo.getValue());
        txtGenero.setDisable(!esPelicula);
        chkEstreno.setDisable(!esPelicula);
        chkPromocion.setDisable(!esPelicula);
        chkPackCompleto.setDisable(!esSerie);
    }

    private void limpiarFormulario() {
        contenidoEnEdicion = null;
        cmbTipo.setDisable(false);
        cmbTipo.setValue(null);
        txtTitulo.clear();
        txtCopias.clear();
        txtDuracion.clear();
        txtGenero.clear();
        chkEstreno.setSelected(false);
        chkPromocion.setSelected(false);
        chkPackCompleto.setSelected(false);
        btnRegistrar.setText(TEXTO_REGISTRAR);
        btnCancelar.setDisable(true);
        tablaContenidos.getSelectionModel().clearSelection();
    }

    private void mostrarMensaje(String mensaje) {
        lblMensaje.setText(mensaje);
    }
}
