package com.duoc.biblio_db.controller;

import com.duoc.biblio_db.exception.PersistenciaException;
import com.duoc.biblio_db.exception.ValidacionException;
import com.duoc.biblio_db.model.Miembro;
import com.duoc.biblio_db.repository.MiembroRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.IOException;

public class MiembroController {

    @FXML private TextField txtRut;
    @FXML private TextField txtNombreCompleto;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtEmail;

    @FXML private TableView<Miembro> tablaMiembros;
    @FXML private TableColumn<Miembro, String> colRut;
    @FXML private TableColumn<Miembro, String> colNombre;
    @FXML private TableColumn<Miembro, String> colTelefono;
    @FXML private TableColumn<Miembro, String> colEmail;

    private final MiembroRepository miembroRepo = new MiembroRepository();

    @FXML
    public void initialize() {
        colRut.setCellValueFactory(new PropertyValueFactory<>("rut"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombreCompleto"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));

        cargarTabla();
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
            miembroRepo.registrarMiembro(nuevo);
            mostrarAlerta(Alert.AlertType.INFORMATION, "Registro exitoso", "Miembro registrado correctamente.");
            limpiarFormulario();
            cargarTabla();
        } catch (ValidacionException | PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    @FXML
    public void actualizarMiembro() {
        try {
            Miembro actualizado = new Miembro(
                    txtRut.getText(),
                    txtNombreCompleto.getText(),
                    txtTelefono.getText(),
                    txtEmail.getText()
            );
            miembroRepo.actualizarMiembro(actualizado);
            mostrarAlerta(Alert.AlertType.INFORMATION, "Actualización exitosa", "Datos del miembro actualizados.");
            limpiarFormulario();
            cargarTabla();
        } catch (ValidacionException | PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    @FXML
    public void eliminarMiembro() {
        Miembro seleccionado = tablaMiembros.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Selecciona un miembro de la tabla para eliminar.");
            return;
        }

        // RF5: Confirmación antes de eliminar
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText("¿Seguro que deseas eliminar al miembro " + seleccionado.getRut() + " (" + seleccionado.getNombreCompleto() + ")?");

        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                miembroRepo.eliminarMiembro(seleccionado.getRut());
                mostrarAlerta(Alert.AlertType.INFORMATION, "Eliminado", "Miembro eliminado correctamente.");
                limpiarFormulario();
                cargarTabla();
            } catch (ValidacionException | PersistenciaException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
            }
        }
    }

    @FXML
    public void seleccionarDeTabla() {
        Miembro seleccionado = tablaMiembros.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            txtRut.setText(seleccionado.getRut());
            txtRut.setDisable(true);
            txtNombreCompleto.setText(seleccionado.getNombreCompleto());
            txtTelefono.setText(seleccionado.getTelefono());
            txtEmail.setText(seleccionado.getEmail());
        }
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
    public void volverAlCatalogo() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/duoc/biblio_db/view/MainView.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) tablaMiembros.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de navegación", "No se pudo volver al catálogo: " + e.getMessage());
        }
    }

    private void cargarTabla() {
        try {
            tablaMiembros.setItems(FXCollections.observableArrayList(miembroRepo.listarMiembros()));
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