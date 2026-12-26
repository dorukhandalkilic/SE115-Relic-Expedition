import java.io.File;
import java.util.Scanner;

public class Main {
    private static final String RESULTS_PATH = "data/results.txt";

    public static void main(String[] args) {

        Scanner scanner= new Scanner(System.in);
        Expedition game = new Expedition();
        boolean running = true;

        while (running){
            System.out.println("RELIC EXPEDITION");
            System.out.println("1. New Game");
            System.out.println("2. Exit");
            System.out.print("Choice: ");

            String choice = scanner.nextLine().trim();

            if (choice.equals("1")) {
                System.out.println("New Game Starting");
                boolean started = false;

                while (!started) {
                    int rows = readInt(scanner,"Enter rows (5-12): ");
                    int cols = readInt(scanner,"Enter cols (5-12): ");

                    started = game.startNewGame(rows,cols);
                    if (!started) {
                        System.out.println("Invalid dimension. Both rows and cols must be between 5 and 12. Please try again.");
                    }
                }

                while (game.getStatus().equals("ACTIVE")){
                    System.out.println("\n" + game.renderMap());
                    System.out.println("Energy: " + game.getEnergy() + "/" + game.getMaxEnergy());
                    System.out.println("Relics: " + game.getCollectedRelics() + "/" + game.getRequiredRelics());
                    System.out.println("Moves: " + game.getMoves());

                    System.out.println("Enter command (U/D/L/R, status, map, help, quit): ");
                    String input = scanner.nextLine();

                    String outcome = game.execute(input);

                    if ("MOVED".equals(outcome)){

                    } else if ("BLOCKED".equals(outcome)) {
                        System.out.println("You hit the map boundary! No energy was spent");
                    }else if ("INVALID_COMMAND".equals(outcome)) {
                        System.out.println("Invalid command. Please enter only U, D, L, R, status, map, help or quit.");
                    }else if ("QUIT".equals(outcome)){
                        System.out.println("Expedition abandoned.");
                    }else if ("NOT_ACTIVE".equals(outcome)){
                        System.out.println("Game is not active.");
                    }else if ("VICTORY".equals(outcome) || "DEFEAT".equals(outcome)){
                        System.out.println("Outcome: " + outcome);
                    }else{
                        System.out.println(outcome);
                    }
                }

                String finalStatus = game.getStatus();
                System.out.println("\n--- Game Over ---");
                System.out.println(game.renderMap());
                System.out.println("Outcome: " + game.getStatus());
                System.out.println("Final Score: " + game.getScore());

                if ("VICTORY".equals(finalStatus) || "DEFEAT".equals(finalStatus) || "ABANDONED".equals(finalStatus)){
                    File dataDir = new File("data");
                    if (!dataDir.exists()) {
                        dataDir.mkdirs();
                    }

                    while (true) {
                        System.out.println("Enter player name (1-20 chars, A-Z/a-z/0-9/_/-, or '-' to skip):");
                        String playerName = scanner.nextLine().trim();

                        if ("-".equals(playerName)) {
                            System.out.println("Results was not saved.");
                            break;
                        }

                        boolean saved = ResultStore.appendResult(RESULTS_PATH, playerName, game.getScore(), finalStatus);
                        if (saved) {
                            System.out.println("Result saved to " + RESULTS_PATH);
                            break;
                        }
                        System.out.println("Invalid name or write error. Please try again.");
                    }

                    String[][] records = ResultStore.loadRecords(RESULTS_PATH);
                    int best = ResultStore.highestWinningScore(records);
                    if (best == -1) {
                        System.out.println("No VICTORY record yet.");
                    }else {
                        System.out.println("Highest winning score : " + best);
                    }
                }
            } else if (choice.equals ("2")){
                System.out.println("Exiting");
                running = false;
            } else{
                System.out.println("Invalid choice, please enter 1 or 2");

             }
            }
        scanner.close();
        }

        private static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.println(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid integer.");
            }
        }
        }


    }