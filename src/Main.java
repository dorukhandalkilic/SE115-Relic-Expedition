import java.util.Locale;
import java.util.Scanner;

public class Main {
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

                    System.out.println("Enter move (U/D/L/R):");
                    String dir = scanner.nextLine().trim().toUpperCase(Locale.ROOT);

                    String outcome = game.move(dir);

                    if (outcome.equals("BLOCKED")) {
                        System.out.println("You hit the map boundary! No energy was spent");
                    }else if (outcome.equals("INVALID_COMMAND")) {
                        System.out.println("Invalid command. Please enter only U, D, L, R.");
                    }
                }

                System.out.println("\n--- Game Over ---");
                System.out.println(game.renderMap());
                System.out.println("Outcome: " + game.getStatus());
                System.out.println("Final Score: " + game.getScore());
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

