#include <stdio.h>

int main(void) {
    int a, b;
    printf("=== Poly Execute C Sample ===\n");
    if (scanf("%d %d", &a, &b) == 2) {
        printf("Sum: %d + %d = %d\n", a, b, a + b);
        printf("Product: %d * %d = %d\n", a, b, a * b);
    } else {
        printf("Provide two integers on stdin (e.g., 12 8)\n");
    }
    return 0;
}
