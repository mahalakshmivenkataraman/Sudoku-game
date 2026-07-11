/*
 * SudokuGUI.java
 * Java Swing graphical interface for the Sudoku game.
 * Communicates with sudoku_engine.exe via stdin/stdout (process-based).
 *
 * Features:
 * - Difficulty selection (Easy, Medium, Hard)
 * - Interactive 9x9 grid with clickable cells
 * - Instant color feedback (green = correct, red = wrong)
 * - Hint button (fills selected cell, or any empty cell if none selected)
 * - Timer showing elapsed time
 * - New Game button
 * - Win detection with congratulations message
 */

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;

public class SudokuGUI extends JFrame {

    /* ======================== COLORS ======================== */
    private static final Color COLOR_BG         = new Color(30, 30, 60);
    private static final Color COLOR_HEADER     = new Color(40, 40, 80);
    private static final Color COLOR_GIVEN_BG   = new Color(220, 225, 240);
    private static final Color COLOR_EMPTY_BG   = Color.WHITE;
    private static final Color COLOR_CORRECT_BG = new Color(180, 240, 180);
    private static final Color COLOR_WRONG_BG   = new Color(255, 180, 180);
    private static final Color COLOR_SELECTED   = new Color(200, 220, 255);
    private static final Color COLOR_GIVEN_TEXT  = new Color(30, 30, 100);
    private static final Color COLOR_USER_TEXT   = new Color(20, 20, 20);
    private static final Color COLOR_BTN_EASY   = new Color(76, 175, 80);
    private static final Color COLOR_BTN_MED    = new Color(255, 152, 0);
    private static final Color COLOR_BTN_HARD   = new Color(244, 67, 54);
    private static final Color COLOR_BTN_HINT   = new Color(33, 150, 243);
    private static final Color COLOR_BTN_NEW    = new Color(156, 39, 176);
    private static final Color COLOR_GRID_LINE  = new Color(50, 50, 50);
    private static final Color COLOR_BOX_LINE   = new Color(20, 20, 60);

    /* ======================== GAME STATE ======================== */
    private JTextField[][] cells = new JTextField[9][9];
    private int[][] puzzle   = new int[9][9];
    private int[][] solution = new int[9][9];
    private boolean[][] isGiven = new boolean[9][9];
    private int selectedRow = -1, selectedCol = -1;

    /* ======================== PROCESS ======================== */
    private Process engineProcess;
    private BufferedReader engineReader;
    private PrintWriter engineWriter;

    /* ======================== UI PANELS ======================== */
    private JPanel mainPanel;
    private CardLayout cardLayout;
    private JLabel difficultyLabel;
    private JLabel timerLabel;

    /* ======================== TIMER ======================== */
    private Timer gameTimer;
    private int elapsedSeconds = 0;

    /* ======================== FONTS ======================== */
    private Font cellFont;
    private Font titleFont;
    private Font buttonFont;

    /* Flag to prevent validation while updating grid programmatically */
    private boolean updatingGrid = false;

