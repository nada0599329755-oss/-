package controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.*;
import javafx.scene.control.cell.PropertyValueFactory;
import model.Member;
import java.util.List;
import java.util.stream.Collectors;

public class MembersController {

    @FXML private TextField nameField;
    @FXML private TextField contactField;
    @FXML private Button addEditBtn;
    @FXML private Button deleteBtn; // تمت إضافته
    
    @FXML private TableView<Member> membersTable;
    @FXML private TableColumn<Member, Integer> idCol;
    @FXML private TableColumn<Member, String> nameCol;
    @FXML private TableColumn<Member, String> contactCol;

    @FXML private TextField searchField;
    @FXML private Button searchBtn;
    @FXML private Button showAllBtn;
    @FXML private ComboBox<String> sortCombo;

    private ObservableList<Member> members = FXCollections.observableArrayList();
    private Member selectedMember = null;

    @FXML
    public void initialize() {
        // تهيئة الأعمدة
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        contactCol.setCellValueFactory(new PropertyValueFactory<>("contact"));

        // تحميل البيانات من قاعدة البيانات
        loadMembersFromDatabase();

        // إضافة مستمع لاختيار الجدول
        membersTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                selectedMember = newSel;
                nameField.setText(newSel.getName());
                contactField.setText(newSel.getContact());
                addEditBtn.setText("تعديل");
                deleteBtn.setDisable(false); // تفعيل زر الحذف
            } else {
                clearFields();
            }
        });

        // تهيئة ComboBox للفرز
        sortCombo.getItems().addAll("الاسم", "الاتصال");
        sortCombo.setOnAction(e -> sortMembers());
        
        // تعطيل زر الحذف في البداية
        deleteBtn.setDisable(true);
    }

    private void loadMembersFromDatabase() {
        members.clear();
        List<Member> memberList = Member.getAllMembers();
        members.addAll(memberList);
        membersTable.setItems(members);
    }

    @FXML
    private void addOrEditMember() {
        String name = nameField.getText().trim();
        String contact = contactField.getText().trim();

        if (name.isEmpty() || contact.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "خطأ", "الرجاء تعبئة كل الحقول.");
            return;
        }

        boolean success;
        if (selectedMember == null) {
            // إضافة عضو جديد
            if (members.stream().anyMatch(m -> m.getName().equalsIgnoreCase(name))) {
                showAlert(Alert.AlertType.ERROR, "خطأ", "العضو موجود مسبقاً.");
                return;
            }
            
            Member newMember = new Member(0, name, contact);
            success = Member.addMember(newMember);
        } else {
            // تعديل العضو المحدد
            selectedMember.setName(name);
            selectedMember.setContact(contact);
            success = Member.updateMember(selectedMember);
        }

        if (success) {
            loadMembersFromDatabase();
            clearFields();
            showAlert(Alert.AlertType.INFORMATION, "نجاح", "تم حفظ البيانات بنجاح!");
        } else {
            showAlert(Alert.AlertType.ERROR, "خطأ", "تعذر حفظ البيانات في قاعدة البيانات");
        }
    }

    @FXML
    private void deleteMember() {
        if (selectedMember == null) {
            showAlert(Alert.AlertType.WARNING, "تنبيه", "الرجاء اختيار عضو للحذف.");
            return;
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("تأكيد الحذف");
        confirmAlert.setHeaderText(null);
        confirmAlert.setContentText("هل أنت متأكد من حذف العضو: " + selectedMember.getName() + "؟");

        if (confirmAlert.showAndWait().get() == ButtonType.OK) {
            if (Member.deleteMember(selectedMember.getId())) {
                loadMembersFromDatabase();
                clearFields();
                showAlert(Alert.AlertType.INFORMATION, "نجاح", "تم حذف العضو بنجاح!");
            } else {
                showAlert(Alert.AlertType.ERROR, "خطأ", "تعذر حذف العضو من قاعدة البيانات");
            }
        }
    }

    @FXML
    private void searchMembers() {
        String keyword = searchField.getText().trim().toLowerCase();

        if (keyword.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "تنبيه", "الرجاء إدخال كلمة للبحث.");
            return;
        }

        List<Member> result = members.stream()
                .filter(m -> m.getName().toLowerCase().contains(keyword))
                .collect(Collectors.toList());

        if (result.isEmpty()) {
            showAlert(Alert.AlertType.INFORMATION, "لا يوجد نتائج", "لم يتم العثور على أعضاء مطابقين.");
        }

        membersTable.setItems(FXCollections.observableArrayList(result));
    }

    @FXML
    private void showAllMembers() {
        membersTable.setItems(members);
    }

    private void sortMembers() {
        String option = sortCombo.getValue();
        if (option == null) return;

        List<Member> sorted = members.stream()
                .sorted((m1, m2) -> {
                    if ("الاسم".equals(option)) {
                        return m1.getName().compareToIgnoreCase(m2.getName());
                    } else if ("الاتصال".equals(option)) {
                        return m1.getContact().compareToIgnoreCase(m2.getContact());
                    }
                    return 0;
                })
                .collect(Collectors.toList());

        membersTable.setItems(FXCollections.observableArrayList(sorted));
    }

    private void clearFields() {
        nameField.clear();
        contactField.clear();
        selectedMember = null;
        addEditBtn.setText("إضافة");
        deleteBtn.setDisable(true); // تعطيل زر الحذف
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}