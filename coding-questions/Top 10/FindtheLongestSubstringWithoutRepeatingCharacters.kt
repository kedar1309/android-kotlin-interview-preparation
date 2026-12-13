/*


Difficulty: Medium

Question: Given a string, find the length of the longest substring that contains no repeating characters.

Sample input:
abcabcbb


Sample output:
3

 */

fun longestSubstring(input: String): Int {

    val seen = mutableMapOf<Char, Int>()

    var left = 0
    var maxLength = 0

    for (right in input.indices) {

        val char = input[right]

        if (seen.containsKey(char) &&
            seen[char]!! >= left
        ) {
            left = seen[char]!! + 1
        }

        seen[char] = right

        maxLength = maxOf(
            maxLength,
            right - left + 1
        )
    }

    return maxLength
}

fun main() {
    println(longestSubstring("abcabcbb"))
}