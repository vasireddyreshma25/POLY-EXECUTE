import java.util.Arrays;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== Poly Execute Java Sample ===");
        Scanner sc = new Scanner(System.in);
        String line = sc.hasNextLine() ? sc.nextLine().trim() : "10 20 30 40";
        int sum = Arrays.stream(line.split("\\s+"))
                .mapToInt(Integer::parseInt)
                .sum();
        System.out.println("Input numbers: " + line);
        System.out.println("Total sum: " + sum);
    }
}
