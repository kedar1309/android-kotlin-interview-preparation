/*


Difficulty: Medium

Question: Given a list of words, group words that contain the same characters in a different order.

Sample input:
["eat", "tea", "tan", "ate", "nat", "bat"]


Sample output:
[[eat, tea, ate], [tan, nat], [bat]]

 */

fun groupAnagrams(words: List<String>): List<List<String>> {
    val groups = mutableMapOf<String, MutableList<String>>()

    for (word in words) {
        val key = word.toCharArray().sorted().joinToString("")

        groups.getOrPut(key) {
            mutableListOf()
        }.add(word)
    }

    return groups.values.toList()
}

fun main() {
    val words = listOf("eat", "tea", "tan", "ate", "nat", "bat")

    println(groupAnagrams(words))
}