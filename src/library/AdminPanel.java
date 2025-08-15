package library;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.Map;

/**
 * AdminPanel.java
 * Basic admin GUI for adding/updating/deleting books & viewing borrow history.
 */
public class AdminPanel extends JFrame {
    private int adminId;
    private String adminName;

    private DefaultTableModel booksModel;
    private JTable booksTable;

    public AdminPanel(int adminId, String adminName) {
        this.adminId = adminId;
        this.adminName = adminName;
        setTitle("Admin Panel - " + adminName);
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        initUI();
        setVisible(true);
    }

    private void initUI() {
        JPanel top = new JPanel(new BorderLayout());
        top.add(new JLabel("Admin: " + adminName), BorderLayout.WEST);

        JButton refreshBtn = new JButton("Refresh Books");
        refreshBtn.addActionListener(e -> loadBooks());
        top.add(refreshBtn, BorderLayout.EAST);

        add(top, BorderLayout.NORTH);

        booksModel = new DefaultTableModel(new Object[]{"ID","Title","Author","Category","Price","Qty"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        booksTable = new JTable(booksModel);
        add(new JScrollPane(booksTable), BorderLayout.CENTER);

        JPanel controls = new JPanel();
        JButton addBtn = new JButton("Add Book");
        JButton updateBtn = new JButton("Update Book");
        JButton deleteBtn = new JButton("Delete Book");
        JButton historyBtn = new JButton("View Borrow History");
        JButton exportBtn = new JButton("Export Borrow History CSV");
        JButton chartBtn = new JButton("Most Borrowed Chart");

        controls.add(addBtn);
        controls.add(updateBtn);
        controls.add(deleteBtn);
        controls.add(historyBtn);
        controls.add(exportBtn);
        controls.add(chartBtn);

        add(controls, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> openAddDialog());
        updateBtn.addActionListener(e -> openUpdateDialog());
        deleteBtn.addActionListener(e -> deleteSelectedBook());
        historyBtn.addActionListener(e -> showBorrowHistory());
        exportBtn.addActionListener(e -> exportBorrowHistory());
        chartBtn.addActionListener(e -> showMostBorrowedChart());

        loadBooks();
    }

    private void loadBooks() {
        booksModel.setRowCount(0);
        String sql = "SELECT * FROM books";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                booksModel.addRow(new Object[] {
                        rs.getInt("book_id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getString("category"),
                        rs.getDouble("price"),
                        rs.getInt("quantity")
                });
            }
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void openAddDialog() {
        JTextField tTitle = new JTextField();
        JTextField tAuthor = new JTextField();
        JTextField tCategory = new JTextField();
        JTextField tPrice = new JTextField();
        JTextField tQty = new JTextField();
        Object[] fields = {"Title", tTitle, "Author", tAuthor, "Category", tCategory, "Price", tPrice, "Quantity", tQty};
        int rc = JOptionPane.showConfirmDialog(this, fields, "Add Book", JOptionPane.OK_CANCEL_OPTION);
        if (rc == JOptionPane.OK_OPTION) {
            try {
                BookOperations.addBook(tTitle.getText(), tAuthor.getText(), tCategory.getText(),
                        Double.parseDouble(tPrice.getText()), Integer.parseInt(tQty.getText()));
                loadBooks();
            } catch (Exception ex) {
                showError(ex);
            }
        }
    }

    private void openUpdateDialog() {
        int sel = booksTable.getSelectedRow();
        if (sel < 0) { JOptionPane.showMessageDialog(this, "Select a book to update"); return;}
        int bookId = (int) booksModel.getValueAt(sel, 0);
        String title = (String) booksModel.getValueAt(sel, 1);
        String author = (String) booksModel.getValueAt(sel, 2);
        String category = (String) booksModel.getValueAt(sel, 3);
        Double price = (Double) booksModel.getValueAt(sel, 4);
        Integer qty = (Integer) booksModel.getValueAt(sel, 5);

        JTextField tTitle = new JTextField(title);
        JTextField tAuthor = new JTextField(author);
        JTextField tCategory = new JTextField(category);
        JTextField tPrice = new JTextField(String.valueOf(price));
        JTextField tQty = new JTextField(String.valueOf(qty));
        Object[] fields = {"Title", tTitle, "Author", tAuthor, "Category", tCategory, "Price", tPrice, "Quantity", tQty};
        int rc = JOptionPane.showConfirmDialog(this, fields, "Update Book", JOptionPane.OK_CANCEL_OPTION);
        if (rc == JOptionPane.OK_OPTION) {
            try {
                BookOperations.updateBook(bookId, tTitle.getText(), tAuthor.getText(), tCategory.getText(),
                        Double.parseDouble(tPrice.getText()), Integer.parseInt(tQty.getText()));
                loadBooks();
            } catch (Exception ex) {
                showError(ex);
            }
        }
    }

    private void deleteSelectedBook() {
        int sel = booksTable.getSelectedRow();
        if (sel < 0) { JOptionPane.showMessageDialog(this, "Select a book to delete"); return;}
        int bookId = (int) booksModel.getValueAt(sel, 0);
        int rc = JOptionPane.showConfirmDialog(this, "Confirm delete book ID " + bookId);
        if (rc == JOptionPane.YES_OPTION) {
            try {
                BookOperations.deleteBook(bookId);
                loadBooks();
            } catch (Exception ex) { showError(ex); }
        }
    }

    private void showBorrowHistory() {
        JDialog dlg = new JDialog(this, "Borrow History", true);
        dlg.setSize(800, 400);
        String[] cols = {"ID","Username","Book Title","Borrow Date","Return Date","Fine"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        String sql = "SELECT bh.borrow_id, u.username, b.title, bh.borrow_date, bh.return_date, bh.fine " +
                "FROM borrow_history bh JOIN users u ON bh.user_id = u.user_id JOIN books b ON bh.book_id = b.book_id ORDER BY bh.borrow_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                model.addRow(new Object[] {
                        rs.getInt("borrow_id"),
                        rs.getString("username"),
                        rs.getString("title"),
                        rs.getDate("borrow_date"),
                        rs.getDate("return_date"),
                        rs.getDouble("fine")
                });
            }
        } catch (SQLException ex) { showError(ex); }

        dlg.add(new JScrollPane(table));
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
    }

