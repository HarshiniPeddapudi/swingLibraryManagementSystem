import java.sql.*;
import java.util.Scanner;

public class LibraryOperations {
    private Connection conn;
    private Scanner sc;

    public LibraryOperations() {
        conn = DBConnection.getConnection();
        sc = new Scanner(System.in);

        if (conn == null) {
            System.out.println("❌ Database connection failed. Exiting...");
            System.exit(1);
        }
    }

    public void addBook() {
        try {
            System.out.print("Enter Book Title: ");
            String title = sc.nextLine();
            System.out.print("Enter Author Name: ");
            String author = sc.nextLine();
            System.out.print("Enter Quantity: ");
            int quantity = sc.nextInt();
            sc.nextLine();

            String sql = "INSERT INTO books(title, author, quantity) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, title);
                ps.setString(2, author);
                ps.setInt(3, quantity);
                ps.executeUpdate();
                System.out.println("✅ Book Added Successfully!");
            }
        } catch (SQLException e) {
            System.out.println("Error adding book:");
            e.printStackTrace();
        }
    }

    public void viewBooks() {
        String sql = "SELECT * FROM books";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            System.out.println("\nID | Title | Author | Quantity");
            System.out.println("-------------------------------------");
            while (rs.next()) {
                System.out.println(rs.getInt("id") + " | " +
                                   rs.getString("title") + " | " +
                                   rs.getString("author") + " | " +
                                   rs.getInt("quantity"));
            }
        } catch (SQLException e) {
            System.out.println("Error fetching books:");
            e.printStackTrace();
        }
    }

    public void updateBookQuantity() {
        try {
            System.out.print("Enter Book ID to update quantity: ");
            int id = sc.nextInt();
            System.out.print("Enter new Quantity: ");
            int quantity = sc.nextInt();
            sc.nextLine();

            String sql = "UPDATE books SET quantity = ? WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, quantity);
                ps.setInt(2, id);
                int rows = ps.executeUpdate();
                if (rows > 0) System.out.println("✅ Quantity Updated!");
                else System.out.println("❌ Book ID not found.");
            }
        } catch (SQLException e) {
            System.out.println("Error updating quantity:");
            e.printStackTrace();
        }
    }

    public void deleteBook() {
        try {
            System.out.print("Enter Book ID to delete: ");
            int id = sc.nextInt();
            sc.nextLine();

            String sql = "DELETE FROM books WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                int rows = ps.executeUpdate();
                if (rows > 0) System.out.println("✅ Book Deleted!");
                else System.out.println("❌ Book ID not found.");
            }
        } catch (SQLException e) {
            System.out.println("Error deleting book:");
            e.printStackTrace();
        }
    }

    public void searchBooks() {
        try {
            System.out.print("Enter keyword to search in title or author: ");
            String keyword = sc.nextLine();

            String sql = "SELECT * FROM books WHERE title LIKE ? OR author LIKE ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                String likeKeyword = "%" + keyword + "%";
                ps.setString(1, likeKeyword);
                ps.setString(2, likeKeyword);

                try (ResultSet rs = ps.executeQuery()) {
                    System.out.println("\nID | Title | Author | Quantity");
                    System.out.println("-------------------------------------");
                    boolean found = false;
                    while (rs.next()) {
                        found = true;
                        System.out.println(rs.getInt("id") + " | " +
                                           rs.getString("title") + " | " +
                                           rs.getString("author") + " | " +
                                           rs.getInt("quantity"));
                    }
                    if (!found) System.out.println("No books found for keyword '" + keyword + "'");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error searching books:");
            e.printStackTrace();
        }
    }

    public void closeScanner() {
        if (sc != null) sc.close();
    }
}
