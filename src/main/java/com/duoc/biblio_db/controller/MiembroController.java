package com.duoc.biblio_db.controller;

import com.duoc.biblio_db.exception.PersistenciaException;
import com.duoc.biblio_db.exception.ValidacionException;
import com.duoc.biblio_db.model.Miembro;
import com.duoc.biblio_db.repository.MiembroRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.IOException;

public class MiembroController {

    @FXML
    private TextField txtRut;
    @FXML
    private TextField txtNombreCompleto;
    @FXML
    private TextField txtTelefono;
    @FXML
    private TextField txtEmail;

    @FXML
    private TableView<Miembro> tablaMiembros;
    @FXML
    private TableColumn<Miembro, String> colRut;
    @FXML
    private TableColumn<Miembro, String> colNombre;
    @FXML
    private TableColumn<Miembro, String> colTelefono;
    @FXML
    private TableColumn<Miembro, String> colEmail;

    private final MiembroRepository miembroRepository = new MiembroRepository();
    private final ObservableList<Miembro> listaMiembros = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colRut.setCellValueFactory(new PropertyValueFactory<>("rut"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombreCompleto"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));

        tablaMiembros.setItems(listaMiembros);
        cargarMiembros();
    }

    @FXML
    public void registrarMiembro() {
        try {
            Miembro nuevo = new Miembro(
                    txtRut.getText(),
                    txtNombreCompleto.getText(),
                    txtTelefono.getText(),
                    txtEmail.getText()
            );
            miembroRepository.registrarMiembro(nuevo);
            mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Miembro registrado correctamente.");
            limpiarFormulario();
            cargarMiembros();
        } catch (ValidacionException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    @FXML
    public void actualizarMiembro() {
        Miembro seleccionado = tablaMiembros.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Seleccione un miembro de la tabla primero.");
            return;
        }
        try {
            Miembro actualizado = new Miembro(
                    txtRut.getText(),
                    txtNombreCompleto.getText(),
                    txtTelefono.getText(),
                    txtEmail.getText()
            );
            miembroRepository.actualizarMiembro(actualizado);
            mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Datos del miembro actualizados.");
            limpiarFormulario();
            cargarMiembros();
        } catch (ValidacionException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    @FXML
    public void eliminarMiembro() {
        Miembro seleccionado = tablaMiembros.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Seleccione un miembro de la tabla para eliminar.");
            return;
        }
        try {
            miembroRepository.eliminarMiembro(seleccionado.getRut());
            mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Miembro eliminado.");
            limpiarFormulario();
            cargarMiembros();
        } catch (ValidacionException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    @FXML
    public void seleccionarDeTabla() {
        Miembro m = tablaMiembros.getSelectionModel().getSelectedItem();
        if (m == null) return;

        txtRut.setText(m.getRut());
        txtRut.setDisable(true);
        txtNombreCompleto.setText(m.getNombreCompleto());
        txtTelefono.setText(m.getTelefono());
        txtEmail.setText(m.getEmail());
    }

    @FXML
    public void limpiarFormulario() {
        txtRut.clear();
        txtRut.setDisable(false);
        txtNombreCompleto.clear();
        txtTelefono.clear();
        txtEmail.clear();
        tablaMiembros.getSelectionModel().clearSelection();
    }

    @FXML
    public void volverAlCatalogo(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/duoc/biblio_db/view/MainView.fxml"));
            Scene scene = new Scene(loader.load(), 1050, 640);
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setTitle("Biblio_DB - Gestión de Biblioteca");
            stage.setScene(scene);
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Navegación", "No se pudo volver al catálogo: " + e.getMessage());
        }
    }

    private void cargarMiembros() {
        try {
            listaMiembros.setAll(miembroRepository.listarMiembros());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Conexión", e.getMessage());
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