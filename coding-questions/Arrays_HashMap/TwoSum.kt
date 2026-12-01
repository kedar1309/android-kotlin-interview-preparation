/**
 * Problem: Two Sum
 * LeetCode: https://leetcode.com/problems/two-sum/
 *
 * Approach:
 * Use HashMap to store previously visited numbers.
 *
 * Time Complexity: O(n)
 * Space Complexity: O(n)
 */

class Solution {
    fun twoSum(nums: IntArray, target: Int): IntArray {
        val map = HashMap<Int, Int>()

        for (i in nums.indices) {
            val complement = target - nums[i]

            if (map.containsKey(complement)) {
                return intArrayOf(map[complement]!!, i)
            }

            map[nums[i]] = i
        }

        return intArrayOf()
    }
}