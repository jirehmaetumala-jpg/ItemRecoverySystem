import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.*;
import javax.swing.ListSelectionModel;

public class ItemRecoverySystem extends JFrame {
    private JTable itemTable;
    private DefaultTableModel tableModel;
    private final java.util.List<Item> items;
    private JTextField txtId, txtName, txtDescription, txtLocation, txtFinderName, txtSearch, txtContact;
    
    public ItemRecoverySystem() {
        items = new ArrayList<>();
        initializeComponents();
        setupGUI();
        loadSampleData();
    }
    
    private void initializeComponents() {
        String[] columns = {"ID", "Item Name", "Description", "Location Found", "Date Found", 
                           "Finder Name", "Status", "Contact Info"};
        tableModel = new DefaultTableModel(columns, 0);
        itemTable = new JTable(tableModel);
        itemTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        txtId = new JTextField(10);
        txtName = new JTextField(15);
        txtDescription = new JTextField(20);
        txtLocation = new JTextField(15);
        txtFinderName = new JTextField(15);
        txtSearch = new JTextField(15);
        txtContact = new JTextField(15);
    }
    
    private void setupGUI() {
        setTitle("Item Recovery System - Lost & Found Management");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 700);
        setLocationRelativeTo(null);
        
       
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
       
        JPanel inputPanel = createInputPanel();
        mainPanel.add(inputPanel, BorderLayout.NORTH);
        
        
        JScrollPane scrollPane = new JScrollPane(itemTable);
        scrollPane.setPreferredSize(new Dimension(1100, 400));
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        
        JPanel southPanel = createSouthPanel();
        mainPanel.add(southPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
       
        JLabel titleLabel = new JLabel("Add New Found Item", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 4;
        panel.add(titleLabel, gbc);
        
        
        String[] labels = {"Item ID:", "Item Name:", "Description:", "Location:", 
                          "Finder Name:", "Contact Info:"};
        JTextField[] fields = {txtId, txtName, txtDescription,
                       txtLocation, txtFinderName, txtContact};
        
        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0; gbc.gridy = i + 1; gbc.gridwidth = 1;
            panel.add(new JLabel(labels[i]), gbc);
            
            gbc.gridx = 1; gbc.gridy = i + 1;
            panel.add(fields[i], gbc);
        }
        
        
        JButton addBtn = new JButton("Add Item");
        addBtn.setBackground(new Color(34, 139, 34));
        addBtn.setForeground(Color.WHITE);
        gbc.gridx = 1; gbc.gridy = 7; gbc.gridwidth = 2;
        panel.add(addBtn, gbc);
        
        addBtn.addActionListener(e -> addItem());
        return panel;
    }
    
    private JPanel createSouthPanel() {
        JPanel panel = new JPanel(new FlowLayout());
        
        
        panel.add(new JLabel("Search: "));
        panel.add(txtSearch);
        JButton searchBtn = new JButton("Search");
        searchBtn.setBackground(Color.BLUE);
        searchBtn.setForeground(Color.WHITE);
        searchBtn.addActionListener(e -> searchItems());
        panel.add(searchBtn);
        
        
        JButton markRecoveredBtn = new JButton("Mark as Recovered");
        markRecoveredBtn.setBackground(new Color(255, 140, 0));
        markRecoveredBtn.setForeground(Color.WHITE);
        markRecoveredBtn.addActionListener(e -> markAsRecovered());
        panel.add(markRecoveredBtn);
        
        JButton clearBtn = new JButton("Clear Filters");
        clearBtn.addActionListener(e -> refreshTable());
        panel.add(clearBtn);
        
        JButton reportBtn = new JButton("Generate Report");
        reportBtn.setBackground(Color.MAGENTA);
        reportBtn.setForeground(Color.WHITE);
        reportBtn.addActionListener(e -> generateReport());
        panel.add(reportBtn);
        
        return panel;
    }
    
