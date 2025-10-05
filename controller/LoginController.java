package controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.event.ActionEvent;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import model.User;

import java.security.MessageDigest;

public class LoginController {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;

    // -----------------------------------
    // زر تسجيل الدخول
    // -----------------------------------
    @FXML
    private void handleLogin(ActionEvent event) {
        String email = emailField.getText().trim();
        String password = passwordField.getText().trim();

        if(email.isEmpty() || password.isEmpty()){
            showAlert(Alert.AlertType.WARNING,"تنبيه","يرجى إدخال البريد الإلكتروني وكلمة المرور.");
            return;
        }

        try {
            // استخدام الموديل الجديد للتحقق من المستخدم
            User user = User.getUserByEmail(email);
            
            if (user != null) {
                String inputPasswordHash = md5(password);
                if (user.getPasswordHash().equals(inputPasswordHash)) {
                    openDashboard(user.getFirstName());
                    return;
                }
            }
            
            showAlert(Alert.AlertType.ERROR,"خطأ","البريد الإلكتروني أو كلمة المرور غير صحيحة.");
        } catch (Exception ex){
            showAlert(Alert.AlertType.ERROR,"خطأ","تعذر الاتصال بقاعدة البيانات: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    // -----------------------------------
    // زر إنشاء حساب جديد
    // -----------------------------------
    @FXML
    private void openSignUp(ActionEvent event) {
        try {
            Stage stage = (Stage) emailField.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/SignUp.fxml"));
            Parent root = loader.load();

            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "خطأ", "تعذر فتح صفحة إنشاء حساب: " + e.getMessage());
        }
    }

    // -----------------------------------
    // فتح لوحة التحكم بعد تسجيل الدخول
    // -----------------------------------
    private void openDashboard(String firstName){
        try {
            Stage stage = (Stage) emailField.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/Dashboard.fxml"));
            Parent root = loader.load();

            // تمرير اسم المستخدم للوحة التحكم
            DashboardController controller = loader.getController();
            controller.setWelcomeName(firstName);

            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e){
            showAlert(Alert.AlertType.ERROR,"خطأ","حدث خطأ أثناء تحميل لوحة التحكم: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // -----------------------------------
    // دالة تحويل كلمة المرور إلى MD5
    // -----------------------------------
    private String md5(String input){
        try{
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(input.getBytes());
            StringBuilder sb = new StringBuilder();
            for(byte b: digest) sb.append(String.format("%02x",b));
            return sb.toString();
        }catch(Exception e){ 
            return ""; 
        }
    }

    // -----------------------------------
    // عرض رسائل التنبيه أو الخطأ
    // -----------------------------------
    private void showAlert(Alert.AlertType type,String title,String message){
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}