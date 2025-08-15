package library;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * BookOperations.java
 * Encapsulates CRUD operations for books.
 * All queries use PreparedStatement to avoid SQL injection.
 * See Oracle's PreparedStatement docs. :contentReference[oaicite:3]{index=3}
 */
public class BookOperations {

    public static void addBook(String title, String author, String category, double price, int quantity) throws SQLException {
        String sql = "INSERT INTO books (title, author, category, price, quantity) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, title);
            pst.setString(2, author);
            pst.setString(3, category);
            pst.setDouble(4, price);
            pst.setInt(5, quantity);
            pst.executeUpdate();
        }
    }

    public static void updateBook(int bookId, String title, String author, String category, double price, int quantity) throws SQLException {
        String sql = "UPDATE books SET title=?, author=?, category=?, price=?, quantity=? WHERE book_id=?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, title);
            pst.setString(2, author);
            pst.setString(3, category);
            pst.setDouble(4, price);
            pst.setInt(5, quantity);
            pst.setInt(6, bookId);
            pst.executeUpdate();
        }
    }

    public static void deleteBook(int bookId) throws SQLException {
        String sql = "DELETE FROM books WHERE book_id=?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, bookId);
            pst.executeUpdate();
        }
    }

    public static ResultSet getAllBooksRS() throws SQLException {
        Connection conn = DBConnection.getConnection();
        String sql = "SELECT * FROM books";
        PreparedStatement pst = conn.prepareStatement(sql, ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
        return pst.executeQuery(); // caller MUST close resultset & connection
    }

    public static List<Book> searchBooks(String keyword) throws SQLException {
        List<Book> list = new ArrayList<>();
        String q = "%" + keyword + "%";
        String sql = "SELECT * FROM books WHERE title LIKE ? OR author LIKE ? OR category LIKE ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, q);
            pst.setString(2, q);
            pst.setString(3, q);
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Book b = new Book(rs.getInt("book_id"), rs.getString("title"), rs.getString("author"),
                            rs.getString("category"), rs.getDouble("price"), rs.getInt("quantity"));
                    list.add(b);
                }
            }
        }
        return list;
    }
}
