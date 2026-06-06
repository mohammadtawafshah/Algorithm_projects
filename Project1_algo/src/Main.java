import java.util.Scanner;

/**
 * Max LED Lighting — solved with Dynamic Programming (LCS approach)
 *
 * Problem mapping:
 *   X = S = <1, 2, 3, ..., n>   (source board, always sorted)
 *   Y = L = <permutation>        (LED board, given by user)
 *   LCS(S, L) = longest set of LEDs that can be wired without crossing
 *
 * Why LCS works:
 *   A wire from L[i] to its matching source S[j]=L[i] crosses another wire
 *   from L[i'] to S[j']=L[i'] if and only if i < i' but j > j' (or vice-versa).
 *   Non-crossing connections correspond to a common subsequence of S and L,
 *   so the maximum is exactly LCS(S, L).
 *
 * DP recurrence (CLRS / course chapter style):
 *   c[i][0] = 0   (base case)
 *   c[0][j] = 0   (base case)
 *   if S[i] == L[j]:  c[i][j] = c[i-1][j-1] + 1
 *   else:             c[i][j] = max(c[i-1][j], c[i][j-1])
 *
 * Direction table b[i][j]:
 *   'D' = diagonal (match)
 *   'U' = up       (came from c[i-1][j])
 *   'L' = left     (came from c[i][j-1])
 *
 * Time  complexity: O(n^2)
 * Space complexity: O(n^2)
 */
public class Main {

    // ---- Global DP tables (filled by computeLCS, read by printTable & reconstruct) ----
    static int[][] c; // c[i][j] = LCS length of S[1..i] and L[1..j]
    static char[][] b; // direction used to reach c[i][j]

    // ================================================================
    //  Step 4 — Fill the DP table
    // ================================================================
    static void computeLCS(int[] S, int[] L, int n) {
        // Allocate (n+1) x (n+1) so indices 1..n map naturally; row 0 / col 0 stay 0
        c = new int[n + 1][n + 1];
        b = new char[n + 1][n + 1];

        for (int i = 1; i <= n; i++) {
            for (int j = 1; j <= n; j++) {
                if (S[i] == L[j]) {
                    // Characters match: extend the LCS found so far
                    c[i][j] = c[i - 1][j - 1] + 1;
                    b[i][j] = 'D'; // diagonal arrow
                } else if (c[i - 1][j] >= c[i][j - 1]) {
                    // Best comes from skipping S[i]
                    c[i][j] = c[i - 1][j];
                    b[i][j] = 'U'; // up arrow
                } else {
                    // Best comes from skipping L[j]
                    c[i][j] = c[i][j - 1];
                    b[i][j] = 'L'; // left arrow
                }
            }
        }
    }

    // ================================================================
    //  Step 5 — Reconstruct the optimal solution using b[][]
    //  Walks b[][] from b[i][j] back to a base case, collecting matches.
    //  Returns the number of elements stored in result[].
    // ================================================================
    static int reconstruct(int[] S, int i, int j, int[] result, int pos) {
        // Base case: reached the edge of the table
        if (i == 0 || j == 0) return pos;

        if (b[i][j] == 'D') {
            // Match found: first recurse to get earlier matches, then append this one
            pos = reconstruct(S, i - 1, j - 1, result, pos);
            result[pos++] = S[i]; // S[i] == L[j] at a diagonal step
        } else if (b[i][j] == 'U') {
            // Came from row above: move up
            pos = reconstruct(S, i - 1, j, result, pos);
        } else {
            // Came from column left: move left
            pos = reconstruct(S, i, j - 1, result, pos);
        }
        return pos;
    }

    // ================================================================
    //  Print the DP table (requirement 2)
    //  Column headers show L values; row headers show S values.
    // ================================================================
    static void printDPTable(int[] S, int[] L, int n) {
        System.out.println();
        System.out.println("2. DP Table  c[i][j]");
        System.out.println("   Rows  = S indices (0 = base case, then S[1]..S[n])");
        System.out.println("   Cols  = L indices (0 = base case, then L[1]..L[n])");
        System.out.println();

        // ---- top header: L values ----
        System.out.printf("   %5s", " ");   // row-label column
        System.out.printf(" %4s", "0");      // base-case column
        for (int j = 1; j <= n; j++) {
            System.out.printf(" %4d", L[j]);
        }
        System.out.println();

        // ---- separator line ----
        System.out.print("   ");
        for (int k = 0; k <= n + 1; k++) System.out.print("-----");
        System.out.println();

        // ---- data rows ----
        for (int i = 0; i <= n; i++) {
            // Row label: 0 for base-case row, otherwise S[i]
            if (i == 0) System.out.printf("   %4s |", "0");
            else        System.out.printf("   %4d |", S[i]);

            for (int j = 0; j <= n; j++) {
                System.out.printf(" %4d", c[i][j]);
            }
            System.out.println();
        }
    }

