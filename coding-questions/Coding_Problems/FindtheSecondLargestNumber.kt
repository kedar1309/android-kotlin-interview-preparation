/*


Question: Find the second-largest distinct number in an integer array without sorting.

Sample input:
[10, 5, 20, 8, 20, 15]


Sample output:
15

 */

import java.util.*

fun secondLargest(numbers: IntArray, k : Int): Int{
    val maxHeap = PriorityQueue<Int>(compareByDescending { it })
    for(n in numbers){
        maxHeap.add(n)
    }
    var count = 0
    var res = 0
    while(!maxHeap.isEmpty()){
        var pop = maxHeap.remove()
        if(count+1 == k){
            res = pop
            break
        }
        println("pop = $pop")
        count++
    }
    println("secondLargest = $res")
    return res
}

fun secondLargest(nums: IntArray): Int? {
    var largest = Int.MIN_VALUE
    var secondLargest = Int.MIN_VALUE

    for (num in nums) {
        if (num > largest) {
            secondLargest = largest
            largest = num
        } else if (num < largest && num > secondLargest) {
            secondLargest = num
        }
    }

    return if (secondLargest == Int.MIN_VALUE) {
        null
    } else {
        secondLargest
    }
}

fun main() {
    println(secondLargest(intArrayOf(10, 5, 20, 8, 20, 15)))
}


fun secondLargestSafe(nums: IntArray): Int? {
    var largest: Int? = null
    var second: Int? = null

    for (num in nums) {
        when {
            largest == null || num > largest!! -> {
                second = largest
                largest = num
            }
            num < largest!! && (second == null || num > second!!) -> {
                second = num
            }
        }
    }

    return second
}