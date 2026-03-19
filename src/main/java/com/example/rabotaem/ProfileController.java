package com.example.rabotaem;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ResourceBundle;

public class ProfileController implements Initializable {

    @FXML private Label userNameLabel;
    @FXML private Label userRoleLabel;
    @FXML private Label userEventsCountLabel;
    @FXML private TableView<Event> userEventsTable;

    private MainController mainController;
    private ObservableList<Event> userEvents;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTable();
    }

    public void setMainController(MainController mainController) {
        this.mainController = mainController;
        updateUserInfo();
        loadUserEvents();
    }

    private void setupTable() {
        // Очищаємо існуючі колонки
        userEventsTable.getColumns().clear();

        TableColumn<Event, String> nameCol = new TableColumn<>("Назва");
        nameCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getNameOfEvent()));
        nameCol.setPrefWidth(200);

        TableColumn<Event, String> timeCol = new TableColumn<>("Час");
        timeCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getTimeOfEvent()));
        timeCol.setPrefWidth(100);

        TableColumn<Event, String> priceCol = new TableColumn<>("Ціна");
        priceCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getPriceOfEvent() + "$"));
        priceCol.setPrefWidth(80);

        TableColumn<Event, String> typeCol = new TableColumn<>("Тип");
        typeCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getTypeOfEvent()));
        typeCol.setPrefWidth(100);

        TableColumn<Event, Void> actionsCol = new TableColumn<>("Дії");
        actionsCol.setCellFactory(param -> new TableCell<Event, Void>() {
            private final Button editBtn = new Button("✏️");
            private final Button deleteBtn = new Button("🗑️");

            {
                editBtn.setStyle("-fx-background-color: #FFC107; -fx-text-fill: black; -fx-font-size: 10px;");
                deleteBtn.setStyle("-fx-background-color: #F44336; -fx-text-fill: white; -fx-font-size: 10px;");

                editBtn.setOnAction(event -> {
                    Event eventObj = getTableView().getItems().get(getIndex());
                    editEvent(eventObj);
                });

                deleteBtn.setOnAction(event -> {
                    Event eventObj = getTableView().getItems().get(getIndex());
                    deleteEvent(eventObj);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    HBox buttons = new HBox(5, editBtn, deleteBtn);
                    setGraphic(buttons);
                }
            }
        });
        actionsCol.setPrefWidth(120);

        userEventsTable.getColumns().addAll(nameCol, timeCol, priceCol, typeCol, actionsCol);
    }

    private void updateUserInfo() {
        if (mainController != null) {
            User currentUser = mainController.getCurrentUser();
            userNameLabel.setText("Ім'я користувача: " + currentUser.getNameOfUser());

            String roleText = currentUser.getRole().toString();
            if (currentUser.isFionKorAdmin()) {
                roleText += " 👑";
                userRoleLabel.setStyle("-fx-text-fill: #FF5722; -fx-font-weight: bold;");
                userNameLabel.setStyle("-fx-text-fill: #FF5722; -fx-font-weight: bold;");
            } else {
                userRoleLabel.setStyle("");
                userNameLabel.setStyle("");
            }
            userRoleLabel.setText("Роль: " + roleText);

            userEventsCountLabel.setText("Мої події: " +
                    mainController.getEventList().getUserEventCount(currentUser));
        }
    }

    private void loadUserEvents() {
        if (mainController != null) {
            userEvents = FXCollections.observableArrayList(
                    mainController.getEventList().getUserEvents(mainController.getCurrentUser())
            );
            userEventsTable.setItems(userEvents);
        }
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
                    loadUserEvents();
                    updateUserInfo();
                    showAlert("Успіх", "Подію '" + newEvent.getNameOfEvent() + "' успішно створено!");
                }
            }

        } catch (Exception e) {
            Logger.logError("Помилка при відкритті діалогу створення події", e);
            showAlert("Помилка", "Не вдалося відкрити форму створення події: " + e.getMessage());
        }
    }

    @FXML
    private void refreshEvents() {
        loadUserEvents();
        updateUserInfo();
        showAlert("Оновлено", "Список подій оновлено!");
    }

    private void editEvent(Event event) {
        if (event == null) return;

        if (!event.canModify(mainController.getCurrentUser())) {
            showAlert("Помилка", "У вас немає прав для редагування цієї події!");
            return;
        }

        event.editEvent(mainController.getCurrentUser());
        loadUserEvents(); // Оновлюємо таблицю після редагування
    }

    private void deleteEvent(Event event) {
        if (event == null) return;

        if (!event.canModify(mainController.getCurrentUser())) {
            showAlert("Помилка", "У вас немає прав для видалення цієї події!");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Підтвердження видалення");
        confirmation.setHeaderText("Видалення події");
        confirmation.setContentText("Ви впевнені, що хочете видалити подію '" + event.getNameOfEvent() + "'?");

        confirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (mainController.getEventList().deleteEvent(event.getEventId(), mainController.getCurrentUser())) {
                    loadUserEvents();
                    updateUserInfo();
                    showAlert("Успіх", "Подію успішно видалено!");
                }
            }
        });
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}