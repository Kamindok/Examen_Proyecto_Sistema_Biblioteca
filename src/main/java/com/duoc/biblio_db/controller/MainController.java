package com.duoc.biblio_db.controller;

import com.duoc.biblio_db.exception.PersistenciaException;
import com.duoc.biblio_db.exception.ValidacionException;
import com.duoc.biblio_db.model.*;
import com.duoc.biblio_db.repository.MaterialRepository;
import com.duoc.biblio_db.repository.MiembroRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.IOException;

public class MainController {

    @FXML
    private TextField txtCodigo;
    @FXML
    private ComboBox<String> cmbTipoMaterial;
    @FXML
    private TextField txtTitulo;
    @FXML
    private TextField txtAutor;
    @FXML
    private TextField txtAnio;
    @FXML
    private TextField txtIsbn;
    @FXML
    private TextField txtPaginas;
    @FXML
    private ComboBox<GeneroLiterario> cmbGenero;
    @FXML
    private TextField txtEdicion;
    @FXML
    private ComboBox<Periodicidad> cmbPeriodicidad;
    @FXML
    private ComboBox<Miembro> cmbMiembroPrestamo;

    @FXML
    private TableView<MaterialBibliografico> tablaMateriales;
    @FXML
    private TableColumn<MaterialBibliografico, String> colCodigo;
    @FXML
    private TableColumn<MaterialBibliografico, String> colTipo;
    @FXML
    private TableColumn<MaterialBibliografico, String> colTitulo;
    @FXML
    private TableColumn<MaterialBibliografico, String> colAutor;
    @FXML
    private TableColumn<MaterialBibliografico, Integer> colAnio;
    @FXML
    private TableColumn<MaterialBibliografico, EstadoMaterial> colEstado;
    @FXML
    private TableColumn<MaterialBibliografico, String> colMiembro;

    private final MaterialRepository materialRepository = new MaterialRepository();
    private final MiembroRepository miembroRepository = new MiembroRepository();
    private final ObservableList<MaterialBibliografico> listaMateriales = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        cmbTipoMaterial.setItems(FXCollections.observableArrayList("LIBRO", "REVISTA"));
        cmbTipoMaterial.setValue("LIBRO");
        cmbGenero.setItems(FXCollections.observableArrayList(GeneroLiterario.values()));
        cmbPeriodicidad.setItems(FXCollections.observableArrayList(Periodicidad.values()));

        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipoMaterial"));
        colTitulo.setCellValueFactory(new PropertyValueFactory<>("titulo"));
        colAutor.setCellValueFactory(new PropertyValueFactory<>("autor"));
        colAnio.setCellValueFactory(new PropertyValueFactory<>("anioPublicacion"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colMiembro.setCellValueFactory(celda -> {
            Miembro m = celda.getValue().getMiembroAsignado();
            return new SimpleStringProperty(m != null ? m.getNombreCompleto() + " (" + m.getRut() + ")" : "Disponible");
        });

        tablaMateriales.setItems(listaMateriales);
        alCambiarTipo();
        cargarDatos();
    }

    @FXML
    public void alCambiarTipo() {
        boolean esLibro = "LIBRO".equals(cmbTipoMaterial.getValue());
        txtIsbn.setDisable(!esLibro);
        txtPaginas.setDisable(!esLibro);
        cmbGenero.setDisable(!esLibro);

        txtEdicion.setDisable(esLibro);
        cmbPeriodicidad.setDisable(esLibro);
    }

    @FXML
    public void guardarMaterial() {
        try {
            MaterialBibliografico material = construirMaterialDesdeFormulario(EstadoMaterial.DISPONIBLE, null);
            materialRepository.registrarMaterial(material);
            mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Material guardado correctamente.");
            limpiarFormulario();
            cargarDatos();
        } catch (ValidacionException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Dato inválido", "Año, páginas y edición deben ser números enteros.");
        }
    }

    @FXML
    public void actualizarMaterial() {
        MaterialBibliografico seleccionado = tablaMateriales.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Seleccione un material de la tabla primero.");
            return;
        }
        try {
            MaterialBibliografico actualizado = construirMaterialDesdeFormulario(
                    seleccionado.getEstado(),
                    seleccionado.getMiembroAsignado()
            );
            materialRepository.actualizarMaterial(actualizado);
            mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Material actualizado correctamente.");
            limpiarFormulario();
            cargarDatos();
        } catch (ValidacionException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Dato inválido", "Año, páginas y edición deben ser números enteros.");
        }
    }

