```kotlin
/**
 * Problem: Contains Duplicate
 * LeetCode: https://leetcode.com/problems/contains-duplicate/
 *
 * Difficulty: Easy
 *
 * Problem Statement:
 * Given an integer array nums, return true if any value appears
 * at least twice in the array. Return false if every element is distinct.
 *
 * Approach:
 * Use a HashSet to track elements we've already visited.
 *
 * 1. Iterate through the array.
 * 2. Try adding each element to the HashSet.
 * 3. If add() returns false, the element already exists.
 * 4. Return true if a duplicate is found.
 * 5. If the loop completes, return false.
 *
 * Time Complexity: O(n)
 * Space Complexity: O(n)
 */

class Solution {

    fun containsDuplicate(nums: IntArray): Boolean {

        val seen = HashSet<Int>()

        for (num in nums) {

            // add() returns false if the element already exists
            if (!seen.add(num)) {
                return true
            }
        }

        return false
    }
}
```