package com.mindsilence.game.feature.game // Level length and full-attempt seconds.

/** Seconds for [level]: 5, 8, then each next length is the sum of the two before. Level ≤ 0 is 0. */
fun durationForLevel(level: Int): Int = durationForFibonacciLevel(level) // Both MVI screens share this schedule.

/** Seconds for Fibonacci [level]: 5, 8, then each next length is the sum of the two before. Level ≤ 0 is 0. */
fun durationForFibonacciLevel(level: Int): Int { // 5, 8, 13, 21, 34, … No max level.
    if (level <= 0) return 0 // Idle uses 0.
    if (level == 1) return 5 // First Fibonacci period.
    if (level == 2) return 8 // Second Fibonacci period.

    var previous = 5 // Length of level 1 while walking forward.
    var current = 8 // Length of level 2 while walking forward.
    for (currentLevel in 3..level) { // Next length is the sum of the two before it.
        val next = previous + current // 5+8=13, 8+13=21, …
        previous = current // Shift the window.
        current = next // This level's length.
    } // End for.
    return current // Length of the requested Fibonacci level.
} // End durationForFibonacciLevel.

/** Seconds for [level] on either MVI training screen. */
fun durationForTrainingLevel(level: Int, fibonacci: Boolean): Int = // GameUiState and Thought totals share this.
    durationForFibonacciLevel(level) // Both screens use 5, 8, 13, 21, 34, …

/** Full attempt length: sum of completed levels plus elapsed seconds on the current one. */
fun totalSessionSeconds( // Used when recording Thought.
    level: Int, // Level at Thought.
    elapsedSecAtLevel: Int, // Seconds already spent on that level.
    fibonacci: Boolean = false, // Kept for callers; both screens use the same lengths.
): Int { // Start totalSessionSeconds.
    if (level <= 0) return 0 // No session.

    var total = elapsedSecAtLevel // Time already spent on the current level.
    for (currentLevel in 1 until level) { // Add every fully finished level.
        total += durationForTrainingLevel(currentLevel, fibonacci) // Shared 5, 8, 13, 21, 34, … lengths.
    } // End for.
    return total // Persist this as the attempt length.
} // End totalSessionSeconds.
