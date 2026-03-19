package com.example.rabotaem;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class AuthController {

    @FXML private TextField loginUsernameField;
    @FXML private PasswordField loginPasswordField;
    @FXML private TextField registerUsernameField;
    @FXML private PasswordField registerPasswordField;

    private MainController mainController;

    public void setMainController(MainController mainController) {
        this.mainController = mainController;
    }

    @FXML
    private void handleLogin() {
        if (mainController == null) {
            showAlert("Помилка", "Головний контролер не ініціалізований. Перезапустіть додаток.");
            return;
        }

        String username = loginUsernameField.getText().trim();
        String password = loginPasswordField.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            showAlert("Помилка", "Введіть ім'я користувача та пароль!");
            return;
        }

        // Валідація вхідних даних
        try {
            ValidationUtils.validateUsername(username);
            ValidationUtils.validatePassword(password);
        } catch (AppException e) {
            showAlert("Помилка валідації", e.getMessage());
            return;
        }

        // Пошук користувача у списку
        User foundUser = findUser(username, password);
        if (foundUser != null) {
            // Оновлюємо поточного користувача у головному контролері
            mainController.getCurrentUser().logout(); // Виходимо з поточного
            copyUserData(foundUser, mainController.getCurrentUser());

            // Оновлюємо інтерфейс після входу
            mainController.updateUIForUserRole();

            showAlert("Успіх", "Вхід виконано! Ласкаво просимо, " + username);
            mainController.showHome();
        } else {
            showAlert("Помилка", "Невірне ім'я користувача або пароль!");
        }
    }

    @FXML
    private void handleRegister() {
        if (mainController == null) {
            showAlert("Помилка", "Головний контролер не ініціалізований. Перезапустіть додаток.");
            return;
        }

        String username = registerUsernameField.getText().trim();
        String password = registerPasswordField.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            showAlert("Помилка", "Введіть ім'я користувача та пароль!");
            return;
        }

        // Валідація вхідних даних
        try {
            ValidationUtils.validateUsername(username);
            ValidationUtils.validatePassword(password);
        } catch (AppException e) {
            showAlert("Помилка валідації", e.getMessage());
            return;
        }

        // Перевіряємо, чи не існує вже користувач з таким іменем
        if (isUsernameTaken(username)) {
            showAlert("Помилка", "Користувач з іменем '" + username + "' вже існує! Виберіть інше ім'я.");
            return;
        }

        User newUser = new User();
        if (newUser.register(username, password)) {
            mainController.getUsers().add(newUser);
            mainController.getDataManager().saveAllData();

            // Автоматично входимо після реєстрації
            mainController.getCurrentUser().logout();
            copyUserData(newUser, mainController.getCurrentUser());

            // Оновлюємо інтерфейс після реєстрації
            mainController.updateUIForUserRole();

            showAlert("Реєстрація успішна", "Користувача " + username + " зареєстровано та виконано вхід!");
            mainController.showHome();
        } else {
            showAlert("Помилка", "Реєстрація не вдалася. Перевірте дані та спробуйте знову.");
        }
    }

    @FXML
    private void handleLogout() {
        if (mainController == null) {
            showAlert("Помилка", "Головний контролер не ініціалізований. Перезапустіть додаток.");
            return;
        }

        User currentUser = mainController.getCurrentUser();
        if (currentUser != null && !currentUser.isGuest()) {
            currentUser.logout();
            clearFormFields();

            // Оновлюємо інтерфейс після виходу
            mainController.updateUIForUserRole();

            showAlert("Вихід", "Ви успішно вийшли з системи!");
        } else {
            showAlert("Інформація", "Ви не авторизовані в системі.");
        }
    }

    private User findUser(String username, String password) {
        for (User user : mainController.getUsers()) {
            if (user.getNameOfUser().equals(username) &&
                    password.equals(user.getPassword())) {
                return user;
            }
        }
        return null;
    }

    // Перевірка зайнятості імені користувача
    private boolean isUsernameTaken(String username) {
        for (User user : mainController.getUsers()) {
            if (user.getNameOfUser() != null && user.getNameOfUser().equals(username)) {
                return true;
            }
        }
        return false;
    }

    private void copyUserData(User source, User target) {
        try {
            // Використовуємо рефлексію для копіювання даних користувача
            java.lang.reflect.Field usernameField = User.class.getDeclaredField("username");
            java.lang.reflect.Field passwordField = User.class.getDeclaredField("password");
            java.lang.reflect.Field roleField = User.class.getDeclaredField("role");

            usernameField.setAccessible(true);
            passwordField.setAccessible(true);
            roleField.setAccessible(true);

            usernameField.set(target, usernameField.get(source));
            passwordField.set(target, passwordField.get(source));
            roleField.set(target, roleField.get(source));

        } catch (Exception e) {
            Logger.logError("Помилка копіювання даних користувача", e);
        }
    }

    private void clearFormFields() {
        loginUsernameField.clear();
        loginPasswordField.clear();
        registerUsernameField.clear();
        registerPasswordField.clear();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}