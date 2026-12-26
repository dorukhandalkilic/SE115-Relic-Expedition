import java.io.*;
import java.nio.charset.StandardCharsets;

public class ResultStore {

    public static boolean appendResult(String path, String name, int score, String outcome) {
        if (path == null || path.trim().isEmpty()) {
            return false;
        }
        if (!isValidName(name) || score < 0 || !isValidOutcome(outcome)){
            return false;
        }

        File file = new File(path);

        try {
            boolean needExtraNewline = file.exists() && file.length() >  0 && !endWithNewline(file);
            String line = name + "|" + score + "|" + outcome + "\n";

            OutputStreamWriter out = new OutputStreamWriter(
                    new FileOutputStream(file, true), StandardCharsets.UTF_8);
            try {
                if (needExtraNewline) {
                    out.write('\n');
                }
                out.write(line);
            }finally {
                out.close();
            }
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public static String[][] loadRecords(String path) {
        if (path == null || path.trim().isEmpty()){
            return new String[0][0];
        }

        File file = new File(path);
        if (!file.exists() || !file.isFile() || !file.canRead()) {
            return new String[0][0];
        }

        String[][] temp = new String[50][3];
        int count = 0;

        try {
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8));
            try {
                String line;
                while (count <50 && (line = reader.readLine()) != null) {
                    String[] parts = line.split("\\|", -1);
                    if (parts.length == 3
                    && isValidName(parts[0])
                    && isValidScoreText(parts[1])
                    && isValidOutcome(parts[2])) {
                        temp[count][0] = parts[0];
                        temp[count][1] = parts[1];
                        temp[count][2] = parts[2];
                        count++;
                    }
                }
            }finally {
                reader.close();

            }
        } catch (IOException e) {
            return new String[0][0];
        }

        String[][] result = new String[count][3];
        for (int i = 0; i < count; i++) {
            result[i][0] = temp[i][0];
            result[i][1] = temp[i][1];
            result[i][2] = temp[i][2];
        }
        return result;
    }

    public static int highestWinningScore(String[][] records) {
        if (records == null){
            return -1;
        }

        int max = -1;
        for (int i = 0 ; i < records.length; i++) {
            String[] row = records[i];
            if (row == null || row.length< 3)  {
                continue;
            }
            if ("VICTORY".equals(row[2]) && isValidScoreText(row[1])) {
                int score = Integer.parseInt(row[1]);
                if (score > max){
                    max = score;
                }
            }
        }
        return max;
    }

    private static boolean isValidName(String name){
        if (name == null || name.length() < 1 || name.length() > 20) {
            return false;
        }
        for (int i = 0; i < name.length(); i++){
            char c = name.charAt(i);
            boolean ok = (c>= 'A' && c <= 'Z')
                    || (c >= 'a' && c<= 'z')
                    || (c >= '0' && c <= '9')
                    || c == '_' || c == '-';
            if (!ok) {
                return false;
            }
        }
        return true;
    }

    private static boolean isValidOutcome(String outcome) {
        return "VICTORY".equals(outcome)
                || "DEFEAT".equals(outcome)
                || "ABANDONED".equals(outcome);
    }

    private static boolean isValidScoreText(String s) {
        if (s == null || s.length() == 0){
            return false;
        }
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < '0' || c> '9') {
                return false;
            }
        }
        try {
            Integer.parseInt(s);
            return true;
        }catch (NumberFormatException e) {
            return false;
        }
    }

    private static boolean endWithNewline(File file) throws IOException {
        long len = file.length();
        if (len == 0) {
            return true;
        }
        FileInputStream fis = new FileInputStream(file);
        try {
            long skipped = 0;
            while (skipped < len - 1) {
                long n = fis.skip(len -1 - skipped);
                if (n <= 0) {
                    break;
                }
                skipped += n;
            }
            return fis.read() == '\n';
        }finally {
            fis.close();
        }
    }
}
