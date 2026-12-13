/*


1. Reverse a String Without Using reversed()
Difficulty: Easy

Question: Given a string, reverse it without using the built-in reversed() function.

Sample input:
Android


Sample output:
diordnA
 */

fun reverseString(input: String): String {
    val result = StringBuilder()

    for (i in input.length - 1 downTo 0) {
        result.append(input[i])
    }

    return result.toString()
}

fun main() {
    println(reverseString("Android"))
}