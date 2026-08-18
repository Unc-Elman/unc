import java.util.Random;
import java.util.Scanner;

public class Main {

    private static final char EMPTY = ' ';
    private static final char PLAYER_X = 'X';
    private static final char PLAYER_O = 'O';

    private static class Scoreboard {
        // Player vs Computer
        int playerWins = 0;
        int computerWins = 0;
        int vsComputerDraws = 0;
        int vsComputerGames = 0;

        // Player vs Player
        int playerXWins = 0;
        int playerOWins = 0;
        int pvpDraws = 0;
        int pvpGames = 0;


        public void recordResult(boolean vsComputer, char result) {
            if (vsComputer) {
                vsComputerGames++;
                if (result == PLAYER_X) {
                    playerWins++;
                } else if (result == PLAYER_O) {
                    computerWins++;
                } else {
                    vsComputerDraws++;
                }
            } else {
                pvpGames++;
                if (result == PLAYER_X) {
                    playerXWins++;
                } else if (result == PLAYER_O) {
                    playerOWins++;
                } else {
                    pvpDraws++;
                }
            }
        }

        public void print() {
            int totalGames = vsComputerGames + pvpGames;
            int totalDraws = vsComputerDraws + pvpDraws;

            System.out.println();
            System.out.println("================================");
            System.out.println("          SCOREBOARD");
            System.out.println("================================");
            System.out.println("  -- Player vs Computer --");
            System.out.println("  Player wins:      " + playerWins);
            System.out.println("  Computer wins:    " + computerWins);
            System.out.println("  Draws:            " + vsComputerDraws);
            System.out.println("  Games:            " + vsComputerGames);
            System.out.println("--------------------------------");
            System.out.println("  -- Player vs Player --");
            System.out.println("  Player X wins:    " + playerXWins);
            System.out.println("  Player O wins:    " + playerOWins);
            System.out.println("  Draws:            " + pvpDraws);
            System.out.println("  Games:            " + pvpGames);
            System.out.println("--------------------------------");
            System.out.println("  Total draws:      " + totalDraws);
            System.out.println("  Total games:      " + totalGames);
            System.out.println("================================");
            System.out.println();
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Random random = new Random();
        Scoreboard scoreboard = new Scoreboard();

        System.out.println("=========================");
        System.out.println("     TIC-TAC-TOE");
        System.out.println("=========================");

        scoreboard.print();

        boolean playAgain = true;
        while (playAgain) {
            boolean vsComputer = chooseMode(scanner);
            char result = playOneGame(scanner, random, vsComputer);

            scoreboard.recordResult(vsComputer, result);
            scoreboard.print();

            playAgain = askPlayAgain(scanner);
        }

        System.out.println("===== FINAL SCOREBOARD =====");
        scoreboard.print();
        System.out.println("Thanks for playing!");
        scanner.close();
    }

    private static boolean chooseMode(Scanner scanner) {
        while (true) {
            System.out.println("Choose mode:");
            System.out.println("  1 - Player vs Computer");
            System.out.println("  2 - Player vs Player");
            System.out.print("Enter 1 or 2: ");

            String input = scanner.nextLine().trim();
            if (input.equals("1")) {
                return true;
            }
            if (input.equals("2")) {
                return false;
            }
            System.out.println("Invalid choice. Please enter 1 or 2.");
        }
    }

    private static char playOneGame(Scanner scanner, Random random, boolean vsComputer) {
        char[][] board = createEmptyBoard();
        char current = PLAYER_X;

        System.out.println();
        if (vsComputer) {
            System.out.println("New game: Player (X) vs Computer (O)");
        } else {
            System.out.println("New game: Player X vs Player O");
        }
        System.out.println("Positions (type 1-9):");
        printPositionGuide();
        printBoard(board);

        while (true) {
            if (vsComputer && current == PLAYER_O) {
                System.out.println("Computer (O) is thinking...");
                int move = computerMove(board, random);
                placeMark(board, move, PLAYER_O);
                System.out.println("Computer plays position " + move);
            } else {
                String label;
                if (current == PLAYER_X) {
                    label = vsComputer ? "Player (X)" : "Player X";
                } else {
                    label = "Player O";
                }
                int move = askForMove(scanner, board, label);
                placeMark(board, move, current);
            }

            printBoard(board);

            if (hasWinner(board, current)) {
                if (vsComputer && current == PLAYER_O) {
                    System.out.println(">>> Computer wins this game! <<<");
                } else if (vsComputer && current == PLAYER_X) {
                    System.out.println(">>> You (Player) win this game! <<<");
                } else {
                    System.out.println(">>> Player " + current + " wins this game! <<<");
                }
                return current;
            }

            if (isBoardFull(board)) {
                System.out.println(">>> This game is a draw! <<<");
                return 'D';
            }

            current = (current == PLAYER_X) ? PLAYER_O : PLAYER_X;
        }
    }

