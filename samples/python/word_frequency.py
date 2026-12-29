import sys
from collections import Counter

print("=== Poly Execute Python 3 Sample ===")
text = sys.stdin.read().strip() or "poly execute java python c cpp javascript python java"
counts = Counter(text.lower().split())
for word, freq in counts.most_common():
    print(f"{word}: {freq}")
