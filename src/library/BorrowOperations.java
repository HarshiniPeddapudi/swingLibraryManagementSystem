package library;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * BorrowOperations.java
 * Handles borrow and return operations.
 * Borrowing auto sets borrow_date = today and due_date = today + 14 days.
 * Returning calculates fine as ₹5 per day late, updates fine and sets return_date to actual return date.
 */
public class BorrowOperations {

    private static final int BORROW_DAYS = 14; // default borrow duration
    private static final double FINE_PER_DAY = 5.0; // ₹5/day

    public static void borrowBook(int userId, int bookId) throws SQLException, IllegalStateException {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // check quantity
                String q1 = "SELECT quantity FROM books WHERE book_id=? FOR UPDATE";
                try (PreparedStatement pst = conn.prepareStatement(q1)) {
                    pst.setInt(1, bookId);
                    try (ResultSet rs = pst.executeQuery()) {
                        if (!rs.next()) throw new IllegalStateException("Book not found");
                        int qty = rs.getInt("quantity");
                        if (qty <= 0) throw new IllegalStateException("Book not available for borrowing (quantity = 0)");
                    }
                }

                String decQty = "UPDATE books SET quantity = quantity - 1 WHERE book_id=?";
                try (PreparedStatement pst = conn.prepareStatement(decQty)) {
                    pst.setInt(1, bookId);
                    pst.executeUpdate();
                }

                LocalDate today = LocalDate.now();
                LocalDate due = today.plusDays(BORROW_DAYS);

                String ins = "INSERT INTO borrow_history (user_id, book_id, borrow_date, return_date, fine) VALUES (?, ?, ?, ?, 0.0)";
                try (PreparedStatement pst = conn.prepareStatement(ins)) {
                    pst.setInt(1, userId);
                    pst.setInt(2, bookId);
                    pst.setDate(3, java.sql.Date.valueOf(today));
                    pst.setDate(4, java.sql.Date.valueOf(due)); // store due date here
                    pst.executeUpdate();
                }

                conn.commit();
            } catch (Exception ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public static double returnBook(int borrowId) throws SQLException, IllegalStateException {
        // compute fine and update fine & return_date to actual return date
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String sel = "SELECT book_id, return_date FROM borrow_history WHERE borrow_id=? FOR UPDATE";
                int bookId;
                java.sql.Date storedDate;
                try (PreparedStatement pst = conn.prepareStatement(sel)) {
                    pst.setInt(1, borrowId);
                    try (ResultSet rs = pst.executeQuery()) {
                        if (!rs.next()) throw new IllegalStateException("Borrow record not found");
                        bookId = rs.getInt("book_id");
                        storedDate = rs.getDate("return_date"); // due date stored earlier
                    }
                }
                LocalDate dueDate = storedDate.toLocalDate();
                LocalDate today = LocalDate.now();
                long lateDays = ChronoUnit.DAYS.between(dueDate, today);
                double fine = 0.0;
                if (lateDays > 0) fine = lateDays * FINE_PER_DAY;

                // update borrow_history: fine and set return_date to actual return date
                String upd = "UPDATE borrow_history SET fine = ?, return_date = ? WHERE borrow_id = ?";
                try (PreparedStatement pst = conn.prepareStatement(upd)) {
                    pst.setDouble(1, fine);
                    pst.setDate(2, java.sql.Date.valueOf(today));
                    pst.setInt(3, borrowId);
                    pst.executeUpdate();
                }

                // increment book quantity back
                String inc = "UPDATE books SET quantity = quantity + 1 WHERE book_id = ?";
                try (PreparedStatement pst = conn.prepareStatement(inc)) {
                    pst.setInt(1, bookId);
                    pst.executeUpdate();
                }

                conn.commit();
                return fine;
            } catch (Exception ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // export borrow history to CSV
    public static void exportBorrowHistoryToCSV(String filePath) throws Exception {
        String sql = "SELECT bh.borrow_id, u.username, b.title, bh.borrow_date, bh.return_date, bh.fine " +
                     "FROM borrow_history bh " +
                     "JOIN users u ON bh.user_id = u.user_id " +
                     "JOIN books b ON bh.book_id = b.book_id " +
                     "ORDER BY bh.borrow_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery();
             java.io.PrintWriter pw = new java.io.PrintWriter(filePath)) {

            pw.println("borrow_id,username,book_title,borrow_date,return_date,fine");
            while (rs.next()) {
                pw.printf("%d,%s,%s,%s,%s,%.2f%n",
                        rs.getInt("borrow_id"),
                        escapeCsv(rs.getString("username")),
                        escapeCsv(rs.getString("title")),
                        rs.getDate("borrow_date"),
                        rs.getDate("return_date"),
                        rs.getDouble("fine"));
            }
        }
    }

    private static String escapeCsv(String s) {
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"")) {
            s = s.replace("\"", "\"\"");
            return "\"" + s + "\"";
        }
        return s;
    }

    // returns map bookTitle -> borrowCount (for chart)
    public static Map<String, Integer> getMostBorrowedBooks(int limit) throws SQLException {
        Map<String, Integer> map = new LinkedHashMap<>();
        String sql = "SELECT b.title, COUNT(*) AS times FROM borrow_history bh " +
                     "JOIN books b ON bh.book_id = b.book_id " +
                     "GROUP BY bh.book_id ORDER BY times DESC LIMIT ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, limit);
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getString("title"), rs.getInt("times"));
                }
            }
        }
        return map;
    }
}
