/*

prices = [7, 1, 5, 3, 6, 4]

Output:
5
Explanation:
- Buy on day 2 at price 1
- Sell on day 5 at price 6
- Profit = 6 - 1 = 5

 */


fun maxProfit(prices: IntArray): Int {
    var minPrice = Int.MAX_VALUE
    var maxProfit = 0

    for (price in prices) {
        minPrice = minOf(minPrice, price)

        val profit = price - minPrice

        maxProfit = maxOf(maxProfit, profit)
    }

    return maxProfit
}