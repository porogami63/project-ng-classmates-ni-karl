import javax.swing.*;
import java.awt.*;

public class LostAndFoundSystem extends JFrame {

    private CardLayout cardLayout;
    private JPanel cardPanel;

    private LoginPanel loginPanel;
    private RegisterPanel registerPanel;
    private UserPanel userPanel;
    private AdminPanel adminPanel;

    private User currentUser;

    public LostAndFoundSystem() {
        setTitle("Rizal High School - Lost and Found System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 650);
        setLocationRelativeTo(null);

        DataStore.init(); // load data from disk

        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);

        loginPanel = new LoginPanel(this);
        registerPanel = new RegisterPanel(this);
        userPanel = new UserPanel(this);
        adminPanel = new AdminPanel(this);

        cardPanel.add(loginPanel, "LOGIN");
        cardPanel.add(registerPanel, "REGISTER");
        cardPanel.add(userPanel, "USER");
        cardPanel.add(adminPanel, "ADMIN");

        setContentPane(cardPanel);
        showLogin();
    }

    public void showLogin() {
        currentUser = null;
        cardLayout.show(cardPanel, "LOGIN");
        loginPanel.clearFields();
    }

    public void showRegister() {
        currentUser = null;
        cardLayout.show(cardPanel, "REGISTER");
    }

    public void loginAs(User user) {
        this.currentUser = user;
        if (user.getRole() == Role.ADMIN) {
            adminPanel.refreshTables();
            cardLayout.show(cardPanel, "ADMIN");
        } else {
            userPanel.setCurrentUser(user);
            cardLayout.show(cardPanel, "USER");
        }
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public static void main(String[] args) {
        // Ensure a default admin exists
        DataStore.ensureDefaultAdmin();

        SwingUtilities.invokeLater(() -> {
            LostAndFoundSystem frame = new LostAndFoundSystem();
            frame.setVisible(true);
        });
    }
}
