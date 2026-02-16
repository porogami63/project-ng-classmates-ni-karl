import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.awt.Window;
import javax.swing.SwingUtilities;
import java.util.ArrayList;
import java.util.List;

// Dashboard for regular users to report and view items
public class UserPanel extends JPanel {
    private final LostAndFoundSystem app;
    private User currentUser;

    private final JTextField titleField;
    private final JTextArea descriptionArea;
    private final JTextField categoryField;
    private final JTextField locationField;
    private final JTextField dateField;
    private final JTextField contactField;
    private final JComboBox<String> statusBox;
    private final JLabel imagePreviewLabel;
    private File selectedImageFile = null;

    private final JTable myItemsTable;
    private final DefaultTableModel myItemsModel;
    private final JTextField mySearchField;
    private final JComboBox<String> myDateOrderBox;

    public UserPanel(LostAndFoundSystem app) {
        this.app = app;

        setLayout(new BorderLayout(5, 5));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        // Top bar
        JPanel topBar = new JPanel(new BorderLayout());
        JLabel title = new JLabel("User Dashboard - Lost and Found", SwingConstants.LEFT);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        topBar.add(title, BorderLayout.WEST);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> app.showLogin());
        topBar.add(logoutBtn, BorderLayout.EAST);

        JButton browseBtn = new JButton("Browse Lost Items");
        browseBtn.addActionListener(e -> openBrowseWindow());
        topBar.add(browseBtn, BorderLayout.CENTER);

        add(topBar, BorderLayout.NORTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(420);

        // LEFT: form to submit an item
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Report Lost / Found Item"));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(4, 4, 4, 4);
        gc.anchor = GridBagConstraints.WEST;

        titleField = new JTextField(20);
        descriptionArea = new JTextArea(4, 20);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        categoryField = new JTextField(20);
        locationField = new JTextField(20);
        dateField = new JTextField(20);
        contactField = new JTextField(20);
        statusBox = new JComboBox<>(new String[]{"LOST", "FOUND"});

        gc.gridx = 0;
        gc.gridy = 0;
        formPanel.add(new JLabel("Title:"), gc);
        gc.gridx = 1;
        formPanel.add(titleField, gc);

        gc.gridx = 0;
        gc.gridy = 1;
        formPanel.add(new JLabel("Description:"), gc);
        gc.gridx = 1;
        formPanel.add(new JScrollPane(descriptionArea), gc);

        gc.gridx = 0;
        gc.gridy = 2;
        formPanel.add(new JLabel("Category (e.g. wallet, ID, bag):"), gc);
        gc.gridx = 1;
        formPanel.add(categoryField, gc);

        gc.gridx = 0;
        gc.gridy = 3;
        formPanel.add(new JLabel("Location (where lost/found):"), gc);
        gc.gridx = 1;
        formPanel.add(locationField, gc);

        gc.gridx = 0;
        gc.gridy = 4;
        formPanel.add(new JLabel("Date:"), gc);
        gc.gridx = 1;
        JPanel datePanel = new JPanel(new BorderLayout(5, 0));
        datePanel.add(dateField, BorderLayout.CENTER);
        JButton pickDateBtn = new JButton("Pick Date");
        pickDateBtn.addActionListener(e -> openDatePicker());
        datePanel.add(pickDateBtn, BorderLayout.EAST);
        formPanel.add(datePanel, gc);

        gc.gridx = 0;
        gc.gridy = 5;
        formPanel.add(new JLabel("Contact Info (phone/email):"), gc);
        gc.gridx = 1;
        formPanel.add(contactField, gc);

        gc.gridx = 0;
        gc.gridy = 6;
        formPanel.add(new JLabel("Status:"), gc);
        gc.gridx = 1;
        formPanel.add(statusBox, gc);

        // Image upload
        JButton uploadBtn = new JButton("Choose Image...");
        uploadBtn.addActionListener(e -> chooseImage());
        imagePreviewLabel = new JLabel("No image selected", SwingConstants.CENTER);
        imagePreviewLabel.setPreferredSize(new Dimension(200, 150));
        imagePreviewLabel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

        gc.gridx = 0;
        gc.gridy = 7;
        formPanel.add(new JLabel("Image (optional):"), gc);
        gc.gridx = 1;
        formPanel.add(uploadBtn, gc);

        gc.gridx = 1;
        gc.gridy = 8;
        formPanel.add(imagePreviewLabel, gc);

        JButton submitBtn = new JButton("Submit");
        submitBtn.addActionListener(e -> submitItem());

        gc.gridx = 0;
        gc.gridy = 9;
        gc.gridwidth = 2;
        gc.anchor = GridBagConstraints.CENTER;
        formPanel.add(submitBtn, gc);

        splitPane.setLeftComponent(new JScrollPane(formPanel));

        // RIGHT: table of my items
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBorder(BorderFactory.createTitledBorder("My Reported Items"));

        JPanel myTopPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        myTopPanel.add(new JLabel("Search:"));
        mySearchField = new JTextField(12);
        mySearchField.addActionListener(e -> refreshMyItemsTable());
        myTopPanel.add(mySearchField);
        myTopPanel.add(new JLabel("Date order:"));
        myDateOrderBox = new JComboBox<>(new String[]{"Newest first", "Oldest first"});
        myDateOrderBox.addActionListener(e -> refreshMyItemsTable());
        myTopPanel.add(myDateOrderBox);
        rightPanel.add(myTopPanel, BorderLayout.NORTH);

        myItemsModel = new DefaultTableModel(
                new Object[]{"ID", "Title", "Status", "Date", "Location"}, 0
        ) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        myItemsTable = new JTable(myItemsModel);
        rightPanel.add(new JScrollPane(myItemsTable), BorderLayout.CENTER);

        splitPane.setRightComponent(rightPanel);

        add(splitPane, BorderLayout.CENTER);
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
        refreshMyItemsTable();
    }

