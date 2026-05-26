package brainbox;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;

public class AccountManagementFrame extends JFrame {
    private final JTextField searchField = new JTextField(18);
    private final JTable userTable;
    private final UserTableModel tableModel = new UserTableModel();
    private final JTextField usernameField = new JTextField(14);
    private final JPasswordField passwordField = new JPasswordField(14);
    private final JComboBox<String> roleCombo = new JComboBox<>(new String[] {"Braineer", "Brainmaster"});
    private final JButton addButton = new JButton("Add User");
    private final JButton editButton = new JButton("Edit Selected");
    private final JButton deleteButton = new JButton("Delete Selected");
    private final JButton deactivateButton = new JButton("Deactivate Selected");
    private final JButton saveButton = new JButton("Save Changes");
    private final JButton cancelButton = new JButton("Cancel Edit");
    private final List<User> allUsers = new ArrayList<>();
    private User editingUser = null;

    public AccountManagementFrame(User currentUser) {
        setTitle("Account Access");
        setSize(720, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        userTable = new JTable(tableModel);
        initUI(currentUser);
        refreshTable();
    }

    private void initUI(User currentUser) {
        GradientPanel content = new GradientPanel(new Color(255, 153, 51), new Color(204, 102, 204));
        content.setLayout(new BorderLayout(12, 12));
        content.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel header = UIUtils.createHeader("Account Access");
        content.add(header, BorderLayout.NORTH);

        JPanel topBar = new JPanel(new BorderLayout(8, 8));
        topBar.setOpaque(false);
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        searchPanel.setOpaque(false);
        searchPanel.add(new JLabel("Find Someone Here.."));
        searchPanel.add(searchField);
        searchField.setPreferredSize(new Dimension(280, 28));
        searchPanel.add(createButton("Search", e -> refreshTable()));
        searchPanel.add(createButton("Delete", e -> deleteUserAction(currentUser)));
        searchPanel.add(createButton("Deactivate", e -> deactivateUserAction(currentUser)));
        topBar.add(searchPanel, BorderLayout.CENTER);
        content.add(topBar, BorderLayout.PAGE_START);

        JScrollPane tableScroll = new JScrollPane(userTable);
        tableScroll.setPreferredSize(new Dimension(680, 260));
        content.add(tableScroll, BorderLayout.CENTER);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        formPanel.add(usernameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        formPanel.add(passwordField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Role:"), gbc);
        gbc.gridx = 1;
        formPanel.add(roleCombo, gbc);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actionPanel.setOpaque(false);
        actionPanel.add(createButton("Add User", e -> addUserAction()));
        actionPanel.add(editButton);
        actionPanel.add(deleteButton);
        actionPanel.add(deactivateButton);
        actionPanel.add(saveButton);
        actionPanel.add(cancelButton);

        editButton.addActionListener(e -> startEditAction());
        deleteButton.addActionListener(e -> deleteUserAction(currentUser));
        deactivateButton.addActionListener(e -> deactivateUserAction(currentUser));
        saveButton.addActionListener(e -> saveEditAction());
        cancelButton.addActionListener(e -> cancelEditAction());
        saveButton.setEnabled(false);
        cancelButton.setEnabled(false);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setOpaque(false);
        bottomPanel.add(formPanel, BorderLayout.WEST);
        bottomPanel.add(actionPanel, BorderLayout.SOUTH);

        content.add(bottomPanel, BorderLayout.SOUTH);
        setContentPane(content);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { refreshTable(); }
            public void removeUpdate(DocumentEvent e) { refreshTable(); }
            public void changedUpdate(DocumentEvent e) { refreshTable(); }
        });
    }

    private JButton createButton(String label, java.awt.event.ActionListener listener) {
        JButton button = new JButton(label);
        UIUtils.styleButton(button);
        button.addActionListener(listener);
        return button;
    }

    private void refreshTable() {
        allUsers.clear();
        allUsers.addAll(Database.getInstance().getUsers());
        String filter = searchField.getText().trim().toLowerCase();
        tableModel.setUsers(allUsers, filter);
    }

    private void addUserAction() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        Role role = Role.fromString((String) roleCombo.getSelectedItem());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username and password cannot be empty.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (Database.getInstance().userExists(username)) {
            JOptionPane.showMessageDialog(this, "That username already exists.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Database.getInstance().addUser(new User(username, password, role));
        clearForm();
        refreshTable();
    }

    private void deleteUserAction(User currentUser) {
        int selected = userTable.getSelectedRow();
        if (selected < 0) {
            JOptionPane.showMessageDialog(this, "Please select a user to delete.", "Delete Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        User user = tableModel.getUserAt(selected);
        if (user.getRole() == Role.BRAINMASTER) {
            JOptionPane.showMessageDialog(this, "Brainmaster accounts cannot be deleted.", "Delete Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (user.getUsername().equalsIgnoreCase(currentUser.getUsername())) {
            JOptionPane.showMessageDialog(this, "You cannot delete your own account while logged in.", "Delete Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Database.getInstance().deleteUser(user);
        refreshTable();
    }

    private void deactivateUserAction(User currentUser) {
        int selected = userTable.getSelectedRow();
        if (selected < 0) {
            JOptionPane.showMessageDialog(this, "Please select a user to deactivate.", "Deactivate Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        User user = tableModel.getUserAt(selected);
        if (user.getRole() == Role.BRAINMASTER) {
            JOptionPane.showMessageDialog(this, "Brainmaster accounts cannot be deactivated.", "Deactivate Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (user.getUsername().equalsIgnoreCase(currentUser.getUsername())) {
            JOptionPane.showMessageDialog(this, "You cannot deactivate your own account while logged in.", "Deactivate Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        user.setActive(false);
        Database.getInstance().saveData();
        refreshTable();
    }

    private void startEditAction() {
        int selected = userTable.getSelectedRow();
        if (selected < 0) {
            JOptionPane.showMessageDialog(this, "Please select a user to edit.", "Edit Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        editingUser = tableModel.getUserAt(selected);
        usernameField.setText(editingUser.getUsername());
        usernameField.setEditable(false);
        passwordField.setText("");
        roleCombo.setSelectedItem(editingUser.getRole().displayName());
        editButton.setEnabled(false);
        saveButton.setEnabled(true);
        cancelButton.setEnabled(true);
    }

    private void saveEditAction() {
        if (editingUser == null) return;
        String newPassword = new String(passwordField.getPassword()).trim();
        Role newRole = Role.fromString((String) roleCombo.getSelectedItem());
        if (newPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Password cannot be empty.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Database.getInstance().deleteUser(editingUser);
        User updated = new User(editingUser.getUsername(), newPassword, newRole, editingUser.isActive());
        Database.getInstance().addUser(updated);
        cancelEditAction();
        refreshTable();
    }

    private void cancelEditAction() {
        editingUser = null;
        clearForm();
        editButton.setEnabled(true);
        saveButton.setEnabled(false);
        cancelButton.setEnabled(false);
    }

    private void clearForm() {
        usernameField.setText("");
        usernameField.setEditable(true);
        passwordField.setText("");
        roleCombo.setSelectedIndex(0);
    }

    private class UserTableModel extends AbstractTableModel {
        private final String[] columns = {"Username", "Role", "Active"};
        private final List<User> users = new ArrayList<>();

        public void setUsers(List<User> source, String filter) {
            users.clear();
            for (User user : source) {
                if (filter.isEmpty() || user.getUsername().toLowerCase().contains(filter)) {
                    users.add(user);
                }
            }
            fireTableDataChanged();
        }

        public User getUserAt(int rowIndex) {
            return users.get(rowIndex);
        }

        @Override
        public int getRowCount() {
            return users.size();
        }

        @Override
        public int getColumnCount() {
            return columns.length;
        }

        @Override
        public String getColumnName(int column) {
            return columns[column];
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            User user = users.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> user.getUsername();
                case 1 -> user.getRole().displayName();
                case 2 -> user.isActive() ? "Yes" : "No";
                default -> "";
            };
        }

        @Override
        public boolean isCellEditable(int rowIndex, int columnIndex) {
            return false;
        }
    }
}
