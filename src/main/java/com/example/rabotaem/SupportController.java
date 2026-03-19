package com.example.rabotaem;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import java.net.URL;
import java.util.ResourceBundle;

public class SupportController implements Initializable {

    @FXML private TextArea feedbackArea;

    private MainController mainController;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Ініціалізація контролера
    }

    public void setMainController(MainController mainController) {
        this.mainController = mainController;
    }

    @FXML
    private void handleSendFeedback() {
        String feedback = feedbackArea.getText().trim();

        if (feedback.isEmpty()) {
            showAlert("Помилка", "Будь ласка, введіть ваше повідомлення!");
            return;
        }

        if (feedback.length() < 10) {
            showAlert("Помилка", "Повідомлення має містити мінімум 10 символів!");
            return;
        }

        // У реальному додатку тут була б відправка на сервер
        Logger.logInfo("Надіслано повідомлення в підтримку: " + feedback);

        showAlert("Успіх", "Ваше повідомлення надіслано! Ми зв'яжемося з вами найближчим часом.");
        feedbackArea.clear();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}