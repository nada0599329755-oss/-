package controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.*;
import javafx.scene.control.cell.PropertyValueFactory;
import model.Book;
import java.util.List;
import java.util.Comparator;

public class BooksController {

    @FXML private TextField titleField;
    @FXML private TextField authorField;
    @FXML private ComboBox<String> statusCombo;
    @FXML private Button addEditBtn;
    
    @FXML private TableView<Book> booksTable;
    @FXML private TableColumn<Book, Integer> idCol;
    @FXML private TableColumn<Book, String> titleCol;
    @FXML private TableColumn<Book, String> authorCol;
    @FXML private TableColumn<Book, String> statusCol;

    @FXML private TextField searchField;
    @FXML private ComboBox<String> sortCombo;

    private ObservableList<Book> books = FXCollections.observableArrayList();
    private Book selectedBook = null;

    @FXML
    public void initialize() {
        statusCombo.getItems().addAll("available", "borrowed");
        
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        authorCol.setCellValueFactory(new PropertyValueFactory<>("author"));
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        loadBooksFromDatabase();

        booksTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                selectedBook = newSel;
                titleField.setText(newSel.getTitle());
                authorField.setText(newSel.getAuthor());
                statusCombo.setValue(newSel.getStatus());
                addEditBtn.setText("تعديل");
            } else {
                clearFields();
            }
        });

        sortCombo.getItems().addAll("العنوان", "المؤلف");
        sortCombo.setOnAction(e -> sortBooks());
    }

    @FXML
    private void addOrEditBook() {
        String title = titleField.getText().trim();
        String author = authorField.getText().trim();
        String status = statusCombo.getValue();

        if (title.isEmpty() || author.isEmpty() || status == null) {
            showAlert(Alert.AlertType.ERROR, "خطأ", "الرجاء إدخال العنوان والمؤلف والحالة.");
            return;
        }

        boolean success;
        if (selectedBook == null) {
            // التحقق من عدم تكرار الكتاب
            if (books.stream().anyMatch(b -> b.getTitle().equalsIgnoreCase(title) && 
                                            b.getAuthor().equalsIgnoreCase(author))) {
                showAlert(Alert.AlertType.ERROR, "خطأ", "الكتاب موجود مسبقاً.");
                return;
            }
            
            Book newBook = new Book(0, title, author, status);
            success = Book.addBook(newBook);
        } else {
            selectedBook.setTitle(title);
            selectedBook.setAuthor(author);
            selectedBook.setStatus(status);
            success = Book.updateBook(selectedBook);
        }

        if (success) {
            loadBooksFromDatabase();
            clearFields();
            showAlert(Alert.AlertType.INFORMATION, "نجاح", "تم حفظ البيانات بنجاح!");
        } else {
            showAlert(Alert.AlertType.ERROR, "خطأ", "تعذر حفظ البيانات في قاعدة البيانات");
        }
    }

    @FXML
    private void deleteBook() {
        if (selectedBook == null) {
            showAlert(Alert.AlertType.WARNING, "تنبيه", "الرجاء اختيار كتاب للحذف.");
            return;
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("تأكيد الحذف");
        confirmAlert.setHeaderText(null);
        confirmAlert.setContentText("هل أنت متأكد من حذف الكتاب: " + selectedBook.getTitle() + "؟");

        if (confirmAlert.showAndWait().get() == ButtonType.OK) {
            if (Book.deleteBook(selectedBook.getId())) {
                loadBooksFromDatabase();
                clearFields();
                showAlert(Alert.AlertType.INFORMATION, "نجاح", "تم حذف الكتاب بنجاح!");
            } else {
                showAlert(Alert.AlertType.ERROR, "خطأ", "تعذر حذف الكتاب من قاعدة البيانات");
            }
        }
    }

    @FXML
    private void showAvailableBooks() {
        List<Book> availableBooks = books.stream()
                .filter(book -> "available".equals(book.getStatus()))
                .toList();
        booksTable.setItems(FXCollections.observableArrayList(availableBooks));
    }

    @FXML
    private void showBorrowedBooks() {
        List<Book> borrowedBooks = books.stream()
                .filter(book -> "borrowed".equals(book.getStatus()))
                .toList();
        booksTable.setItems(FXCollections.observableArrayList(borrowedBooks));
    }

    @FXML
    private void refreshData() {
        loadBooksFromDatabase();
        showAlert(Alert.AlertType.INFORMATION, "تحديث", "تم تحديث البيانات بنجاح");
    }

    @FXML
    private void searchBooks() {
        String keyword = searchField.getText().trim().toLowerCase();

        if (keyword.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "تنبيه", "الرجاء إدخال كلمة للبحث.");
            return;
        }

        List<Book> result = books.stream()
                .filter(b -> b.getTitle().toLowerCase().contains(keyword) || 
                            b.getAuthor().toLowerCase().contains(keyword))
                .toList();

        if (result.isEmpty()) {
            showAlert(Alert.AlertType.INFORMATION, "لا يوجد نتائج", "لم يتم العثور على كتب مطابقة.");
        }

        booksTable.setItems(FXCollections.observableArrayList(result));
    }

    @FXML
    private void showAllBooks() {
        booksTable.setItems(books);
    }

    @FXML
    private void clearFields() {
        titleField.clear();
        authorField.clear();
        statusCombo.setValue(null);
        selectedBook = null;
        addEditBtn.setText("إضافة");
    }

    private void loadBooksFromDatabase() {
        books.clear();
        List<Book> bookList = Book.getAllBooks();
        books.addAll(bookList);
        booksTable.setItems(books);
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void sortBooks() {
        String option = sortCombo.getValue();
        if (option == null) return;

        List<Book> sorted = switch (option) {
            case "العنوان" -> books.stream()
                    .sorted(Comparator.comparing(Book::getTitle, String.CASE_INSENSITIVE_ORDER))
                    .toList();
            case "المؤلف" -> books.stream()
                    .sorted(Comparator.comparing(Book::getAuthor, String.CASE_INSENSITIVE_ORDER))
                    .toList();
            default -> books.stream().toList();
        };

        booksTable.setItems(FXCollections.observableArrayList(sorted));
    }
}