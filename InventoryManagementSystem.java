import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class InventoryManagementSystem extends JFrame {
    private JTable inventoryTable;
    private DefaultTableModel tableModel;
    private JTextField idField, nameField, quantityField, priceField, searchField;
    private JButton addBtn, updateBtn, deleteBtn, clearBtn, searchBtn;
    private List<Product> products;
    private int selectedRow = -1;

    public InventoryManagementSystem() {
        products = new ArrayList<>();
        initializeUI();
        loadSampleData();
    }

    private void initializeUI() {
        setTitle("Inventory Management System");
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Main panel with modern design
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(240, 242, 245));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Top Panel - Title
        JPanel topPanel = createTopPanel();

        // Center Panel - Table
        JPanel centerPanel = createCenterPanel();

        // Right Panel - Form
        JPanel rightPanel = createRightPanel();

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(rightPanel, BorderLayout.EAST);

        add(mainPanel);
    }

    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(240, 242, 245));

        JLabel titleLabel = new JLabel("Inventory Management System");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(25, 118, 210));

        // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        searchPanel.setBackground(new Color(240, 242, 245));

        searchField = new JTextField(20);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchField.setPreferredSize(new Dimension(200, 35));

        searchBtn = createStyledButton("Search", new Color(76, 175, 80));
        searchBtn.addActionListener(e -> searchProduct());

        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);

        panel.add(titleLabel, BorderLayout.WEST);
        panel.add(searchPanel, BorderLayout.EAST);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        return panel;
    }

    private JPanel createCenterPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        String[] columns = {"ID", "Product Name", "Quantity", "Price ($)", "Total Value ($)"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        inventoryTable = new JTable(tableModel);
        inventoryTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        inventoryTable.setRowHeight(30);
        inventoryTable.setSelectionBackground(new Color(197, 225, 253));
        inventoryTable.setSelectionForeground(Color.BLACK);
        inventoryTable.setGridColor(new Color(230, 230, 230));

        JTableHeader header = inventoryTable.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBackground(new Color(25, 118, 210));
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 40));

        inventoryTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                selectedRow = inventoryTable.getSelectedRow();
                if (selectedRow != -1) {
                    populateFields();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(inventoryTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createRightPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setPreferredSize(new Dimension(350, 0));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JLabel formTitle = new JLabel("Product Details");
        formTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        formTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        formTitle.setForeground(new Color(25, 118, 210));

        panel.add(formTitle);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Form fields
        idField = createFormField(panel, "Product ID:");
        nameField = createFormField(panel, "Product Name:");
        quantityField = createFormField(panel, "Quantity:");
        priceField = createFormField(panel, "Price ($):");

        panel.add(Box.createRigidArea(new Dimension(0, 30)));

        // Buttons
        JPanel buttonPanel = new JPanel(new GridLayout(4, 1, 0, 10));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setMaximumSize(new Dimension(310, 200));
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        addBtn = createStyledButton("Add Product", new Color(76, 175, 80));
        updateBtn = createStyledButton("Update Product", new Color(255, 152, 0));
        deleteBtn = createStyledButton("Delete Product", new Color(244, 67, 54));
        clearBtn = createStyledButton("Clear Fields", new Color(158, 158, 158));

        addBtn.addActionListener(e -> addProduct());
        updateBtn.addActionListener(e -> updateProduct());
        deleteBtn.addActionListener(e -> deleteProduct());
        clearBtn.addActionListener(e -> clearFields());

        buttonPanel.add(addBtn);
        buttonPanel.add(updateBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(clearBtn);

        panel.add(buttonPanel);

        return panel;
    }

    private JTextField createFormField(JPanel parent, String label) {
        JLabel jLabel = new JLabel(label);
        jLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        jLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField textField = new JTextField();
        textField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        textField.setMaximumSize(new Dimension(310, 35));
        textField.setAlignmentX(Component.LEFT_ALIGNMENT);

        parent.add(jLabel);
        parent.add(Box.createRigidArea(new Dimension(0, 5)));
        parent.add(textField);
        parent.add(Box.createRigidArea(new Dimension(0, 15)));

        return textField;
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(150, 40));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(bgColor.darker());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }

    private void addProduct() {
        try {
            String id = idField.getText().trim();
            String name = nameField.getText().trim();
            int quantity = Integer.parseInt(quantityField.getText().trim());
            double price = Double.parseDouble(priceField.getText().trim());

            if (id.isEmpty() || name.isEmpty()) {
                showError("Please fill all fields!");
                return;
            }

            // Check for duplicate ID
            for (Product p : products) {
                if (p.getId().equals(id)) {
                    showError("Product ID already exists!");
                    return;
                }
            }

            Product product = new Product(id, name, quantity, price);
            products.add(product);
            addProductToTable(product);
            clearFields();
            showSuccess("Product added successfully!");
        } catch (NumberFormatException ex) {
            showError("Invalid quantity or price format!");
        }
    }

    private void updateProduct() {
        if (selectedRow == -1) {
            showError("Please select a product to update!");
            return;
        }

        try {
            String id = idField.getText().trim();
            String name = nameField.getText().trim();
            int quantity = Integer.parseInt(quantityField.getText().trim());
            double price = Double.parseDouble(priceField.getText().trim());

            Product product = products.get(selectedRow);
            product.setName(name);
            product.setQuantity(quantity);
            product.setPrice(price);

            updateTableRow(selectedRow, product);
            clearFields();
            showSuccess("Product updated successfully!");
        } catch (NumberFormatException ex) {
            showError("Invalid quantity or price format!");
        }
    }

    private void deleteProduct() {
        if (selectedRow == -1) {
            showError("Please select a product to delete!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this product?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            products.remove(selectedRow);
            tableModel.removeRow(selectedRow);
            clearFields();
            showSuccess("Product deleted successfully!");
        }
    }

    private void searchProduct() {
        String searchTerm = searchField.getText().trim().toLowerCase();
        if (searchTerm.isEmpty()) {
            refreshTable();
            return;
        }

        tableModel.setRowCount(0);
        for (Product p : products) {
            if (p.getId().toLowerCase().contains(searchTerm) ||
                    p.getName().toLowerCase().contains(searchTerm)) {
                addProductToTable(p);
            }
        }
    }

    private void populateFields() {
        Product product = products.get(selectedRow);
        idField.setText(product.getId());
        nameField.setText(product.getName());
        quantityField.setText(String.valueOf(product.getQuantity()));
        priceField.setText(String.valueOf(product.getPrice()));
        idField.setEditable(false);
    }

    private void clearFields() {
        idField.setText("");
        nameField.setText("");
        quantityField.setText("");
        priceField.setText("");
        idField.setEditable(true);
        selectedRow = -1;
        inventoryTable.clearSelection();
    }

    private void addProductToTable(Product product) {
        Object[] row = {
                product.getId(),
                product.getName(),
                product.getQuantity(),
                String.format("%.2f", product.getPrice()),
                String.format("%.2f", product.getTotalValue())
        };
        tableModel.addRow(row);
    }

    private void updateTableRow(int row, Product product) {
        tableModel.setValueAt(product.getId(), row, 0);
        tableModel.setValueAt(product.getName(), row, 1);
        tableModel.setValueAt(product.getQuantity(), row, 2);
        tableModel.setValueAt(String.format("%.2f", product.getPrice()), row, 3);
        tableModel.setValueAt(String.format("%.2f", product.getTotalValue()), row, 4);
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Product p : products) {
            addProductToTable(p);
        }
    }

    private void loadSampleData() {
        products.add(new Product("P001", "Laptop", 15, 899.99));
        products.add(new Product("P002", "Mouse", 50, 29.99));
        products.add(new Product("P003", "Keyboard", 30, 79.99));
        products.add(new Product("P004", "Monitor", 20, 299.99));
        refreshTable();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showSuccess(String message) {
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            InventoryManagementSystem system = new InventoryManagementSystem();
            system.setVisible(true);
        });
    }
}

class Product {
    private String id;
    private String name;
    private int quantity;
    private double price;

    public Product(String id, String name, int quantity, double price) {
        this.id = id;
        this.name = name;
        this.quantity = quantity;
        this.price = price;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public double getTotalValue() { return quantity*price;}
}