    private static char[][] createEmptyBoard() {
        char[][] board = new char[3][3];
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                board[r][c] = EMPTY;
            }
        }
        return board;
    }

    private static void printPositionGuide() {
        System.out.println(" 1 | 2 | 3 ");
        System.out.println("---+---+---");
        System.out.println(" 4 | 5 | 6 ");
        System.out.println("---+---+---");
        System.out.println(" 7 | 8 | 9 ");
    }

    private static void printBoard(char[][] board) {
        System.out.println();
        for (int r = 0; r < 3; r++) {
            System.out.print(" ");
            for (int c = 0; c < 3; c++) {
                System.out.print(board[r][c]);
                if (c < 2) {
                    System.out.print(" | ");
                }
            }
            System.out.println();
            if (r < 2) {
                System.out.println("---+---+---");
            }
        }
        System.out.println();
    }

    private static int askForMove(Scanner scanner, char[][] board, String playerLabel) {
        while (true) {
            System.out.print(playerLabel + ", enter position (1-9): ");
            String input = scanner.nextLine().trim();

            int position;
            try {
                position = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number from 1 to 9.");
                continue;
            }

            if (position < 1 || position > 9) {
                System.out.println("Position must be between 1 and 9.");
                continue;
            }

            if (!isEmpty(board, position)) {
                System.out.println("That square is already taken. Try again.");
                continue;
            }

            return position;
        }
    }

    private static int computerMove(char[][] board, Random random) {
        int win = findWinningMove(board, PLAYER_O);
        if (win != -1) {
            return win;
        }

        int block = findWinningMove(board, PLAYER_X);
        if (block != -1) {
            return block;
        }

        if (isEmpty(board, 5)) {
            return 5;
        }

        int[] corners = {1, 3, 7, 9};
        int corner = pickRandomEmpty(board, corners, random);
        if (corner != -1) {
            return corner;
        }

        int[] all = {1, 2, 3, 4, 5, 6, 7, 8, 9};
        return pickRandomEmpty(board, all, random);
    }

    private static int findWinningMove(char[][] board, char mark) {
        for (int pos = 1; pos <= 9; pos++) {
            if (!isEmpty(board, pos)) {
                continue;
            }
            placeMark(board, pos, mark);
            boolean wins = hasWinner(board, mark);
            placeMark(board, pos, EMPTY);
            if (wins) {
                return pos;
            }
        }
        return -1;
    }

    private static int pickRandomEmpty(char[][] board, int[] positions, Random random) {
        int count = 0;
        for (int p : positions) {
            if (isEmpty(board, p)) {
                count++;
            }
        }
        if (count == 0) {
            return -1;
        }

        int pick = random.nextInt(count);
        int seen = 0;
        for (int p : positions) {
            if (isEmpty(board, p)) {
                if (seen == pick) {
                    return p;
                }
                seen++;
            }
        }
        return -1;
    }

    private static void placeMark(char[][] board, int position, char mark) {
        int row = (position - 1) / 3;
        int col = (position - 1) % 3;
        board[row][col] = mark;
    }

    private static boolean isEmpty(char[][] board, int position) {
        int row = (position - 1) / 3;
        int col = (position - 1) % 3;
        return board[row][col] == EMPTY;
    }

    private static boolean hasWinner(char[][] board, char mark) {
        for (int r = 0; r < 3; r++) {
            if (board[r][0] == mark && board[r][1] == mark && board[r][2] == mark) {
                return true;
            }
        }
        for (int c = 0; c < 3; c++) {
            if (board[0][c] == mark && board[1][c] == mark && board[2][c] == mark) {
                return true;
            }
        }
        if (board[0][0] == mark && board[1][1] == mark && board[2][2] == mark) {
            return true;
        }
        if (board[0][2] == mark && board[1][1] == mark && board[2][0] == mark) {
            return true;
        }
        return false;
    }

    private static boolean isBoardFull(char[][] board) {
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (board[r][c] == EMPTY) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean askPlayAgain(Scanner scanner) {
        while (true) {
            System.out.print("Play again? (y/n): ");
            String input = scanner.nextLine().trim().toLowerCase();
            if (input.equals("y") || input.equals("yes")) {
                return true;
            }
            if (input.equals("n") || input.equals("no")) {
                return false;
            }
            System.out.println("Please enter y or n.");
        }
    }
}