    private void exportBorrowHistory() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new java.io.File("borrow_history.csv"));
        int rc = fc.showSaveDialog(this);
        if (rc == JFileChooser.APPROVE_OPTION) {
            try {
                BorrowOperations.exportBorrowHistoryToCSV(fc.getSelectedFile().getAbsolutePath());
                JOptionPane.showMessageDialog(this, "Exported successfully.");
            } catch (Exception ex) { showError(ex); }
        }
    }

    private void showMostBorrowedChart() {
        try {
            Map<String, Integer> map = BorrowOperations.getMostBorrowedBooks(10);
            JDialog dlg = new JDialog(this, "Most Borrowed Books", true);
            dlg.setSize(800, 400);
            dlg.setLocationRelativeTo(this);
            dlg.add(new ChartPanel(map));
            dlg.setVisible(true);
        } catch (SQLException ex) { showError(ex); }
    }

    private void showError(Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }

    // Inner class for simple bar chart using Swing (no external libs)
    static class ChartPanel extends JPanel {
        private java.util.List<String> labels;
        private java.util.List<Integer> values;
        public ChartPanel(Map<String,Integer> map) {
            labels = new java.util.ArrayList<>(map.keySet());
            values = new java.util.ArrayList<>(map.values());
        }
        @Override
        public Dimension getPreferredSize() { return new Dimension(780, 360); }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (labels.isEmpty()) {
                g.drawString("No data available", 10, 20);
                return;
            }
            Graphics2D g2 = (Graphics2D) g;
            int w = getWidth();
            int h = getHeight();
            int padding = 50;
            int barWidth = (w - 2*padding) / labels.size();
            int max = values.stream().mapToInt(Integer::intValue).max().orElse(1);
            // draw axes
            g2.drawLine(padding, h - padding, w - padding, h - padding);
            g2.drawLine(padding, padding, padding, h - padding);
            // bars
            for (int i=0;i<labels.size();i++) {
                int val = values.get(i);
                int barHeight = (int) ((double)val / max * (h - 2*padding));
                int x = padding + i * barWidth + 10;
                int y = h - padding - barHeight;
                g2.fillRect(x, y, barWidth - 20, barHeight);
                // label
                String lab = labels.get(i);
                g2.drawString(lab.length() > 15 ? lab.substring(0,15)+"..." : lab, x, h - padding + 15);
                g2.drawString(String.valueOf(val), x, y - 5);
            }
        }
    }
}
