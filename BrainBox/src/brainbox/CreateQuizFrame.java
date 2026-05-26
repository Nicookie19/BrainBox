package brainbox;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class CreateQuizFrame extends JFrame {
    private final JTextField titleField = new JTextField(20);
    private final JTextField descriptionField = new JTextField(20);
    private final JComboBox<String> difficultyCombo = new JComboBox<>(new String[] {"Easy", "Moderate", "Hard"});
    private final JTextField keywordsField = new JTextField(20);
    private final JComboBox<String> typeCombo = new JComboBox<>(new String[] {"Identification", "Multiple Choice"});
    private final JTextField promptField = new JTextField(22);
    private final JTextField optionsField = new JTextField(22);
    private final JTextField answerField = new JTextField(22);
    private final JLabel optionsLabel = new JLabel("Options (comma-separated):");
    private final JLabel messageLabel = new JLabel(" ");
    private final DefaultTableModel questionTableModel = new DefaultTableModel(new String[] {"Prompt", "Type", "Answer", "Options"}, 0);
    private final JTable questionTable = new JTable(questionTableModel);
    private final DefaultListModel<Quiz> quizListModel = new DefaultListModel<>();
    private final JList<Quiz> quizList = new JList<>(quizListModel);
    private final JButton newQuizButton = new JButton("New Quiz");
    private final JButton editQuizButton = new JButton("Edit Selected Quiz");
    private final JButton deleteQuizButton = new JButton("Delete Selected Quiz");
    private Quiz editingQuiz;

    public CreateQuizFrame(User currentUser) {
        setTitle("BrainBox Quiz Management");
        setSize(980, 620);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(820, 520));
        if (currentUser.getRole() != Role.BRAINMASTER) {
            setContentPane(createAccessDeniedPanel());
            return;
        }
        initUI(currentUser);
    }

    private JPanel createAccessDeniedPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        JLabel title = new JLabel("Access Denied", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        JLabel message = new JLabel("Only Brainmaster accounts can create, edit, or delete quizzes.", SwingConstants.CENTER);
        JButton closeButton = new JButton("Close");
        UIUtils.styleButton(closeButton);
        closeButton.addActionListener(e -> dispose());
        panel.add(title, BorderLayout.NORTH);
        panel.add(message, BorderLayout.CENTER);
        panel.add(closeButton, BorderLayout.SOUTH);
        return panel;
    }

    private void initUI(User currentUser) {
        GradientPanel content = new GradientPanel(new Color(255, 153, 51), new Color(204, 102, 204));
        content.setLayout(new BorderLayout(12, 12));
        content.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel header = UIUtils.createHeader("Quiz Management");
        content.add(header, BorderLayout.NORTH);

        JPanel quizListPanel = new JPanel(new BorderLayout(8, 8));
        quizListPanel.setOpaque(false);
        quizListPanel.add(new JLabel("Created Quizzes"), BorderLayout.NORTH);
        quizList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane quizScroll = new JScrollPane(quizList);
        quizScroll.setPreferredSize(new Dimension(230, 420));
        quizListPanel.add(quizScroll, BorderLayout.CENTER);

        JPanel quizButtonPanel = new JPanel(new GridLayout(3, 1, 6, 6));
        quizButtonPanel.setOpaque(false);
        UIUtils.styleButton(newQuizButton);
        UIUtils.styleButton(editQuizButton);
        UIUtils.styleButton(deleteQuizButton);
        newQuizButton.addActionListener(e -> clearQuizForm());
        editQuizButton.addActionListener(e -> loadSelectedQuizForEditing());
        deleteQuizButton.addActionListener(e -> deleteSelectedQuiz());
        quizButtonPanel.add(newQuizButton);
        quizButtonPanel.add(editQuizButton);
        quizButtonPanel.add(deleteQuizButton);
        quizListPanel.add(quizButtonPanel, BorderLayout.SOUTH);
        content.add(quizListPanel, BorderLayout.WEST);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Quiz Title:"), gbc);
        gbc.gridx = 1;
        formPanel.add(titleField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1;
        formPanel.add(descriptionField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Keywords (comma-separated):"), gbc);
        gbc.gridx = 1;
        formPanel.add(keywordsField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Difficulty:"), gbc);
        gbc.gridx = 1;
        formPanel.add(difficultyCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(new JLabel("Question Type:"), gbc);
        gbc.gridx = 1;
        formPanel.add(typeCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        formPanel.add(new JLabel("Question Prompt:"), gbc);
        gbc.gridx = 1;
        formPanel.add(promptField, gbc);

        gbc.gridx = 0; gbc.gridy = 6;
        formPanel.add(optionsLabel, gbc);
        gbc.gridx = 1;
        formPanel.add(optionsField, gbc);

        gbc.gridx = 0; gbc.gridy = 7;
        formPanel.add(new JLabel("Correct Answer:"), gbc);
        gbc.gridx = 1;
        formPanel.add(answerField, gbc);

        JButton addQuestionButton = createStyledButton("Add Question", e -> addQuestionAction());
        JButton deleteQuestionButton = createStyledButton("Delete Selected", e -> deleteSelectedQuestion());
        JButton saveQuizButton = createStyledButton("Save Quiz", e -> saveQuizAction(currentUser));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(addQuestionButton);
        buttonPanel.add(deleteQuestionButton);
        buttonPanel.add(saveQuizButton);

        questionTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        questionTable.removeColumn(questionTable.getColumnModel().getColumn(3));
        JScrollPane tableScroll = new JScrollPane(questionTable);
        tableScroll.setPreferredSize(new Dimension(700, 240));

        messageLabel.setForeground(Color.WHITE);

        JPanel southPanel = new JPanel(new BorderLayout(10, 10));
        southPanel.setOpaque(false);
        southPanel.add(buttonPanel, BorderLayout.NORTH);
        southPanel.add(tableScroll, BorderLayout.CENTER);
        southPanel.add(messageLabel, BorderLayout.SOUTH);

        JPanel editorPanel = new JPanel(new BorderLayout(12, 12));
        editorPanel.setOpaque(false);
        editorPanel.add(formPanel, BorderLayout.CENTER);
        editorPanel.add(southPanel, BorderLayout.SOUTH);
        content.add(editorPanel, BorderLayout.CENTER);

        JScrollPane pageScroll = new JScrollPane(content);
        pageScroll.setBorder(BorderFactory.createEmptyBorder());
        pageScroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        pageScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        pageScroll.getVerticalScrollBar().setUnitIncrement(16);
        pageScroll.getHorizontalScrollBar().setUnitIncrement(16);
        setContentPane(pageScroll);

        typeCombo.addActionListener(e -> {
            boolean enabled = isMultipleChoice();
            optionsLabel.setEnabled(enabled);
            optionsField.setEnabled(enabled);
        });
        boolean enabled = isMultipleChoice();
        optionsLabel.setEnabled(enabled);
        optionsField.setEnabled(enabled);
        refreshQuizList();
    }

    private JButton createStyledButton(String label, java.awt.event.ActionListener listener) {
        JButton button = new JButton(label);
        UIUtils.styleButton(button);
        button.addActionListener(listener);
        return button;
    }

    private boolean isMultipleChoice() {
        return "Multiple Choice".equals(typeCombo.getSelectedItem());
    }

    private void addQuestionAction() {
        String prompt = promptField.getText().trim();
        String correctAnswer = answerField.getText().trim();
        if (prompt.isEmpty() || correctAnswer.isEmpty()) {
            messageLabel.setText("Question prompt and correct answer are required.");
            return;
        }

        QuestionType questionType = QuestionType.fromString((String) typeCombo.getSelectedItem());
        java.util.List<String> options = null;
        if (questionType == QuestionType.MULTIPLE_CHOICE) {
            String raw = optionsField.getText().trim();
            if (raw.isEmpty()) {
                messageLabel.setText("Options are required for multiple choice questions.");
                return;
            }
            options = java.util.Arrays.stream(raw.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .toList();
            if (options.size() < 2) {
                messageLabel.setText("Provide at least two options.");
                return;
            }
        }

        questionTableModel.addRow(new Object[] {
                prompt,
                questionType.displayName(),
                correctAnswer,
                options
        });
        promptField.setText("");
        optionsField.setText("");
        answerField.setText("");
        messageLabel.setText("Question added.");
    }

    private void deleteSelectedQuestion() {
        int selected = questionTable.getSelectedRow();
        if (selected >= 0) {
            questionTableModel.removeRow(selected);
            messageLabel.setText("Question removed.");
        } else {
            messageLabel.setText("Select a question to delete.");
        }
    }

    private void saveQuizAction(User currentUser) {
        String title = titleField.getText().trim();
        String description = descriptionField.getText().trim();
        String rawKeywords = keywordsField.getText().trim();

        if (title.isEmpty()) {
            messageLabel.setText("Quiz title is required.");
            return;
        }
        if (questionTableModel.getRowCount() == 0) {
            messageLabel.setText("Add at least one question before saving.");
            return;
        }

        Difficulty difficulty = Difficulty.fromString((String) difficultyCombo.getSelectedItem());
        Quiz quiz = new Quiz(title, description, difficulty);
        if (!rawKeywords.isEmpty()) {
            for (String k : rawKeywords.split(",")) {
                String t = k.trim().toLowerCase();
                if (!t.isEmpty()) {
                    quiz.addKeyword(t);
                }
            }
        }
        for (int i = 0; i < questionTableModel.getRowCount(); i++) {
            String prompt = (String) questionTableModel.getValueAt(i, 0);
            QuestionType type = QuestionType.fromString((String) questionTableModel.getValueAt(i, 1));
            String answer = (String) questionTableModel.getValueAt(i, 2);
            @SuppressWarnings("unchecked")
            java.util.List<String> options = (java.util.List<String>) questionTableModel.getValueAt(i, 3);
            quiz.addQuestion(new Question(prompt, type, options, answer));
        }
        if (editingQuiz == null) {
            Database.getInstance().addQuiz(quiz);
            JOptionPane.showMessageDialog(this, "Quiz created successfully.", "Saved", JOptionPane.INFORMATION_MESSAGE);
            messageLabel.setText("Quiz created and stored locally.");
        } else {
            Database.getInstance().updateQuiz(editingQuiz, quiz);
            JOptionPane.showMessageDialog(this, "Quiz updated successfully.", "Saved", JOptionPane.INFORMATION_MESSAGE);
            messageLabel.setText("Quiz updated and stored locally.");
        }
        clearQuizForm();
        refreshQuizList();
    }

    private void refreshQuizList() {
        quizListModel.clear();
        for (Quiz quiz : Database.getInstance().getQuizzes()) {
            quizListModel.addElement(quiz);
        }
    }

    private void loadSelectedQuizForEditing() {
        Quiz selected = quizList.getSelectedValue();
        if (selected == null) {
            messageLabel.setText("Select a quiz to edit.");
            return;
        }
        editingQuiz = selected;
        titleField.setText(selected.getTitle());
        descriptionField.setText(selected.getDescription());
        difficultyCombo.setSelectedItem(selected.getDifficulty().displayName());
        keywordsField.setText(String.join(", ", selected.getKeywords()));
        questionTableModel.setRowCount(0);
        for (Question question : selected.getQuestions()) {
            questionTableModel.addRow(new Object[] {
                    question.getPrompt(),
                    question.getType().displayName(),
                    question.getCorrectAnswer(),
                    question.getOptions()
            });
        }
        messageLabel.setText("Editing quiz: " + selected.getTitle());
    }

    private void deleteSelectedQuiz() {
        Quiz selected = quizList.getSelectedValue();
        if (selected == null) {
            messageLabel.setText("Select a quiz to delete.");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Delete quiz \"" + selected.getTitle() + "\"? This cannot be undone.",
                "Delete Quiz",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        Database.getInstance().deleteQuiz(selected);
        if (selected == editingQuiz) {
            clearQuizForm();
        }
        refreshQuizList();
        messageLabel.setText("Quiz deleted.");
    }

    private void clearQuizForm() {
        editingQuiz = null;
        titleField.setText("");
        descriptionField.setText("");
        keywordsField.setText("");
        difficultyCombo.setSelectedIndex(0);
        typeCombo.setSelectedIndex(0);
        promptField.setText("");
        optionsField.setText("");
        answerField.setText("");
        questionTableModel.setRowCount(0);
        quizList.clearSelection();
        messageLabel.setText("Ready to create a new quiz.");
    }
}
