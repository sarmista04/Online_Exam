import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.util.*;

class Question {
    String question;
    String[] options;
    int correctOption;

    Question(String q, String[] opts, int correct) {
        question = q;
        options = opts;
        correctOption = correct;
    }
}

public class OnlineExam extends JFrame implements ActionListener {
    JLabel questionLabel, timerLabel, bookmarkCountLabel;
    JRadioButton[] optionButtons = new JRadioButton[4];
    JButton nextButton, bookmarkButton;
    ButtonGroup bg;

    int currentQuestion = 0;
    int totalQuestions = 10;
    int[] userAnswers; // -1 = unattempted
    boolean[] visited; // question visited
    boolean[] bookmarked; // bookmarked questions

    ArrayList<Question> examQuestions;
    javax.swing.Timer timer;
    int timeLeft = 600; // 10 minutes
    JButton[] statusButtons;

    static Map<String, ArrayList<Question>> questionBank = new HashMap<>();

    public OnlineExam(String language) {
        super("Online Exam - " + language);

        ArrayList<Question> allQuestions = questionBank.get(language);
        if (allQuestions == null || allQuestions.size() < 10) {
            JOptionPane.showMessageDialog(this, "Not enough questions for " + language);
            System.exit(0);
        }

        Collections.shuffle(allQuestions);
        examQuestions = new ArrayList<>(allQuestions.subList(0, totalQuestions));

        userAnswers = new int[totalQuestions];
        Arrays.fill(userAnswers, -1);
        visited = new boolean[totalQuestions];
        bookmarked = new boolean[totalQuestions];

        setLayout(null);

        questionLabel = new JLabel();
        questionLabel.setBounds(30, 30, 450, 30);
        add(questionLabel);

        bg = new ButtonGroup();
        for (int i = 0; i < 4; i++) {
            optionButtons[i] = new JRadioButton();
            optionButtons[i].setBounds(50, 80 + i * 40, 450, 30);
            bg.add(optionButtons[i]);
            add(optionButtons[i]);
        }

        nextButton = new JButton("Next");
        nextButton.setBounds(100, 300, 100, 30);
        nextButton.addActionListener(this);
        add(nextButton);

        bookmarkButton = new JButton("Bookmark");
        bookmarkButton.setBounds(250, 300, 120, 30);
        bookmarkButton.addActionListener(this);
        add(bookmarkButton);

        timerLabel = new JLabel("Time Left: 10:00");
        timerLabel.setBounds(400, 10, 200, 30);
        add(timerLabel);

        bookmarkCountLabel = new JLabel("Bookmarked: 0");
        bookmarkCountLabel.setBounds(400, 40, 200, 30);
        add(bookmarkCountLabel);

        statusButtons = new JButton[totalQuestions];
        for (int i = 0; i < totalQuestions; i++) {
            statusButtons[i] = new JButton("Q" + (i + 1));
            statusButtons[i].setBounds(520, 30 + i * 30, 90, 25);
            statusButtons[i].setBackground(Color.LIGHT_GRAY);
            final int index = i;
            statusButtons[i].addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    currentQuestion = index;
                    displayQuestion();
                }
            });
            add(statusButtons[i]);
        }

        displayQuestion();

        timer = new javax.swing.Timer(1000, new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                timeLeft--;
                int min = timeLeft / 60;
                int sec = timeLeft % 60;
                timerLabel.setText(String.format("Time Left: %02d:%02d", min, sec));
                if (timeLeft <= 0) {
                    timer.stop();
                    showResult();
                }
            }
        });
        timer.start();

        setSize(650, 450);
        setLocation(200, 150);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    void displayQuestion() {
        visited[currentQuestion] = true;
        Question q = examQuestions.get(currentQuestion);
        questionLabel.setText("Q" + (currentQuestion + 1) + ": " + q.question);

        for (int i = 0; i < 4; i++)
            optionButtons[i].setText(q.options[i]);

        bg.clearSelection();
        if (userAnswers[currentQuestion] >= 0)
            optionButtons[userAnswers[currentQuestion]].setSelected(true);

        updateStatusButtons();

        if (currentQuestion == totalQuestions - 1) {
            nextButton.setEnabled(false);
            bookmarkButton.setText("Submit");
        } else {
            nextButton.setEnabled(true);
            bookmarkButton.setText(bookmarked[currentQuestion] ? "Bookmarked" : "Bookmark");
        }
    }

    void updateStatusButtons() {
        int countBookmarks = 0;
        for (int i = 0; i < totalQuestions; i++) {
            if (bookmarked[i]) {
                statusButtons[i].setBackground(Color.ORANGE);
                countBookmarks++;
            } else if (userAnswers[i] >= 0) {
                statusButtons[i].setBackground(Color.CYAN);
            } else if (visited[i]) {
                statusButtons[i].setBackground(Color.RED);
            } else {
                statusButtons[i].setBackground(Color.LIGHT_GRAY);
            }
        }
        bookmarkCountLabel.setText("Bookmarked: " + countBookmarks);
    }

    public void actionPerformed(ActionEvent e) {
        boolean answered = false;
        for (int i = 0; i < 4; i++) {
            if (optionButtons[i].isSelected()) {
                userAnswers[currentQuestion] = i;
                answered = true;
            }
        }

        if (!answered && visited[currentQuestion]) {
            userAnswers[currentQuestion] = -1;
        }

        if (e.getSource() == nextButton) {
            if (currentQuestion < totalQuestions - 1)
                currentQuestion++;
            displayQuestion();
        } else if (e.getSource() == bookmarkButton) {
            if (bookmarkButton.getText().equals("Submit")) {
                showResult();
                return;
            }
            bookmarked[currentQuestion] = true;
            displayQuestion();

            if (currentQuestion < totalQuestions - 1)
                currentQuestion++;
            displayQuestion();
        }
    }

    void showResult() {
        int correct = 0, attempted = 0, unattempted = 0;

        for (int i = 0; i < totalQuestions; i++) {
            if (userAnswers[i] >= 0) {
                attempted++;
                if (userAnswers[i] == examQuestions.get(i).correctOption)
                    correct++;
            } else {
                unattempted++;
            }
        }

        StringBuilder result = new StringBuilder();
        result.append("Correct Answers: " + correct + " / " + totalQuestions + "\n");
        result.append("Attempted Questions: " + attempted + "\n");
        result.append("Unattempted/Skipped Questions: " + unattempted + "\n\n");
        result.append("Review:\n");

        for (int i = 0; i < totalQuestions; i++) {
            Question q = examQuestions.get(i);
            result.append("Q").append(i + 1).append(": ").append(q.question).append("\n");
            result.append("Your answer: ");
            if (userAnswers[i] >= 0)
                result.append(q.options[userAnswers[i]]);
            else
                result.append("Skipped / Not Attempted");
            result.append("\nCorrect answer: ").append(q.options[q.correctOption]).append("\n\n");
        }

        JOptionPane.showMessageDialog(this, result.toString());
        System.exit(0);
    }

    static void initializeQuestions() {
        // Java questions
        ArrayList<Question> javaQs = new ArrayList<>();
        javaQs.add(new Question("Which is not a primitive datatype in Java?", new String[]{"int","Float","boolean","char"}, 1));
        javaQs.add(new Question("Which class is automatically available in Java?", new String[]{"Swing","Applet","Object","ActionEvent"}, 2));
        javaQs.add(new Question("Which package is automatically imported?", new String[]{"swing","applet","net","lang"}, 3));
        javaQs.add(new Question("String class belongs to which package?", new String[]{"lang","Swing","Applet","awt"}, 0));
        javaQs.add(new Question("Which one is not a Java keyword?", new String[]{"class","int","get","if"}, 2));
        javaQs.add(new Question("Which is not a valid Java component?", new String[]{"JButton","JList","JButtonGroup","JTextArea"}, 2));
        javaQs.add(new Question("Which is not a method of Object class?", new String[]{"toString","finalize","equals","getDocumentBase"}, 3));
        javaQs.add(new Question("Which class is not a valid Java class?", new String[]{"Swing","Actionperformed","ActionEvent","Button"}, 1));
        javaQs.add(new Question("Which method is not in Applet class?", new String[]{"init","main","start","destroy"}, 1));
        javaQs.add(new Question("Best institute for Java coaching?", new String[]{"Utek","Aptech","SSS IT","jtek"}, 2));
        questionBank.put("Java", javaQs);

        // C questions
        ArrayList<Question> cQs = new ArrayList<>();
        cQs.add(new Question("Which of these is not a C keyword?", new String[]{"int","float","main","return"}, 2));
        cQs.add(new Question("C language is developed by?", new String[]{"Dennis Ritchie","Bjarne Stroustrup","James Gosling","Ken Thompson"}, 0));
        cQs.add(new Question("Which symbol is used for comments in C?", new String[]{"//","/* */","#","<!-- -->"}, 1));
        cQs.add(new Question("C language is of type?", new String[]{"High-level","Low-level","Middle-level","Assembly-level"}, 2));
        cQs.add(new Question("Which function is used to print in C?", new String[]{"scanf","printf","cout","cin"}, 1));
        cQs.add(new Question("Which header file is needed for printf?", new String[]{"stdio.h","conio.h","math.h","string.h"}, 0));
        cQs.add(new Question("Which is not a data type in C?", new String[]{"int","char","boolean","float"}, 2));
        cQs.add(new Question("Which operator is for multiplication?", new String[]{"*","x","%","$"}, 0));
        cQs.add(new Question("Which function reads input from user?", new String[]{"scanf","gets","cin","input"}, 0));
        cQs.add(new Question("C was developed in which year?", new String[]{"1972","1980","1990","1969"}, 0));
        questionBank.put("C", cQs);

        // Python questions
        ArrayList<Question> pyQs = new ArrayList<>();
        pyQs.add(new Question("Which keyword is used to define a function in Python?", new String[]{"def","function","fun","define"}, 0));
        pyQs.add(new Question("Python is of which type?", new String[]{"Compiled","Interpreted","Both","None"}, 1));
        pyQs.add(new Question("Which of these is used for comments?", new String[]{"#","//","/* */","<!-- -->"}, 0));
        pyQs.add(new Question("Which function prints output in Python?", new String[]{"echo","printf","print","cout"}, 2));
        pyQs.add(new Question("Which keyword is used for loops?", new String[]{"for","loop","while","repeat"}, 0));
        pyQs.add(new Question("Python uses which indentation?", new String[]{"Curly braces","Tabs/Spaces","Parentheses","Colon"}, 1));
        pyQs.add(new Question("Which is not a valid Python data type?", new String[]{"int","float","real","str"}, 2));
        pyQs.add(new Question("Python was developed by?", new String[]{"Guido van Rossum","James Gosling","Dennis Ritchie","Bjarne Stroustrup"}, 0));
        pyQs.add(new Question("Which operator is exponentiation?", new String[]{"^","**","pow","%%"}, 1));
        pyQs.add(new Question("Which method converts string to lowercase?", new String[]{"lower()","toLower()","tolower()","lowercase()"}, 0));
        questionBank.put("Python", pyQs);
    }

    public static void main(String[] args) {
        initializeQuestions();

        String[] languages = questionBank.keySet().toArray(new String[0]);
        String language = (String) JOptionPane.showInputDialog(null,
                "Select Language:", "Language Selection",
                JOptionPane.QUESTION_MESSAGE, null,
                languages, languages[0]);
        if (language == null) System.exit(0);

        new OnlineExam(language);
    }
}
