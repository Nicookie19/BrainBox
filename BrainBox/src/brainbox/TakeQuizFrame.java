package brainbox;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public class TakeQuizFrame extends JFrame {
    private final User currentUser;
    private final JComboBox<Quiz> quizCombo = new JComboBox<>();
    private final JComboBox<String> difficultyFilter = new JComboBox<>(new String[] {"All", "Easy", "Moderate", "Hard"});
    private final JButton startButton = new JButton("Start Quiz");
    private final JTextField quizSearchField = new JTextField(16);
    private final JLabel questionLabel = new JLabel("", SwingConstants.LEFT);
    private final JPanel answerPanel = new JPanel(new GridLayout(0, 1, 4, 4));
    private final JTextField answerField = new JTextField();
    private final JButton nextButton = new JButton("Next Question");
    private final JLabel timerLabel = new JLabel("Timer: 0s");

    private Quiz currentQuiz;
    private int currentIndex;
    private int score;
    private javax.swing.Timer timer;
    private int remainingSeconds;
    private final List<String> userAnswers = new ArrayList<>();
    private final List<Boolean> answerCorrectness = new ArrayList<>();

    public TakeQuizFrame(User currentUser) {
        this.currentUser = currentUser;
        setTitle("BrainBox Take Quiz");
        setSize(720, 520);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        initUI();
        loadQuizList();
    }

    private void initUI() {
        JLabel instructions = new JLabel("Select a quiz and answer the questions.", SwingConstants.CENTER);
        instructions.setFont(new Font("SansSerif", Font.PLAIN, 14));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        topPanel.add(new JLabel("Choose Quiz:"));
        topPanel.add(quizCombo);
        topPanel.add(new JLabel("Difficulty:"));
        topPanel.add(difficultyFilter);
        topPanel.add(new JLabel("Search:"));
        topPanel.add(quizSearchField);
        quizSearchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { loadQuizList(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { loadQuizList(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { loadQuizList(); }
        });
        difficultyFilter.addActionListener(e -> loadQuizList());
        topPanel.add(startButton);
        topPanel.add(timerLabel);
        timerLabel.setFont(new Font("SansSerif", Font.BOLD, 14));

        startButton.addActionListener(e -> startQuiz());
        nextButton.addActionListener(e -> advanceQuestion());
        nextButton.setEnabled(false);

        questionLabel.setVerticalAlignment(SwingConstants.TOP);
        questionLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        questionLabel.setPreferredSize(new Dimension(660, 120));

        JPanel quizPanel = new JPanel(new BorderLayout(10, 10));
        quizPanel.add(questionLabel, BorderLayout.NORTH);
        quizPanel.add(answerPanel, BorderLayout.CENTER);
        quizPanel.add(answerField, BorderLayout.SOUTH);
        answerField.setEnabled(false);

        JPanel northPanel = new JPanel(new BorderLayout(8, 8));
        northPanel.add(instructions, BorderLayout.NORTH);
        northPanel.add(topPanel, BorderLayout.SOUTH);

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        content.add(northPanel, BorderLayout.NORTH);
        content.add(quizPanel, BorderLayout.CENTER);
        content.add(nextButton, BorderLayout.SOUTH);

        setContentPane(content);
    }

    private void loadQuizList() {
        quizCombo.removeAllItems();
        List<Quiz> quizzes = Database.getInstance().getQuizzes();
        if (quizzes.isEmpty()) {
            quizCombo.addItem(new Quiz("No quizzes available", "Add a quiz first.", Difficulty.EASY));
            startButton.setEnabled(false);
            return;
        }
        String filter = quizSearchField.getText().trim().toLowerCase();
        String difficulty = ((String) difficultyFilter.getSelectedItem()).toUpperCase();
        boolean any = false;
        for (Quiz quiz : quizzes) {
            boolean matchesFilter = filter.isEmpty()
                    || quiz.getTitle().toLowerCase().contains(filter)
                    || quiz.getDescription().toLowerCase().contains(filter)
                    || quiz.getKeywords().stream().anyMatch(k -> k.contains(filter));
            boolean matchesDifficulty = difficulty.equals("ALL")
                    || quiz.getDifficulty().name().equals(difficulty);
            if (matchesFilter && matchesDifficulty) {
                quizCombo.addItem(quiz);
                any = true;
            }
        }
        startButton.setEnabled(any);
    }

    private void startQuiz() {
        currentQuiz = (Quiz) quizCombo.getSelectedItem();
        if (currentQuiz == null || currentQuiz.getQuestions().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a quiz with at least one question.", "Quiz Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        quizCombo.setEnabled(false);
        startButton.setEnabled(false);
        answerField.setEnabled(true);
        currentIndex = 0;
        score = 0;
        userAnswers.clear();
        answerCorrectness.clear();
        currentQuiz.getQuestions().forEach(q -> userAnswers.add(""));
        currentQuiz.getQuestions().forEach(q -> answerCorrectness.add(false));
        remainingSeconds = currentQuiz.getQuestions().size() * 25;
        timerLabel.setText("Timer: " + remainingSeconds + "s");
        nextButton.setEnabled(true);
        setupTimer();
        displayCurrentQuestion();
    }

    private void setupTimer() {
        if (timer != null && timer.isRunning()) {
            timer.stop();
        }
        timer = new javax.swing.Timer(1000, e -> {
            remainingSeconds--;
            timerLabel.setText("Timer: " + remainingSeconds + "s");
            if (remainingSeconds <= 0) {
                timer.stop();
                JOptionPane.showMessageDialog(this, "Time is up! The quiz will finish.", "Time Up", JOptionPane.INFORMATION_MESSAGE);
                finishQuiz();
            }
        });
        timer.start();
    }

    private void displayCurrentQuestion() {
        Question currentQuestion = currentQuiz.getQuestions().get(currentIndex);
        questionLabel.setText("<html><b>Question " + (currentIndex + 1) + ":</b> " + currentQuestion.getPrompt() + "</html>");
        answerPanel.removeAll();
        answerField.setText("");

        if (currentQuestion.getType() == QuestionType.MULTIPLE_CHOICE) {
            answerPanel.setLayout(new GridLayout(0, 1, 4, 4));
            ButtonGroup group = new ButtonGroup();
            for (String option : currentQuestion.getOptions()) {
                JRadioButton radio = new JRadioButton(option);
                group.add(radio);
                answerPanel.add(radio);
            }
            answerField.setEnabled(false);
        } else {
            answerPanel.setLayout(new BorderLayout());
            answerPanel.add(new JLabel("Type your answer below:"), BorderLayout.NORTH);
            answerField.setEnabled(true);
        }
        answerPanel.revalidate();
        answerPanel.repaint();
    }

    private void advanceQuestion() {
        if (currentQuiz == null) {
            return;
        }
        Question question = currentQuiz.getQuestions().get(currentIndex);
        String answer = "";
        if (question.getType() == QuestionType.MULTIPLE_CHOICE) {
            for (Component c : answerPanel.getComponents()) {
                if (c instanceof JRadioButton radio && radio.isSelected()) {
                    answer = radio.getText();
                }
            }
        } else {
            answer = answerField.getText().trim();
        }
        if (answer.isBlank()) {
            JOptionPane.showMessageDialog(this, "Please answer the current question before continuing.", "Missing Answer", JOptionPane.WARNING_MESSAGE);
            return;
        }
        userAnswers.set(currentIndex, answer);
        boolean correct = question.matches(answer);
        answerCorrectness.set(currentIndex, correct);
        if (correct) {
            score++;
        }
        currentIndex++;
        if (currentIndex >= currentQuiz.getQuestions().size()) {
            finishQuiz();
        } else {
            displayCurrentQuestion();
        }
    }

    private void finishQuiz() {
        if (timer != null) {
            timer.stop();
        }
        quizCombo.setEnabled(true);
        startButton.setEnabled(true);
        nextButton.setEnabled(false);
        answerField.setEnabled(false);

        String username = currentUser.getRole() == Role.GUEST ? "Guest" : currentUser.getUsername();
        QuizResult result = new QuizResult(currentQuiz.getTitle(), username, score);
        result.setUser(currentUser);
        List<Question> questions = currentQuiz.getQuestions();
        for (int i = 0; i < questions.size(); i++) {
            Question question = questions.get(i);
            result.addAnswerDetail(
                    question.getPrompt(),
                    i < userAnswers.size() ? userAnswers.get(i) : "",
                    question.getCorrectAnswer(),
                    i < answerCorrectness.size() && answerCorrectness.get(i));
        }
        Database.getInstance().saveResult(result);

        JOptionPane.showMessageDialog(this,
                "Quiz complete! Score: " + score + " / " + currentQuiz.getQuestions().size(),
                "Quiz Finished", JOptionPane.INFORMATION_MESSAGE);
        currentQuiz = null;
        questionLabel.setText("");
        answerPanel.removeAll();
        answerPanel.revalidate();
        answerPanel.repaint();
    }
}
