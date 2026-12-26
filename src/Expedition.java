import javax.print.DocFlavor;
import java.util.Locale;
import java.util.Random;

public class Expedition {



    private char[][] map;
    private int column;
    private int row;
    private int energy;
    private int maxEnergy;
    private int moves;
    private String status;
    private int collectedRelics;
    private int requiredRelics;



    public Expedition () {
        map = new char[0][0];
        row = -1;
        column = -1;
        energy = 0;
        maxEnergy = 0;
        collectedRelics = 0;
        requiredRelics = 0;
        moves = 0;
        status = "NOT_STARTED";
    }
    public char[][] getMap() {
        if (map.length == 0){
            return new char[0][0];
        }
        int rows = map.length;
        int cols = map[0].length;
        char[][] copy = new char[rows][cols];

        for (int r = 0; r < map.length; r++) {
            for (int c = 0; c < cols; c++)
                 copy[r][c] = map[r][c];
        }
        return copy;

    }

    public String move(String direction) {

        if (!status.equals("ACTIVE")) {
            return "NOT_ACTIVE";
        }
        if (direction == null) {
            return "INVALID_COMMAND";
        }

        int nextRow = row;
        int nextCol = column;

        if (direction.equals("U")) {
            nextRow--;
        } else if (direction.equals("D")) {
            nextRow++;
        } else if (direction.equals("L")) {
            nextCol--;
        } else if (direction.equals("R")) {
            nextCol++;
        }else {
            return "INVALID_COMMAND";
        }
        if (nextRow < 0 || nextRow >= map.length || nextCol < 0 || nextCol >= map[0].length) {
            return "BLOCKED";

        }

        row = nextRow;
        column = nextCol;
        moves++;
        energy--;

        if (energy == 0) {
            status = "DEFEAT";
            return "DEFEAT";

        }
        char cell = map[row][column];

        if (cell == 'R') {
        collectedRelics++;
        map[row][column] = '.';
        }
        else if (cell == 'H') {
        energy-=2;
        if (energy <= 0 ) {
            energy = 0;
            status = "DEFEAT";
            return "DEFEAT";
        }
        } else if (cell == 'C') {
            energy += 5;
            map[row][column] = '.';
            if (energy > maxEnergy) {
                energy = maxEnergy;

            }
        } else if (cell == 'X') {
            if (collectedRelics == requiredRelics) {
                status = "VICTORY";
                return "VICTORY";
            } else {
                status = "ABANDONED";
                return "ABANDONED";
            }

        }

        return "MOVED";
    }

    public String renderMap() {
        if (status.equals("NOT_STARTED") || map.length  == 0) {
            return "";
        }

        StringBuilder sb = new StringBuilder();

        for (int r = 0; r < map.length; r++) {
            for (int c = 0; c < map[r].length; c++) {

                if (r == row && c == column) {
                    sb.append('@');
                } else {
                    sb.append(map[r][c]);
                }

                if (c < map[r].length - 1) {
                    sb.append(' ');
                }
            }
            if (r < map.length-1){
                sb.append('\n');
            }

        }
        return sb.toString();
    }

    public String execute(String command) {
        if (command == null) {
            return "INVALID_COMMAND";
        }

        String normalized = command.trim().toLowerCase(java.util.Locale.ROOT);
        if (normalized.isEmpty()){
            return "INVALID_COMMAND";
        }

        switch (normalized) {
            case "u":
                return move("U");

            case "d":
                return move("D");

            case  "l":
                return move("L");

            case "r":
                return move("R");

            case "status":
                return getStatus();

            case "map":
                return renderMap();

            case "help":
                return "U D L R status map help quit";

            case "quit":
                if ("ACTIVE".equals(status)){
                    status = "ABANDONED";
                    return "QUIT";

                }
                return "NOT_ACTIVE";
            default:
                return "INVALID_COMMAND";

        }

    }

    public int getRow() {
        return row;
    }

    public int getColumn() {
        return column;
    }

    public int getEnergy() {
        return energy;
    }

    public int getMaxEnergy() {
        return maxEnergy;
    }

    public int getCollectedRelics(){
        return collectedRelics;
    }

    public int getRequiredRelics() {
        return requiredRelics;
    }

    public int getMoves() {
        return moves;
    }

    public String getStatus() {
        return status;
    }
    public int getScore() {
        return (int) ((100 * collectedRelics) + (5 * energy));
    }

    public boolean startNewGame(int rows, int cols) {
        if (rows < 5 || rows > 12 || cols <5 || cols > 12) {
            return false;
        }
        map = new char[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                map[r][c] = '.' ;
            }
        }
        map[0][0] = 'S';

        Random rand= new Random();
        placeItems(rand, 'X', 1, rows, cols);
        placeItems(rand, 'R', 3, rows, cols);
        placeItems(rand,'H', 3 ,rows , cols);
        placeItems(rand, 'C', 1, rows, cols);

        row = 0;
        column = 0;
        maxEnergy = 4 * rows * cols;
        energy = maxEnergy;
        collectedRelics = 0;
        requiredRelics = 3;
        moves = 0;
        status = "ACTIVE";


        return true;
    }

    private void placeItems(Random rand, char symbol, int count,int rows, int cols){
        int placed = 0;
        while (placed< count) {
            int r = rand.nextInt(rows);
            int c = rand.nextInt(cols);

            if (map[r][c] == '.') {
                map[r][c] = symbol;

                placed++;

            }
        }

    }


}

