package brainbox;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ReviewQuizFrame extends JFrame {
    private final User currentUser;
    private final DefaultListModel<String> historyModel = new DefaultListModel<>();
    private final DefaultListModel<String> leaderboardModel = new DefaultListModel<>();
    private final JList<String> historyList = new JList<>(historyModel);
    private final JTextArea detailArea = new JTextArea();
    private List<QuizResult> visibleHistory = java.util.Collections.emptyList();

    public ReviewQuizFrame(User currentUser) {
        this.currentUser = currentUser;
        setTitle("BrainBox Review and Leaderboard");
        setSize(620, 420);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        initUI();
        refreshLists();
    }

    private void initUI() {
        JTabbedPane tabs = new JTabbedPane();

        detailArea.setEditable(false);
        detailArea.setLineWrap(true);
        detailArea.setWrapStyleWord(true);
        JSplitPane historyPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, new JScrollPane(historyList), new JScrollPane(detailArea));
        historyPane.setResizeWeight(0.45);
        tabs.add("My History", historyPane);
        historyList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelectedResult();
            }
        });

        JList<String> leaderboardList = new JList<>(leaderboardModel);
        JScrollPane leaderboardScroll = new JScrollPane(leaderboardList);
        tabs.add("Leaderboard", leaderboardScroll);

        JLabel note = new JLabel("Review completed quizzes and compare top scores.", SwingConstants.CENTER);
        note.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        content.add(note, BorderLayout.NORTH);
        content.add(tabs, BorderLayout.CENTER);
        setContentPane(content);
    }

    private void refreshLists() {
        historyModel.clear();
        leaderboardModel.clear();

        String username = currentUser.getRole() == Role.GUEST ? "Guest" : currentUser.getUsername();
        visibleHistory = Database.getInstance().getResultsForUser(username);
        if (visibleHistory.isEmpty()) {
            historyModel.addElement("No quiz attempts found.");
            detailArea.setText("");
        } else {
            for (QuizResult result : visibleHistory) {
                historyModel.addElement(result.toString());
            }
            historyList.setSelectedIndex(0);
        }

        List<QuizResult> leaderboard = Database.getInstance().getLeaderboard();
        if (leaderboard.isEmpty()) {
            leaderboardModel.addElement("No results yet.");
        } else {
            int position = 1;
            for (QuizResult result : leaderboard) {
                leaderboardModel.addElement(position++ + ". " + result.toString());
            }
        }
    }

    private void showSelectedResult() {
        int selected = historyList.getSelectedIndex();
        if (selected < 0 || selected >= visibleHistory.size()) {
            detailArea.setText("");
            return;
        }
        QuizResult result = visibleHistory.get(selected);
        StringBuilder details = new StringBuilder();
        details.append(result).append("\n\n");
        List<java.util.Map<String, String>> answerDetails = result.getAnswerDetails();
        if (answerDetails.isEmpty()) {
            details.append("No answer review details were saved for this attempt.");
        } else {
            for (int i = 0; i < answerDetails.size(); i++) {
                java.util.Map<String, String> item = answerDetails.get(i);
                details.append(i + 1).append(". ").append(item.getOrDefault("prompt", "")).append("\n");
                details.append("Your answer: ").append(item.getOrDefault("userAnswer", "(blank)")).append("\n");
                details.append("Correct answer: ").append(item.getOrDefault("correctAnswer", "")).append("\n");
                details.append("Result: ").append(Boolean.parseBoolean(item.getOrDefault("correct", "false")) ? "Correct" : "Incorrect").append("\n\n");
            }
        }
        detailArea.setText(details.toString());
        detailArea.setCaretPosition(0);
    }
}