    @FXML
    public void eliminarMaterial() {
        MaterialBibliografico seleccionado = tablaMateriales.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Seleccione un material de la tabla para eliminar.");
            return;
        }
        try {
            materialRepository.eliminarMaterial(seleccionado.getCodigo());
            mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Material eliminado.");
            limpiarFormulario();
            cargarDatos();
        } catch (ValidacionException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    @FXML
    public void avanzarEstado() {
        MaterialBibliografico seleccionado = tablaMateriales.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Seleccione un material de la tabla.");
            return;
        }
        try {
            materialRepository.avanzarEstadoMaterial(seleccionado.getCodigo());
            cargarDatos();
        } catch (ValidacionException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    @FXML
    public void prestarMaterial() {
        MaterialBibliografico seleccionado = tablaMateriales.getSelectionModel().getSelectedItem();
        Miembro miembro = cmbMiembroPrestamo.getValue();
        if (seleccionado == null || miembro == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Seleccione un material en la tabla y un miembro en la lista.");
            return;
        }
        try {
            materialRepository.prestarMaterial(seleccionado.getCodigo(), miembro.getRut());
            mostrarAlerta(Alert.AlertType.INFORMATION, "Préstamo registrado", "Material prestado a " + miembro.getNombreCompleto());
            cargarDatos();
        } catch (ValidacionException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    @FXML
    public void devolverMaterial() {
        MaterialBibliografico seleccionado = tablaMateriales.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Seleccione el material prestado que desea devolver.");
            return;
        }
        try {
            materialRepository.devolverMaterial(seleccionado.getCodigo());
            mostrarAlerta(Alert.AlertType.INFORMATION, "Devolución registrada", "El material volvió a estar disponible.");
            cargarDatos();
        } catch (ValidacionException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    @FXML
    public void seleccionarDeTabla() {
        MaterialBibliografico m = tablaMateriales.getSelectionModel().getSelectedItem();
        if (m == null) return;

        txtCodigo.setText(m.getCodigo());
        txtCodigo.setDisable(true);
        cmbTipoMaterial.setValue(m.getTipoMaterial());
        alCambiarTipo();
        txtTitulo.setText(m.getTitulo());
        txtAutor.setText(m.getAutor());
        txtAnio.setText(String.valueOf(m.getAnioPublicacion()));

        if (m instanceof Libro) {
            Libro libro = (Libro) m;
            txtIsbn.setText(libro.getIsbn());
            txtPaginas.setText(String.valueOf(libro.getNumeroPaginas()));
            cmbGenero.setValue(libro.getGenero());
        } else if (m instanceof Revista) {
            Revista revista = (Revista) m;
            txtEdicion.setText(String.valueOf(revista.getNumeroEdicion()));
            cmbPeriodicidad.setValue(revista.getPeriodicidad());
        }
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
    public void irAGestionMiembros(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/duoc/biblio_db/view/MiembrosView.fxml"));
            Scene scene = new Scene(loader.load(), 1050, 640);
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setTitle("Biblio_DB - Gestión de Miembros");
            stage.setScene(scene);
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Navegación", "No se pudo abrir la vista de miembros: " + e.getMessage());
        }
    }

    private void cargarDatos() {
        try {
            listaMateriales.setAll(materialRepository.listarMateriales());
            cmbMiembroPrestamo.setItems(FXCollections.observableArrayList(miembroRepository.listarMiembros()));
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Conexión", e.getMessage());
        }
    }

    private MaterialBibliografico construirMaterialDesdeFormulario(EstadoMaterial estado, Miembro miembro) throws ValidacionException {
        String codigo = txtCodigo.getText();
        String titulo = txtTitulo.getText();
        String autor = txtAutor.getText();
        int anio = Integer.parseInt(txtAnio.getText().trim());

        if ("LIBRO".equals(cmbTipoMaterial.getValue())) {
            String isbn = txtIsbn.getText();
            int paginas = Integer.parseInt(txtPaginas.getText().trim());
            GeneroLiterario genero = cmbGenero.getValue();
            return new Libro(codigo, titulo, autor, anio, estado, miembro, isbn, paginas, genero);
        } else {
            int edicion = Integer.parseInt(txtEdicion.getText().trim());
            Periodicidad periodicidad = cmbPeriodicidad.getValue();
            return new Revista(codigo, titulo, autor, anio, estado, miembro, edicion, periodicidad);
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