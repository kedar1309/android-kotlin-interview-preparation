```kotlin
/**
 * Problem: Group Anagrams
 * LeetCode: https://leetcode.com/problems/group-anagrams/
 *
 * Difficulty: Medium
 *
 * Problem Statement:
 * Given an array of strings, group the anagrams together.
 * You can return the answer in any order.
 *
 * Example:
 * Input:  ["eat", "tea", "tan", "ate", "nat", "bat"]
 * Output: [["eat", "tea", "ate"], ["tan", "nat"], ["bat"]]
 *
 * Approach:
 * Use a HashMap where:
 * - Key   = Sorted characters of the string
 * - Value = List of strings having the same sorted characters
 *
 * 1. Iterate through each string.
 * 2. Sort its characters to generate a unique key.
 * 3. Add the original string to the corresponding HashMap entry.
 * 4. Return all grouped values.
 *
 * Time Complexity: O(n * k log k)
 * Space Complexity: O(n * k)
 *
 * n = Number of strings
 * k = Maximum length of a string
 */

class Solution {

    fun groupAnagrams(strs: Array<String>): List<List<String>> {

        val map = HashMap<String, MutableList<String>>()

        for (str in strs) {

            // Sort characters to create an anagram key
            val key = str.toCharArray().sorted().joinToString("")

            // Group strings with the same key
            map.getOrPut(key) { mutableListOf() }.add(str)
        }

        return map.values.toList()
    }
}
