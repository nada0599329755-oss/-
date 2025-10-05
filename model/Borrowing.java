package model;

import util.DatabaseConnection;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Borrowing {
    private int id;
    private int bookId;
    private int memberId;
    private LocalDate borrowDate;
    private LocalDate returnDate;

    public Borrowing(int id, int bookId, int memberId, LocalDate borrowDate, LocalDate returnDate) {
        this.id = id;
        this.bookId = bookId;
        this.memberId = memberId;
        this.borrowDate = borrowDate;
        this.returnDate = returnDate;
    }

    // Getters
    public int getId() { return id; }
    public int getBookId() { return bookId; }
    public int getMemberId() { return memberId; }
    public LocalDate getBorrowDate() { return borrowDate; }
    public LocalDate getReturnDate() { return returnDate; }

    // Setters
    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    public String getBorrowDateString() {
        return borrowDate != null ? borrowDate.toString() : "";
    }
    
    public String getReturnDateString() {
        return returnDate != null ? returnDate.toString() : "";
    }

    // Database operations
    public static List<Borrowing> getAllBorrowings() {
        List<Borrowing> borrowings = new ArrayList<>();
        String query = "SELECT * FROM Borrowing";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                borrowings.add(new Borrowing(
                    rs.getInt("id"),
                    rs.getInt("book_id"),
                    rs.getInt("member_id"),
                    rs.getDate("borrow_date").toLocalDate(),
                    rs.getDate("return_date") != null ? rs.getDate("return_date").toLocalDate() : null
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return borrowings;
    }

    public static boolean addBorrowing(Borrowing borrowing) {
        String query = "INSERT INTO Borrowing (book_id, member_id, borrow_date) VALUES (?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, borrowing.getBookId());
            pstmt.setInt(2, borrowing.getMemberId());
            pstmt.setDate(3, Date.valueOf(borrowing.getBorrowDate()));
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean updateBorrowing(Borrowing borrowing) {
        String query = "UPDATE Borrowing SET book_id = ?, member_id = ?, borrow_date = ?, return_date = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, borrowing.getBookId());
            pstmt.setInt(2, borrowing.getMemberId());
            pstmt.setDate(3, Date.valueOf(borrowing.getBorrowDate()));
            if (borrowing.getReturnDate() != null) {
                pstmt.setDate(4, Date.valueOf(borrowing.getReturnDate()));
            } else {
                pstmt.setNull(4, Types.DATE);
            }
            pstmt.setInt(5, borrowing.getId());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean deleteBorrowing(int id) {
        String query = "DELETE FROM Borrowing WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}