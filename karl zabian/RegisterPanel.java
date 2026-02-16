import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;

// Separate registration panel for students
public class RegisterPanel extends JPanel {

    private final LostAndFoundSystem app;

    private final JTextField fullNameField;
    private final JTextField usernameField;
    private final JPasswordField passwordField;
    private final JTextField addressField;
    private final JTextField studentNumberField;
    private final JTextField gradeField;
    private final JTextField sectionField;
    private final JTextField strandField;
    private final JLabel profileImagePreview;
    private File selectedProfileImageFile = null;

    public RegisterPanel(LostAndFoundSystem app) {
        this.app = app;

        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(20, 40, 20, 40));

        JPanel header = new JPanel(new BorderLayout());
        JLabel title = new JLabel("Rizal High School - Student Registration", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        header.add(title, BorderLayout.CENTER);

        // Optional school logo on the left
        JLabel logoLabel = new JLabel();
        ImageIcon logoIcon = loadSchoolLogo(80, 80);
        if (logoIcon != null) {
            logoLabel.setIcon(logoIcon);
        } else {
            logoLabel.setText("RHS");
        }
        header.add(logoLabel, BorderLayout.WEST);

        add(header, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Create Student Profile"));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(5, 5, 5, 5);
        gc.anchor = GridBagConstraints.WEST;

        fullNameField = new JTextField(18);
        usernameField = new JTextField(18);
        passwordField = new JPasswordField(18);
        addressField = new JTextField(18);
        studentNumberField = new JTextField(18);
        gradeField = new JTextField(18);
        sectionField = new JTextField(18);
        strandField = new JTextField(18);

        int row = 0;
        gc.gridx = 0; gc.gridy = row;
        form.add(new JLabel("Full Name:"), gc);
        gc.gridx = 1;
        form.add(fullNameField, gc);

        row++;
        gc.gridx = 0; gc.gridy = row;
        form.add(new JLabel("Username:"), gc);
        gc.gridx = 1;
        form.add(usernameField, gc);

        row++;
        gc.gridx = 0; gc.gridy = row;
        form.add(new JLabel("Password:"), gc);
        gc.gridx = 1;
        form.add(passwordField, gc);

        row++;
        gc.gridx = 0; gc.gridy = row;
        form.add(new JLabel("Address:"), gc);
        gc.gridx = 1;
        form.add(addressField, gc);

        row++;
        gc.gridx = 0; gc.gridy = row;
        form.add(new JLabel("Student Number:"), gc);
        gc.gridx = 1;
        form.add(studentNumberField, gc);

        row++;
        gc.gridx = 0; gc.gridy = row;
        form.add(new JLabel("Grade:"), gc);
        gc.gridx = 1;
        form.add(gradeField, gc);

        row++;
        gc.gridx = 0; gc.gridy = row;
        form.add(new JLabel("Section:"), gc);
        gc.gridx = 1;
        form.add(sectionField, gc);

        row++;
        gc.gridx = 0; gc.gridy = row;
        form.add(new JLabel("SHS Strand:"), gc);
        gc.gridx = 1;
        form.add(strandField, gc);

        // Profile image
        row++;
        gc.gridx = 0; gc.gridy = row;
        form.add(new JLabel("Profile Picture:"), gc);
        gc.gridx = 1;
        JButton chooseImgBtn = new JButton("Choose Image...");
        chooseImgBtn.addActionListener(e -> chooseProfileImage());
        form.add(chooseImgBtn, gc);

        row++;
        gc.gridx = 1; gc.gridy = row;
        profileImagePreview = new JLabel("No image", SwingConstants.CENTER);
        profileImagePreview.setPreferredSize(new Dimension(150, 120));
        profileImagePreview.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        form.add(profileImagePreview, gc);

        add(form, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton backBtn = new JButton("Back to Login");
        backBtn.addActionListener(e -> app.showLogin());
        JButton registerBtn = new JButton("Register");
        registerBtn.addActionListener(e -> performRegistration());
        bottom.add(backBtn);
        bottom.add(registerBtn);
        add(bottom, BorderLayout.SOUTH);
    }

    private void chooseProfileImage() {
        JFileChooser chooser = new JFileChooser();
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            selectedProfileImageFile = chooser.getSelectedFile();
            ImageIcon icon = new ImageIcon(selectedProfileImageFile.getAbsolutePath());
            Image img = icon.getImage().getScaledInstance(150, 120, Image.SCALE_SMOOTH);
            profileImagePreview.setIcon(new ImageIcon(img));
            profileImagePreview.setText("");
        }
    }

    private void performRegistration() {
        String fullName = fullNameField.getText().trim();
        String username = usernameField.getText().trim();
        String pass = new String(passwordField.getPassword()).trim();
        String address = addressField.getText().trim();
        String studentNumber = studentNumberField.getText().trim();
        String grade = gradeField.getText().trim();
        String section = sectionField.getText().trim();
        String strand = strandField.getText().trim();

        if (fullName.isEmpty() || username.isEmpty() || pass.isEmpty() ||
                address.isEmpty() || studentNumber.isEmpty() || grade.isEmpty() ||
                section.isEmpty() || strand.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.");
            return;
        }

        if (username.contains(" ")) {
            JOptionPane.showMessageDialog(this, "Username must not contain spaces.");
            return;
        }
        if (pass.length() < 4) {
            JOptionPane.showMessageDialog(this, "Password must be at least 4 characters long.");
            return;
        }
        if (DataStore.findUserByUsername(username) != null) {
            JOptionPane.showMessageDialog(this, "Username already exists.");
            return;
        }

        String storedProfilePath = null;
        if (selectedProfileImageFile != null) {
            storedProfilePath = DataStore.copyImageToLocal(selectedProfileImageFile);
        }

        User newUser = new User(
                username,
                pass,
                fullName,
                Role.USER,
                address,
                studentNumber,
                grade,
                section,
                strand,
                storedProfilePath
        );
        DataStore.addUser(newUser);
        JOptionPane.showMessageDialog(this, "Registration successful! You can now login.");
        clearForm();
        app.showLogin();
    }

    private void clearForm() {
        fullNameField.setText("");
        usernameField.setText("");
        passwordField.setText("");
        addressField.setText("");
        studentNumberField.setText("");
        gradeField.setText("");
        sectionField.setText("");
        strandField.setText("");
        selectedProfileImageFile = null;
        profileImagePreview.setIcon(null);
        profileImagePreview.setText("No image");
    }

    private ImageIcon loadSchoolLogo(int width, int height) {
        // Expecting logo file named "rhs_logo.png" in the working directory.
        // You can change this path if needed.
        String path = "rhs_logo.png";
        java.io.File f = new java.io.File(path);
        if (!f.exists()) {
            return null;
        }
        ImageIcon icon = new ImageIcon(path);
        Image img = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(img);
    }
}

