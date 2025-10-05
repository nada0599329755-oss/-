package controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.Parent;
import java.io.IOException;

public class DashboardController {

    @FXML private Label welcomeLabel;
    @FXML private Button booksBtn;
    @FXML private Button membersBtn;
    @FXML private Button borrowingBtn;
    @FXML private Button logoutBtn;

    public void setWelcomeName(String firstName) {
        if (welcomeLabel != null && firstName != null && !firstName.isEmpty()) {
            welcomeLabel.setText("أهلاً بك، " + firstName + "!");
        }
    }

    @FXML
    private void openBooks() { openPage("/Fxml/Books.fxml"); }

    @FXML
    private void openMembers() { openPage("/Fxml/Members.fxml"); }

    @FXML
    private void openBorrowing() { openPage("/Fxml/Borrowing.fxml"); }

    @FXML
    private void logout() { openPage("/Fxml/login.fxml"); }

    private void openPage(String fxmlFile) {
        try {
            // تحقق أولاً إذا الملف موجود
            if (getClass().getResource(fxmlFile) == null) {
                System.out.println("❌ ERROR: File not found - " + fxmlFile);
                showErrorAlert("الملف غير موجود: " + fxmlFile + "\nتأكد من وجود الملف في مجلد Fxml");
                return;
            }
            
            Parent root = FXMLLoader.load(getClass().getResource(fxmlFile));
            Stage stage = (Stage) welcomeLabel.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            System.out.println("❌ Error loading: " + fxmlFile);
            e.printStackTrace();
            showErrorAlert("تعذر تحميل الصفحة: " + e.getMessage());
        }
    }

    private void showErrorAlert(String message) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
            javafx.scene.control.Alert.AlertType.ERROR);
        alert.setTitle("خطأ");
        alert.setHeaderText("حدث خطأ");
        alert.setContentText(message);
        alert.showAndWait();
    }
}