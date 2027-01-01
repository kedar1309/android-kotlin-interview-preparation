/*

nums = [0, 1, 0, 3, 12] > [1, 3, 12, 0, 0]
nums = [0, 0, 1] > [1, 0, 0]

 */

fun moveZeroes(nums: IntArray) {
    var left = 0

    for (right in nums.indices) {
        if (nums[right] != 0) {
            val temp = nums[left]
            nums[left] = nums[right]
            nums[right] = temp

            left++
        }
    }
}