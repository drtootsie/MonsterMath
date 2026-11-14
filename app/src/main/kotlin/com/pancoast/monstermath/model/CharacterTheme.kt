package com.pancoast.monstermath.model

enum class CharacterTheme(
    val id: String,
    val displayName: String,
    val emoji: String,
    val tagline: String,
    val cheerGreeting: String,
    val victoryPhrase: String
) {
    DOG_MAN(
        id = "dog_man",
        displayName = "Dog Man & Bark Knight",
        emoji = "🐶",
        tagline = "Supa Buddies Unite!",
        cheerGreeting = "Woof! Supa Buddy Dog Man is here!",
        victoryPhrase = "Supa Buddies save the day! High paw!"
    ),
    NUMBERBLOCKS(
        id = "numberblocks",
        displayName = "Numberblocks",
        emoji = "🟥",
        tagline = "Numberblock Land!",
        cheerGreeting = "I am One! Whole wide world! Let's count!",
        victoryPhrase = "Numberblock power! Ten out of ten!"
    ),
    ALPHABLOCKS(
        id = "alphablocks",
        displayName = "Alphablocks",
        emoji = "🔤",
        tagline = "Word Magic!",
        cheerGreeting = "A-L-P-H-A-B-L-O-C-K-S! Ready for word magic?",
        victoryPhrase = "Word magic unlocked! You did it!"
    ),
    COLORBLOCKS(
        id = "colorblocks",
        displayName = "Colorblocks",
        emoji = "🎨",
        tagline = "Color Mixing Adventures!",
        cheerGreeting = "Let's mix some magical colors!",
        victoryPhrase = "Brilliant colors! What a masterpiece!"
    ),
    MONSTER(
        id = "monster",
        displayName = "Number Monster",
        emoji = "👾",
        tagline = "Hungry for Math Snacks!",
        cheerGreeting = "I'm hungry! Feed me a math snack!",
        victoryPhrase = "OM NOM NOM! Delicious math!"
    );

    companion object {
        fun fromId(id: String?): CharacterTheme {
            return entries.find { it.id == id } ?: DOG_MAN
        }
    }
}
