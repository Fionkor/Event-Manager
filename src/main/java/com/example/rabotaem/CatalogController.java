package com.example.rabotaem;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.net.URL;
import java.util.ResourceBundle;

public class CatalogController implements Initializable {

    @FXML private TableView<Event> eventsTable;
    @FXML private ComboBox<String> categoryFilter;
    @FXML private TextField searchField;
    @FXML private Label selectedEventLabel;
    @FXML private TextArea eventDescriptionArea;
    @FXML private Button buyTicketButton;
    @FXML private VBox eventDetailsPanel;

    private MainController mainController;
    private ObservableList<Event> allEvents;
    private Event selectedEvent;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTable();
        setupFilters();
        eventDetailsPanel.setVisible(false);

        // Додаємо обробники подій
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {

            if (newValue != null && newValue.length() >= 2) {
                searchEvents();
            } else if (newValue == null || newValue.isEmpty()) {

                applyFilter();
            }
        });
    }

    public void setMainController(MainController mainController) {
        this.mainController = mainController;
        loadEvents();
    }

    private void setupTable() {
        // Очищаємо існуючі колонки
        eventsTable.getColumns().clear();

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

        TableColumn<Event, String> ownerCol = new TableColumn<>("Створювач");
        ownerCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getOwnerUsername()));
        ownerCol.setPrefWidth(120);

        // Додаємо Tooltip з описом для кожного рядка
        eventsTable.setRowFactory(tv -> {
            TableRow<Event> row = new TableRow<Event>() {
                private final Tooltip tooltip = new Tooltip();

                {
                    tooltip.setShowDelay(Duration.millis(300));
                    tooltip.setWrapText(true);
                    tooltip.setMaxWidth(300);
                }

                @Override
                protected void updateItem(Event event, boolean empty) {
                    super.updateItem(event, empty);
                    if (empty || event == null) {
                        setTooltip(null);
                    } else {
                        String description = event.getInfoOfEvent();
                        if (description != null && !description.trim().isEmpty()) {
                            tooltip.setText("Опис: " + description);
                            setTooltip(tooltip);
                        } else {
                            setTooltip(null);
                        }
                    }
                }
            };

            // Обробник кліку для вибору події
            row.setOnMouseClicked(event -> {
                if (!row.isEmpty() && event.getClickCount() == 1) {
                    selectedEvent = row.getItem();
                    showEventDetails(selectedEvent);
                }
            });

            return row;
        });

        eventsTable.getColumns().addAll(nameCol, timeCol, priceCol, typeCol, ownerCol);
    }

    private void setupFilters() {
        categoryFilter.getItems().addAll("Всі події", "СТЕНДАП", "ТЕАТР", "КІНО", "КОНЦЕРТ");
        categoryFilter.setValue("Всі події");
    }

    private void loadEvents() {
        if (mainController != null) {
            allEvents = FXCollections.observableArrayList(mainController.getEventList().getAllEvents());
            eventsTable.setItems(allEvents);
        }
    }

    private void showEventDetails(Event event) {
        if (event == null) return;

        selectedEvent = event;
        selectedEventLabel.setText(event.getNameOfEvent());
        eventDescriptionArea.setText(event.getInfoOfEvent());

        // Активуємо кнопку покупки тільки для авторизованих користувачів
        buyTicketButton.setDisable(!mainController.getCurrentUser().isUserOrAdmin());

        eventDetailsPanel.setVisible(true);
    }

    @FXML
    private void applyFilter() {
        String selectedCategory = categoryFilter.getValue();
        if (selectedCategory == null) return;

        if ("Всі події".equals(selectedCategory)) {
            eventsTable.setItems(allEvents);
        } else {
            ObservableList<Event> filteredEvents = FXCollections.observableArrayList();
            for (Event event : allEvents) {
                if (selectedCategory.equals(event.getTypeOfEvent())) {
                    filteredEvents.add(event);
                }
            }
            eventsTable.setItems(filteredEvents);
        }
        // Скидаємо вибрану подію при фільтрації
        eventDetailsPanel.setVisible(false);
        selectedEvent = null;
    }

    @FXML
    private void searchEvents() {
        String searchTerm = searchField.getText().toLowerCase();
        if (searchTerm.isEmpty()) {
            applyFilter();
            return;
        }

        ObservableList<Event> searchResults = FXCollections.observableArrayList();
        for (Event event : allEvents) {
            if (event.getNameOfEvent().toLowerCase().contains(searchTerm) ||
                    event.getInfoOfEvent().toLowerCase().contains(searchTerm) ||
                    event.getTypeOfEvent().toLowerCase().contains(searchTerm) ||
                    event.getOwnerUsername().toLowerCase().contains(searchTerm)) {
                searchResults.add(event);
            }
        }
        eventsTable.setItems(searchResults);
        // Скидаємо вибрану подію при пошуку
        eventDetailsPanel.setVisible(false);
        selectedEvent = null;
    }

    @FXML
    private void buyTicket() {
        if (selectedEvent == null) {
            showAlert("Помилка", "Будь ласка, виберіть подію для покупки квитка!");
            return;
        }

        if (!mainController.getCurrentUser().isUserOrAdmin()) {
            showAlert("Помилка", "Для покупки квитків необхідно увійти до системи!");
            return;
        }

        // Створюємо діалог підтвердження покупки
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Покупка квитка");
        confirmation.setHeaderText("Підтвердження покупки");
        confirmation.setContentText(
                "Ви впевнені, що хочете купити квиток на подію:\n\n" +
                        "🎭 " + selectedEvent.getNameOfEvent() + "\n" +
                        "⏰ " + selectedEvent.getTimeOfEvent() + "\n" +
                        "💰 " + selectedEvent.getPriceOfEvent() + "$\n" +
                        "🎪 " + selectedEvent.getTypeOfEvent() + "\n\n" +
                        "Сума до оплати: " + selectedEvent.getPriceOfEvent() + "$"
        );

        confirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                processTicketPurchase(selectedEvent);
            }
        });
    }

    private void processTicketPurchase(Event event) {
        try {
            Logger.logInfo("Користувач " + mainController.getCurrentUser().getNameOfUser() +
                    " купив квиток на подію: " + event.getNameOfEvent());

            showAlert("Успіх",
                    "🎉 Квиток успішно придбано!\n\n" +
                            "Подія: " + event.getNameOfEvent() + "\n" +
                            "Час: " + event.getTimeOfEvent() + "\n" +
                            "Місце: Уточнюйте у організатора\n" +
                            "Квиток буде відправлено на вашу пошту\n\n" +
                            "Приємного проведення часу! 🎭"
            );

            // Скидаємо вибрану подію після покупки
            eventDetailsPanel.setVisible(false);
            selectedEvent = null;

        } catch (Exception e) {
            Logger.logError("Помилка при покупці квитка", e);
            showAlert("Помилка", "Не вдалося завершити покупку. Спробуйте пізніше.");
        }
    }

    @FXML
    private void clearSelection() {
        eventsTable.getSelectionModel().clearSelection();
        eventDetailsPanel.setVisible(false);
        selectedEvent = null;
    }

    @FXML
    private void viewEventDetails() {
        Event selectedEvent = eventsTable.getSelectionModel().getSelectedItem();
        if (selectedEvent == null) {
            showAlert("Помилка", "Будь ласка, виберіть подію для перегляду!");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Деталі події");
        alert.setHeaderText(selectedEvent.getNameOfEvent());
        alert.setContentText(
                "ID: " + selectedEvent.getEventId() + "\n" +
                        "Опис: " + selectedEvent.getInfoOfEvent() + "\n" +
                        "Час: " + selectedEvent.getTimeOfEvent() + "\n" +
                        "Ціна: " + selectedEvent.getPriceOfEvent() + "$\n" +
                        "Тип: " + selectedEvent.getTypeOfEvent() + "\n" +
                        "Створювач: " + selectedEvent.getOwnerUsername()
        );
        alert.showAndWait();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}