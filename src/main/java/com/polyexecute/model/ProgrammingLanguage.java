package com.polyexecute.model;

import java.util.List;

/**
 * Supported programming languages with default starter templates,
 * file extensions, and curated sample programs.
 */
public enum ProgrammingLanguage {

    C(
            "c",
            "C (GCC)",
            ".c",
            "text/x-csrc",
            true,
            """
            #include <stdio.h>

            int main(void) {
                char name[64];
                printf("Welcome to Poly Execute (C)!\\n");
                if (fgets(name, sizeof(name), stdin) != NULL) {
                    printf("Hello, %s", name);
                } else {
                    printf("Tip: Provide stdin input in the Input box!\\n");
                }
                return 0;
            }
            """,
            List.of(
                    new SampleProgram("Hello & Stdin", """
                            #include <stdio.h>

                            int main(void) {
                                int a, b;
                                if (scanf("%d %d", &a, &b) == 2) {
                                    printf("Sum = %d\\n", a + b);
                                } else {
                                    printf("Hello from Poly Execute C Compiler!\\n");
                                }
                                return 0;
                            }
                            """, "15 27"),
                    new SampleProgram("Factorial & Fibonacci", """
                            #include <stdio.h>

                            long long factorial(int n) {
                                return (n <= 1) ? 1 : n * factorial(n - 1);
                            }

                            int main(void) {
                                int n = 6;
                                scanf("%d", &n);
                                printf("Factorial(%d) = %lld\\n", n, factorial(n));
                                int a = 0, b = 1;
                                printf("Fibonacci(%d): ", n);
                                for (int i = 0; i < n; i++) {
                                    printf("%d ", a);
                                    int next = a + b;
                                    a = b;
                                    b = next;
                                }
                                printf("\\n");
                                return 0;
                            }
                            """, "7")
            )
    ),
    CPP(
            "cpp",
            "C++ (G++ 17)",
            ".cpp",
            "text/x-c++src",
            true,
            """
            #include <iostream>
            #include <string>

            int main() {
                std::ios::sync_with_stdio(false);
                std::cin.tie(nullptr);

                std::cout << "Welcome to Poly Execute (C++17)!\\n";
                std::string name;
                if (std::getline(std::cin, name) && !name.empty()) {
                    std::cout << "Hello, " << name << "!\\n";
                } else {
                    std::cout << "Ready to compile and run modern C++!\\n";
                }
                return 0;
            }
            """,
            List.of(
                    new SampleProgram("Vector Sort & Stdin", """
                            #include <algorithm>
                            #include <iostream>
                            #include <vector>

                            int main() {
                                int n;
                                if (!(std::cin >> n)) {
                                    std::vector<int> nums = {42, 7, 19, 3, 28};
                                    std::sort(nums.begin(), nums.end());
                                    std::cout << "Sorted default array: ";
                                    for (int x : nums) std::cout << x << " ";
                                    std::cout << "\\n";
                                    return 0;
                                }
                                std::vector<int> arr(n);
                                for (int i = 0; i < n; i++) std::cin >> arr[i];
                                std::sort(arr.begin(), arr.end());
                                std::cout << "Sorted: ";
                                for (int x : arr) std::cout << x << " ";
                                std::cout << "\\n";
                                return 0;
                            }
                            """, "5\n42 7 19 3 28"),
                    new SampleProgram("Prime Checker", """
                            #include <iostream>
                            #include <cmath>

                            bool isPrime(int n) {
                                if (n < 2) return false;
                                for (int i = 2; i * i <= n; i++) {
                                    if (n % i == 0) return false;
                                }
                                return true;
                            }

                            int main() {
                                int limit = 30;
                                std::cin >> limit;
                                std::cout << "Primes up to " << limit << ": ";
                                for (int i = 2; i <= limit; i++) {
                                    if (isPrime(i)) std::cout << i << " ";
                                }
                                std::cout << "\\n";
                                return 0;
                            }
                            """, "30")
            )
    ),
    JAVA(
            "java",
            "Java (OpenJDK)",
            ".java",
            "text/x-java",
            true,
            """
            import java.util.Scanner;

            public class Main {
                public static void main(String[] args) {
                    System.out.println("Welcome to Poly Execute (Java)!");
                    Scanner scanner = new Scanner(System.in);
                    if (scanner.hasNextLine()) {
                        String line = scanner.nextLine();
                        System.out.println("Hello, " + line + "!");
                    } else {
                        System.out.println("Java runtime executed cleanly.");
                    }
                }
            }
            """,
            List.of(
                    new SampleProgram("Streams & Stdin", """
                            import java.util.Arrays;
                            import java.util.Scanner;

                            public class Main {
                                public static void main(String[] args) {
                                    Scanner sc = new Scanner(System.in);
                                    String input = sc.hasNextLine() ? sc.nextLine() : "10 20 30 40 50";
                                    int sum = Arrays.stream(input.trim().split("\\\\s+"))
                                            .mapToInt(Integer::parseInt)
                                            .sum();
                                    System.out.println("Numbers: " + input);
                                    System.out.println("Sum = " + sum);
                                }
                            }
                            """, "10 25 35 50"),
                    new SampleProgram("Palindrome Checker", """
                            import java.util.Scanner;

                            public class Main {
                                public static void main(String[] args) {
                                    Scanner sc = new Scanner(System.in);
                                    String text = sc.hasNextLine() ? sc.nextLine().trim() : "racecar";
                                    String cleaned = text.replaceAll("[^a-zA-Z0-9]", "").toLowerCase();
                                    String reversed = new StringBuilder(cleaned).reverse().toString();
                                    System.out.println("Input: " + text);
                                    System.out.println("Is Palindrome? " + cleaned.equals(reversed));
                                }
                            }
                            """, "A man a plan a canal Panama")
            )
    ),
    PYTHON(
            "python",
            "Python 3",
            ".py",
            "python",
            false,
            """
            import sys

            def main():
                print("Welcome to Poly Execute (Python 3)!")
                data = sys.stdin.read().strip()
                if data:
                    print(f"Received input: {data}")
                else:
                    squares = [x * x for x in range(1, 6)]
                    print("Squares:", squares)

            if __name__ == "__main__":
                main()
            """,
            List.of(
                    new SampleProgram("Word Frequency", """
                            import sys
                            from collections import Counter

                            text = sys.stdin.read().strip() or "poly execute java python c cpp javascript python java"
                            counts = Counter(text.lower().split())
                            print("Word Frequencies:")
                            for word, freq in counts.most_common():
                                print(f"  {word}: {freq}")
                            """, "poly execute java python c cpp javascript python java"),
                    new SampleProgram("Matrix Transpose", """
                            matrix = [
                                [1, 2, 3],
                                [4, 5, 6],
                                [7, 8, 9]
                            ]
                            transpose = [[row[i] for row in matrix] for i in range(len(matrix[0]))]
                            print("Original:", matrix)
                            print("Transpose:", transpose)
                            """, "")
            )
    ),
    JAVASCRIPT(
            "javascript",
            "JavaScript (Node.js)",
            ".js",
            "javascript",
            false,
            """
            const fs = require("fs");

            console.log("Welcome to Poly Execute (Node.js)!");
            const input = fs.readFileSync(0, "utf8").trim();
            if (input) {
                console.log(`Hello, ${input}!`);
            } else {
                const nums = [1, 2, 3, 4, 5];
                console.log("Doubled:", nums.map(n => n * 2));
            }
            """,
            List.of(
                    new SampleProgram("JSON Stats & Stdin", """
                            const fs = require("fs");

                            const raw = fs.readFileSync(0, "utf8").trim() || "12 45 7 89 23";
                            const nums = raw.split(/\\s+/).map(Number).filter(n => !Number.isNaN(n));
                            const sum = nums.reduce((acc, v) => acc + v, 0);
                            const avg = nums.length ? (sum / nums.length).toFixed(2) : 0;

                            console.log(JSON.stringify({
                                count: nums.length,
                                min: Math.min(...nums),
                                max: Math.max(...nums),
                                sum,
                                average: Number(avg)
                            }, null, 2));
                            """, "12 45 7 89 23"),
                    new SampleProgram("Binary Search", """
                            function binarySearch(arr, target) {
                                let lo = 0, hi = arr.length - 1;
                                while (lo <= hi) {
                                    const mid = Math.floor((lo + hi) / 2);
                                    if (arr[mid] === target) return mid;
                                    if (arr[mid] < target) lo = mid + 1;
                                    else hi = mid - 1;
                                }
                                return -1;
                            }

                            const sorted = [3, 9, 14, 21, 35, 48, 62];
                            const target = 21;
                            console.log("Array:", sorted.join(", "));
                            console.log(`Index of ${target}:`, binarySearch(sorted, target));
                            """, "")
            )
    );

    private final String id;
    private final String displayName;
    private final String extension;
    private final String editorMode;
    private final boolean compiled;
    private final String defaultTemplate;
    private final List<SampleProgram> samples;

    ProgrammingLanguage(
            String id,
            String displayName,
            String extension,
            String editorMode,
            boolean compiled,
            String defaultTemplate,
            List<SampleProgram> samples) {
        this.id = id;
        this.displayName = displayName;
        this.extension = extension;
        this.editorMode = editorMode;
        this.compiled = compiled;
        this.defaultTemplate = defaultTemplate;
        this.samples = samples;
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getExtension() {
        return extension;
    }

    public String getEditorMode() {
        return editorMode;
    }

    public boolean isCompiled() {
        return compiled;
    }

    public String getDefaultTemplate() {
        return defaultTemplate;
    }

    public List<SampleProgram> getSamples() {
        return samples;
    }

    public record SampleProgram(String title, String code, String sampleInput) {
    }
}
