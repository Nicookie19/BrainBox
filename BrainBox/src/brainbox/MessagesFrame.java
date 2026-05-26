package brainbox;

import java.awt.*;
import java.util.List;
import javax.swing.*;

public class MessagesFrame extends JFrame {
    private final User currentUser;
    private final DefaultListModel<String> listModel = new DefaultListModel<>();
    private final JList<String> messageList = new JList<>(listModel);

    public MessagesFrame(User currentUser) {
        this.currentUser = currentUser;
        setTitle("BrainBox Messages");
        setSize(600, 420);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        initUI();
        loadMessages();
    }

    private void initUI() {
        JPanel top = new JPanel(new BorderLayout());
        JTextField toField = new JTextField();
        JTextArea bodyArea = new JTextArea(6, 40);
        JButton sendBtn = new JButton("Send");

        JScrollPane listScroll = new JScrollPane(messageList);

        if (currentUser.getRole() == Role.BRAINMASTER) {
            toField.setEnabled(true);
            toField.setToolTipText("Enter recipient username to message back.");
        } else {
            toField.setText("brainmaster");
            toField.setEnabled(false);
        }

        sendBtn.addActionListener(e -> {
            String to = toField.getText().trim();
            String body = bodyArea.getText().trim();
            if (to.isEmpty() || body.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Recipient and message are required.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Database.getInstance().addMessage(new Message(currentUser.getUsername(), to, body));
            bodyArea.setText("");
            loadMessages();
        });

        JPanel compose = new JPanel(new BorderLayout());
        JPanel composeTop = new JPanel(new FlowLayout(FlowLayout.LEFT));
        composeTop.add(new JLabel("To:"));
        composeTop.add(toField);
        compose.add(composeTop, BorderLayout.NORTH);
        compose.add(new JScrollPane(bodyArea), BorderLayout.CENTER);
        compose.add(sendBtn, BorderLayout.SOUTH);

        JPanel content = new JPanel(new BorderLayout(10,10));
        content.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        content.add(listScroll, BorderLayout.CENTER);
        content.add(compose, BorderLayout.SOUTH);

        setContentPane(content);
    }

    private void loadMessages() {
        listModel.clear();
        List<Message> msgs;
        if (currentUser.getRole() == Role.BRAINMASTER) {
            msgs = Database.getInstance().getAllMessages();
        } else {
            msgs = Database.getInstance().getMessagesForUser(currentUser.getUsername());
        }
        if (msgs.isEmpty()) {
            listModel.addElement("No messages.");
            return;
        }
        for (Message m : msgs) {
            String line = String.format("From: %s  To: %s  — %s", m.getFromUser(), m.getToUser(), m.getBody());
            listModel.addElement(line);
        }
    }
}
