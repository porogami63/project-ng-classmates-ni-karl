import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

// Admin dashboard to manage all items and users
public class AdminPanel extends JPanel {
    private final LostAndFoundSystem app;

    private final JTable allItemsTable;
    private final DefaultTableModel allItemsModel;
    private final JTable usersTable;
    private final DefaultTableModel usersModel;

    private final JLabel imagePreviewLabel;
    private final JTextArea itemDetailsArea;
    private final JComboBox<String> filterStatusBox;
    private final JTextField searchField;
    private final JComboBox<String> dateOrderBox;

    public AdminPanel(LostAndFoundSystem app) {
        this.app = app;

        setLayout(new BorderLayout(5, 5));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        // Top bar
        JPanel topBar = new JPanel(new BorderLayout());
        JLabel title = new JLabel("Admin Dashboard - Lost and Found", SwingConstants.LEFT);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        topBar.add(title, BorderLayout.WEST);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> app.showLogin());
        topBar.add(logoutBtn, BorderLayout.EAST);

        add(topBar, BorderLayout.NORTH);

        JSplitPane mainSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        mainSplit.setDividerLocation(600);

        // LEFT: items table and controls
        JPanel leftPanel = new JPanel(new BorderLayout());

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.add(new JLabel("Filter by status:"));
        filterStatusBox = new JComboBox<>(new String[]{"ALL", "LOST", "FOUND", "CLAIMED"});
        filterStatusBox.addActionListener(e -> refreshItemsTable());
        filterPanel.add(filterStatusBox);

        filterPanel.add(new JLabel("Search:"));
        searchField = new JTextField(12);
        searchField.addActionListener(e -> refreshItemsTable());
        filterPanel.add(searchField);

        filterPanel.add(new JLabel("Date order:"));
        dateOrderBox = new JComboBox<>(new String[]{"Newest first", "Oldest first"});
        dateOrderBox.addActionListener(e -> refreshItemsTable());
        filterPanel.add(dateOrderBox);

        leftPanel.add(filterPanel, BorderLayout.NORTH);

        allItemsModel = new DefaultTableModel(
                new Object[]{"ID", "Title", "Status", "Reporter", "Date", "Location"}, 0
        ) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        allItemsTable = new JTable(allItemsModel);
        allItemsTable.getSelectionModel().addListSelectionListener(e -> updateSelectedItemDetails());