    private void addItem() {
        try {
            String id = txtId.getText().trim();
            String name = txtName.getText().trim();
            String desc = txtDescription.getText().trim();
            String location = txtLocation.getText().trim();
            String finder = txtFinderName.getText().trim();
            String contact = txtContact.getText().trim();
            
            if (id.isEmpty() || name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "ID and Item Name are required!", 
                                            "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            Item item = new Item(id, name, desc, location, new Date(), finder, "Found", contact);
            items.add(item);
            
          
            tableModel.addRow(new Object[]{
                item.getId(),
                item.getName(),
                item.getDescription(),
                item.getLocation(),
                new SimpleDateFormat("yyyy-MM-dd").format(item.getDateFound()),
                item.getFinderName(),
                item.getStatus(),
                item.getContactInfo()
            });
            
            clearFields();
            JOptionPane.showMessageDialog(this, "Item added successfully!");
            txtContact.setText("");
        } catch (HeadlessException ex) {
            JOptionPane.showMessageDialog(this, "Error adding item: " + ex.getMessage(),
                                        "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void markAsRecovered() {
        int selectedRow = itemTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an item to mark as recovered!",
                                        "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Mark this item as recovered?", "Confirm Recovery", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            Item item = items.get(selectedRow);
            item.setStatus("Recovered");
            tableModel.setValueAt("Recovered", selectedRow, 6);
            JOptionPane.showMessageDialog(this, "Item marked as recovered!");
        }
    }
    
    private void searchItems() {
        String searchTerm = txtSearch.getText().toLowerCase().trim();
        refreshTable();
        
        if (searchTerm.isEmpty()) return;
        
        for (int i = tableModel.getRowCount() - 1; i >= 0; i--) {
            boolean found = false;
            for (int j = 0; j < tableModel.getColumnCount(); j++) {
                if (tableModel.getValueAt(i, j).toString().toLowerCase().contains(searchTerm)) {
                    found = true;
                    break;
                }
            }
            if (!found) {
                tableModel.removeRow(i);
            }
        }
    }
    
    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Item item : items) {
            tableModel.addRow(new Object[]{
                item.getId(),
                item.getName(),
                item.getDescription(),
                item.getLocation(),
                new SimpleDateFormat("yyyy-MM-dd").format(item.getDateFound()),
                item.getFinderName(),
                item.getStatus(),
                item.getContactInfo()
            });
        }
    }
    
    private void generateReport() {
        int total = items.size();
        int recovered = (int) items.stream().filter(item -> "Recovered".equals(item.getStatus())).count();
        int pending = total - recovered;
        
        String report;
        report = String.format("""
                               === ITEM RECOVERY REPORT ===
                               Total Items: %d
                               Recovered: %d
                               Pending: %d
                               Recovery Rate: %.1f%%
                               
                               RECOVERED ITEMS:
                               %s""",
                total, recovered, pending,
                (double) recovered / total * 100,
                items.stream()
                        .filter(item -> "Recovered".equals(item.getStatus()))
                        .map(Item::toString)
                        .reduce((a, b) -> a + "\n" + b)
                        .orElse("None")
        );
        
        JOptionPane.showMessageDialog(this, report, "Recovery Report", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void clearFields() {
        txtId.setText("");
        txtName.setText("");
        txtDescription.setText("");
        txtLocation.setText("");
        txtFinderName.setText("");
        txtSearch.setText("");
    }
    
    private void loadSampleData() {
        items.add(new Item("001", "Black Wallet", "Leather wallet with cards", 
                          "Library Entrance", new Date(), "Joel Amboy", "Found", "09123456789"));
        items.add(new Item("002", "Blue Umbrella", "Foldable umbrella", 
                          "Cafeteria", new Date(), "Ben Angalan", "Found", "09987654321"));
        items.add(new Item("003", "Laptop Bag", "Black backpack", 
                          "Computer Lab", new Date(), "Ron Emmanuel", "Recovered", "09090807060"));
        items.add(new Item("004", "Cellphone", "Purple Phone Case", 
                          "Classroom", new Date(), "Brail Viernes", "Recovered", "09121314156"));
         items.add(new Item("005", "Car key", "Black toyota brand", 
                          "Supermarket", new Date(), "Johan Louis", "Recovered", "09011302167"));
        refreshTable();
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (ClassNotFoundException | IllegalAccessException | InstantiationException | UnsupportedLookAndFeelException e) {
            }
            new ItemRecoverySystem().setVisible(true);
        });
    }
}

class Item {

    private final String id;
    private final String name;
    private final String description;
    private final String location;
    private final String finderName;
    private final String contactInfo;
    private final Date dateFound;
    
    public Item(String id, String name, String description, String location, 
                Date dateFound, String finderName, String status, String contactInfo) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.location = location;
        this.dateFound = dateFound;
        this.finderName = finderName;
        this.status = status;
        this.contactInfo = contactInfo;
    }
    

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getLocation() { return location; }
    public Date getDateFound() { return dateFound; }
    public String getFinderName() { return finderName; }
    public String getStatus() { return status; }
    public String getContactInfo() { return contactInfo; }
    
  
    private final String status;
    
    @Override
    public String toString() {
        return String.format("%s - %s (Found by %s)", id, name, finderName);
    }

    void setStatus(String recovered) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}