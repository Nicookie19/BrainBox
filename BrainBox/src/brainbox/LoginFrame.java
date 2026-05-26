package brainbox;

import java.awt.*;
import java.awt.event.ActionEvent;
import javax.swing.*;

public class LoginFrame extends JFrame {
    private final JTextField usernameField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);
    private final JComboBox<String> roleCombo = new JComboBox<>(new String[] {"Brainmaster", "Braineer", "Guest"});
    private final JLabel statusLabel = new JLabel(" ");

    public LoginFrame() {
        setTitle("BrainBox Login");
        setSize(420, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        initUI();
    }

    private void initUI() {
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        form.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        form.add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        form.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        form.add(passwordField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        form.add(new JLabel("Role:"), gbc);
        gbc.gridx = 1;
        form.add(roleCombo, gbc);

        JButton loginButton = new JButton("Login");
        JButton guestButton = new JButton("Continue as Guest");
        JButton signUpButton = new JButton("Create Account");

        loginButton.addActionListener(this::handleLogin);
        guestButton.addActionListener(e -> openMainMenu(new User("Guest", "", Role.GUEST)));
        signUpButton.addActionListener(e -> new SignUpFrame().setVisible(true));
        roleCombo.addActionListener(e -> passwordField.setEnabled(!isGuestSelected()));

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(loginButton);
        buttonPanel.add(guestButton);
        buttonPanel.add(signUpButton);

        statusLabel.setForeground(Color.RED);
        JLabel hintLabel = new JLabel("Test accounts: brainmaster/admin123 or student/student123", SwingConstants.CENTER);
        hintLabel.setFont(hintLabel.getFont().deriveFont(Font.ITALIC, 12f));

        JPanel bottomPanel = new JPanel(new BorderLayout(4, 4));
        bottomPanel.add(buttonPanel, BorderLayout.NORTH);
        bottomPanel.add(hintLabel, BorderLayout.SOUTH);

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        content.add(statusLabel, BorderLayout.NORTH);
        content.add(form, BorderLayout.CENTER);
        content.add(bottomPanel, BorderLayout.SOUTH);
        setContentPane(content);
    }

    private boolean isGuestSelected() {
        return "Guest".equals(roleCombo.getSelectedItem());
    }

    private void handleLogin(ActionEvent event) {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        String selectedRole = (String) roleCombo.getSelectedItem();

        if (username.isEmpty()) {
            statusLabel.setText("Username cannot be empty.");
            return;
        }
        if (!isGuestSelected() && password.isEmpty()) {
            statusLabel.setText("Password cannot be empty.");
            return;
        }

        if (isGuestSelected()) {
            openMainMenu(new User("Guest", "", Role.GUEST));
            return;
        }

        Role role = Role.fromString(selectedRole);
        User user = Database.getInstance().authenticate(username, password, role);
        if (user == null) {
            statusLabel.setText("Invalid credentials or role. Try again.");
            return;
        }
        openMainMenu(user);
    }

    private void openMainMenu(User currentUser) {
        new MainMenuFrame(currentUser).setVisible(true);
        dispose();
    }
}
