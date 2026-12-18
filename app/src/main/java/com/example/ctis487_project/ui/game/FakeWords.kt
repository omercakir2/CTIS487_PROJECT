package com.example.ctis487_project.ui.game

import com.example.ctis487_project.data.model.Word

/**
 * Temporary hardcoded word list so the game can be built before
 * Retrofit (WordRepository) is ready. Replace with the repository later.
 */
object FakeWords {

    val list = listOf(
        Word(1, "Happy", "Feeling or showing pleasure",
            listOf("Glad", "Joyful", "Cheerful"),
            listOf("Glad", "Angry", "Tired", "Cold"), "Glad", "easy"),
        Word(2, "Big", "Of considerable size",
            listOf("Large", "Huge", "Enormous"),
            listOf("Tiny", "Large", "Weak", "Slow"), "Large", "easy"),
        Word(3, "Fast", "Moving at high speed",
            listOf("Quick", "Rapid", "Swift"),
            listOf("Quick", "Late", "Heavy", "Quiet"), "Quick", "easy"),
        Word(4, "Smart", "Having or showing intelligence",
            listOf("Clever", "Bright", "Intelligent"),
            listOf("Lazy", "Clever", "Rude", "Shy"), "Clever", "easy"),
        Word(5, "Begin", "To start doing something",
            listOf("Start", "Commence", "Launch"),
            listOf("Finish", "Stop", "Start", "Break"), "Start", "easy"),
        Word(6, "Brave", "Ready to face danger or pain",
            listOf("Courageous", "Bold", "Fearless"),
            listOf("Scared", "Courageous", "Gentle", "Calm"), "Courageous", "medium"),
        Word(7, "Ancient", "Belonging to the very distant past",
            listOf("Old", "Antique", "Archaic"),
            listOf("Modern", "Fresh", "Old", "Young"), "Old", "medium"),
        Word(8, "Silent", "Not making any sound",
            listOf("Quiet", "Mute", "Still"),
            listOf("Loud", "Quiet", "Busy", "Bright"), "Quiet", "medium"),
        Word(9, "Wealthy", "Having a lot of money",
            listOf("Rich", "Affluent", "Prosperous"),
            listOf("Poor", "Rich", "Kind", "Honest"), "Rich", "medium"),
        Word(10, "Fragile", "Easily broken or damaged",
            listOf("Delicate", "Brittle", "Weak"),
            listOf("Strong", "Solid", "Delicate", "Rough"), "Delicate", "hard"),
        Word(11, "Abundant", "Existing in large quantities",
            listOf("Plentiful", "Ample", "Copious"),
            listOf("Scarce", "Plentiful", "Empty", "Rare"), "Plentiful", "hard"),
        Word(12, "Diligent", "Showing care and effort in work",
            listOf("Hardworking", "Industrious", "Careful"),
            listOf("Careless", "Idle", "Hardworking", "Sleepy"), "Hardworking", "hard")
    )
}
