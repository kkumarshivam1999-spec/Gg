package com.example.data.catalog

import com.example.data.model.Alignment
import com.example.data.model.DcCharacter
import com.example.data.model.DcCostume

object CuratedCatalog {

    val allCostumes: List<DcCostume> = CuratedCostumesPart1.items + CuratedCostumesPart2.items

    private val costumesByCharacter: Map<String, List<DcCostume>> =
        allCostumes.groupBy { it.characterId }

    val characters: List<DcCharacter> = listOf(
        DcCharacter(
            id = "batman",
            wikiTitle = "Bruce Wayne (Prime Earth)",
            name = "Batman",
            alterEgo = "Bruce Wayne",
            universe = "Prime Earth (Earth-0)",
            alignment = Alignment.HERO,
            teamAffiliation = "Justice League • Batman Family",
            firstAppearance = "Detective Comics #27 (1939)",
            summary = "Gotham City's Dark Knight, master detective, and tactical genius relying on peak human conditioning and an evolving armory of specialized Batsuits.",
            powers = listOf("Genius-level intellect", "Master martial artist", "Forensic detective", "Tactical Batsuit armory"),
            accentColorArgb = 0xFF1F85FF,
            costumes = costumesByCharacter["batman"].orEmpty()
        ),
        DcCharacter(
            id = "superman",
            wikiTitle = "Clark Kent (Prime Earth)",
            name = "Superman",
            alterEgo = "Kal-El / Clark Kent",
            universe = "Prime Earth (Earth-0)",
            alignment = Alignment.HERO,
            teamAffiliation = "Justice League • Superman Family",
            firstAppearance = "Action Comics #1 (1938)",
            summary = "Last Son of Krypton empowered by Earth's yellow sun. From his 1938 strongman tunic to the black Recovery Suit and Kryptonian armor, his emblem defines hope.",
            powers = listOf("Solar invulnerability", "Flight & super-speed", "Heat vision & freeze breath", "Superhuman strength"),
            accentColorArgb = 0xFF0476F2,
            costumes = costumesByCharacter["superman"].orEmpty()
        ),
        DcCharacter(
            id = "wonder_woman",
            wikiTitle = "Diana of Themyscira (Prime Earth)",
            name = "Wonder Woman",
            alterEgo = "Princess Diana of Themyscira",
            universe = "Prime Earth (Earth-0)",
            alignment = Alignment.HERO,
            teamAffiliation = "Justice League • Amazons",
            firstAppearance = "All Star Comics #8 (1941)",
            summary = "Amazonian warrior princess, ambassador of peace, and champion of truth whose suits range from classic star-spangled regalia to the winged Golden Eagle armor.",
            powers = listOf("Divine strength & flight", "Combat mastery", "Lasso of Truth", "Indestructible bracelets"),
            accentColorArgb = 0xFFF5C518,
            costumes = costumesByCharacter["wonder_woman"].orEmpty()
        ),
        DcCharacter(
            id = "flash",
            wikiTitle = "Barry Allen (Prime Earth)",
            name = "The Flash",
            alterEgo = "Barry Allen / Wally West",
            universe = "Prime Earth (Earth-0)",
            alignment = Alignment.HERO,
            teamAffiliation = "Justice League • Flash Family",
            firstAppearance = "Showcase #4 (1956)",
            summary = "Forensic scientist tapped into the extradimensional Speed Force. His ring-compressed scarlet suits protect him from lethal friction across time and the Multiverse.",
            powers = listOf("Speed Force connection", "Time & Multiverse travel", "Molecular vibration", "Accelerated healing"),
            accentColorArgb = 0xFFEF4444,
            costumes = costumesByCharacter["flash"].orEmpty()
        ),
        DcCharacter(
            id = "green_lantern",
            wikiTitle = "Hal Jordan (Prime Earth)",
            name = "Green Lantern",
            alterEgo = "Hal Jordan / Alan Scott",
            universe = "Prime Earth (Earth-0)",
            alignment = Alignment.HERO,
            teamAffiliation = "Green Lantern Corps • Justice League",
            firstAppearance = "Showcase #22 (1959)",
            summary = "Fearless Earthman chosen by the Ring of Willpower. Every Corps suit is pure hard-light energy manifested directly from the wearer's willpower.",
            powers = listOf("Hard-light constructs", "Interstellar flight", "Universal translator", "Emotional Spectrum mastery"),
            accentColorArgb = 0xFF10B981,
            costumes = costumesByCharacter["green_lantern"].orEmpty()
        ),
        DcCharacter(
            id = "nightwing",
            wikiTitle = "Richard Grayson (Prime Earth)",
            name = "Nightwing",
            alterEgo = "Dick Grayson",
            universe = "Prime Earth (Earth-0)",
            alignment = Alignment.HERO,
            teamAffiliation = "Titans • Batman Family",
            firstAppearance = "Detective Comics #38 (1940)",
            summary = "The original Robin who forged his own identity in Blüdhaven—evolving from bright circus colors to sleek electric-blue and crimson stealth suits.",
            powers = listOf("World-class acrobatics", "Escrima mastery", "Leadership & strategy", "Peak agility"),
            accentColorArgb = 0xFF0EA5E9,
            costumes = costumesByCharacter["nightwing"].orEmpty()
        ),
        DcCharacter(
            id = "aquaman",
            wikiTitle = "Arthur Curry (Prime Earth)",
            name = "Aquaman",
            alterEgo = "Arthur Curry / Orin",
            universe = "Prime Earth (Earth-0)",
            alignment = Alignment.HERO,
            teamAffiliation = "Justice League • Atlantis",
            firstAppearance = "More Fun Comics #73 (1941)",
            summary = "King of the Seven Seas bridging land and Atlantis, clad in iconic orange-and-emerald scale mail, gladiator armor, and the mystical Waterbearer attire.",
            powers = listOf("Marine telepathy", "Atlantean durability", "Trident of Neptune", "Supersonic swimming"),
            accentColorArgb = 0xFFF97316,
            costumes = costumesByCharacter["aquaman"].orEmpty()
        ),
        DcCharacter(
            id = "supergirl",
            wikiTitle = "Kara Zor-El (Prime Earth)",
            name = "Supergirl",
            alterEgo = "Kara Zor-El",
            universe = "Prime Earth (Earth-0)",
            alignment = Alignment.HERO,
            teamAffiliation = "Superman Family • Justice League",
            firstAppearance = "Action Comics #252 (1959)",
            summary = "Kryptonian survivor who has worn classic skirts, DCAU tees, Red Lantern plasma armor, and cosmic battle tunics across space.",
            powers = listOf("Kryptonian solar powers", "Flight & heat vision", "Super-strength", "Red Lantern plasma"),
            accentColorArgb = 0xFF3B82F6,
            costumes = costumesByCharacter["supergirl"].orEmpty()
        ),
        DcCharacter(
            id = "harley_quinn",
            wikiTitle = "Harleen Quinzel (Prime Earth)",
            name = "Harley Quinn",
            alterEgo = "Dr. Harleen Quinzel",
            universe = "Prime Earth (Earth-0)",
            alignment = Alignment.ANTI_HERO,
            teamAffiliation = "Suicide Squad • Gotham City Sirens",
            firstAppearance = "Batman: The Animated Series (1992)",
            summary = "Former Arkham psychiatrist turned unpredictable vigilante—famous for her classic red-and-black jester suit, roller-derby gear, and Rebirth bomber jacket.",
            powers = listOf("Olympic-level gymnastics", "Toxin immunity", "Unpredictable combat", "Heavy mallet weaponry"),
            accentColorArgb = 0xFFE11D48,
            costumes = costumesByCharacter["harley_quinn"].orEmpty()
        ),
        DcCharacter(
            id = "joker",
            wikiTitle = "Joker (Prime Earth)",
            name = "The Joker",
            alterEgo = "Unknown / Jack Napier",
            universe = "Prime Earth (Earth-0)",
            alignment = Alignment.VILLAIN,
            teamAffiliation = "Injustice League",
            firstAppearance = "Batman #1 (1940)",
            summary = "Batman's chaotic nemesis clad in signature plum tailcoats, Red Hood helmets, and lethal trickster accessories.",
            powers = listOf("Chemical genius", "Joker Venom toxins", "Pain tolerance", "Psychological manipulation"),
            accentColorArgb = 0xFF7C3AED,
            costumes = costumesByCharacter["joker"].orEmpty()
        ),
        DcCharacter(
            id = "batgirl",
            wikiTitle = "Barbara Gordon (Prime Earth)",
            name = "Batgirl",
            alterEgo = "Barbara Gordon / Cassandra Cain",
            universe = "Prime Earth (Earth-0)",
            alignment = Alignment.HERO,
            teamAffiliation = "Birds of Prey • Batman Family",
            firstAppearance = "Detective Comics #359 (1967)",
            summary = "Genius hacker Oracle and agile Gotham protector whose suits evolved from Silver Age slate-grey to the leather Burnside jacket.",
            powers = listOf("Eidetic memory", "Master cyber-intelligence", "Martial arts", "Grapple & Batarang tech"),
            accentColorArgb = 0xFF7C3AED,
            costumes = costumesByCharacter["batgirl"].orEmpty()
        ),
        DcCharacter(
            id = "red_hood",
            wikiTitle = "Jason Todd (Prime Earth)",
            name = "Red Hood",
            alterEgo = "Jason Todd",
            universe = "Prime Earth (Earth-0)",
            alignment = Alignment.ANTI_HERO,
            teamAffiliation = "Outlaws • Batman Family",
            firstAppearance = "Batman #357 (1983)",
            summary = "Resurrected second Robin turned ruthless anti-hero wearing a crimson ballistic helmet and dual-weapon tactical leather.",
            powers = listOf("Lethal marksmanship", "All-Caste mystical blades", "League of Assassins training", "Tactical armor"),
            accentColorArgb = 0xFFDC2626,
            costumes = costumesByCharacter["red_hood"].orEmpty()
        ),
        DcCharacter(
            id = "cyborg",
            wikiTitle = "Victor Stone (Prime Earth)",
            name = "Cyborg",
            alterEgo = "Victor Stone",
            universe = "Prime Earth (Earth-0)",
            alignment = Alignment.HERO,
            teamAffiliation = "Justice League • Teen Titans",
            firstAppearance = "DC Comics Presents #26 (1980)",
            summary = "Rebuilt with Promethium and Apokoliptian Mother Box technology, transforming from classic chrome Teen Titan into a living Boom Tube.",
            powers = listOf("Technopathy", "Sonic white-sound cannon", "Boom Tube portals", "Morphing cyber-armor"),
            accentColorArgb = 0xFF38BDF8,
            costumes = costumesByCharacter["cyborg"].orEmpty()
        ),
        DcCharacter(
            id = "shazam",
            wikiTitle = "William Batson (Prime Earth)",
            name = "Shazam",
            alterEgo = "Billy Batson",
            universe = "Prime Earth (Earth-0)",
            alignment = Alignment.HERO,
            teamAffiliation = "Justice League • Shazam Family",
            firstAppearance = "Whiz Comics #2 (1940)",
            summary = "Empowered by the Wizard with the magic word SHAZAM—clad in timeless scarlet, lightning-gold, and white hooded wizard cloaks.",
            powers = listOf("Power of Zeus lightning", "Strength of Hercules", "Speed of Mercury", "Wisdom of Solomon"),
            accentColorArgb = 0xFFF5C518,
            costumes = costumesByCharacter["shazam"].orEmpty()
        ),
        DcCharacter(
            id = "lex_luthor",
            wikiTitle = "Alexander Luthor (Prime Earth)",
            name = "Lex Luthor",
            alterEgo = "Alexander Joseph Luthor",
            universe = "Prime Earth (Earth-0)",
            alignment = Alignment.VILLAIN,
            teamAffiliation = "Legion of Doom • LexCorp",
            firstAppearance = "Action Comics #23 (1940)",
            summary = "Metropolis's apex intellect who swaps tailored boardroom suits for Kryptonite-fueled green-and-purple LexCorp Warsuits.",
            powers = listOf("12th-level intellect", "Kryptonite Warsuit", "Force-field shielding", "Plasma weaponry"),
            accentColorArgb = 0xFF10B981,
            costumes = costumesByCharacter["lex_luthor"].orEmpty()
        ),
        DcCharacter(
            id = "deathstroke",
            wikiTitle = "Slade Wilson (Prime Earth)",
            name = "Deathstroke",
            alterEgo = "Slade Wilson",
            universe = "Prime Earth (Earth-0)",
            alignment = Alignment.VILLAIN,
            teamAffiliation = "Secret Society • Suicide Squad",
            firstAppearance = "New Teen Titans #2 (1980)",
            summary = "Enhanced super-soldier mercenary clad in Promethium mail and the gravity-deflecting Ikon Suit.",
            powers = listOf("90% brain tactical speed", "Healing factor", "Promethium swordsmanship", "Ikon kinetic shield"),
            accentColorArgb = 0xFFF97316,
            costumes = costumesByCharacter["deathstroke"].orEmpty()
        ),
        DcCharacter(
            id = "reverse_flash",
            wikiTitle = "Eobard Thawne (Prime Earth)",
            name = "Reverse-Flash",
            alterEgo = "Professor Eobard Thawne",
            universe = "25th Century / Prime Earth",
            alignment = Alignment.VILLAIN,
            teamAffiliation = "Legion of Doom • Rogues",
            firstAppearance = "The Flash #139 (1963)",
            summary = "Living paradox powered by the Negative Speed Force in a vibrant inverted yellow Flash uniform.",
            powers = listOf("Negative Speed Force", "Paradox immortality", "Time manipulation", "Molecular phasing"),
            accentColorArgb = 0xFFFACC15,
            costumes = costumesByCharacter["reverse_flash"].orEmpty()
        ),
        DcCharacter(
            id = "darkseid",
            wikiTitle = "Uxas (Prime Earth)",
            name = "Darkseid",
            alterEgo = "Lord Uxas of Apokolips",
            universe = "Fourth World / Multiverse",
            alignment = Alignment.VILLAIN,
            teamAffiliation = "New Gods of Apokolips",
            firstAppearance = "Superman's Pal Jimmy Olsen #134 (1970)",
            summary = "Tyrant New God seeking the Anti-Life Equation in monolithic stone-blue Apokoliptian battle tunics.",
            powers = listOf("Omega Beams", "New God immortality", "Cosmic strength", "Boom Tube armies"),
            accentColorArgb = 0xFFEF4444,
            costumes = costumesByCharacter["darkseid"].orEmpty()
        ),
        DcCharacter(
            id = "green_arrow",
            wikiTitle = "Oliver Queen (Prime Earth)",
            name = "Green Arrow",
            alterEgo = "Oliver Queen",
            universe = "Prime Earth (Earth-0)",
            alignment = Alignment.HERO,
            teamAffiliation = "Justice League • Team Arrow",
            firstAppearance = "More Fun Comics #73 (1941)",
            summary = "Star City's emerald archer evolving from Robin Hood caps to gritty Longbow Hunters hoods and tactical quivers.",
            powers = listOf("Pinpoint archery", "Trick arrow arsenal", "Acrobatics", "Martial arts"),
            accentColorArgb = 0xFF22C55E,
            costumes = costumesByCharacter["green_arrow"].orEmpty()
        ),
        DcCharacter(
            id = "raven",
            wikiTitle = "Rachel Roth (Prime Earth)",
            name = "Raven",
            alterEgo = "Rachel Roth",
            universe = "Prime Earth (Earth-0)",
            alignment = Alignment.HERO,
            teamAffiliation = "Teen Titans • Justice League Dark",
            firstAppearance = "DC Comics Presents #26 (1980)",
            summary = "Half-demon empath of Azarath wrapped in midnight-indigo mystical cloaks to contain her Soul-Self.",
            powers = listOf("Soul-Self projection", "Empathic healing", "Teleportation", "Umbrakinesis"),
            accentColorArgb = 0xFF6366F1,
            costumes = costumesByCharacter["raven"].orEmpty()
        ),
        DcCharacter(
            id = "starfire",
            wikiTitle = "Koriand'r (Prime Earth)",
            name = "Starfire",
            alterEgo = "Princess Koriand'r",
            universe = "Prime Earth (Earth-0)",
            alignment = Alignment.HERO,
            teamAffiliation = "Titans • Outlaws",
            firstAppearance = "DC Comics Presents #26 (1980)",
            summary = "Tamaranean warrior princess whose violet solar-absorbing battle outfits channel blinding ultraviolet starbolts.",
            powers = listOf("Ultraviolet starbolts", "Interstellar flight", "Superhuman strength", "Linguistic assimilation"),
            accentColorArgb = 0xFFA855F7,
            costumes = costumesByCharacter["starfire"].orEmpty()
        ),
        DcCharacter(
            id = "constantine",
            wikiTitle = "John Constantine (Prime Earth)",
            name = "John Constantine",
            alterEgo = "John Constantine",
            universe = "Prime Earth (Earth-0)",
            alignment = Alignment.ANTI_HERO,
            teamAffiliation = "Justice League Dark",
            firstAppearance = "Swamp Thing #37 (1985)",
            summary = "Streetwise occult detective in a signature rumpled tan trench coat and loosened crimson tie.",
            powers = listOf("Occult sorcery", "Demonology & sigils", "Synchronicity wave", "Deception mastery"),
            accentColorArgb = 0xFFD97706,
            costumes = costumesByCharacter["constantine"].orEmpty()
        ),
        DcCharacter(
            id = "zatanna",
            wikiTitle = "Zatanna Zatara (Prime Earth)",
            name = "Zatanna",
            alterEgo = "Zatanna Zatara",
            universe = "Prime Earth (Earth-0)",
            alignment = Alignment.HERO,
            teamAffiliation = "Justice League Dark",
            firstAppearance = "Hawkman #4 (1964)",
            summary = "Homo Magi illusionist casting reality-bending backward spells in her iconic stage-magician tuxedo and top hat.",
            powers = listOf("Logomancy backward magic", "Elemental control", "Teleportation", "Stage sleight-of-hand"),
            accentColorArgb = 0xFF38BDF8,
            costumes = costumesByCharacter["zatanna"].orEmpty()
        ),
        DcCharacter(
            id = "catwoman",
            wikiTitle = "Selina Kyle (Prime Earth)",
            name = "Catwoman",
            alterEgo = "Selina Kyle",
            universe = "Prime Earth (Earth-0)",
            alignment = Alignment.ANTI_HERO,
            teamAffiliation = "Gotham City Sirens • Batman Family",
            firstAppearance = "Batman #1 (1940)",
            summary = "Gotham's master cat-burglar evolving from purple capes to Darwyn Cooke's sleek goggled leather catsuit.",
            powers = listOf("Stealth & agility", "Bullwhip mastery", "Master thief", "Infrared cat-goggles"),
            accentColorArgb = 0xFF9333EA,
            costumes = costumesByCharacter["catwoman"].orEmpty()
        )
    )

    fun findCuratedByWikiTitleOrId(idOrTitle: String): DcCharacter? {
        return characters.firstOrNull {
            it.id.equals(idOrTitle, ignoreCase = true) ||
                it.wikiTitle.equals(idOrTitle, ignoreCase = true) ||
                it.name.equals(idOrTitle, ignoreCase = true)
        }
    }

    fun findCuratedCostumesForTitle(title: String): List<DcCostume> {
        val lower = title.lowercase()
        return characters.firstOrNull { char ->
            lower.contains(char.name.lowercase()) ||
                lower.contains(char.alterEgo.substringBefore("/").trim().lowercase())
        }?.costumes.orEmpty()
    }
}
