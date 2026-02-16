import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;

// Handles login UI; registration is in a separate RegisterPanel
public class LoginPanel extends JPanel {
    private final LostAndFoundSystem app;

    private final JTextField usernameField;
    private final JPasswordField passwordField;

    public LoginPanel(LostAndFoundSystem app) {
        this.app = app;
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(20, 40, 20, 40));

        JPanel header = new JPanel(new BorderLayout());
        JLabel title = new JLabel("Rizal High School - Lost and Found System", SwingConstants.CENTER);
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

        JPanel center = new JPanel(new GridBagLayout());
        center.setBorder(BorderFactory.createTitledBorder("Login"));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(5, 5, 5, 5);
        gc.anchor = GridBagConstraints.WEST;

        usernameField = new JTextField(18);
        passwordField = new JPasswordField(18);

        gc.gridx = 0;
        gc.gridy = 0;
        center.add(new JLabel("Username:"), gc);
        gc.gridx = 1;
        center.add(usernameField, gc);

        gc.gridx = 0;
        gc.gridy = 1;
        center.add(new JLabel("Password:"), gc);
        gc.gridx = 1;
        center.add(passwordField, gc);

        JButton loginBtn = new JButton("Login");
        loginBtn.addActionListener(this::handleLogin);

        gc.gridx = 0;
        gc.gridy = 2;
        gc.gridwidth = 2;
        gc.anchor = GridBagConstraints.CENTER;
        center.add(loginBtn, gc);

        JButton registerBtn = new JButton("Create Student Account");
        registerBtn.addActionListener(e -> app.showRegister());

        gc.gridy = 3;
        center.add(registerBtn, gc);

        add(center, BorderLayout.CENTER);

        JLabel footer = new JLabel("Admin account: admin / admin123", SwingConstants.CENTER);
        footer.setFont(new Font("SansSerif", Font.ITALIC, 11));
        add(footer, BorderLayout.SOUTH);
    }

    private void handleLogin(ActionEvent e) {
        String user = usernameField.getText().trim();
        String pass = new String(passwordField.getPassword()).trim();

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.");
            return;
        }

        User found = DataStore.findUserByUsername(user);
        if (found == null || !found.getPassword().equals(pass)) {
            JOptionPane.showMessageDialog(this, "Invalid username or password.");
            return;
        }

        app.loginAs(found);
    }

    public void clearFields() {
        usernameField.setText("");
        passwordField.setText("");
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

