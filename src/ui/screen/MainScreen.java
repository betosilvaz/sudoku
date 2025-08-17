package ui.screen;

import models.GameStatusEnum;
import models.Space;
import service.BoardService;
import service.EventEnum;
import service.NotifierService;
import ui.button.CheckGameStatusButton;
import ui.button.FinishGameButton;
import ui.button.ResetButton;
import ui.frame.MainFrame;
import ui.input.NumberText;
import ui.panel.MainPanel;
import ui.panel.SudokuSector;

import javax.swing.*;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MainScreen {

    private final static Dimension dimension = new Dimension(600, 600);

    private final BoardService boardService;
    private final NotifierService notifyService;

    private JButton checkGameStatusButton;
    private JButton resetButton;
    private JButton finishGameButton;

    public MainScreen(final Map<String, String> gameConfig) {
        this.boardService = new BoardService(gameConfig);
        this.notifyService = new NotifierService();
    }

    public void buildMainScreen() {
        JPanel mainPanel = new MainPanel(dimension);
        JFrame mainFrame = new MainFrame(dimension, mainPanel);

        for(int i= 0; i < 9; i += 3) {
            int endRow = i + 2;
            for(int j = 0; j < 9; j += 3) {
                int endCol = j + 2;
                List<Space> spaces = getSpacesFromSector(boardService.getSpaces(), j, endCol, i, endRow);
                JPanel sector = generateSection(spaces);
                mainPanel.add(sector);
            }
        }

        addResetButton(mainPanel);
        addShowGameStatus(mainPanel);
        addFinishGameButton(mainPanel);
        mainFrame.revalidate();
        mainFrame.repaint();
    }

    private JPanel generateSection(final List<Space> spaces) {
        List<NumberText> fields = new ArrayList<>(spaces.stream().map(NumberText::new).toList());
        fields.forEach(t -> notifyService.subscribe(EventEnum.CLEAR_SPACE, t));
        return new SudokuSector(fields);
    }

    private List<Space> getSpacesFromSector(final List<List<Space>> spaces, final int initCol, final int endCol, final int initRow, final int endRow) {
        List<Space> spaceSector = new ArrayList<>();
        for(int i = initRow; i <= endRow; i++) {
            for(int j = initCol; j <= endCol; j++) {
                spaceSector.add(spaces.get(j).get(i));
            }
        }
        return spaceSector;
    }

    private void addFinishGameButton(JPanel mainPanel) {
        finishGameButton = new FinishGameButton(e -> {
            if(boardService.gameIsFinished()) {
                JOptionPane.showMessageDialog(null, "Congratulations! you finished the game!");
                resetButton.setEnabled(false);
                checkGameStatusButton.setEnabled(false);
                finishGameButton.setEnabled(false);
            } else {
                JOptionPane.showMessageDialog(null, "Your game is not correct, try a little more");
            }
        });
        mainPanel.add(finishGameButton);
    }

    private void addShowGameStatus(JPanel mainPanel) {
        checkGameStatusButton = new CheckGameStatusButton(e -> {
            boolean hasErrors = boardService.hasErrors();
            GameStatusEnum gameStatus = boardService.getStatus();
            String message = switch(gameStatus) {
                case NON_STARTED -> "The game was not started yet";
                case INCOMPLETE -> "The game is not complete";
                case COMPLETE -> "The game is complete";
            };
            message += hasErrors ? " and has errors" : " and has no errors";
            JOptionPane.showMessageDialog(null, message);
        });
        mainPanel.add(checkGameStatusButton);
    }

    private void addResetButton(JPanel mainPanel) {
        resetButton = new ResetButton(e -> {
            int dialogResult = JOptionPane.showConfirmDialog(null, "Wish restart the game?", "Clear game", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if(dialogResult == 0) {
                boardService.reset();
                notifyService.notify(EventEnum.CLEAR_SPACE);
            }
        });
        mainPanel.add(resetButton);
    }

}
