package com.duoc.biblio_db.controller;

import com.duoc.biblio_db.exception.PersistenciaException;
import com.duoc.biblio_db.exception.ValidacionException;
import com.duoc.biblio_db.model.EstadoMaterial;
import com.duoc.biblio_db.model.GeneroLiterario;
import com.duoc.biblio_db.model.Libro;
import com.duoc.biblio_db.model.MaterialBibliografico;
import com.duoc.biblio_db.model.Miembro;
import com.duoc.biblio_db.model.Periodicidad;
import com.duoc.biblio_db.model.Revista;
import com.duoc.biblio_db.repository.MaterialRepository;
import com.duoc.biblio_db.repository.MiembroRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class MainController {

    @FXML private
    ComboBox<String> cmbTipo;
    @FXML private
    TextField txtCodigo;
    @FXML private
    TextField txtTitulo;
    @FXML private
    TextField txtAutor;
    @FXML private
    TextField txtAnio;

    @FXML private
    TextField txtIsbn;
    @FXML private
    TextField txtPaginas;
    @FXML private
    ComboBox<String> cmbGenero;

    @FXML private
    TextField txtEdicion;
    @FXML private
    ComboBox<String> cmbPeriodicidad;

    @FXML private
    ComboBox<String> cmbFiltroTipo;
    @FXML private
    TextField txtBuscar;

    @FXML private
    TableView<MaterialBibliografico> tablaMateriales;
    @FXML private
    TableColumn<MaterialBibliografico, String> colCodigo;
    @FXML private
    TableColumn<MaterialBibliografico, String> colTipo;
    @FXML private
    TableColumn<MaterialBibliografico, String> colTitulo;
    @FXML private
    TableColumn<MaterialBibliografico, String> colAutor;
    @FXML private
    TableColumn<MaterialBibliografico, String> colEstado;
    @FXML private
    TableColumn<MaterialBibliografico, Integer> colValor;
    @FXML private
    TableColumn<MaterialBibliografico, String> colMiembro;

    @FXML private ComboBox<Miembro> cmbMiembro;

    private final MaterialRepository materialRepo = new MaterialRepository();
    private final MiembroRepository miembroRepo = new MiembroRepository();
    private List<MaterialBibliografico> listaCompleta = new ArrayList<>();

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList("LIBRO", "REVISTA"));
        cmbTipo.setValue("LIBRO");

        cmbGenero.setItems(FXCollections.observableArrayList(
                GeneroLiterario.NOVELA,
                GeneroLiterario.CIENCIA_FICCION,
                GeneroLiterario.HISTORIA,
                GeneroLiterario.TECNICO,
                GeneroLiterario.INFANTIL
        ));

        cmbPeriodicidad.setItems(FXCollections.observableArrayList(
                Periodicidad.SEMANAL,
                Periodicidad.MENSUAL,
                Periodicidad.TRIMESTRAL,
                Periodicidad.ANUAL
        ));

        cmbFiltroTipo.setItems(FXCollections.observableArrayList("Todos", "LIBRO", "REVISTA"));
        cmbFiltroTipo.setValue("Todos");

        // Enlace de columnas (RF2)
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipoMaterial"));
        colTitulo.setCellValueFactory(new PropertyValueFactory<>("titulo"));
        colAutor.setCellValueFactory(new PropertyValueFactory<>("autor"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colValor.setCellValueFactory(new PropertyValueFactory<>("valorReferencia"));
        colMiembro.setCellValueFactory(new PropertyValueFactory<>("nombreMiembroAsignado"));

        alCambiarTipo();
        cargarDatos();
    }

    @FXML
    public void alCambiarTipo() {
        boolean esLibro = "LIBRO".equals(cmbTipo.getValue());
        txtIsbn.setDisable(!esLibro);
        txtPaginas.setDisable(!esLibro);
        cmbGenero.setDisable(!esLibro);

        txtEdicion.setDisable(esLibro);
        cmbPeriodicidad.setDisable(esLibro);
    }

    @FXML
    public void registrarMaterial() {
        try {
            MaterialBibliografico material = construirMaterialDesdeFormulario();
            materialRepo.registrarMaterial(material);
            mostrarAlerta(Alert.AlertType.INFORMATION, "Registro exitoso", "Material registrado en el catálogo.");
            limpiarFormulario();
            cargarDatos();
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Dato numérico inválido", "Año, páginas y edición deben ser números enteros.");
        } catch (ValidacionException | PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    @FXML
    public void actualizarMaterial() {
        try {
            MaterialBibliografico material = construirMaterialDesdeFormulario();
            materialRepo.actualizarMaterial(material);
            mostrarAlerta(Alert.AlertType.INFORMATION, "Actualización exitosa", "Datos del material actualizados.");
            limpiarFormulario();
            cargarDatos();
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Dato numérico inválido", "Año, páginas y edición deben ser números enteros.");
        } catch (ValidacionException | PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    @FXML
    public void eliminarMaterial() {
        MaterialBibliografico seleccionado = tablaMateriales.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Selecciona un material de la tabla para eliminar.");
            return;
        }

        // RF5: Confirmación antes de eliminar
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText("¿Seguro que deseas eliminar el material " + seleccionado.getCodigo() + "?");

        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                materialRepo.eliminarMaterial(seleccionado.getCodigo());
                mostrarAlerta(Alert.AlertType.INFORMATION, "Eliminado", "Material eliminado del catálogo.");
                limpiarFormulario();
                cargarDatos();
            } catch (ValidacionException | PersistenciaException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
            }
        }
    }

    @FXML
    public void prestarMaterial() {
        MaterialBibliografico seleccionado = tablaMateriales.getSelectionModel().getSelectedItem();
        Miembro miembro = cmbMiembro.getValue();

        if (seleccionado == null || miembro == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos incompletos", "Selecciona un material de la tabla y un miembro.");
            return;
        }

        try {
            materialRepo.prestarMaterial(seleccionado.getCodigo(), miembro.getRut());
            mostrarAlerta(Alert.AlertType.INFORMATION, "Préstamo realizado", "Material prestado a " + miembro.getNombreCompleto() + ".");
            cargarDatos();
        } catch (ValidacionException | PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    @FXML
    public void devolverMaterial() {
        MaterialBibliografico seleccionado = tablaMateriales.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Selecciona un material prestado de la tabla.");
            return;
        }

        try {
            materialRepo.devolverMaterial(seleccionado.getCodigo());
            mostrarAlerta(Alert.AlertType.INFORMATION, "Devolución registrada", "El material volvió a estado DISPONIBLE.");
            cargarDatos();
        } catch (ValidacionException | PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    @FXML
    public void avanzarEstado() {
        MaterialBibliografico seleccionado = tablaMateriales.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Selecciona un material de la tabla.");
            return;
        }

        try {
            materialRepo.avanzarEstadoMaterial(seleccionado.getCodigo());
            mostrarAlerta(Alert.AlertType.INFORMATION, "Estado actualizado", "El estado avanzó según la secuencia R1.");
            cargarDatos();
        } catch (ValidacionException | PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    @FXML
    public void verFichaResumen() {
        MaterialBibliografico seleccionado = tablaMateriales.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Selecciona un material para ver su ficha.");
            return;
        }
        mostrarAlerta(Alert.AlertType.INFORMATION, "Ficha Catalogable (C3)", seleccionado.generarFichaResumen());
    }

    @FXML
    public void seleccionarDeTabla() {
        MaterialBibliografico seleccionado = tablaMateriales.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            return;
        }

        txtCodigo.setText(seleccionado.getCodigo());
        txtCodigo.setDisable(true); // RF4: Código bloqueado al editar
        txtTitulo.setText(seleccionado.getTitulo());
        txtAutor.setText(seleccionado.getAutor());
        txtAnio.setText(String.valueOf(seleccionado.getAnioPublicacion()));

        if (seleccionado instanceof Libro) {
            Libro libro = (Libro) seleccionado;
            cmbTipo.setValue("LIBRO");
            alCambiarTipo();
            txtIsbn.setText(libro.getIsbn());
            txtPaginas.setText(String.valueOf(libro.getNumeroPaginas()));
            cmbGenero.setValue(libro.getGenero());
            txtEdicion.clear();
            cmbPeriodicidad.setValue(null);
        } else if (seleccionado instanceof Revista) {
            Revista revista = (Revista) seleccionado;
            cmbTipo.setValue("REVISTA");
            alCambiarTipo();
            txtEdicion.setText(String.valueOf(revista.getNumeroEdicion()));
            cmbPeriodicidad.setValue(revista.getPeriodicidad());
            txtIsbn.clear();
            txtPaginas.clear();
            cmbGenero.setValue(null);
        }
    }

    @FXML
    public void filtrarTabla() {
        String tipoSeleccionado = cmbFiltroTipo.getValue();
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();

        ObservableList<MaterialBibliografico> filtrada = FXCollections.observableArrayList();
        for (MaterialBibliografico m : listaCompleta) {
            boolean cumpleTipo = "Todos".equals(tipoSeleccionado) || m.getTipoMaterial().equals(tipoSeleccionado);
            boolean cumpleTexto = texto.isEmpty()
                    || m.getCodigo().toLowerCase().contains(texto)
                    || m.getNombreMiembroAsignado().toLowerCase().contains(texto);

            if (cumpleTipo && cumpleTexto) {
                filtrada.add(m);
            }
        }
        tablaMateriales.setItems(filtrada);
    }

    @FXML
    public void limpiarFormulario() {
        txtCodigo.clear();
        txtCodigo.setDisable(false);
        txtTitulo.clear();
        txtAutor.clear();
        txtAnio.clear();
        txtIsbn.clear();
        txtPaginas.clear();
        cmbGenero.setValue(null);
        txtEdicion.clear();
        cmbPeriodicidad.setValue(null);
        tablaMateriales.getSelectionModel().clearSelection();
    }

    @FXML
    public void irAGestionMiembros() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/duoc/biblio_db/view/MiembrosView.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) tablaMateriales.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de navegación", "No se pudo abrir la vista de miembros: " + e.getMessage());
        }
    }

    private MaterialBibliografico construirMaterialDesdeFormulario() {
        String codigo = txtCodigo.getText();
        String titulo = txtTitulo.getText();
        String autor = txtAutor.getText();
        int anio = Integer.parseInt(txtAnio.getText().trim());

        if ("LIBRO".equals(cmbTipo.getValue())) {
            String isbn = txtIsbn.getText();
            int paginas = Integer.parseInt(txtPaginas.getText().trim());
            String genero = cmbGenero.getValue();
            return new Libro(codigo, titulo, autor, anio, EstadoMaterial.DISPONIBLE, null, isbn, paginas, genero);
        } else {
            int edicion = Integer.parseInt(txtEdicion.getText().trim());
            String periodicidad = cmbPeriodicidad.getValue();
            return new Revista(codigo, titulo, autor, anio, EstadoMaterial.DISPONIBLE, null, edicion, periodicidad);
        }
    }

    private void cargarDatos() {
        try {
            listaCompleta = materialRepo.listarMateriales();
            filtrarTabla();
            cmbMiembro.setItems(FXCollections.observableArrayList(miembroRepo.listarMiembros()));
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", e.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}