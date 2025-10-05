package controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.*;
import javafx.scene.control.cell.PropertyValueFactory;
import model.Book;
import model.Member;
import model.Borrowing;
import javafx.beans.property.SimpleStringProperty;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class BorrowingController {

    @FXML private ComboBox<Book> bookCombo;
    @FXML private ComboBox<Member> memberCombo;
    @FXML private DatePicker borrowDatePicker;
    @FXML private Button borrowBtn;

    @FXML private TextField searchField;
    @FXML private DatePicker searchDatePicker;
    @FXML private Button searchBtn;
    @FXML private Button showAllBtn;
    @FXML private ComboBox<String> sortCombo;
    
    @FXML private TableView<Borrowing> borrowingsTable;
    @FXML private TableColumn<Borrowing, Integer> idCol;
    @FXML private TableColumn<Borrowing, String> bookCol;
    @FXML private TableColumn<Borrowing, String> memberCol;
    @FXML private TableColumn<Borrowing, String> borrowDateCol;
    @FXML private TableColumn<Borrowing, String> returnDateCol;

    private ObservableList<Book> books = FXCollections.observableArrayList();
    private ObservableList<Member> members = FXCollections.observableArrayList();
    private ObservableList<Borrowing> borrowings = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        loadBooks();
        loadMembers();
        loadBorrowings();

        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        bookCol.setCellValueFactory(cellData -> {
            int bookId = cellData.getValue().getBookId();
            Book book = books.stream()
                .filter(b -> b.getId() == bookId)
                .findFirst()
                .orElse(null);
            return new SimpleStringProperty(book != null ? book.getTitle() : "Unknown");
        });
        memberCol.setCellValueFactory(cellData -> {
            int memberId = cellData.getValue().getMemberId();
            Member member = members.stream()
                .filter(m -> m.getId() == memberId)
                .findFirst()
                .orElse(null);
            return new SimpleStringProperty(member != null ? member.getName() : "Unknown");
        });
        borrowDateCol.setCellValueFactory(new PropertyValueFactory<>("borrowDateString"));
        returnDateCol.setCellValueFactory(new PropertyValueFactory<>("returnDateString"));

        borrowingsTable.setItems(borrowings);

        sortCombo.getItems().addAll("Borrowing Date");
        sortCombo.setOnAction(e -> sortBorrowings());

        updateBookCombo();
        memberCombo.setItems(members);
        
        borrowDatePicker.setValue(LocalDate.now());
    }

    private void updateBookCombo() {
        ObservableList<Book> availableBooks = FXCollections.observableArrayList(
            books.stream()
                .filter(book -> "available".equals(book.getStatus()))
                .collect(Collectors.toList())
        );
        bookCombo.setItems(availableBooks);
    }

    private void loadBorrowings() {
        borrowings.clear();
        List<Borrowing> borrowingList = Borrowing.getAllBorrowings();
        borrowings.addAll(borrowingList);
    }

    @FXML
    private void borrowBook() {
        Book book = bookCombo.getValue();
        Member member = memberCombo.getValue();
        LocalDate date = borrowDatePicker.getValue();

        if (book == null || member == null || date == null) {
            showAlert(Alert.AlertType.ERROR, "خطأ", "الرجاء تعبئة كل الحقول.");
            return;
        }

        if (!"available".equals(book.getStatus())) {
            showAlert(Alert.AlertType.ERROR, "خطأ", "الكتاب غير متاح.");
            return;
        }

        Borrowing newBorrowing = new Borrowing(0, book.getId(), member.getId(), date, null);
        boolean success = Borrowing.addBorrowing(newBorrowing);

        if (success) {
            book.setStatus("borrowed");
            Book.updateBook(book);
            
            loadBorrowings();
            loadBooks();
            updateBookCombo();

            showAlert(Alert.AlertType.INFORMATION, "نجاح", "تم تسجيل الاستعارة بنجاح!");
        } else {
            showAlert(Alert.AlertType.ERROR, "خطأ", "تعذر تسجيل الاستعارة في قاعدة البيانات");
        }
    }

    @FXML
    private void returnBook() {
        Borrowing selectedBorrowing = borrowingsTable.getSelectionModel().getSelectedItem();
        
        if (selectedBorrowing == null) {
            showAlert(Alert.AlertType.WARNING, "تنبيه", "الرجاء اختيار سجل إعارة للإرجاع.");
            return;
        }

        if (selectedBorrowing.getReturnDate() != null) {
            showAlert(Alert.AlertType.WARNING, "تنبيه", "هذا الكتاب تم إرجاعه مسبقاً.");
            return;
        }

        selectedBorrowing.setReturnDate(LocalDate.now());
        boolean success = Borrowing.updateBorrowing(selectedBorrowing);

        if (success) {
            Book book = books.stream()
                .filter(b -> b.getId() == selectedBorrowing.getBookId())
                .findFirst()
                .orElse(null);
            
            if (book != null) {
                book.setStatus("available");
                Book.updateBook(book);
            }

            loadBorrowings();
            loadBooks();
            updateBookCombo();

            showAlert(Alert.AlertType.INFORMATION, "نجاح", "تم تسجيل إرجاع الكتاب بنجاح!");
        } else {
            showAlert(Alert.AlertType.ERROR, "خطأ", "تعذر تسجيل الإرجاع في قاعدة البيانات");
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void searchBorrowings() {
        String keyword = searchField.getText().trim().toLowerCase();
        LocalDate date = searchDatePicker.getValue();

        if (keyword.isEmpty() && date == null) {
            showAlert(Alert.AlertType.WARNING, "تنبيه", "الرجاء إدخال كلمة للبحث أو اختيار تاريخ.");
            return;
        }

        List<Borrowing> result = borrowings.stream().filter(b -> {
            boolean matchesKeyword = keyword.isEmpty();
            
            if (!matchesKeyword) {
                Book book = books.stream()
                    .filter(bk -> bk.getId() == b.getBookId())
                    .findFirst()
                    .orElse(null);
                
                Member member = members.stream()
                    .filter(m -> m.getId() == b.getMemberId())
                    .findFirst()
                    .orElse(null);
                
                matchesKeyword = (book != null && book.getTitle().toLowerCase().contains(keyword)) ||
                                (member != null && member.getName().toLowerCase().contains(keyword));
            }
            
            boolean matchesDate = date == null || 
                                (b.getBorrowDate() != null && b.getBorrowDate().equals(date));
            
            return matchesKeyword && matchesDate;
        }).collect(Collectors.toList());

        if (result.isEmpty()) {
            showAlert(Alert.AlertType.INFORMATION, "لا يوجد نتائج", "لم يتم العثور على نتائج مطابقة.");
        } else {
            borrowingsTable.setItems(FXCollections.observableArrayList(result));
        }
    }

    @FXML
    private void showAllBorrowings() {
        borrowingsTable.setItems(borrowings);
    }

    private void sortBorrowings() {
        String option = sortCombo.getValue();
        if (option == null) return;

        List<Borrowing> sorted = borrowings.stream()
                .sorted(Comparator.comparing(Borrowing::getBorrowDate))
                .collect(Collectors.toList());

        borrowingsTable.setItems(FXCollections.observableArrayList(sorted));
    }
    
    private void loadBooks() {
        books.clear();
        List<Book> bookList = Book.getAllBooks();
        books.addAll(bookList);
    }

    private void loadMembers() {
        members.clear();
        List<Member> memberList = Member.getAllMembers();
        members.addAll(memberList);
    }
}