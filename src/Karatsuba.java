import java.io.FileWriter;
import java.io.IOException;
import java.math.BigInteger;
import java.util.Random;

public class Karatsuba {

    // Global counter to track primitive operations
    public static long operationCount = 0;

    public static void main(String[] args) {
        System.out.println("=== PART 2: Karatsuba Algorithm (n vs Operations) ===\n");

        // Testing various n values up to 10,000 as required by the rubric
        int[] testSizes = {10, 50, 100, 250, 500, 1000, 2500, 5000, 10000};

        // --- CSV WRITER SETUP ---
        try (FileWriter csvWriter = new FileWriter("karatsuba_results.csv")) {
            // Write the header row for the CSV file
            csvWriter.append("n (digits),Primitive Operations,Time (ms)\n");

            for (int n : testSizes) {
                // Randomly generate two numbers of n digits
                BigInteger x = generateRandomBigInt(n);
                BigInteger y = generateRandomBigInt(n);

                operationCount = 0; // Reset counter for the current run

                // Capture start time (BEFORE printing to keep timing accurate)
                long startTime = System.nanoTime();

                // Perform the multiplication
                BigInteger result = mult(x, y);

                // Capture end time
                long endTime = System.nanoTime();
                long timeInMillis = (endTime - startTime) / 1000000;

                // --- NEW: Print the inputs, outputs, and performance metrics ---
                System.out.println("---------------------------------------------------------");
                System.out.println("TESTING n = " + n + " digits");
                System.out.println("Multiplicand (x) : " + truncateForConsole(x.toString()));
                System.out.println("Multiplier (y)   : " + truncateForConsole(y.toString()));
                System.out.println("Answer           : " + truncateForConsole(result.toString()));
                System.out.println("Operations Executed : " + operationCount);
                System.out.println("Time Taken          : " + timeInMillis + " ms\n");

                // Write the data row to the CSV file
                csvWriter.append(n + "," + operationCount + "," + timeInMillis + "\n");
            }

            System.out.println("---------------------------------------------------------");
            System.out.println("Success! Dataset saved to 'karatsuba_results.csv'");

        } catch (IOException e) {
            System.err.println("An error occurred while saving the CSV file: " + e.getMessage());
        }
    }

    // Helper method to prevent the console from freezing on massive numbers
    public static String truncateForConsole(String str) {
        // If the number is 50 digits or smaller, print the whole thing
        if (str.length() <= 50) {
            return str;
        }
        // If it's massive, print the first 20 digits, skip the middle, and print the last 20
        return str.substring(0, 20) + "  ... " + str.substring(str.length() - 20);
    }

    // Method for multiplying two numbers using Karatsuba algorithm
    public static BigInteger mult(BigInteger x, BigInteger y) {
        int xLen = x.toString().length();
        int yLen = y.toString().length();
        int n = Math.max(xLen, yLen);

        operationCount += 2;

        if (n <= 1) {
            operationCount++;
            return x.multiply(y);
        }

        int m = (n / 2) + (n % 2);
        operationCount += 3;

        BigInteger multiplier = BigInteger.TEN.pow(m);
        operationCount += n;

        BigInteger[] xSplit = x.divideAndRemainder(multiplier);
        BigInteger a = xSplit[0];
        BigInteger b = xSplit[1];

        BigInteger[] ySplit = y.divideAndRemainder(multiplier);
        BigInteger c = ySplit[0];
        BigInteger d = ySplit[1];

        operationCount += n;

        BigInteger z0 = mult(a, c);
        BigInteger z2 = mult(b, d);
        BigInteger z1 = mult(a.add(b), c.add(d));

        operationCount += 2 * m;

        BigInteger z1_z0_z2 = z1.subtract(z0).subtract(z2);
        operationCount += 2 * n;

        BigInteger term1 = z0.multiply(BigInteger.TEN.pow(2 * m));
        BigInteger term2 = z1_z0_z2.multiply(multiplier);

        operationCount += 2 * n;

        BigInteger ans = term1.add(term2).add(z2);
        operationCount += 2 * n;

        return ans;
    }

    // Helper method to randomly generate an n-digit number
    public static BigInteger generateRandomBigInt(int n) {
        StringBuilder sb = new StringBuilder(n);
        Random rand = new Random();

        sb.append(rand.nextInt(9) + 1);

        for (int i = 1; i < n; i++) {
            sb.append(rand.nextInt(10));
        }

        return new BigInteger(sb.toString());
    }
}