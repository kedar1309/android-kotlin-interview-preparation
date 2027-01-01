/*
An index is an equilibrium index if the sum of elements to its left equals the sum of elements to its right.
The element at the index itself is excluded.
[1, 3, 5, 2, 2] → 2
[1, 2, 3]       → -1
[0, 0, 0]       → 0
 */

fun equilibriumIndex(nums: IntArray): Int {
    var totalSum = 0
    var leftSum = 0

    for (num in nums) {
        totalSum += num
    }

    for (i in nums.indices) {
        val rightSum = totalSum - leftSum - nums[i]

        if (leftSum == rightSum) {
            return i
        }

        leftSum += nums[i]
    }

    return -1
}

fun main() {
    println(equilibriumIndex(intArrayOf(1, 3, 5, 2, 2))) // 2
    println(equilibriumIndex(intArrayOf(1, 2, 3)))       // -1
    println(equilibriumIndex(intArrayOf(0, 0, 0)))       // 0
}