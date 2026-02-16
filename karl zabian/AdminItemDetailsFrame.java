import javax.swing.*;
import java.awt.*;
import javax.swing.DefaultListModel;

// Separate window for admins to view full item details and related comments
public class AdminItemDetailsFrame extends JFrame {

    private final JTextArea detailsArea;
    private final JLabel imageLabel;
    private final DefaultListModel<ItemComment> commentsModel;
    private final JList<ItemComment> commentsList;
    private final JLabel commentImageLabel;

    public AdminItemDetailsFrame(Item item) {
        setTitle("Item Details (Admin) - ID " + item.getId());
        setSize(600, 600);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout(5, 5));

        detailsArea = new JTextArea();
        detailsArea.setEditable(false);
        detailsArea.setLineWrap(true);
        detailsArea.setWrapStyleWord(true);

        imageLabel = new JLabel("No image", SwingConstants.CENTER);
        imageLabel.setPreferredSize(new Dimension(250, 180));
        imageLabel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createTitledBorder("Item Information"));
        topPanel.add(new JScrollPane(detailsArea), BorderLayout.CENTER);
        topPanel.add(imageLabel, BorderLayout.EAST);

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

        JPanel commentsPanel = new JPanel(new BorderLayout());
        commentsPanel.setBorder(BorderFactory.createTitledBorder("Student Comments"));
        commentsPanel.add(new JScrollPane(commentsList), BorderLayout.CENTER);
        commentImageLabel = new JLabel("No image for selected comment", SwingConstants.CENTER);
        commentImageLabel.setPreferredSize(new Dimension(250, 140));
        commentImageLabel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        commentsPanel.add(commentImageLabel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.CENTER);
        add(commentsPanel, BorderLayout.SOUTH);

        populate(item);
    }

    private void populate(Item item) {
        StringBuilder sb = new StringBuilder();
        sb.append("ID: ").append(item.getId()).append("\n");
        sb.append("Title: ").append(item.getTitle()).append("\n");
        sb.append("Status: ").append(item.getStatus()).append("\n");
        sb.append("Category: ").append(item.getCategory()).append("\n\n");
        sb.append("Description:\n").append(item.getDescription()).append("\n\n");
        sb.append("Location: ").append(item.getLocation()).append("\n");
        sb.append("Date: ").append(item.getDate()).append("\n");
        sb.append("Reporter: ").append(item.getReporterName())
                .append(" (").append(item.getReporterUsername()).append(")\n");

        // Include additional student profile information if available
        User reporter = DataStore.findUserByUsername(item.getReporterUsername());
        if (reporter != null) {
            if (reporter.getStudentNumber() != null) {
                sb.append("Student No.: ").append(reporter.getStudentNumber()).append("\n");
            }
            if (reporter.getGrade() != null || reporter.getSection() != null) {
                sb.append("Grade/Section: ")
                        .append(reporter.getGrade() != null ? reporter.getGrade() : "")
                        .append(" ")
                        .append(reporter.getSection() != null ? reporter.getSection() : "")
                        .append("\n");
            }
            if (reporter.getStrand() != null) {
                sb.append("SHS Strand: ").append(reporter.getStrand()).append("\n");
            }
            if (reporter.getAddress() != null) {
                sb.append("Address: ").append(reporter.getAddress()).append("\n");
            }
        }

        sb.append("Contact: ").append(item.getContactInfo()).append("\n");
        if (item.getResolutionDetails() != null && !item.getResolutionDetails().isEmpty()) {
            sb.append("Resolution: ").append(item.getResolutionDetails()).append("\n");
        }

        detailsArea.setText(sb.toString());

        String path = item.getImagePath();
        if (path != null && !path.isEmpty()) {
            ImageIcon icon = new ImageIcon(path);
            Image img = icon.getImage().getScaledInstance(250, 180, Image.SCALE_SMOOTH);
            imageLabel.setIcon(new ImageIcon(img));
            imageLabel.setText("");
        } else {
            imageLabel.setIcon(null);
            imageLabel.setText("No image");
        }

        commentsModel.clear();
        for (ItemComment c : DataStore.getCommentsForItem(item.getId())) {
            commentsModel.addElement(c);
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
        Image img = icon.getImage().getScaledInstance(250, 140, Image.SCALE_SMOOTH);
        commentImageLabel.setIcon(new ImageIcon(img));
        commentImageLabel.setText("");
    }
}

