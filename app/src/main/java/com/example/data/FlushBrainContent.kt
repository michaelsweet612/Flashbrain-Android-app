package com.example.data

enum class WisdomCategory(val label: String) {
    ALL("All"),
    SAVED("Saved"),
    BRAIN_MELTER("Brain Melters"),
    REAL_FACT("Real Facts"),
    BAD_RIDDLE("Bad Riddles"),
}

enum class ReminderFrequency(
    val id: String,
    val label: String,
    val detail: String,
) {
    EVERY_2_HOURS("2h", "Every 2h", "Frequent giggle check-ins"),
    EVERY_4_HOURS("4h", "Every 4h", "Balanced throne reminders"),
    DAILY_MORNING("morning", "9:00 AM", "Daily morning throne briefing"),
    DAILY_EVENING("evening", "8:00 PM", "Evening brain-drain unwind");

    companion object {
        fun fromId(id: String?): ReminderFrequency {
            return entries.firstOrNull { it.id == id } ?: EVERY_4_HOURS
        }
    }
}

data class LevelProgress(
    val level: Int,
    val title: String,
    val perk: String,
    val totalXp: Int,
    val xpIntoLevel: Int,
    val xpRequiredForNext: Int,
) {
    val progressFraction: Float
        get() = if (xpRequiredForNext <= 0) 1f else (xpIntoLevel.toFloat() / xpRequiredForNext.toFloat()).coerceIn(0f, 1f)
}

data class ToiletWisdom(
    val id: String,
    val category: WisdomCategory,
    val prompt: String,
    val punchline: String? = null,
    val stupidityScore: Int,
)

enum class QuizPack(
    val id: String,
    val title: String,
    val tagline: String,
    val badge: String,
    val xpRewardLabel: String,
) {
    TRICK_QUESTIONS(
        id = "trick",
        title = "Trick Brain Teasers",
        tagline = "Questions engineered to make smart people doubt basic math.",
        badge = "6 TRAPS",
        xpRewardLabel = "+190 XP MAX",
    ),
    BATHROOM_SCIENCE(
        id = "science",
        title = "Porcelain Science",
        tagline = "Weirdly real toilet patents, acoustics, and throne trivia.",
        badge = "6 FACTS",
        xpRewardLabel = "+190 XP MAX",
    ),
    PURE_NONSENSE(
        id = "nonsense",
        title = "Certified Silliness",
        tagline = "Zero logic, maximum goofy bathroom philosophy.",
        badge = "6 CHAOS",
        xpRewardLabel = "+190 XP MAX",
    ),
    MIDNIGHT_MADNESS(
        id = "midnight",
        title = "Midnight Madness",
        tagline = "3 AM shower thoughts turned into absurd multiple-choice chaos.",
        badge = "6 NEW",
        xpRewardLabel = "+190 XP MAX",
    ),
}

