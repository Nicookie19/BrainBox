package brainbox;

import java.awt.*;
import javax.swing.*;

public class MainMenuFrame extends JFrame {
    private final User currentUser;

    public MainMenuFrame(User currentUser) {
        this.currentUser = currentUser;
        setTitle("BrainBox Main Menu");
        setSize(520, 360);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        initUI();
    }

    private void initUI() {
        JLabel title = new JLabel("Welcome to BrainBox", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));

        JLabel userInfo = new JLabel("Signed in as: " + currentUser.getUsername() + " (" + currentUser.getRole().displayName() + ")", SwingConstants.CENTER);

        JButton createQuizButton = new JButton("Quiz Management");
        JButton takeQuizButton = new JButton("Take Quiz");
        JButton reviewQuizButton = new JButton("Review Past Quizzes");
        JButton accountButton = new JButton("Account Management");
        JButton settingsButton = new JButton("Settings");
        JButton messagesButton = new JButton("Messages");
        JButton logoutButton = new JButton("Logout");
        JButton exitButton = new JButton("Exit");

        createQuizButton.addActionListener(e -> {
            if (currentUser.getRole() != Role.BRAINMASTER) {
                JOptionPane.showMessageDialog(this,
                        "Only Brainmaster accounts can create, edit, or delete quizzes.",
                        "Access Denied",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            new CreateQuizFrame(currentUser).setVisible(true);
        });
        takeQuizButton.addActionListener(e -> new TakeQuizFrame(currentUser).setVisible(true));
        reviewQuizButton.addActionListener(e -> new ReviewQuizFrame(currentUser).setVisible(true));
        accountButton.addActionListener(e -> new AccountManagementFrame(currentUser).setVisible(true));
        settingsButton.addActionListener(e -> new SettingsFrame().setVisible(true));
        messagesButton.addActionListener(e -> new MessagesFrame(currentUser).setVisible(true));
        logoutButton.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
        exitButton.addActionListener(e -> System.exit(0));

        boolean isBrainmaster = currentUser.getRole() == Role.BRAINMASTER;
        createQuizButton.setEnabled(isBrainmaster);
        createQuizButton.setToolTipText(isBrainmaster
                ? "Create, edit, and delete quizzes."
                : "Only Brainmaster accounts can manage quizzes.");
        takeQuizButton.setEnabled(true);

        if (!isBrainmaster) {
            accountButton.setEnabled(false);
        }

        JPanel buttonPanel = new JPanel(new GridLayout(4, 2, 12, 12));
        buttonPanel.add(createQuizButton);
        buttonPanel.add(takeQuizButton);
        buttonPanel.add(reviewQuizButton);
        buttonPanel.add(accountButton);
        buttonPanel.add(settingsButton);
        buttonPanel.add(messagesButton);
        buttonPanel.add(logoutButton);
        buttonPanel.add(exitButton);

        JPanel content = new JPanel(new BorderLayout(15, 15));
        content.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        content.add(title, BorderLayout.NORTH);
        content.add(userInfo, BorderLayout.CENTER);
        content.add(buttonPanel, BorderLayout.SOUTH);

        setContentPane(content);
    }
}