    private void chooseImage() {
        JFileChooser chooser = new JFileChooser();
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            selectedImageFile = chooser.getSelectedFile();
            showImagePreview(selectedImageFile.getAbsolutePath());
        }
    }

    private void showImagePreview(String path) {
        if (path == null) {
            imagePreviewLabel.setText("No image selected");
            imagePreviewLabel.setIcon(null);
            return;
        }
        ImageIcon icon = new ImageIcon(path);
        Image img = icon.getImage().getScaledInstance(200, 150, Image.SCALE_SMOOTH);
        imagePreviewLabel.setIcon(new ImageIcon(img));
        imagePreviewLabel.setText("");
    }

    private void submitItem() {
        if (currentUser == null) return;

        String title = titleField.getText().trim();
        String desc = descriptionArea.getText().trim();
        String cat = categoryField.getText().trim();
        String loc = locationField.getText().trim();
        String date = dateField.getText().trim();
        String contact = contactField.getText().trim();
        String statusStr = (String) statusBox.getSelectedItem();

        if (title.isEmpty() || desc.isEmpty() || cat.isEmpty() ||
                loc.isEmpty() || date.isEmpty() || contact.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.");
            return;
        }

        // Validate date format (yyyy-MM-dd)
        try {
            LocalDate.parse(date);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid date in format YYYY-MM-DD.",
                    "Invalid date",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Simple length check for contact info
        if (contact.length() < 5) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a more complete contact detail.",
                    "Invalid contact",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        ItemStatus status = statusStr.equals("FOUND") ? ItemStatus.FOUND : ItemStatus.LOST;

        String storedPath = null;
        if (selectedImageFile != null) {
            storedPath = DataStore.copyImageToLocal(selectedImageFile);
        }

        Item item = new Item(
                title, desc, cat, loc, date,
                currentUser.getUsername(), currentUser.getFullName(),
                contact, status, storedPath
        );

        DataStore.addItem(item);
        JOptionPane.showMessageDialog(this, "Item submitted successfully!");

        clearForm();
        refreshMyItemsTable();
    }

    private void clearForm() {
        titleField.setText("");
        descriptionArea.setText("");
        categoryField.setText("");
        locationField.setText("");
        contactField.setText("");
        dateField.setText("");
        selectedImageFile = null;
        showImagePreview(null);
    }

    private void refreshMyItemsTable() {
        myItemsModel.setRowCount(0);
        if (currentUser == null) return;

        String query = mySearchField.getText() == null ? "" : mySearchField.getText().trim().toLowerCase();
        boolean newestFirst = "Newest first".equals(myDateOrderBox.getSelectedItem());

        List<Item> mine = new ArrayList<>();
        for (Item i : DataStore.getItems()) {
            if (i.getReporterUsername().equalsIgnoreCase(currentUser.getUsername())) {
                if (!query.isEmpty()) {
                    String haystack = (i.getTitle() + " " + i.getDescription() + " " +
                            i.getLocation()).toLowerCase();
                    if (!haystack.contains(query)) {
                        continue;
                    }
                }
                mine.add(i);
            }
        }

        mine.sort((a, b) -> {
            LocalDate da = parseDateSafe(a.getDate());
            LocalDate db = parseDateSafe(b.getDate());
            int cmp = da.compareTo(db);
            return newestFirst ? -cmp : cmp;
        });

        for (Item i : mine) {
            myItemsModel.addRow(new Object[]{
                    i.getId(), i.getTitle(), i.getStatus(), i.getDate(), i.getLocation()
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

    private void openBrowseWindow() {
        if (currentUser == null) {
            JOptionPane.showMessageDialog(this, "No user is currently logged in.");
            return;
        }
        StudentItemViewFrame frame = new StudentItemViewFrame(currentUser);
        frame.setVisible(true);
    }

    private void openDatePicker() {
        Window owner = SwingUtilities.getWindowAncestor(this);
        DatePickerDialog dialog = new DatePickerDialog(owner);
        dialog.setVisible(true);
        String chosen = dialog.getSelectedDate();
        if (chosen != null) {
            dateField.setText(chosen);
        }
    }
}

