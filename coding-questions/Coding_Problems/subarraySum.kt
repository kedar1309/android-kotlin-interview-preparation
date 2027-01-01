import java.util.*

/*
 *
Input: nums = [1, 1, 1], k = 2
Output: 2

Input: nums = [1, 2, 3], k = 3
Output: 2

Input: nums = [1, -1, 0], k = 0
Output: 3
 */

fun main()  {
    var res = subarraySum(intArrayOf(1, 1, 1), 2)
    println("res = $res")
}


fun subarraySum(nums: IntArray, k: Int): Int{
    var left = 0
    var sum = nums[0]
    var res = 0
    for(right in 1..nums.size -1){
        sum = sum + nums[right]
        when {
            sum > k -> {
                sum = sum - nums[left]
                left++
            }
            sum == k -> {
                var window = right -left +1
                res = maxOf(res, window)
            } else -> {

        }
        }

    }

    return res

}