    /* ======================== CONSTRUCTOR ======================== */
    public SudokuGUI() {
        setTitle("Sudoku Game");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        getContentPane().setBackground(COLOR_BG);

        /* Set up fonts */
        cellFont   = new Font("SansSerif", Font.BOLD, 22);
        titleFont  = new Font("SansSerif", Font.BOLD, 36);
        buttonFont = new Font("SansSerif", Font.BOLD, 16);

        /* Card layout to switch between menu and game screens */
        cardLayout = new CardLayout();
        mainPanel  = new JPanel(cardLayout);
        mainPanel.setBackground(COLOR_BG);

        mainPanel.add(createMenuScreen(), "menu");
        mainPanel.add(createGameScreen(), "game");

        add(mainPanel);
        pack();
        setLocationRelativeTo(null);

        /* Set up the timer (fires every 1 second) */
        gameTimer = new Timer(1000, new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                elapsedSeconds++;
                updateTimerDisplay();
            }
        });

        /* Start the C engine process */
        startEngine();

        /* Show menu first */
        cardLayout.show(mainPanel, "menu");

        /* Clean up engine on window close */
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                gameTimer.stop();
                stopEngine();
            }
        });
    }

    /* ======================== TIMER DISPLAY ======================== */
    private void updateTimerDisplay() {
        int mins = elapsedSeconds / 60;
        int secs = elapsedSeconds % 60;
        timerLabel.setText(String.format("\u23F1 %02d:%02d", mins, secs));
    }

    /* ======================== MENU SCREEN ======================== */
    private JPanel createMenuScreen() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(COLOR_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(60, 80, 60, 80));

        /* Title */
        JLabel title = new JLabel("\uD83C\uDFAF SUDOKU");
        title.setFont(titleFont.deriveFont(48f));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        /* Subtitle */
        JLabel subtitle = new JLabel("Select Difficulty");
        subtitle.setFont(buttonFont.deriveFont(18f));
        subtitle.setForeground(new Color(180, 180, 220));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(title);
        panel.add(Box.createVerticalStrut(10));
        panel.add(subtitle);
        panel.add(Box.createVerticalStrut(40));

        /* Difficulty buttons with emojis */
        JButton easyBtn   = createStyledButton("\uD83D\uDE0A Easy",   COLOR_BTN_EASY);
        JButton mediumBtn = createStyledButton("\uD83D\uDE10 Medium", COLOR_BTN_MED);
        JButton hardBtn   = createStyledButton("\uD83D\uDD25 Hard",   COLOR_BTN_HARD);

        easyBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { startNewGame(1, "Easy"); }
        });
        mediumBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { startNewGame(2, "Medium"); }
        });
        hardBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { startNewGame(3, "Hard"); }
        });

        panel.add(easyBtn);
        panel.add(Box.createVerticalStrut(15));
        panel.add(mediumBtn);
        panel.add(Box.createVerticalStrut(15));
        panel.add(hardBtn);

        return panel;
    }

    /* ======================== GAME SCREEN ======================== */
    private JPanel createGameScreen() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(COLOR_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        /* Header with title, difficulty, and timer */
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(COLOR_HEADER);
        header.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        header.setPreferredSize(new Dimension(540, 50));

        JLabel gameTitle = new JLabel("SUDOKU");
        gameTitle.setFont(titleFont.deriveFont(24f));
        gameTitle.setForeground(Color.WHITE);

        /* Right side: difficulty + timer */
        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        rightHeader.setBackground(COLOR_HEADER);

        difficultyLabel = new JLabel("Easy");
        difficultyLabel.setFont(buttonFont);
        difficultyLabel.setForeground(new Color(180, 180, 220));

        timerLabel = new JLabel("\u23F1 00:00");
        timerLabel.setFont(buttonFont);
        timerLabel.setForeground(new Color(220, 220, 255));

        rightHeader.add(difficultyLabel);
        rightHeader.add(timerLabel);

        header.add(gameTitle, BorderLayout.WEST);
        header.add(rightHeader, BorderLayout.EAST);

        /* Grid */
        JPanel gridPanel = createGridPanel();

        /* Buttons */
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        buttonPanel.setBackground(COLOR_BG);

        JButton hintBtn = createStyledButton("\uD83D\uDCA1 Hint", COLOR_BTN_HINT);
        JButton newBtn  = createStyledButton("\uD83D\uDD04 New Game", COLOR_BTN_NEW);

        hintBtn.setPreferredSize(new Dimension(150, 42));
        newBtn.setPreferredSize(new Dimension(150, 42));

        hintBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { getHint(); }
        });
        newBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                gameTimer.stop();
                cardLayout.show(mainPanel, "menu");
            }
        });

        buttonPanel.add(hintBtn);
        buttonPanel.add(newBtn);

        panel.add(header, BorderLayout.NORTH);
        panel.add(gridPanel, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    /* ======================== GRID PANEL ======================== */
    private JPanel createGridPanel() {
        /* Use a 3x3 grid of 3x3 sub-panels to get thick box borders */
        JPanel outerGrid = new JPanel(new GridLayout(3, 3, 0, 0));
        outerGrid.setBackground(COLOR_BOX_LINE);
        outerGrid.setBorder(BorderFactory.createLineBorder(COLOR_BOX_LINE, 3));

        for (int boxRow = 0; boxRow < 3; boxRow++) {
            for (int boxCol = 0; boxCol < 3; boxCol++) {
                JPanel box = new JPanel(new GridLayout(3, 3, 0, 0));
                box.setBackground(COLOR_GRID_LINE);
                box.setBorder(BorderFactory.createLineBorder(COLOR_BOX_LINE, 2));

                for (int r = 0; r < 3; r++) {
                    for (int c = 0; c < 3; c++) {
                        int row = boxRow * 3 + r;
                        int col = boxCol * 3 + c;

                        JTextField cell = new JTextField();
                        cell.setFont(cellFont);
                        cell.setHorizontalAlignment(JTextField.CENTER);
                        cell.setPreferredSize(new Dimension(55, 55));
                        cell.setBorder(BorderFactory.createLineBorder(COLOR_GRID_LINE, 1));
                        cell.setBackground(COLOR_EMPTY_BG);

                        /* Limit input to a single digit 1-9 */
                        ((AbstractDocument) cell.getDocument()).setDocumentFilter(new DigitFilter());

                        /* Add click/focus listener for cell selection */
                        final int fRow = row;
                        final int fCol = col;
                        cell.addFocusListener(new FocusAdapter() {
                            public void focusGained(FocusEvent e) {
                                selectedRow = fRow;
                                selectedCol = fCol;
                                highlightSelectedCell();
                            }
                        });

                        /* Add text change listener for validation */
                        cell.getDocument().addDocumentListener(new DocumentListener() {
                            public void insertUpdate(DocumentEvent e)  { onCellChanged(fRow, fCol); }
                            public void removeUpdate(DocumentEvent e)  { onCellChanged(fRow, fCol); }
                            public void changedUpdate(DocumentEvent e) { onCellChanged(fRow, fCol); }
                        });

                        cells[row][col] = cell;
                        box.add(cell);
                    }
                }
                outerGrid.add(box);
            }
        }
        return outerGrid;
    }

    /* ======================== STYLED BUTTON ======================== */
    private JButton createStyledButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(buttonFont);
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(250, 50));
        btn.setPreferredSize(new Dimension(250, 50));

        /* Hover effect */
        final Color hoverColor = bgColor.brighter();
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(hoverColor); }
            public void mouseExited(MouseEvent e)  { btn.setBackground(bgColor); }
        });

        return btn;
    }

    /* ======================== ENGINE COMMUNICATION ======================== */
    private void startEngine() {
        try {
            ProcessBuilder pb = new ProcessBuilder("sudoku_engine.exe");
            pb.directory(new File("."));
            pb.redirectErrorStream(true);
            engineProcess = pb.start();
            engineReader = new BufferedReader(
                new InputStreamReader(engineProcess.getInputStream()));
            engineWriter = new PrintWriter(
                engineProcess.getOutputStream(), true);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                "Error: Could not start sudoku_engine.exe!\n" +
                "Make sure sudoku_engine.exe is in the same folder.\n\n" +
                "Error: " + e.getMessage(),
                "Engine Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void stopEngine() {
        try {
            if (engineWriter != null) {
                engineWriter.println("QUIT");
                engineWriter.flush();
            }
            if (engineProcess != null) {
                engineProcess.destroy();
            }
        } catch (Exception e) {
            /* Ignore errors during shutdown */
        }
    }

    private String sendCommand(String command) {
        try {
            engineWriter.println(command);
            engineWriter.flush();
            return engineReader.readLine();
        } catch (Exception e) {
            return null;
        }
    }

    /* ======================== GAME LOGIC ======================== */
    private void startNewGame(int difficulty, String diffName) {
        if (engineWriter == null) {
            JOptionPane.showMessageDialog(this,
                "Engine not running! Please restart the application.",
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        /* Send NEW command to C engine */
        engineWriter.println("NEW " + difficulty);
        engineWriter.flush();

        try {
            String puzzleLine   = engineReader.readLine();
            String solutionLine = engineReader.readLine();

            if (puzzleLine == null || solutionLine == null ||
                puzzleLine.length() < 81 || solutionLine.length() < 81) {
                JOptionPane.showMessageDialog(this,
                    "Error: Invalid response from engine.",
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            /* Parse the 81-character strings into 9x9 arrays */
            for (int i = 0; i < 9; i++) {
                for (int j = 0; j < 9; j++) {
                    int idx = i * 9 + j;
                    puzzle[i][j]   = puzzleLine.charAt(idx) - '0';
                    solution[i][j] = solutionLine.charAt(idx) - '0';
                    isGiven[i][j]  = (puzzle[i][j] != 0);
                }
            }

            /* Update the visual grid */
            updateGrid();

            /* Reset selection */
            selectedRow = -1;
            selectedCol = -1;

            /* Update difficulty label and switch to game screen */
            difficultyLabel.setText(diffName);
            cardLayout.show(mainPanel, "game");

            /* Reset and start timer */
            elapsedSeconds = 0;
            updateTimerDisplay();
            gameTimer.start();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                "Error communicating with engine: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /* Updates all cells to reflect the current puzzle state */
    private void updateGrid() {
        updatingGrid = true;  /* Prevent validation triggers */

        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                JTextField cell = cells[i][j];

                if (isGiven[i][j]) {
                    /* Given cell: show number, non-editable, styled */
                    cell.setText(String.valueOf(puzzle[i][j]));
                    cell.setEditable(false);
                    cell.setBackground(COLOR_GIVEN_BG);
                    cell.setForeground(COLOR_GIVEN_TEXT);
                    cell.setFont(cellFont.deriveFont(Font.BOLD));
                } else {
                    /* Empty cell: editable */
                    cell.setText("");
                    cell.setEditable(true);
                    cell.setBackground(COLOR_EMPTY_BG);
                    cell.setForeground(COLOR_USER_TEXT);
                    cell.setFont(cellFont.deriveFont(Font.PLAIN));
                }
            }
        }

        updatingGrid = false;
    }

    /* Called when a cell's text changes */
    private void onCellChanged(int row, int col) {
        if (updatingGrid) return;       /* Skip during programmatic updates */
        if (isGiven[row][col]) return;  /* Skip given cells */

        String text = cells[row][col].getText().trim();

        if (text.isEmpty()) {
            /* Cell cleared - reset to white */
            cells[row][col].setBackground(COLOR_EMPTY_BG);
            return;
        }

        int num;
        try {
            num = Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return;
        }

        if (num < 1 || num > 9) return;

        /* Validate against the solution for instant feedback */
        if (solution[row][col] == num) {
            cells[row][col].setBackground(COLOR_CORRECT_BG);
        } else {
            cells[row][col].setBackground(COLOR_WRONG_BG);
        }

        /* Check if the puzzle is solved */
        checkWin();
    }

    /* Highlights the currently selected cell */
    private void highlightSelectedCell() {
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                if (isGiven[i][j]) {
                    cells[i][j].setBackground(COLOR_GIVEN_BG);
                } else {
                    String text = cells[i][j].getText().trim();
                    if (!text.isEmpty()) {
                        int num = 0;
                        try { num = Integer.parseInt(text); } catch (Exception e) {}
                        if (num >= 1 && num <= 9) {
                            if (solution[i][j] == num)
                                cells[i][j].setBackground(COLOR_CORRECT_BG);
                            else
                                cells[i][j].setBackground(COLOR_WRONG_BG);
                            continue;
                        }
                    }
                    cells[i][j].setBackground(COLOR_EMPTY_BG);
                }
            }
        }
        /* Highlight selected cell if it's empty */
        if (selectedRow >= 0 && selectedCol >= 0 &&
            !isGiven[selectedRow][selectedCol] &&
            cells[selectedRow][selectedCol].getText().trim().isEmpty()) {
            cells[selectedRow][selectedCol].setBackground(COLOR_SELECTED);
        }
    }

    /* Gets a hint from the C engine */
    private void getHint() {
        /* Build current grid string (81 characters) */
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                if (isGiven[i][j]) {
                    sb.append(puzzle[i][j]);
                } else {
                    String text = cells[i][j].getText().trim();
                    if (!text.isEmpty()) {
                        int num = 0;
                        try { num = Integer.parseInt(text); } catch (Exception e) {}
                        /* Only count correct entries as filled */
                        if (num >= 1 && num <= 9 && solution[i][j] == num) {
                            sb.append(num);
                        } else {
                            sb.append('0');
                        }
                    } else {
                        sb.append('0');
                    }
                }
            }
        }

        /* Send HINT with selected cell (or -1 -1 if none selected) */
        int hintRow = selectedRow;
        int hintCol = selectedCol;

        /* If selected cell is a given cell or already correctly filled, use -1 -1 */
        if (hintRow >= 0 && hintCol >= 0) {
            if (isGiven[hintRow][hintCol]) {
                hintRow = -1;
                hintCol = -1;
            } else {
                String text = cells[hintRow][hintCol].getText().trim();
                if (!text.isEmpty()) {
                    int num = 0;
                    try { num = Integer.parseInt(text); } catch (Exception e) {}
                    if (num == solution[hintRow][hintCol]) {
                        hintRow = -1;
                        hintCol = -1;
                    }
                }
            }
        }

        String response = sendCommand("HINT " + hintRow + " " + hintCol + " " + sb.toString());

        if (response != null && response.startsWith("HINT")) {
            /* Parse: HINT row col value */
            String[] parts = response.split(" ");
            if (parts.length >= 4) {
                int r   = Integer.parseInt(parts[1]);
                int c   = Integer.parseInt(parts[2]);
                int val = Integer.parseInt(parts[3]);

                updatingGrid = true;
                cells[r][c].setText(String.valueOf(val));
                cells[r][c].setBackground(COLOR_CORRECT_BG);
                cells[r][c].setEditable(false);
                updatingGrid = false;

                checkWin();
            }
        } else {
            JOptionPane.showMessageDialog(this,
                "No more hints available! All cells are filled.",
                "Hint", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    /* Checks if all cells are correctly filled */
    private void checkWin() {
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                String text = cells[i][j].getText().trim();
                if (text.isEmpty()) return;
                int num = 0;
                try { num = Integer.parseInt(text); } catch (Exception e) { return; }
                if (num != solution[i][j]) return;
            }
        }

        /* All cells match the solution - puzzle solved! */
        gameTimer.stop();
        int mins = elapsedSeconds / 60;
        int secs = elapsedSeconds % 60;
        JOptionPane.showMessageDialog(this,
            "\uD83C\uDF89 Congratulations! You solved the puzzle!\n" +
            "\u23F1 Time: " + String.format("%02d:%02d", mins, secs),
            "\uD83C\uDFC6 You Win!", JOptionPane.INFORMATION_MESSAGE);
    }

    /* ======================== DIGIT FILTER ======================== */
    /*
     * DocumentFilter that only allows a single digit (1-9) in each cell.
     * This prevents users from typing letters or multiple digits.
     */
    private static class DigitFilter extends DocumentFilter {
        public void insertString(FilterBypass fb, int offset, String string,
                                 AttributeSet attr) throws BadLocationException {
            String filtered = string.replaceAll("[^1-9]", "");
            if (fb.getDocument().getLength() + filtered.length() <= 1) {
                super.insertString(fb, offset, filtered, attr);
            }
        }

        public void replace(FilterBypass fb, int offset, int length, String text,
                            AttributeSet attrs) throws BadLocationException {
            String filtered = (text == null) ? "" : text.replaceAll("[^1-9]", "");
            if (fb.getDocument().getLength() - length + filtered.length() <= 1) {
                super.replace(fb, offset, length, filtered, attrs);
            }
        }

        public void remove(FilterBypass fb, int offset, int length)
                throws BadLocationException {
            super.remove(fb, offset, length);
        }
    }

    /* ======================== MAIN ======================== */
    public static void main(String[] args) {
        /* Use the system look-and-feel for native appearance */
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            /* Fallback to default look-and-feel */
        }

        /* Start the GUI on the Event Dispatch Thread */
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                SudokuGUI gui = new SudokuGUI();
                gui.setVisible(true);
            }
        });
    }
}
