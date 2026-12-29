#include <algorithm>
#include <iostream>
#include <vector>

int main() {
    int n;
    std::cout << "=== Poly Execute C++17 Sample ===\n";
    if (!(std::cin >> n)) {
        std::vector<int> nums = {42, 7, 19, 3, 28};
        std::sort(nums.begin(), nums.end());
        std::cout << "Sorted default vector: ";
        for (int x : nums) std::cout << x << " ";
        std::cout << "\n";
        return 0;
    }

    std::vector<int> arr(n);
    for (int i = 0; i < n; ++i) std::cin >> arr[i];
    std::sort(arr.begin(), arr.end());
    std::cout << "Sorted values: ";
    for (int x : arr) std::cout << x << " ";
    std::cout << "\n";
    return 0;
}
