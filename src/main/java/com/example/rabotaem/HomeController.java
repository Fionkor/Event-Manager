package com.example.rabotaem;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.net.URL;
import java.util.ResourceBundle;

public class HomeController implements Initializable {

    @FXML private Label eventsCountLabel;
    @FXML private Label usersCountLabel;
    @FXML private Label userRoleLabel;

    private MainController mainController;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        updateStatistics();
    }

    public void setMainController(MainController mainController) {
        this.mainController = mainController;
        updateStatistics();
    }

    @FXML
    private void createEvent() {
        if (!mainController.getCurrentUser().isUserOrAdmin()) {
            showAlert("Помилка", "Для створення подій необхідно увійти до системи!");
            return;
        }

        try {
            // Завантажуємо діалогове вікно
            FXMLLoader loader = new FXMLLoader(getClass().getResource("eventCreator.fxml"));
            VBox dialogPane = loader.load();

            EventCreator controller = loader.getController();
            controller.setCurrentUser(mainController.getCurrentUser());

            Stage dialogStage = new Stage();
            controller.setDialogStage(dialogStage);
            dialogStage.setTitle("Створення події");
            dialogStage.setScene(new Scene(dialogPane));
            dialogStage.setResizable(false);

            // Показуємо діалог і чекаємо результату
            dialogStage.showAndWait();

            if (controller.isConfirmed()) {
                Event newEvent = controller.getCreatedEvent();
                if (newEvent != null) {
                    mainController.getEventList().addEvent(newEvent);
                    updateStatistics();
                    showAlert("Успіх", "Подію '" + newEvent.getNameOfEvent() + "' успішно створено!");
                }
            }

        } catch (Exception e) {
            Logger.logError("Помилка при відкритті діалогу створення події", e);
            showAlert("Помилка", "Не вдалося відкрити форму створення події: " + e.getMessage());
        }
    }

    @FXML
    private void showCatalog() {
        mainController.showCatalog();
    }


    private void updateStatistics() {
        if (mainController != null) {
            eventsCountLabel.setText("• Подій у системі: " + mainController.getEventList().getEventCount());
            usersCountLabel.setText("• Користувачів: " + mainController.getUsers().size());
            userRoleLabel.setText("• Ваша роль: " + mainController.getCurrentUser().getRole());

            // Показуємо спеціальне повідомлення для адміністратора
            if (mainController.getCurrentUser().isFionKorAdmin()) {
                userRoleLabel.setText("• Ваша роль: " + mainController.getCurrentUser().getRole() + " 👑");
            }
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}