    // ================================================================
    //  Validate that inputL is a true permutation of 1..n
    // ================================================================
    static boolean isValidPermutation(int[] inputL, int n) {
        boolean[] seen = new boolean[n + 1]; // seen[v] = true once v is encountered

        for (int i = 1; i <= n; i++) {
            int v = inputL[i];

            // Check range
            if (v < 1 || v > n) {
                System.out.println("   [Error] Value " + v + " is out of range [1.." + n + "].");
                return false;
            }
            // Check duplicate
            if (seen[v]) {
                System.out.println("   [Error] Duplicate value " + v + " found.");
                return false;
            }
            seen[v] = true;
        }
        return true;
    }

    // ================================================================
    //  Run one complete test case end-to-end
    // ================================================================
    static void runTestCase(int n, int[] rawL, String label) {
        System.out.println();
        System.out.println("══════════════════════════════════════════════════");
        System.out.println("  Test: " + label);
        System.out.println("══════════════════════════════════════════════════");

        // --- Build S = 1, 2, ..., n  (1-indexed; index 0 unused) ---
        int[] S = new int[n + 1];
        for (int i = 1; i <= n; i++) S[i] = i;

        // --- Copy rawL into 1-indexed array L ---
        int[] L = new int[n + 1];
        for (int i = 1; i <= n; i++) L[i] = rawL[i - 1];

        // --- Display inputs ---
        System.out.print("  S (source board) : ");
        for (int i = 1; i <= n; i++) System.out.print(S[i] + " ");
        System.out.println();

        System.out.print("  L (LED board)    : ");
        for (int i = 1; i <= n; i++) System.out.print(L[i] + " ");
        System.out.println();

        // --- Validate input ---
        if (!isValidPermutation(L, n)) {
            System.out.println("  Invalid permutation — skipping this test case.");
            return;
        }

        // --- Step 4: Fill DP table ---
        computeLCS(S, L, n);

        // --- Output 1: Maximum ---
        System.out.println();
        System.out.println("1. Maximum LEDs lighted: " + c[n][n]);

        // --- Output 2: DP table ---
        printDPTable(S, L, n);

        // --- Step 5: Reconstruct solution ---
        int[] result = new int[n]; // at most n LEDs in the answer
        int count = reconstruct(S, n, n, result, 0);

        // --- Output 3: Which LEDs ---
        System.out.println();
        System.out.print("3. LEDs in optimal connection (LCS): ");
        for (int i = 0; i < count; i++) System.out.print(result[i] + " ");
        System.out.println();

        // --- Output 4: Visual summary ---
        System.out.println();
        System.out.println("4. Visual summary");
        System.out.println("   Position in L :  Connected LEDs are marked with [*]");
        for (int j = 1; j <= n; j++) {
            boolean inLCS = false;
            for (int k = 0; k < count; k++) {
                if (result[k] == L[j]) { inLCS = true; break; }
            }
            if (inLCS)
                System.out.printf("   L[%d] = %2d  [*] <---> S[%d] = %2d%n", j, L[j], L[j], L[j]);
            else
                System.out.printf("   L[%d] = %2d  [ ]%n", j, L[j]);
        }
        System.out.println("   (* = wire connected, [ ] = not connected)");
        System.out.println("   Total wires lit: " + count);
    }

