package com.example.rabotaem;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.io.IOException;
import java.util.ArrayList;

public class MainController {

    @FXML private StackPane contentPane;
    @FXML private Label statusLabel;
    @FXML private Label eventCountLabel;
    @FXML private MenuItem saveDataMenuItem;
    @FXML private MenuItem loadDataMenuItem;
    @FXML private MenuItem exportEventsMenuItem;
    @FXML private MenuItem dataManagementMenuItem;
    @FXML private VBox leftMenu;
    @FXML private Button dataManagementButton;

    private DataManager dataManager;
    private EventList eventList;
    private ArrayList<User> users;
    private User currentUser;

    @FXML
    public void initialize() {
        // Ініціалізація компонентів
        eventList = new EventList();
        users = new ArrayList<>();
        currentUser = new User();
        users.add(currentUser);

        dataManager = new DataManager(eventList, users);
        dataManager.loadAllData();

        updateUIForUserRole();
        updateStatus();
        showHome();
    }

    @FXML
    void showHome() {
        loadFXML("home.fxml");
        updateStatus("Головна сторінка");
    }

    @FXML
    void showCatalog() {
        loadFXML("catalog.fxml");
        updateStatus("Каталог подій");
    }

    @FXML
    private void showProfile() {
        loadFXML("profile.fxml");
        updateStatus("Мій профіль");
    }

    @FXML
    void showAuth() {
        loadFXML("auth.fxml");
        updateStatus("Авторизація");
    }

    @FXML
    void showData() {
        // Перевірка прав доступу для вкладки керування даними
        if (!currentUser.isFionKorAdmin()) {
            showAlert(Alert.AlertType.WARNING, "Доступ заборонений",
                    "Керування даними доступне тільки адміністратору Fion_kor");
            return;
        }
        loadFXML("data.fxml");
        updateStatus("Керування даними (Адмін)");
    }

    @FXML
    private void showSupport() {
        loadFXML("support.fxml");
        updateStatus("Підтримка");
    }

    @FXML
    private void saveData() {
        // Перевірка прав доступу
        if (!currentUser.isFionKorAdmin()) {
            showAlert(Alert.AlertType.WARNING, "Доступ заборонений",
                    "Збереження даних доступне тільки адміністратору Fion_kor");
            return;
        }
        dataManager.saveAllData();
        showAlert(Alert.AlertType.INFORMATION, "Дані збережено", "Усі дані успішно збережено!");
    }

    @FXML
    private void loadData() {
        // Перевірка прав доступу
        if (!currentUser.isFionKorAdmin()) {
            showAlert(Alert.AlertType.WARNING, "Доступ заборонений",
                    "Завантаження даних доступне тільки адміністратору Fion_kor");
            return;
        }
        dataManager.loadAllData();
        updateStatus();
        showAlert(Alert.AlertType.INFORMATION, "Дані завантажено", "Дані успішно завантажено!");
    }

    @FXML
    private void exportEvents() {
        // Перевірка прав доступу
        if (!currentUser.isFionKorAdmin()) {
            showAlert(Alert.AlertType.WARNING, "Доступ заборонений",
                    "Експорт подій доступний тільки адміністратору Fion_kor");
            return;
        }
        dataManager.exportEventsToText();
        showAlert(Alert.AlertType.INFORMATION, "Експорт завершено", "Події експортовано у текстовий файл!");
    }

    @FXML
    private void exitApp() {
        dataManager.saveAllData();
        Stage stage = (Stage) contentPane.getScene().getWindow();
        stage.close();
    }

    @FXML
    private void showAbout() {
        showAlert(Alert.AlertType.INFORMATION, "Про програму",
                "Event Manager v1.0\nСистема керування подіями\n\n© 2024\nАдміністратор: Fion_kor");
    }


    private void loadFXML(String fxmlFile) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
            Parent root = loader.load();

            Object controller = loader.getController();

            if (controller instanceof HomeController) {
                ((HomeController) controller).setMainController(this);
            } else if (controller instanceof AuthController) {
                ((AuthController) controller).setMainController(this);
            } else if (controller instanceof CatalogController) {
                ((CatalogController) controller).setMainController(this);
            } else if (controller instanceof ProfileController) {
                ((ProfileController) controller).setMainController(this);
            } else if (controller instanceof SupportController) {
                ((SupportController) controller).setMainController(this);
            } else if (controller instanceof DataController) {
                ((DataController) controller).setMainController(this);
            }

            contentPane.getChildren().setAll(root);
        } catch (IOException e) {
            Logger.logError("Помилка завантаження FXML: " + fxmlFile, e);
            showAlert(Alert.AlertType.ERROR, "Помилка", "Не вдалося завантажити інтерфейс: " + e.getMessage());
        }
    }

    private void updateStatus() {
        eventCountLabel.setText("Подій: " + eventList.getEventCount());
        String roleText = currentUser.getRole().toString();
        if (currentUser.isFionKorAdmin()) {
            roleText += " 👑";
        }
        statusLabel.setText("Користувач: " + currentUser.getNameOfUser() + " | Роль: " + roleText);
    }

    private void updateStatus(String message) {
        statusLabel.setText(message);
        eventCountLabel.setText("Подій: " + eventList.getEventCount());
    }

    // Оновлення інтерфейсу залежно від ролі користувача (публічний метод)
    public void updateUIForUserRole() {
        boolean isAdmin = currentUser.isFionKorAdmin();

        System.out.println("Оновлення інтерфейсу для користувача: " + currentUser.getNameOfUser());
        System.out.println("Роль: " + currentUser.getRole());
        System.out.println("isAdmin: " + isAdmin);

        // Приховуємо/показуємо пункти меню у верхньому меню
        if (saveDataMenuItem != null) {
            saveDataMenuItem.setVisible(isAdmin);
        }
        if (loadDataMenuItem != null) {
            loadDataMenuItem.setVisible(isAdmin);
        }
        if (exportEventsMenuItem != null) {
            exportEventsMenuItem.setVisible(isAdmin);
        }
        if (dataManagementMenuItem != null) {
            dataManagementMenuItem.setVisible(isAdmin);
        }

        // Приховуємо/показуємо кнопку у лівому меню
        if (dataManagementButton != null) {
            dataManagementButton.setVisible(isAdmin);
            dataManagementButton.setManaged(isAdmin); // Прибираємо з layout (тільки для Button)
        }

        // Примусово оновлюємо статус
        updateStatus();
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Геттери для доступу з інших контролерів
    public DataManager getDataManager() {
        return dataManager;
    }

    public EventList getEventList() {
        return eventList;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public ArrayList<User> getUsers() {
        return users;
    }
}