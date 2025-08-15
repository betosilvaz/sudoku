import models.Board;
import models.Space;
import util.BoardTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;
import static util.BoardTemplate.BOARD_TEMPLATE;

public class Main {

    private final static Scanner sc = new Scanner(System.in);

    private static Board board;

    private final static int BOARD_LIMIT = 9;

    public static void main(String[] args) {

        final var positions = Stream.of(args).collect(Collectors.toMap(
                k -> k.split("[;]")[0],
                v -> v.split("[;]")[1]
        ));

        int option = -1;

        while(true) {
            System.out.println("Selecione uma das opções a seguir");
            System.out.println("1 - Iniciar um novo Jogo");
            System.out.println("2 - Colocar um novo número");
            System.out.println("3 - Remover um número");
            System.out.println("4 - Visualizar jogo atual");
            System.out.println("5 - Verificar status do jogo");
            System.out.println("6 - limpar jogo");
            System.out.println("7 - Finalizar jogo");
            System.out.println("8 - Sair");

            option = sc.nextInt();

            switch(option) {
                case 1 -> startGame(positions);
                case 2 -> inputNumber();
                case 3 -> removeNumber();
                case 4 -> showCurrentGame();
                case 5 -> showGameStatus();
                case 6 -> clearGame();
                case 7 -> finishGame();
                case 8 -> System.exit(0);
                default -> System.out.println("Opção inválida, selecione uma das opções do menu");
            }
        }
    }

    private static void finishGame() {
        if(isNull(board)) {
            System.out.println("O jogo ainda não foi iniciado!");
            return;
        }

        if(board.gameIsFinished()) {
            System.out.println("Parabéns! Você concluiu o jogo!");
            showCurrentGame();
            board = null;
        } else if(board.hasErrors()) {
            System.out.println("Seu tabuleiro tem erros! corrija-os");
        } else {
            System.out.println("Você ainda precisa completar o tabuleiro!");
        }
    }

    private static void clearGame() {
        if(isNull(board)) {
            System.out.println("O jogo ainda não foi iniciado!");
            return;
        }

        System.out.print("Tem certeza que deseja limpar o seu jogo e perder todo o seu progresso?");
        String confirm = sc.next();
        while(!confirm.equalsIgnoreCase("sim") && !confirm.equalsIgnoreCase("não")) {
            System.out.print("Informe 'sim' ou 'não': ");
            confirm = sc.next();
        }

        if(confirm.equalsIgnoreCase("sim"))
            board.reset();
    }

    private static void showGameStatus() {
        if(isNull(board)) {
            System.out.println("O jogo ainda não foi iniciado!");
            return;
        }
        System.out.printf("O jogo atualmente se encontra no status: %s\n", board.getStatus().getLabel());
        if(board.hasErrors()) {
            System.out.println("O jogo contém erros!");
        } else {
            System.out.println("O jogo não contém erros!");
        }
    }

    private static void showCurrentGame() {
        if(isNull(board)) {
            System.out.println("O jogo ainda não foi iniciado!");
            return;
        }

        Object[] args = new Object[BOARD_LIMIT * BOARD_LIMIT];
        int argPos = 0;
        for(int i = 0; i < BOARD_LIMIT; i++) {
            for(List<Space> col : board.getSpaces()) {
                args[argPos++] = " " + ((isNull(col.get(i).getActual())) ? " " : col.get(i).getActual());
            }
        }
        System.out.println("O seu jogo se encontra da seguinte forma: ");
        System.out.printf(BOARD_TEMPLATE + "\n", args);
    }

    private static void inputNumber() {
        if(isNull(board)) {
            System.out.println("O jogo ainda não foi iniciado!");
            return;
        }
        System.out.print("Insira a coluna em que o número será inserido: ");
        int col = runUntilGetValidNumber(0, 8);
        System.out.print("Insira a linha em que o número será inserido: ");;
        int row = runUntilGetValidNumber(0, 8);
        System.out.printf("Informe o número que entrará na posição [%d, %d]", col, row);
        int value = runUntilGetValidNumber(1, 9);

        if(!board.changeValue(col, row, value) ) {
            System.out.printf("A posição [%d, %d] possui valor fixo e portanto não pode ser alterada!", col, row);
            return;
        }


    }

    public static void removeNumber() {
        if(isNull(board)) {
            System.out.println("O jogo ainda não foi iniciado!");
            return;
        }
        System.out.print("Insira a coluna em que o número será removido: ");
        int col = runUntilGetValidNumber(0, 8);
        System.out.print("Insira a linha em que o número será removido: ");;
        int row = runUntilGetValidNumber(0, 8);

        if(!board.clearValue(col, row))
            System.out.printf("A posição [%d, %d] possui valor fixo e portanto não pode ser alterada!\n", col, row);

    }

    private static void startGame(Map<String, String> positions) {
        if(nonNull(board)) {
            System.out.println("O jogo já foi iniciado!");
            return;
        }

        List<List<Space>> spaces = new ArrayList<>();
        for(int i = 0; i < BOARD_LIMIT; i++) {
             spaces.add(new ArrayList<>());
             for(int j = 0; j < BOARD_LIMIT; j++) {
                String positionConfig = positions.get("%s,%s".formatted(i, j));
                int expected = Integer.parseInt(positionConfig.split(",")[0]);
                boolean fixed = Boolean.parseBoolean(positionConfig.split(",")[1]);
                Space space = new Space(expected, fixed);
                spaces.get(i).add(space);
             }
        }
        board = new Board(spaces);
        System.out.println("O jogo está pronto para começar!");
    }

    private static int runUntilGetValidNumber(final int min, final int max) {
        int current = sc.nextInt();
        while(current < min || current > max) {
            System.out.printf("Informe um número entre %d e %d: ", min, max);
            current = sc.nextInt();
        }
        return current;
    }
}