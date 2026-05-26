package brainbox;

import java.awt.*;
import javax.swing.*;

public class SignUpFrame extends JFrame {
    private final JTextField usernameField = new JTextField(16);
    private final JPasswordField passwordField = new JPasswordField(16);
    private final JComboBox<String> roleCombo = new JComboBox<>(new String[] {"Braineer"});

    public SignUpFrame() {
        setTitle("BrainBox Sign Up");
        setSize(360, 220);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        initUI();
    }

    private void initUI() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8,8,8,8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        panel.add(usernameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        panel.add(passwordField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Role:"), gbc);
        gbc.gridx = 1;
        panel.add(roleCombo, gbc);

        JButton create = new JButton("Create Account");
        create.addActionListener(e -> doCreate());
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        panel.add(create, gbc);

        setContentPane(panel);
    }

    private void doCreate() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username and password required.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (Database.getInstance().userExists(username)) {
            JOptionPane.showMessageDialog(this, "Username already exists.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Role role = Role.fromString((String) roleCombo.getSelectedItem());
        Database.getInstance().addUser(new User(username, password, role));
        JOptionPane.showMessageDialog(this, "Account created. You can now login.", "Created", JOptionPane.INFORMATION_MESSAGE);
        dispose();
    }
}