data class QuizQuestion(
    val id: String,
    val pack: QuizPack,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

data class StupidityRank(
    val minScore: Int,
    val title: String,
    val motto: String,
)

object FlushBrainContent {

    private data class LevelTier(
        val level: Int,
        val minXp: Int,
        val title: String,
        val perk: String,
    )

    private val levelTiers = listOf(
        LevelTier(1, 0, "Porcelain Rookie", "Freshly seated & mildly confused"),
        LevelTier(2, 80, "Tile Grout Counter", "Master of counting bathroom floor squares"),
        LevelTier(3, 190, "Shampoo Scholar", "Fluent in Sodium Laureth Sulfate"),
        LevelTier(4, 330, "Bubble Cadet", "Certified rubber duck strategist"),
        LevelTier(5, 500, "Loo Philosopher", "Deep thinker of questionable ideas"),
        LevelTier(6, 710, "Vortex Captain", "Commander of the royal swirl"),
        LevelTier(7, 960, "Golden Plunger Knight", "Defender of all clogged realms"),
        LevelTier(8, 1250, "Duke of Flush", "Royalty of ceramic acoustics"),
        LevelTier(9, 1600, "Grand Commode Wizard", "Bend water & bad jokes to your will"),
        LevelTier(10, 2000, "Eternal Throne Legend", "Peak FlushBrain enlightenment achieved"),
    )

    fun levelProgressForXp(totalXp: Int): LevelProgress {
        val safeXp = totalXp.coerceAtLeast(0)
        val topTier = levelTiers.last()
        if (safeXp >= topTier.minXp) {
            val extraXp = safeXp - topTier.minXp
            val step = 450
            val extraLevels = extraXp / step
            val intoLevel = extraXp % step
            val computedLevel = topTier.level + extraLevels
            return LevelProgress(
                level = computedLevel,
                title = if (extraLevels == 0) topTier.title else "Mythic Throne Legend +$extraLevels",
                perk = topTier.perk,
                totalXp = safeXp,
                xpIntoLevel = intoLevel,
                xpRequiredForNext = step,
            )
        }

        val currentIdx = levelTiers.indexOfLast { safeXp >= it.minXp }.coerceAtLeast(0)
        val current = levelTiers[currentIdx]
        val next = levelTiers[currentIdx + 1]
        return LevelProgress(
            level = current.level,
            title = current.title,
            perk = current.perk,
            totalXp = safeXp,
            xpIntoLevel = safeXp - current.minXp,
            xpRequiredForNext = next.minXp - current.minXp,
        )
    }

    fun minXpForLevel(targetLevel: Int): Int {
        val clamped = targetLevel.coerceAtLeast(1)
        val topTier = levelTiers.last()
        if (clamped <= topTier.level) {
            return levelTiers.firstOrNull { it.level == clamped }?.minXp ?: 0
        }
        val extraLevels = clamped - topTier.level
        return topTier.minXp + (extraLevels * 450)
    }

    fun xpToAdvanceLevels(currentXp: Int, levelsToSkip: Int = 2): Int {
        val current = levelProgressForXp(currentXp)
        val targetMinXp = minXpForLevel(current.level + levelsToSkip.coerceAtLeast(1))
        return (targetMinXp - currentXp.coerceAtLeast(0)).coerceAtLeast(1)
    }

    val reminderPrompts = listOf(
        "Your Royal Throne Misses You!" to "Drop in for a fresh absurd thought, blast a sound effect, and earn +15 XP!",
        "Daily Brain-Drain Check-In" to "Ready to test your Toilet IQ? A 2-minute quiz pack is waiting for you.",
        "FlushBrain Reminder" to "Don't forget to level up your Throne Rank today — pull the handle for quick XP!",
        "Emergency SoundFX Standby" to "Rubber ducky & turbo plunger are charged up and ready to echo.",
        "Numb Legs Prevention Patrol" to "Start the Throne Timer next visit so your feet don't turn into TV static!",
    )

    fun randomReminderCopy(): Pair<String, String> = reminderPrompts.random()

    val stupidityRanks = listOf(
        StupidityRank(0, "Mildly Hydrated Thinker", "Your brain cells are still holding on."),
        StupidityRank(25, "Tile Pattern Counter", "You have counted 47 floor tiles so far."),
        StupidityRank(50, "Porcelain Philosopher", "Questioning gravity while staring at shampoo bottles."),
        StupidityRank(75, "Duke of Distraction", "Forgot why you brought your phone in here."),
        StupidityRank(90, "Supreme Golden Plunger", "Peak bathroom enlightenment achieved."),
    )

    fun rankForLevel(level: Int): StupidityRank {
        return stupidityRanks.lastOrNull { level >= it.minScore } ?: stupidityRanks.first()
    }

    fun timerStatusForSeconds(seconds: Int): String = when {
        seconds == 0 -> "Seat is currently unoccupied."
        seconds < 60 -> "Just warming the porcelain."
        seconds < 180 -> "Reading shampoo ingredients in French."
        seconds < 300 -> "Peak shower-thought velocity reached."
        seconds < 480 -> "Warning: Left foot entering TV-static mode."
        seconds < 660 -> "Legs are officially decorative ornaments."
        else -> "Send a rescue team with a fresh roll."
    }

    fun quizVerdict(correct: Int, total: Int): Pair<Int, String> {
        val ratio = if (total == 0) 0f else correct.toFloat() / total.toFloat()
        return when {
            ratio >= 0.99f -> 198 to "Supreme Porcelain Prodigy"
            ratio >= 0.80f -> 154 to "Golden Plunger Scholar"
            ratio >= 0.60f -> 112 to "Suspiciously Functional Thinker"
            ratio >= 0.40f -> 74 to "Certified Shampoo Bottle Reader"
            ratio >= 0.20f -> 42 to "Glorious Goofball of the Loo"
            else -> 11 to "Legendary Royal Bubble-Brain"
        }
    }

    val wisdomLibrary: List<ToiletWisdom> = listOf(
        // Brain Melters
        ToiletWisdom(
            id = "bm_1",
            category = WisdomCategory.BRAIN_MELTER,
            prompt = "If you drop a brand-new bar of soap on the bathroom floor, did the floor get cleaner or did the soap get dirtier?",
            stupidityScore = 88,
        ),
        ToiletWisdom(
            id = "bm_2",
            category = WisdomCategory.BRAIN_MELTER,
            prompt = "Why do we sit on a toilet to think deeply, yet immediately forget the idea the moment we wash our hands?",
            stupidityScore = 76,
        ),
        ToiletWisdom(
            id = "bm_3",
            category = WisdomCategory.BRAIN_MELTER,
            prompt = "A bathroom mirror never shows you the exact present — light takes a tiny fraction of a nanosecond to bounce back, so you are always staring at a slightly younger goofball.",
            stupidityScore = 91,
        ),
        ToiletWisdom(
            id = "bm_4",
            category = WisdomCategory.BRAIN_MELTER,
            prompt = "Your phone battery drops twice as fast outside, except at 3% in the bathroom where it mysteriously powers an entire documentary.",
            stupidityScore = 84,
        ),
        ToiletWisdom(
            id = "bm_5",
            category = WisdomCategory.BRAIN_MELTER,
            prompt = "Before smartphones existed, millions of humans became accidental experts in Sodium Laureth Sulfate from shampoo bottles.",
            stupidityScore = 79,
        ),
        ToiletWisdom(
            id = "bm_6",
            category = WisdomCategory.BRAIN_MELTER,
            prompt = "If you knock on a locked bathroom door from the outside, the person inside panics even though they literally locked it for that exact scenario.",
            stupidityScore = 93,
        ),
        ToiletWisdom(
            id = "bm_7",
            category = WisdomCategory.BRAIN_MELTER,
            prompt = "Bath towels get dirtier the cleaner you are when you use them.",
            stupidityScore = 82,
        ),
        ToiletWisdom(
            id = "bm_8",
            category = WisdomCategory.BRAIN_MELTER,
            prompt = "The louder the bathroom fan sounds, the more confident your inner opera singer becomes.",
            stupidityScore = 74,
        ),
        ToiletWisdom(
            id = "bm_9",
            category = WisdomCategory.BRAIN_MELTER,
            prompt = "Why is it called a restroom when nobody has ever actually taken a nap in there on purpose?",
            stupidityScore = 86,
        ),
        ToiletWisdom(
            id = "bm_10",
            category = WisdomCategory.BRAIN_MELTER,
            prompt = "Every toilet paper roll is basically a very slow countdown timer to an awkward shout across the hallway.",
            stupidityScore = 95,
        ),
        ToiletWisdom(
            id = "bm_11",
            category = WisdomCategory.BRAIN_MELTER,
            prompt = "When you turn off the bathroom light at night, you suddenly sprint like an Olympic sprinter for no logical reason.",
            stupidityScore = 90,
        ),
        ToiletWisdom(
            id = "bm_12",
            category = WisdomCategory.BRAIN_MELTER,
            prompt = "A bathtub is just the reverse of a boat — it keeps water inside instead of outside.",
            stupidityScore = 94,
        ),

        // Weirdly Real Facts
        ToiletWisdom(
            id = "rf_1",
            category = WisdomCategory.REAL_FACT,
            prompt = "The 1891 U.S. patent for perforated toilet paper (by Seth Wheeler) officially drew the paper hanging OVER the front of the roll — ending the century-long debate.",
            stupidityScore = 65,
        ),
        ToiletWisdom(
            id = "rf_2",
            category = WisdomCategory.REAL_FACT,
            prompt = "Modern high-tech Japanese toilets can play pre-recorded rushing water music called 'Otohime' (Sound Princess) so people save water instead of double-flushing.",
            stupidityScore = 70,
        ),
        ToiletWisdom(
            id = "rf_3",
            category = WisdomCategory.REAL_FACT,
            prompt = "The first flushing toilet in a movie was shown in Alfred Hitchcock's 'Psycho' (1960), which caused a huge scandal with censors at the time.",
            stupidityScore = 68,
        ),
        ToiletWisdom(
            id = "rf_4",
            category = WisdomCategory.REAL_FACT,
            prompt = "In 1596, Sir John Harington invented a flushing toilet for Queen Elizabeth I and named it 'Ajax' — a pun on the slang word 'jakes'.",
            stupidityScore = 77,
        ),
        ToiletWisdom(
            id = "rf_5",
            category = WisdomCategory.REAL_FACT,
            prompt = "The average person spends roughly three whole months of their lifetime sitting on the toilet.",
            stupidityScore = 81,
        ),
        ToiletWisdom(
            id = "rf_6",
            category = WisdomCategory.REAL_FACT,
            prompt = "On the International Space Station, astronauts train using a practice toilet fitted with a tiny alignment camera so zero-gravity physics doesn't win.",
            stupidityScore = 89,
        ),
        ToiletWisdom(
            id = "rf_7",
            category = WisdomCategory.REAL_FACT,
            prompt = "South Korea has a real toilet-shaped house and museum called 'Haewoojae', meaning 'a place of sanctuary where one can solve one's worries'.",
            stupidityScore = 92,
        ),
        ToiletWisdom(
            id = "rf_8",
            category = WisdomCategory.REAL_FACT,
            prompt = "Your singing genuinely sounds better in a tiled bathroom because hard ceramic walls act like a natural reverb chamber and boost resonant frequencies.",
            stupidityScore = 73,
        ),
        ToiletWisdom(
            id = "rf_9",
            category = WisdomCategory.REAL_FACT,
            prompt = "World Toilet Day is an official United Nations observance celebrated every November 19 to promote clean sanitation worldwide.",
            stupidityScore = 62,
        ),

        // Bad Riddles
        ToiletWisdom(
            id = "br_1",
            category = WisdomCategory.BAD_RIDDLE,
            prompt = "Why did the toilet paper roll down the hill?",
            punchline = "To get to the bottom!",
            stupidityScore = 96,
        ),
        ToiletWisdom(
            id = "br_2",
            category = WisdomCategory.BAD_RIDDLE,
            prompt = "What did the bathroom say when it won a poker tournament?",
            punchline = "Read 'em and weep — Royal Flush!",
            stupidityScore = 90,
        ),
        ToiletWisdom(
            id = "br_3",
            category = WisdomCategory.BAD_RIDDLE,
            prompt = "Why was the plunger promoted to CEO?",
            punchline = "Because it always handled pressure and got things moving.",
            stupidityScore = 85,
        ),
        ToiletWisdom(
            id = "br_4",
            category = WisdomCategory.BAD_RIDDLE,
            prompt = "What is a toilet's favorite musical genre?",
            punchline = "Heavy tank metal... or smooth drain jazz.",
            stupidityScore = 94,
        ),
        ToiletWisdom(
            id = "br_5",
            category = WisdomCategory.BAD_RIDDLE,
            prompt = "Why did the rubber ducky bring a notebook into the tub?",
            punchline = "Because it wanted to quack the case of the disappearing soap.",
            stupidityScore = 87,
        ),
        ToiletWisdom(
            id = "br_6",
            category = WisdomCategory.BAD_RIDDLE,
            prompt = "What do you call a toilet that tells terrible jokes?",
            punchline = "A stand-up commode-ian!",
            stupidityScore = 99,
        ),
        ToiletWisdom(
            id = "br_7",
            category = WisdomCategory.BAD_RIDDLE,
            prompt = "Why don't shower curtains ever get invited to secret meetings?",
            punchline = "Because they always get hung up on drama!",
            stupidityScore = 92,
        ),
    )

    val quizQuestions: List<QuizQuestion> = listOf(
        // Pack 1: Trick Questions
        QuizQuestion(
            id = "tq_1",
            pack = QuizPack.TRICK_QUESTIONS,
            prompt = "How many months in a standard calendar year have 28 days?",
            options = listOf("Only February", "All 12 of them", "Every leap month", "Wait, 28 is a myth"),
            correctIndex = 1,
            explanation = "Gotcha! Every single month has at least 28 days. Your brain almost went down the drain!",
        ),
        QuizQuestion(
            id = "tq_2",
            pack = QuizPack.TRICK_QUESTIONS,
            prompt = "You're racing in the Bathroom Olympics and pass the person in 2nd place. What place are you in now?",
            options = listOf("1st place, baby!", "2nd place", "3rd place", "Disqualified for running with a plunger"),
            correctIndex = 1,
            explanation = "You took 2nd place from them — you haven't passed 1st place yet!",
        ),
        QuizQuestion(
            id = "tq_3",
            pack = QuizPack.TRICK_QUESTIONS,
            prompt = "Which weighs more: a kilogram of fluffy 3-ply toilet paper or a kilogram of solid porcelain?",
            options = listOf("The porcelain, obviously", "The toilet paper when wet", "They weigh the exact same", "Whichever falls on your toe"),
            correctIndex = 2,
            explanation = "A kilogram is a kilogram! Though dropping porcelain on your foot definitely feels heavier.",
        ),
        QuizQuestion(
            id = "tq_4",
            pack = QuizPack.TRICK_QUESTIONS,
            prompt = "A silent electric bathroom train is heading north at 60 mph. Which way does the smoke blow?",
            options = listOf("South", "Straight up the vent", "Electric trains don't make smoke", "West because of Coriolis"),
            correctIndex = 2,
            explanation = "Electric trains don't produce smoke! Also, why is there a train in your bathroom?",
        ),
        QuizQuestion(
            id = "tq_5",
            pack = QuizPack.TRICK_QUESTIONS,
            prompt = "If there are 3 rubber ducks on the tub ledge and you take away 2, how many rubber ducks do YOU have?",
            options = listOf("1 duck", "2 ducks", "3 ducks", "Zero, ducks cannot be owned"),
            correctIndex = 1,
            explanation = "YOU took away 2 ducks, so you literally have 2 ducks in your hands!",
        ),
        QuizQuestion(
            id = "tq_6",
            pack = QuizPack.TRICK_QUESTIONS,
            prompt = "Before Mount Everest was officially discovered, what was the highest mountain on Earth?",
            options = listOf("K2", "Mount Kilimanjaro", "Still Mount Everest", "Mount Porcelain"),
            correctIndex = 2,
            explanation = "Mount Everest was still just sitting there being tall even before humans put it on a map!",
        ),

        // Pack 2: Porcelain Science
        QuizQuestion(
            id = "ps_1",
            pack = QuizPack.BATHROOM_SCIENCE,
            prompt = "According to Seth Wheeler's original 1891 toilet paper patent, which way should the sheet hang?",
            options = listOf("Over the top", "Under the back", "Sideways like a scroll", "Floating in zero gravity"),
            correctIndex = 0,
            explanation = "The official 1891 patent diagram clearly shows the paper hanging OVER the front. Case closed!",
        ),
        QuizQuestion(
            id = "ps_2",
            pack = QuizPack.BATHROOM_SCIENCE,
            prompt = "What actually makes a toilet flush water swirl in a particular direction?",
            options = listOf("Earth's magnetic poles", "The angle of the rim water jets", "The phase of the moon", "Tiny trained whirlpool fish"),
            correctIndex = 1,
            explanation = "Earth's Coriolis force is way too tiny for a toilet bowl — it's all about how the manufacturer aimed the rim jets!",
        ),
        QuizQuestion(
            id = "ps_3",
            pack = QuizPack.BATHROOM_SCIENCE,
            prompt = "Why does your singing voice sound oddly legendary inside a tiled bathroom?",
            options = listOf("Steam auto-tunes your throat", "Hard tiles create natural reverb & resonance", "The soap bubbles harmonize", "Your ears are lying to you"),
            correctIndex = 1,
            explanation = "Reflective ceramic walls bounce sound waves around, acting like a mini recording studio!",
        ),
        QuizQuestion(
            id = "ps_4",
            pack = QuizPack.BATHROOM_SCIENCE,
            prompt = "What is the U-shaped curved pipe behind a toilet called that keeps sewer odors out?",
            options = listOf("The Swirl Loop", "The P-Trap (or S-Trap)", "The Aqua Noodle", "The Porcelain Pretzel"),
            correctIndex = 1,
            explanation = "The P-Trap holds a pocket of clean water that creates an airtight seal. Pure plumbing genius!",
        ),
        QuizQuestion(
            id = "ps_5",
            pack = QuizPack.BATHROOM_SCIENCE,
            prompt = "What did Queen Elizabeth I's godson name his 1596 flushing toilet invention?",
            options = listOf("The Royal Splash", "Ajax", "Throne 3000", "The Aqua Stool"),
            correctIndex = 1,
            explanation = "Sir John Harington called it 'Ajax', a cheeky pun on the Tudor slang word 'jakes'!",
        ),
        QuizQuestion(
            id = "ps_6",
            pack = QuizPack.BATHROOM_SCIENCE,
            prompt = "Why do your fingers get wrinkly during a super long bath?",
            options = listOf("Skin absorbs water like a sponge", "Nerves shrink blood vessels to improve wet grip", "Soap dissolves fingerprints", "Porcelain osmosis"),
            correctIndex = 1,
            explanation = "Your nervous system intentionally creates tire-tread wrinkles so you can grip slippery rubber ducks!",
        ),

        // Pack 3: Pure Nonsense
        QuizQuestion(
            id = "pn_1",
            pack = QuizPack.PURE_NONSENSE,
            prompt = "Your phone hits 1% battery on the throne and you left your charger in another room. What is the scientifically proven next move?",
            options = listOf("Finish promptly like a responsible adult", "Read the back of the air freshener can", "Stare at tile grout until it forms a face", "Both B and C simultaneously"),
            correctIndex = 3,
            explanation = "When Wi-Fi fails, the ancient art of reading aerosol safety warnings awakens.",
        ),
        QuizQuestion(
            id = "pn_2",
            pack = QuizPack.PURE_NONSENSE,
            prompt = "You realize there are only 2 squares of toilet paper left. What rank of emergency is this?",
            options = listOf("Mild inconvenience", "DEFCON 1 Royal Crisis", "Time for origami engineering", "Just pretend it's a minimalist spa"),
            correctIndex = 1,
            explanation = "DEFCON 1! Every engineer knows 2 squares requires NASA-level strategic planning.",
        ),
        QuizQuestion(
            id = "pn_3",
            pack = QuizPack.PURE_NONSENSE,
            prompt = "Someone jiggles the locked bathroom doorknob. What is the universally accepted vocal response?",
            options = listOf("Come in, I've been expecting you!", "A panicked 'YEP!' or 'OCCUPIED!'", "Loudly sing opera", "Make submarine sonar noises"),
            correctIndex = 1,
            explanation = "A frantic squeaky 'OCCUPIED!' has defended bathroom privacy for centuries.",
        ),
        QuizQuestion(
            id = "pn_4",
            pack = QuizPack.PURE_NONSENSE,
            prompt = "You stand up after 14 minutes of scrolling and your legs feel like sparkling water. What happened?",
            options = listOf("Gravity doubled locally", "You unlocked the 'TV Static Legs' achievement", "Your kneecaps went on vacation", "The toilet stole your Wi-Fi"),
            correctIndex = 1,
            explanation = "Pins-and-needles: nature's gentle reminder to wrap up the throne session!",
        ),
        QuizQuestion(
            id = "pn_5",
            pack = QuizPack.PURE_NONSENSE,
            prompt = "What is the official mascot of questionable midnight bathroom ideas?",
            options = listOf("A golden plunger wearing a monocle", "A 400-year-old owl", "A stapler", "An accountant"),
            correctIndex = 0,
            explanation = "Nothing represents midnight brilliance quite like a distinguished golden plunger.",
        ),
        QuizQuestion(
            id = "pn_6",
            pack = QuizPack.PURE_NONSENSE,
            prompt = "How many times should you jiggle a stubborn toilet handle before accepting defeat?",
            options = listOf("Exactly once", "Three rhythmic jiggles plus a hopeful glare", "Forty-seven times", "Ask it nicely in Latin"),
            correctIndex = 1,
            explanation = "Three rhythmic jiggles and a firm stare fixes 94% of household plumbing mysteries.",
        ),

        // Pack 4: Midnight Madness
        QuizQuestion(
            id = "mm_1",
            pack = QuizPack.MIDNIGHT_MADNESS,
            prompt = "You step into the bathroom at 3 AM and the cold porcelain seat hits you. What temperature is it legally required to feel like?",
            options = listOf("Room temperature", "Antarctic iceberg (-40°)", "Lukewarm soup", "Mildly sunny"),
            correctIndex = 1,
            explanation = "Science cannot explain how a 70°F bathroom creates a -40°F toilet seat at 3 AM.",
        ),
        QuizQuestion(
            id = "mm_2",
            pack = QuizPack.MIDNIGHT_MADNESS,
            prompt = "If a rubber duck floats in a bathtub on a cruise ship, is the duck floating in the ocean?",
            options = listOf("Yes, transitively!", "Only if it has a tiny passport", "No, it's double-buffered water", "Ask the captain"),
            correctIndex = 2,
            explanation = "It's water inside a boat floating on water — peak inception physics!",
        ),
        QuizQuestion(
            id = "mm_3",
            pack = QuizPack.MIDNIGHT_MADNESS,
            prompt = "Why do you turn down the shower temperature by 1 millimeter and get Arctic frostbite?",
            options = listOf("Shower handles only have 'Lava' and 'Glacier'", "Math broke", "The water pipes are moody", "Your hand slipped"),
            correctIndex = 0,
            explanation = "Every shower dial has a 0.002-degree sweet spot guarded by an ancient plumbing curse.",
        ),
        QuizQuestion(
            id = "mm_4",
            pack = QuizPack.MIDNIGHT_MADNESS,
            prompt = "You brush your teeth, then accidentally look in the mirror and make a ridiculous face. Why?",
            options = listOf("Checking dental aerodynamics", "Universal human reflex", "Practicing for a movie audition", "The mirror started it"),
            correctIndex = 1,
            explanation = "Nobody has ever finished brushing their teeth without raising at least one dramatic eyebrow.",
        ),
        QuizQuestion(
            id = "mm_5",
            pack = QuizPack.MIDNIGHT_MADNESS,
            prompt = "When you open a fresh mega-pack of toilet paper, how long does the first roll last compared to the last roll?",
            options = listOf("Exactly the same", "First roll vanishes in 12 hours; last roll lasts 3 weeks", "Last roll disappears instantly", "Rolls are an illusion"),
            correctIndex = 1,
            explanation = "Pure scarcity economics! When only one roll remains, everyone suddenly becomes a conservationist.",
        ),
        QuizQuestion(
            id = "mm_6",
            pack = QuizPack.MIDNIGHT_MADNESS,
            prompt = "What happens when you try to close a squeaky bathroom door quietly at 2 AM?",
            options = listOf("Silent ninja perfection", "It echoes like a medieval drawbridge", "The hinges politely whisper", "Time stops"),
            correctIndex = 1,
            explanation = "The slower you turn the doorknob, the louder the latch clicks. Physics is cruel at 2 AM.",
        ),
    )
}
