package controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.Parent;
import model.User;

import java.io.IOException;

public class SignUpController {

    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;

    @FXML
    public void initialize() { 
        // لا نحتاج تحميل المستخدمين في الذاكرة بعد الآن
    }

    @FXML
    private void signUp() {
        String first = firstNameField.getText().trim();
        String last = lastNameField.getText().trim();
        String email = emailField.getText().trim();
        String pass = passwordField.getText();
        String confirm = confirmPasswordField.getText();

        if (first.isEmpty() || last.isEmpty() || email.isEmpty() || pass.isEmpty() || confirm.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "خطأ", "الرجاء تعبئة كل الحقول.");
            return;
        }

        if (!email.contains("@") || !email.contains(".")) {
            showAlert(Alert.AlertType.ERROR, "خطأ", "البريد الإلكتروني غير صالح.");
            return;
        }

        if (!pass.equals(confirm)) {
            showAlert(Alert.AlertType.ERROR, "خطأ", "كلمتا المرور غير متطابقتين.");
            return;
        }

        // التحقق من البريد باستخدام الموديل الجديد
        if (User.emailExists(email)) {
            showAlert(Alert.AlertType.ERROR, "خطأ", "البريد الإلكتروني مستخدم مسبقاً.");
            return;
        }

        // إنشاء المستخدم الجديد
        User newUser = new User(0, first, last, email, pass);

        // حفظ المستخدم في قاعدة البيانات
        boolean saved = User.addUser(newUser);
        
        if (!saved) {
            showAlert(Alert.AlertType.ERROR, "خطأ", "حدث خطأ أثناء حفظ البيانات في قاعدة البيانات.");
            return;
        }

        showAlert(Alert.AlertType.INFORMATION, "نجاح", "تم التسجيل بنجاح!");
        backToLogin();
    }

    @FXML
    private void backToLogin() {
        try {
            Stage stage = (Stage) firstNameField.getScene().getWindow();
            Parent root = FXMLLoader.load(getClass().getResource("/Fxml/login.fxml"));
            stage.setScene(new Scene(root));
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "خطأ", "تعذر العودة إلى صفحة تسجيل الدخول: " + e.getMessage());
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}