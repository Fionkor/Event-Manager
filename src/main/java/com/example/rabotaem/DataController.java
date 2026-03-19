package com.example.rabotaem;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;

public class DataController {

    @FXML private Label eventsInfoLabel;
    @FXML private Label usersInfoLabel;

    private MainController mainController;

    public void setMainController(MainController mainController) {
        this.mainController = mainController;
        updateStorageInfo();
    }

    @FXML
    private void handleSaveData(ActionEvent event) {
        if (mainController != null) {
            mainController.getDataManager().saveAllData();
            showAlert(Alert.AlertType.INFORMATION, "Збереження", "Дані успішно збережено");
            updateStorageInfo();
        }
    }

    @FXML
    private void handleLoadData(ActionEvent event) {
        if (mainController != null) {
            mainController.getDataManager().loadAllData();
            showAlert(Alert.AlertType.INFORMATION, "Завантаження", "Дані успішно завантажено");
            updateStorageInfo();
        }
    }

    @FXML
    private void handleCreateBackup(ActionEvent event) {
        if (mainController != null) {
            mainController.getDataManager().createBackup();
            showAlert(Alert.AlertType.INFORMATION, "Резервна копія", "Резервну копію створено");
        }
    }

    @FXML
    private void handleExportToText(ActionEvent event) {
        if (mainController != null) {
            mainController.getDataManager().exportEventsToText();
            showAlert(Alert.AlertType.INFORMATION, "Експорт", "Дані експортовано у текстовий файл");
        }
    }

    @FXML
    private void handleShowStorageInfo(ActionEvent event) {
        updateStorageInfo();
        showAlert(Alert.AlertType.INFORMATION, "Інформація", "Інформацію про сховище оновлено");
    }

    @FXML
    private void handleClearAll(ActionEvent event) {
        if (mainController != null) {
            mainController.getEventList().clearAllEvents();
            updateStorageInfo();
            showAlert(Alert.AlertType.WARNING, "Очищення", "Усі дані очищено");
        }
    }

    private void updateStorageInfo() {
        if (mainController != null) {
            eventsInfoLabel.setText("Подій у пам'яті: " + mainController.getEventList().getEventCount());
            usersInfoLabel.setText("Користувачів у пам'яті: " + mainController.getUsers().size());
        }
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}