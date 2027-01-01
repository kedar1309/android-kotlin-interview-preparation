/*


Difficulty: Medium

Question: Given a string, find the first character that appears only once.

Sample input:
swiss


Sample output:
w

 */

fun firstNonRepeatingChar(input: String): Char? {
    val frequency = mutableMapOf<Char, Int>()

    for (char in input) {
        frequency[char] = frequency.getOrDefault(char, 0) + 1
    }

    for (char in input) {
        if (frequency[char] == 1) {
            return char
        }
    }

    return null
}

fun main() {
    println(firstNonRepeatingChar("swiss"))
}