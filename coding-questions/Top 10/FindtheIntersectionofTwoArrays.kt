/*


Question: Given two arrays, return the distinct elements present in both arrays.

Sample input:
Array 1: [1, 2, 2, 3, 4]
Array 2: [2, 2, 4, 5]


Sample output:
[2, 4]

 */

fun intersection(
    nums1: IntArray,
    nums2: IntArray
): List<Int> {

    val set1 = nums1.toSet()
    val result = mutableSetOf<Int>()

    for (num in nums2) {
        if (num in set1) {
            result.add(num)
        }
    }

    return result.toList()
}

fun main() {
    println(
        intersection(
            intArrayOf(1, 2, 2, 3, 4),
            intArrayOf(2, 2, 4, 5)
        )
    )
}