package com.example.rabotaem;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class EventCreator {

    @FXML private TextField nameField;
    @FXML private TextArea descriptionArea;
    @FXML private TextField timeField;
    @FXML private TextField priceField;
    @FXML private ComboBox<String> typeComboBox;
    @FXML private Button createButton;
    @FXML private Button cancelButton;

    private Stage dialogStage;
    private User currentUser;
    private Event createdEvent;
    private boolean confirmed = false;

    @FXML
    public void initialize() {

        typeComboBox.getItems().addAll("СТЕНДАП", "ТЕАТР", "КІНО", "КОНЦЕРТ");
        typeComboBox.setValue("СТЕНДАП");
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setCurrentUser(User currentUser) {
        this.currentUser = currentUser;
    }

    @FXML
    private void handleCreate() {
        if (isInputValid()) {
            createdEvent = new Event(
                    nameField.getText(),
                    descriptionArea.getText(),
                    timeField.getText(),
                    Integer.parseInt(priceField.getText()),
                    typeComboBox.getValue(),
                    currentUser.getNameOfUser()
            );

            if (createdEvent.validateEvent()) {
                confirmed = true;
                dialogStage.close();
            } else {
                showAlert("Помилка", "Дані події не пройшли валідацію!");
            }
        }
    }

    @FXML
    private void handleCancel() {
        dialogStage.close();
    }

    private boolean isInputValid() {
        StringBuilder errorMessage = new StringBuilder();

        // Валідація назви
        try {
            ValidationUtils.validateEventName(nameField.getText());
        } catch (AppException e) {
            errorMessage.append(e.getMessage()).append("\n");
        }

        // Валідація часу
        try {
            ValidationUtils.validateEventTime(timeField.getText());
        } catch (AppException e) {
            errorMessage.append(e.getMessage()).append("\n");
        }

        // Валідація ціни
        try {
            if (priceField.getText() == null || priceField.getText().trim().isEmpty()) {
                errorMessage.append("Ціна події не може бути порожньою!\n");
            } else {
                int price = Integer.parseInt(priceField.getText());
                ValidationUtils.validateEventPrice(price);
            }
        } catch (NumberFormatException e) {
            errorMessage.append("Ціна має бути числом!\n");
        } catch (AppException e) {
            errorMessage.append(e.getMessage()).append("\n");
        }

        // Валідація типу
        try {
            ValidationUtils.validateEventType(typeComboBox.getValue());
        } catch (AppException e) {
            errorMessage.append(e.getMessage()).append("\n");
        }

        if (errorMessage.length() == 0) {
            return true;
        } else {
            showAlert("Помилка вводу", errorMessage.toString());
            return false;
        }
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public Event getCreatedEvent() {
        return createdEvent;
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}