import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.DefaultListModel;
import javax.swing.event.ListSelectionListener;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

// Read-only window for students to browse lost items and leave comments
public class StudentItemViewFrame extends JFrame {

    private final User currentUser;
    private final JTable itemsTable;
    private final DefaultTableModel itemsModel;
    private final JTextArea detailsArea;
    private final DefaultListModel<ItemComment> commentsModel;
    private final JList<ItemComment> commentsList;
    private final JTextArea newCommentArea;
    private final JLabel imageLabel;
    private final JLabel commentImageLabel;
    private File selectedCommentImageFile = null;
    private final JTextField searchField;
    private final JComboBox<String> dateOrderBox;

    public StudentItemViewFrame(User currentUser) {
        this.currentUser = currentUser;

        setTitle("Browse Lost Items");
        setSize(800, 600);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout(5, 5));
        ((JComponent) getContentPane()).setBorder(new EmptyBorder(8, 8, 8, 8));

        itemsModel = new DefaultTableModel(
                new Object[]{"ID", "Title", "Status", "Date", "Location"}, 0
        ) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        itemsTable = new JTable(itemsModel);
        itemsTable.getSelectionModel().addListSelectionListener(e -> updateSelection());

        JPanel leftPanel = new JPanel(new BorderLayout());
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search:"));
        searchField = new JTextField(12);
        searchField.addActionListener(e -> loadItems());
        searchPanel.add(searchField);
        searchPanel.add(new JLabel("Date order:"));
        dateOrderBox = new JComboBox<>(new String[]{"Newest first", "Oldest first"});
        dateOrderBox.addActionListener(e -> loadItems());
        searchPanel.add(dateOrderBox);
        leftPanel.add(searchPanel, BorderLayout.NORTH);

        JScrollPane tableScroll = new JScrollPane(itemsTable);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Items"));
        leftPanel.add(tableScroll, BorderLayout.CENTER);

        detailsArea = new JTextArea(6, 30);
        detailsArea.setEditable(false);
        detailsArea.setLineWrap(true);
        detailsArea.setWrapStyleWord(true);

