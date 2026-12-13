/*


Difficulty: Easy

Question: Given a list, remove duplicate elements while maintaining their original order.

Sample input:
[1, 2, 2, 3, 4, 3, 5]


Sample output:
[1, 2, 3, 4, 5]

 */

fun removeDuplicates(nums: List<Int>): List<Int> {
    val result = mutableListOf<Int>()
    val seen = mutableSetOf<Int>()

    for (num in nums) {
        if (seen.add(num)) {
            result.add(num)
        }
    }

    return result
}

fun main() {
    println(removeDuplicates(listOf(1, 2, 2, 3, 4, 3, 5)))
}