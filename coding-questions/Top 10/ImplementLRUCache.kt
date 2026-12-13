/*


Difficulty: Medium–Hard

Question: Implement an LRU (Least Recently Used) Cache with a fixed capacity.

When the cache reaches its capacity, remove the least recently used entry.

Support:
- get(key) – Return the value if the key exists; otherwise return -1.
- put(key, value) – Insert or update a key.
- Both operations should run in O(1) average time.
Sample input:
put(1, 10)
put(2, 20)
get(1)
put(3, 30)
get(2)
get(3)


Sample output:
10
-1
30


Explanation: After accessing key 1, key 2 becomes least recently used. Inserting key 3 evicts key 2.

 */

class LRUCache(private val capacity: Int) {

    private val cache = object :
        LinkedHashMap<Int, Int>(
            capacity.coerceAtLeast(1),
            0.75f,
            true
        ) {

        override fun removeEldestEntry(
            eldest: MutableMap.MutableEntry<Int, Int>?
        ): Boolean {
            return size > capacity
        }
    }

    fun get(key: Int): Int {
        return cache[key] ?: -1
    }

    fun put(key: Int, value: Int) {
        if (capacity <= 0) return

        cache[key] = value
    }
}

fun main() {
    val cache = LRUCache(2)

    cache.put(1, 10)
    cache.put(2, 20)

    println(cache.get(1))

    cache.put(3, 30)

    println(cache.get(2))
    println(cache.get(3))
}