        commentsModel = new DefaultListModel<>();
        commentsList = new JList<>(commentsModel);
        commentsList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        commentsList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof ItemComment) {
                    ItemComment c = (ItemComment) value;
                    StringBuilder html = new StringBuilder("<html>");
                    html.append("[").append(c.getTimestamp()).append("] ")
                            .append(c.getCommenterName())
                            .append(" (").append(c.getCommenterUsername()).append(")<br>");
                    html.append(c.getMessage().replace("\n", "<br>"));
                    if (c.getImagePath() != null && !c.getImagePath().isEmpty()) {
                        html.append("<br><i>(Image attached)</i>");
                    }
                    html.append("</html>");
                    lbl.setText(html.toString());
                }
                lbl.setVerticalAlignment(SwingConstants.TOP);
                return lbl;
            }
        });
        commentsList.addListSelectionListener(e -> updateSelectedCommentImage());

        newCommentArea = new JTextArea(3, 30);
        newCommentArea.setLineWrap(true);
        newCommentArea.setWrapStyleWord(true);

        JButton addCommentBtn = new JButton("Add Comment");
        addCommentBtn.addActionListener(e -> addCommentForSelected());

        JButton attachImageBtn = new JButton("Attach Image");
        attachImageBtn.addActionListener(e -> chooseCommentImage());

        JPanel rightPanel = new JPanel(new BorderLayout(5, 5));

        imageLabel = new JLabel("No image", SwingConstants.CENTER);
        imageLabel.setPreferredSize(new Dimension(230, 160));
        imageLabel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

        JPanel topDetails = new JPanel(new BorderLayout());
        topDetails.setBorder(BorderFactory.createTitledBorder("Item Details"));
        topDetails.add(new JScrollPane(detailsArea), BorderLayout.CENTER);
        topDetails.add(imageLabel, BorderLayout.EAST);

        JPanel commentsPanel = new JPanel(new BorderLayout());
        commentsPanel.setBorder(BorderFactory.createTitledBorder("Comments"));
        commentsPanel.add(new JScrollPane(commentsList), BorderLayout.CENTER);
        commentImageLabel = new JLabel("No image for selected comment", SwingConstants.CENTER);
        commentImageLabel.setPreferredSize(new Dimension(230, 120));
        commentImageLabel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        commentsPanel.add(commentImageLabel, BorderLayout.SOUTH);

        JPanel newCommentPanel = new JPanel(new BorderLayout());
        newCommentPanel.setBorder(BorderFactory.createTitledBorder("Add your insight (optional)"));
        newCommentPanel.add(new JScrollPane(newCommentArea), BorderLayout.CENTER);
        JPanel commentButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        commentButtons.add(attachImageBtn);
        commentButtons.add(addCommentBtn);
        newCommentPanel.add(commentButtons, BorderLayout.SOUTH);

        JPanel bottom = new JPanel(new BorderLayout(5, 5));
        bottom.add(commentsPanel, BorderLayout.CENTER);
        bottom.add(newCommentPanel, BorderLayout.SOUTH);

        rightPanel.add(topDetails, BorderLayout.NORTH);
        rightPanel.add(bottom, BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        splitPane.setDividerLocation(320);

        add(splitPane, BorderLayout.CENTER);

        loadItems();
    }

    private void loadItems() {
        itemsModel.setRowCount(0);
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        boolean newestFirst = "Newest first".equals(dateOrderBox.getSelectedItem());

        List<Item> list = new ArrayList<>();
        for (Item i : DataStore.getItems()) {
            if (i.getStatus() == ItemStatus.CLAIMED) continue;
            if (!query.isEmpty()) {
                String haystack = (i.getTitle() + " " + i.getDescription() + " " + i.getLocation()).toLowerCase();
                if (!haystack.contains(query)) continue;
            }
            list.add(i);
        }

        list.sort((a, b) -> {
            LocalDate da = parseDateSafe(a.getDate());
            LocalDate db = parseDateSafe(b.getDate());
            int cmp = da.compareTo(db);
            return newestFirst ? -cmp : cmp;
        });

        for (Item i : list) {
            itemsModel.addRow(new Object[]{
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

    private void updateSelection() {
        int row = itemsTable.getSelectedRow();
        if (row < 0) {
            detailsArea.setText("");
            return;
        }
        Object idObj = itemsModel.getValueAt(row, 0);
        long id = (idObj instanceof Long) ? (Long) idObj : Long.parseLong(idObj.toString());

        Item selected = null;
        for (Item i : DataStore.getItems()) {
            if (i.getId() == id) {
                selected = i;
                break;
            }
        }
        if (selected == null) {
            detailsArea.setText("");
            imageLabel.setIcon(null);
            imageLabel.setText("No image");
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Title: ").append(selected.getTitle()).append("\n");
        sb.append("Status: ").append(selected.getStatus()).append("\n");
        sb.append("Category: ").append(selected.getCategory()).append("\n");
        sb.append("Description:\n").append(selected.getDescription()).append("\n\n");
        sb.append("Location: ").append(selected.getLocation()).append("\n");
        sb.append("Date: ").append(selected.getDate()).append("\n");
        sb.append("Reporter: ").append(selected.getReporterName())
                .append(" (").append(selected.getReporterUsername()).append(")\n");
        sb.append("Contact: ").append(selected.getContactInfo()).append("\n");
        detailsArea.setText(sb.toString());

        String path = selected.getImagePath();
        if (path != null && !path.isEmpty()) {
            ImageIcon icon = new ImageIcon(path);
            Image img = icon.getImage().getScaledInstance(230, 160, Image.SCALE_SMOOTH);
            imageLabel.setIcon(new ImageIcon(img));
            imageLabel.setText("");
        } else {
            imageLabel.setIcon(null);
            imageLabel.setText("No image");
        }

        commentsModel.clear();
        for (ItemComment c : DataStore.getCommentsForItem(selected.getId())) {
            commentsModel.addElement(c);
        }
    }

    private void addCommentForSelected() {
        int row = itemsTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an item first.");
            return;
        }
        String text = newCommentArea.getText().trim();
        if (text.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a comment before submitting.");
            return;
        }
        if (text.length() > 500) {
            JOptionPane.showMessageDialog(this, "Comment is too long (max 500 characters).");
            return;
        }
        Object idObj = itemsModel.getValueAt(row, 0);
        long id = (idObj instanceof Long) ? (Long) idObj : Long.parseLong(idObj.toString());

        String storedImagePath = null;
        if (selectedCommentImageFile != null) {
            storedImagePath = DataStore.copyImageToLocal(selectedCommentImageFile);
        }

        ItemComment comment = new ItemComment(
                id,
                currentUser.getUsername(),
                currentUser.getFullName(),
                text,
                storedImagePath
        );
        DataStore.addComment(comment);
        newCommentArea.setText("");
        selectedCommentImageFile = null;
        updateSelection();
        JOptionPane.showMessageDialog(this, "Comment added.");
    }

    private void chooseCommentImage() {
        JFileChooser chooser = new JFileChooser();
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            selectedCommentImageFile = chooser.getSelectedFile();
            JOptionPane.showMessageDialog(this, "Image attached for this comment.");
        }
    }

    private void updateSelectedCommentImage() {
        ItemComment selected = commentsList.getSelectedValue();
        if (selected == null || selected.getImagePath() == null || selected.getImagePath().isEmpty()) {
            commentImageLabel.setIcon(null);
            commentImageLabel.setText("No image for selected comment");
            return;
        }

        String path = selected.getImagePath();
        ImageIcon icon = new ImageIcon(path);
        Image img = icon.getImage().getScaledInstance(230, 120, Image.SCALE_SMOOTH);
        commentImageLabel.setIcon(new ImageIcon(img));
        commentImageLabel.setText("");
    }
}