        // Color rows by status for readability
        TableCellRenderer statusRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    Object statusObj = table.getModel().getValueAt(row, 2);
                    String statusStr = statusObj == null ? "" : statusObj.toString();
                    if ("LOST".equals(statusStr)) {
                        c.setBackground(new Color(255, 230, 230)); // light red
                    } else if ("FOUND".equals(statusStr)) {
                        c.setBackground(new Color(225, 255, 225)); // light green
                    } else if ("CLAIMED".equals(statusStr)) {
                        c.setBackground(new Color(220, 235, 255)); // light blue
                    } else {
                        c.setBackground(Color.WHITE);
                    }
                }
                return c;
            }
        };
        for (int i = 0; i < allItemsTable.getColumnCount(); i++) {
            allItemsTable.getColumnModel().getColumn(i).setCellRenderer(statusRenderer);
        }

        leftPanel.add(new JScrollPane(allItemsTable), BorderLayout.CENTER);

        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton markFoundBtn = new JButton("Mark as Found");
        markFoundBtn.addActionListener(e -> markSelectedAsFound());
        JButton markClaimedBtn = new JButton("Mark as Claimed");
        markClaimedBtn.addActionListener(e -> markSelectedAsClaimed());
        JButton deleteBtn = new JButton("Delete Item");
        deleteBtn.addActionListener(e -> deleteSelectedItem());
        JButton viewDetailsBtn = new JButton("Open Details Window");
        viewDetailsBtn.addActionListener(e -> openDetailsWindow());
        JButton exportImageBtn = new JButton("Export Item Image");
        exportImageBtn.addActionListener(e -> exportSelectedItemImage());

        actionsPanel.add(markFoundBtn);
        actionsPanel.add(markClaimedBtn);
        actionsPanel.add(deleteBtn);
        actionsPanel.add(viewDetailsBtn);
        actionsPanel.add(exportImageBtn);
        leftPanel.add(actionsPanel, BorderLayout.SOUTH);

        mainSplit.setLeftComponent(leftPanel);

        // RIGHT: item details + image + users list
        JPanel rightPanel = new JPanel(new BorderLayout());

        JPanel detailsPanel = new JPanel(new BorderLayout());
        detailsPanel.setBorder(BorderFactory.createTitledBorder("Item Details"));

        itemDetailsArea = new JTextArea(8, 30);
        itemDetailsArea.setEditable(false);
        itemDetailsArea.setLineWrap(true);
        itemDetailsArea.setWrapStyleWord(true);
        detailsPanel.add(new JScrollPane(itemDetailsArea), BorderLayout.CENTER);

        imagePreviewLabel = new JLabel("No item selected", SwingConstants.CENTER);
        imagePreviewLabel.setPreferredSize(new Dimension(250, 180));
        imagePreviewLabel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

        detailsPanel.add(imagePreviewLabel, BorderLayout.SOUTH);

        rightPanel.add(detailsPanel, BorderLayout.CENTER);

        // Users table at bottom
        usersModel = new DefaultTableModel(
                new Object[]{"Username", "Full Name", "Role"}, 0
        ) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        usersTable = new JTable(usersModel);
        JPanel usersPanel = new JPanel(new BorderLayout());
        usersPanel.setBorder(BorderFactory.createTitledBorder("Registered Users"));
        usersPanel.add(new JScrollPane(usersTable), BorderLayout.CENTER);

        // Export buttons under users table
        JPanel exportPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton exportItemsBtn = new JButton("Export Items (CSV)");
        exportItemsBtn.addActionListener(e -> exportItemsCsv());
        JButton exportUsersBtn = new JButton("Export Users (CSV)");
        exportUsersBtn.addActionListener(e -> exportUsersCsv());
        JButton exportCommentsBtn = new JButton("Export Comments (CSV)");
        exportCommentsBtn.addActionListener(e -> exportCommentsCsv());
        exportPanel.add(exportItemsBtn);
        exportPanel.add(exportUsersBtn);
        exportPanel.add(exportCommentsBtn);
        usersPanel.add(exportPanel, BorderLayout.SOUTH);

        rightPanel.add(usersPanel, BorderLayout.SOUTH);

        mainSplit.setRightComponent(rightPanel);
        add(mainSplit, BorderLayout.CENTER);
    }

    public void refreshTables() {
        refreshItemsTable();
        refreshUsersTable();
    }

    private void refreshItemsTable() {
        allItemsModel.setRowCount(0);
        String filter = (String) filterStatusBox.getSelectedItem();
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();

        List<Item> items = new ArrayList<>(DataStore.getItems());

        // Filter by status and search
        List<Item> filtered = new ArrayList<>();
        for (Item i : items) {
            if (!"ALL".equals(filter) && !i.getStatus().name().equals(filter)) {
                continue;
            }
            if (!query.isEmpty()) {
                String haystack = (i.getTitle() + " " + i.getDescription() + " " +
                        i.getLocation() + " " + i.getReporterName()).toLowerCase();
                if (!haystack.contains(query)) {
                    continue;
                }
            }
            filtered.add(i);
        }

        // Sort by date
        boolean newestFirst = "Newest first".equals(dateOrderBox.getSelectedItem());
        filtered.sort((a, b) -> {
            LocalDate da = parseDateSafe(a.getDate());
            LocalDate db = parseDateSafe(b.getDate());
            int cmp = da.compareTo(db);
            return newestFirst ? -cmp : cmp;
        });

        for (Item i : filtered) {
            allItemsModel.addRow(new Object[]{
                    i.getId(), i.getTitle(), i.getStatus(),
                    i.getReporterName(), i.getDate(), i.getLocation()
            });
        }
    }

    private LocalDate parseDateSafe(String s) {
        if (s == null || s.isEmpty()) {
            return LocalDate.MIN;
        }
        try {
            return LocalDate.parse(s);
        } catch (DateTimeParseException e) {
            return LocalDate.MIN;
        }
    }

    private void refreshUsersTable() {
        usersModel.setRowCount(0);
        for (User u : DataStore.getUsers()) {
            usersModel.addRow(new Object[]{
                    u.getUsername(), u.getFullName(), u.getRole()
            });
        }
    }

    private Item getSelectedItem() {
        int row = allItemsTable.getSelectedRow();
        if (row < 0) return null;
        Object idObj = allItemsModel.getValueAt(row, 0);
        long id = (idObj instanceof Long) ? (Long) idObj : Long.parseLong(idObj.toString());
        for (Item i : DataStore.getItems()) {
            if (i.getId() == id) return i;
        }
        return null;
    }

    private void updateSelectedItemDetails() {
        Item item = getSelectedItem();
        if (item == null) {
            itemDetailsArea.setText("");
            imagePreviewLabel.setIcon(null);
            imagePreviewLabel.setText("No item selected");
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("ID: ").append(item.getId()).append("\n");
        sb.append("Title: ").append(item.getTitle()).append("\n");
        sb.append("Status: ").append(item.getStatus()).append("\n");
        sb.append("Category: ").append(item.getCategory()).append("\n");
        sb.append("Description: ").append(item.getDescription()).append("\n");
        sb.append("Location: ").append(item.getLocation()).append("\n");
        sb.append("Date: ").append(item.getDate()).append("\n");
        sb.append("Reporter: ").append(item.getReporterName())
                .append(" (").append(item.getReporterUsername()).append(")\n");
        sb.append("Contact: ").append(item.getContactInfo()).append("\n");

        itemDetailsArea.setText(sb.toString());

        String path = item.getImagePath();
        if (path != null && !path.isEmpty()) {
            ImageIcon icon = new ImageIcon(path);
            Image img = icon.getImage().getScaledInstance(250, 180, Image.SCALE_SMOOTH);
            imagePreviewLabel.setIcon(new ImageIcon(img));
            imagePreviewLabel.setText("");
        } else {
            imagePreviewLabel.setIcon(null);
            imagePreviewLabel.setText("No image for this item");
        }
    }

    private void markSelectedAsClaimed() {
        Item item = getSelectedItem();
        if (item == null) {
            JOptionPane.showMessageDialog(this, "Please select an item first.");
            return;
        }
        String details = JOptionPane.showInputDialog(this,
                "Enter details of the person CLAIMING this item\n(Name, ID, contact):",
                "Claim details",
                JOptionPane.QUESTION_MESSAGE);
        if (details == null || details.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Claim details are required.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Mark item \"" + item.getTitle() + "\" as CLAIMED?",
                "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            item.setStatus(ItemStatus.CLAIMED);
            item.setResolutionDetails("CLAIMED: " + details.trim());
            DataStore.save();
            refreshItemsTable();
            updateSelectedItemDetails();
        }
    }

    private void deleteSelectedItem() {
        Item item = getSelectedItem();
        if (item == null) {
            JOptionPane.showMessageDialog(this, "Please select an item first.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete item \"" + item.getTitle() + "\"?",
                "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            DataStore.removeItem(item);
            refreshItemsTable();
            itemDetailsArea.setText("");
            imagePreviewLabel.setIcon(null);
            imagePreviewLabel.setText("No item selected");
        }
    }

    private void markSelectedAsFound() {
        Item item = getSelectedItem();
        if (item == null) {
            JOptionPane.showMessageDialog(this, "Please select an item first.");
            return;
        }
        String details = JOptionPane.showInputDialog(this,
                "Enter details of the person who FOUND this item\n(Name, ID, contact):",
                "Found details",
                JOptionPane.QUESTION_MESSAGE);
        if (details == null || details.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Found details are required.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Mark item \"" + item.getTitle() + "\" as FOUND?",
                "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            item.setStatus(ItemStatus.FOUND);
            item.setResolutionDetails("FOUND: " + details.trim());
            DataStore.save();
            refreshItemsTable();
            updateSelectedItemDetails();
        }
    }

    private void openDetailsWindow() {
        Item item = getSelectedItem();
        if (item == null) {
            JOptionPane.showMessageDialog(this, "Please select an item first.");
            return;
        }
        AdminItemDetailsFrame frame = new AdminItemDetailsFrame(item);
        frame.setVisible(true);
    }

    private void exportItemsCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export items to CSV");
        chooser.setSelectedFile(new File("items.csv"));
        int result = chooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File target = chooser.getSelectedFile();
            boolean ok = DataStore.exportItemsToCsv(target);
            JOptionPane.showMessageDialog(this,
                    ok ? "Items exported to " + target.getAbsolutePath()
                            : "Failed to export items.");
        }
    }

    private void exportUsersCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export users to CSV");
        chooser.setSelectedFile(new File("users.csv"));
        int result = chooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File target = chooser.getSelectedFile();
            boolean ok = DataStore.exportUsersToCsv(target);
            JOptionPane.showMessageDialog(this,
                    ok ? "Users exported to " + target.getAbsolutePath()
                            : "Failed to export users.");
        }
    }

    private void exportCommentsCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export comments to CSV");
        chooser.setSelectedFile(new File("comments.csv"));
        int result = chooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File target = chooser.getSelectedFile();
            boolean ok = DataStore.exportCommentsToCsv(target);
            JOptionPane.showMessageDialog(this,
                    ok ? "Comments exported to " + target.getAbsolutePath()
                            : "Failed to export comments.");
        }
    }

    private void exportSelectedItemImage() {
        Item item = getSelectedItem();
        if (item == null) {
            JOptionPane.showMessageDialog(this, "Please select an item first.");
            return;
        }
        String path = item.getImagePath();
        if (path == null || path.isEmpty()) {
            JOptionPane.showMessageDialog(this, "The selected item has no image.");
            return;
        }
        File source = new File(path);
        if (!source.exists()) {
            JOptionPane.showMessageDialog(this, "Image file not found on disk.");
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export item image");
        chooser.setSelectedFile(new File(source.getName()));
        int result = chooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File target = chooser.getSelectedFile();
            try {
                java.nio.file.Files.copy(
                        source.toPath(),
                        target.toPath(),
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING
                );
                JOptionPane.showMessageDialog(this,
                        "Image exported to " + target.getAbsolutePath());
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this,
                        "Failed to export image: " + ex.getMessage());
            }
        }
    }
}