    // ================================================================
    //  main — predefined test cases + interactive mode
    // ================================================================
    public static void main(String[] args) {

        System.out.println("╔══════════════════════════════════════════════════╗");
        System.out.println("║         MAX LED LIGHTING  —  DP Solution         ║");
        System.out.println("║  Algorithm: Longest Common Subsequence (LCS)     ║");
        System.out.println("║  Time O(n²)   |   Space O(n²)                    ║");
        System.out.println("╚══════════════════════════════════════════════════╝");

        // ----------------------------------------------------------------
        //  Predefined test cases
        // ----------------------------------------------------------------

        // Test 1: Example straight from the problem statement
        runTestCase(6,
                new int[]{2, 6, 3, 5, 4, 1},
                "Problem example  n=6  L=[2,6,3,5,4,1]  (expected: 3)");

        // Test 2: L is already in sorted order — all LEDs can be connected
        runTestCase(4,
                new int[]{1, 2, 3, 4},
                "Sorted order  n=4  L=[1,2,3,4]  (expected: 4)");

        // Test 3: L is in reverse order — only 1 LED can be connected
        runTestCase(4,
                new int[]{4, 3, 2, 1},
                "Reverse order  n=4  L=[4,3,2,1]  (expected: 1)");

        // Test 4: Single LED
        runTestCase(1,
                new int[]{1},
                "Single LED  n=1  L=[1]  (expected: 1)");

        // Test 5: Mixed permutation
        runTestCase(5,
                new int[]{3, 1, 4, 2, 5},
                "Mixed  n=5  L=[3,1,4,2,5]  (expected: 3)");

        // Test 6: Larger case — LCS = 1,2,5,7,9 => length 5
        runTestCase(9,
                new int[]{4, 1, 6, 2, 3, 8, 5, 7, 9},
                "Larger case  n=9  L=[4,1,6,2,3,8,5,7,9]  (expected: 5)");

        // Test 7: Deliberately bad input — duplicate (should be caught)
        System.out.println();
        System.out.println("══════════════════════════════════════════════════");
        System.out.println("  Test: Validation — duplicate value");
        System.out.println("══════════════════════════════════════════════════");
        int nBad = 4;
        int[] badL = new int[nBad + 1];
        int[] badRaw = {1, 2, 2, 4}; // duplicate '2'
        for (int i = 1; i <= nBad; i++) badL[i] = badRaw[i - 1];
        System.out.print("  L (bad input) : ");
        for (int i = 1; i <= nBad; i++) System.out.print(badL[i] + " ");
        System.out.println();
        if (!isValidPermutation(badL, nBad)) {
            System.out.println("  Duplicate caught successfully.");
        }

        // Test 8: Out-of-range value (should be caught)
        System.out.println();
        System.out.println("══════════════════════════════════════════════════");
        System.out.println("  Test: Validation — out-of-range value");
        System.out.println("══════════════════════════════════════════════════");
        int[] badRaw2 = {1, 2, 7, 4}; // '7' is out of range for n=4
        int[] badL2 = new int[nBad + 1];
        for (int i = 1; i <= nBad; i++) badL2[i] = badRaw2[i - 1];
        System.out.print("  L (bad input) : ");
        for (int i = 1; i <= nBad; i++) System.out.print(badL2[i] + " ");
        System.out.println();
        if (!isValidPermutation(badL2, nBad)) {
            System.out.println("  Out-of-range value caught successfully.");
        }

        // ----------------------------------------------------------------
        //  Interactive mode
        // ----------------------------------------------------------------
        System.out.println();
        System.out.println("╔══════════════════════════════════════════════════╗");
        System.out.println("║                 INTERACTIVE MODE                 ║");
        System.out.println("╚══════════════════════════════════════════════════╝");

        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println();
            System.out.print("Enter n (1–100), or 0 to quit: ");

            // Guard against non-integer input
            if (!scanner.hasNextInt()) {
                System.out.println("[Error] Please enter a whole number.");
                scanner.next(); // discard bad token
                continue;
            }

            int n = scanner.nextInt();

            if (n == 0) {
                System.out.println("Goodbye!");
                break;
            }

            if (n < 1 || n > 100) {
                System.out.println("[Error] n must be between 1 and 100.");
                continue;
            }

            System.out.println("Enter " + n + " numbers — a permutation of 1 to " + n + ":");

            int[] rawL = new int[n];
            boolean ok = true;
            for (int i = 0; i < n; i++) {
                if (!scanner.hasNextInt()) {
                    System.out.println("[Error] Expected an integer.");
                    scanner.next();
                    ok = false;
                    break;
                }
                rawL[i] = scanner.nextInt();
            }

            if (ok) {
                runTestCase(n, rawL, "User input");
            }
        }

        scanner.close();
    }
}
