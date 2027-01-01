/*


Difficulty: Easy

Question: Given an integer array, find all elements that appear more than once.

Sample input:
[1, 2, 3, 2, 4, 5, 1]


Sample output:
[1, 2]

 */

fun findDuplicates(nums: IntArray): List<Int> {
    val seen = mutableSetOf<Int>()
    val duplicates = mutableSetOf<Int>()

    for (num in nums) {
        if (!seen.add(num)) {
            duplicates.add(num)
        }
    }

    return duplicates.toList()
}

fun main() {
    println(findDuplicates(intArrayOf(1, 2, 3, 2, 4, 5, 1)))
}