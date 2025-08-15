package library;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.List;

/**
 * UserPanel.java
 * Allows user to search books, borrow and return.
 */
public class UserPanel extends JFrame {
    private int userId;
    private String username;

    private DefaultTableModel model;
    private JTable table;

    public UserPanel(int userId, String username) {
        this.userId = userId;
        this.username = username;
        setTitle("User Panel - " + username);
        setSize(850, 540);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        initUI();
        setVisible(true);
    }

    private void initUI() {
        JPanel top = new JPanel();
        JTextField searchField = new JTextField(30);
        JButton searchBtn = new JButton("Search");
        JButton refreshBtn = new JButton("View All");
        top.add(searchField);
        top.add(searchBtn);
        top.add(refreshBtn);
        add(top, BorderLayout.NORTH);

        model = new DefaultTableModel(new Object[]{"ID","Title","Author","Category","Price","Qty"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        JButton borrowBtn = new JButton("Borrow Selected");
        JButton returnBtn = new JButton("Return Selected Borrow (by borrow_id)");
        bottom.add(borrowBtn);
        bottom.add(returnBtn);
        add(bottom, BorderLayout.SOUTH);

        searchBtn.addActionListener(e -> {
            String kw = searchField.getText().trim();
            if (kw.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter a search keyword");
                return;
            }
            try {
                List<Book> list = BookOperations.searchBooks(kw);
                model.setRowCount(0);
                for (Book b : list) model.addRow(new Object[]{b.id, b.title, b.author, b.category, b.price, b.quantity});
            } catch (SQLException ex) { showError(ex); }
        });

        refreshBtn.addActionListener(e -> loadAllBooks());

        borrowBtn.addActionListener(e -> {
            int sel = table.getSelectedRow();
            if (sel < 0) { JOptionPane.showMessageDialog(this, "Select a book to borrow"); return; }
            int bookId = (int) model.getValueAt(sel, 0);
            try {
                BorrowOperations.borrowBook(userId, bookId);
                JOptionPane.showMessageDialog(this, "Borrow successful. Due in 14 days.");
                loadAllBooks();
            } catch (IllegalStateException ise) {
                JOptionPane.showMessageDialog(this, ise.getMessage(), "Unavailable", JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) { showError(ex); }
        });

        returnBtn.addActionListener(e -> {
            String input = JOptionPane.showInputDialog(this, "Enter borrow_id to return:");
            if (input == null || input.trim().isEmpty()) return;
            try {
                int borrowId = Integer.parseInt(input.trim());
                double fine = BorrowOperations.returnBook(borrowId);
                JOptionPane.showMessageDialog(this, "Return processed. Fine = ₹" + fine);
                loadAllBooks();
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Invalid borrow id");
            } catch (Exception ex) { showError(ex); }
        });

        loadAllBooks();
    }

    private void loadAllBooks() {
        model.setRowCount(0);
        String sql = "SELECT * FROM books";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                model.addRow(new Object[] {
                        rs.getInt("book_id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getString("category"),
                        rs.getDouble("price"),
                        rs.getInt("quantity")
                });
            }
        } catch (SQLException ex) { showError(ex); }
    }

    private void showError(Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
