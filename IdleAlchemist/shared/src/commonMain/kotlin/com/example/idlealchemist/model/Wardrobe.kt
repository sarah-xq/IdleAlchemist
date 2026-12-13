package com.example.idlealchemist.model

import kotlinx.serialization.Serializable

/**
 * An equipment slot on the wizard. Exactly one item can be worn per slot.
 *
 * @property label Tab label in the wardrobe.
 * @property slotLabel Short name shown on the stage's equipment pill.
 */
enum class WardrobeSlot(
    val label: String,
    val slotLabel: String,
) {
    HATS("Hats", "HEAD"),
    ROBES("Robes", "BODY"),
    STAFFS("Staffs", "WEAPON"),
    RELICS("Relics", "RELIC"),
}

/** How rare a cosmetic is; drives its colour in the wardrobe. */
enum class WardrobeRarity(val label: String) {
    COMMON("COMMON"),
    ARCANE("ARCANE"),
    RELIC("RELIC"),
    MYTHIC("MYTHIC"),
}

/** Hat silhouettes the low-poly stage knows how to build. */
enum class HatStyle {
    CLASSIC,
    TALL_CROOKED,
    CROWN_MITRE,
    HOOD,
    /** A gold crown ringed by floating $ signs: the Royal Bundle exclusive. */
    FORTUNE_CROWN,
}

/** Staff head shapes the low-poly stage knows how to build. */
enum class StaffHead {
    ORB,
    CRESCENT,
    CRYSTAL,
}

/** Off-hand relic shapes the low-poly stage knows how to build. */
enum class RelicShape {
    ORB,
    TOME,
    PHIAL,
    LANTERN,
}

/**
 * Colours the stage paints one cosmetic with, as ARGB values.
 *
 * @property primary Robe cloth, hat felt, staff wood or relic body.
 * @property trim Belt, band, clasp or metal work.
 * @property accent Sash, gem or rune glow.
 */
data class WardrobePalette(
    val primary: Long,
    val trim: Long,
    val accent: Long,
)

/**
 * One cosmetic that can be bought and worn.
 *
 * @property id Stable identifier stored in the save.
 * @property slot Equipment slot the item occupies.
 * @property name Name shown in the wardrobe.
 * @property description Flavour text under the name.
 * @property shortLabel Name used on the stage's equipment pill.
 * @property rarity Rarity, used for colour and the loadout title.
 * @property cost Essence the first purchase costs; starters cost 0 and are owned.
 * @property palette Colours used by the stage and the wardrobe icons.
 * @property hatStyle Silhouette built for hats.
 * @property staffHead Head built for staffs.
 * @property relicShape Shape built for relics.
 * @property exclusive True for pieces that can't be bought with Essence, only unlocked by the
 * Royal Alchemist Bundle; their [cost] is never charged.
 */
data class WardrobeItem(
    val id: String,
    val slot: WardrobeSlot,
    val name: String,
    val description: String,
    val shortLabel: String,
    val rarity: WardrobeRarity,
    val cost: Int,
    val palette: WardrobePalette,
    val hatStyle: HatStyle = HatStyle.CLASSIC,
    val staffHead: StaffHead = StaffHead.ORB,
    val relicShape: RelicShape = RelicShape.ORB,
    val exclusive: Boolean = false,
)

/** Everything sold in the wizard wardrobe, plus the outfit every alchemist starts with. */
object WardrobeItems {
    val NoviceHat = WardrobeItem(
        id = "hat_novice",
        slot = WardrobeSlot.HATS,
        name = "Novice Pointed Hat",
        description = "Patched apprentice felt with a gilded band.",
        shortLabel = "Pointed Hat",
        rarity = WardrobeRarity.COMMON,
        cost = 0,
        palette = WardrobePalette(primary = 0xFF4A2E7A, trim = 0xFFF5A623, accent = 0xFF2CE6D6),
        hatStyle = HatStyle.CLASSIC,
    )

    val VoidCowl = WardrobeItem(
        id = "hat_void",
        slot = WardrobeSlot.HATS,
        name = "Void-Touched Cowl",
        description = "A crooked cowl that drinks the candlelight.",
        shortLabel = "Void Cowl",
        rarity = WardrobeRarity.ARCANE,
        cost = 0,
        palette = WardrobePalette(primary = 0xFF1A132B, trim = 0xFF2CE6D6, accent = 0xFF8B5CF6),
        hatStyle = HatStyle.TALL_CROOKED,
    )

    val ArchmageMitre = WardrobeItem(
        id = "hat_solstice",
        slot = WardrobeSlot.HATS,
        name = "Archmage Mitre",
        description = "Gold-threaded mitre crowned by a floating shard.",
        shortLabel = "Archmage Mitre",
        rarity = WardrobeRarity.RELIC,
        cost = 250,
        palette = WardrobePalette(primary = 0xFFD97706, trim = 0xFFF4F1EA, accent = 0xFF2CE6D6),
        hatStyle = HatStyle.CROWN_MITRE,
    )

    val AcolyteRobes = WardrobeItem(
        id = "robe_acolyte",
        slot = WardrobeSlot.ROBES,
        name = "Acolyte Indigo Robes",
        description = "Deep indigo wool, belted in brass.",
        shortLabel = "Acolyte Robes",
        rarity = WardrobeRarity.COMMON,
        cost = 0,
        palette = WardrobePalette(primary = 0xFF3B2366, trim = 0xFF9A8FB3, accent = 0xFFF5A623),
    )

    val StarweaverVestments = WardrobeItem(
        id = "robe_starweaver",
        slot = WardrobeSlot.ROBES,
        name = "Starweaver Vestments",
        description = "Cyan silk woven through with starlight.",
        shortLabel = "Starweaver",
        rarity = WardrobeRarity.ARCANE,
        cost = 180,
        palette = WardrobePalette(primary = 0xFF133840, trim = 0xFF2CE6D6, accent = 0xFF8B5CF6),
    )

    val GildedCoat = WardrobeItem(
        id = "robe_archmage",
        slot = WardrobeSlot.ROBES,
        name = "Gilded Transmuter's Coat",
        description = "Crimson coat shot through with molten gold.",
        shortLabel = "Gilded Coat",
        rarity = WardrobeRarity.MYTHIC,
        cost = 420,
        palette = WardrobePalette(primary = 0xFF5C1D2E, trim = 0xFFF5A623, accent = 0xFF2CE6D6),
    )

    val OakStaff = WardrobeItem(
        id = "staff_oak",
        slot = WardrobeSlot.STAFFS,
        name = "Gnarled Oak Staff",
        description = "Oak worn smooth by a century of stirring.",
        shortLabel = "Oak Staff",
        rarity = WardrobeRarity.COMMON,
        cost = 0,
        palette = WardrobePalette(primary = 0xFF6B4423, trim = 0xFFF5A623, accent = 0xFF2CE6D6),
        staffHead = StaffHead.ORB,
    )

    val AirBattlestaff = WardrobeItem(
        id = "staff_runic",
        slot = WardrobeSlot.STAFFS,
        name = "Battlestaff of Air",
        description = "Pale ashwood ringed with a humming crystal.",
        shortLabel = "Air Battlestaff",
        rarity = WardrobeRarity.ARCANE,
        cost = 200,
        palette = WardrobePalette(primary = 0xFFD6CFC2, trim = 0xFFF5A623, accent = 0xFF2CE6D6),
        staffHead = StaffHead.CRESCENT,
    )

    val DewdropOrb = WardrobeItem(
        id = "relic_dewdrop",
        slot = WardrobeSlot.RELICS,
        name = "Dewdrop Scrying Orb",
        description = "A cool droplet of augury cradled in gold.",
        shortLabel = "Dewdrop Orb",
        rarity = WardrobeRarity.COMMON,
        cost = 0,
        palette = WardrobePalette(primary = 0xFF2CE6D6, trim = 0xFFF5A623, accent = 0xFF2CE6D6),
        relicShape = RelicShape.ORB,
    )

    val GrimoireTome = WardrobeItem(
        id = "relic_tome",
        slot = WardrobeSlot.RELICS,
        name = "Alchemist's Grimoire",
        description = "Violet leather, clasped against wandering eyes.",
        shortLabel = "Grimoire",
        rarity = WardrobeRarity.ARCANE,
        cost = 150,
        palette = WardrobePalette(primary = 0xFF8B5CF6, trim = 0xFFF5A623, accent = 0xFF8B5CF6),
        relicShape = RelicShape.TOME,
    )

    val AshenBrim = WardrobeItem(
        id = "hat_ashen",
        slot = WardrobeSlot.HATS,
        name = "Ashen Wide-Brim",
        description = "Grey felt stained by old cinders.",
        shortLabel = "Ashen Brim",
        rarity = WardrobeRarity.COMMON,
        cost = 80,
        palette = WardrobePalette(primary = 0xFF4A4453, trim = 0xFFB9B2C7, accent = 0xFFE05338),
        hatStyle = HatStyle.CLASSIC,
    )

    val HollowHood = WardrobeItem(
        id = "hat_hollow",
        slot = WardrobeSlot.HATS,
        name = "Hollow Seer's Hood",
        description = "A moss-dark cowl that hides every expression.",
        shortLabel = "Seer's Hood",
        rarity = WardrobeRarity.MYTHIC,
        cost = 380,
        palette = WardrobePalette(primary = 0xFF1F3B2E, trim = 0xFFEBB434, accent = 0xFF7EF0C0),
        hatStyle = HatStyle.HOOD,
    )

    val VerdantRobes = WardrobeItem(
        id = "robe_verdant",
        slot = WardrobeSlot.ROBES,
        name = "Verdant Herbalist Robes",
        description = "Coarse green linen scented with dried thyme.",
        shortLabel = "Herbalist Robes",
        rarity = WardrobeRarity.COMMON,
        cost = 90,
        palette = WardrobePalette(primary = 0xFF2E5238, trim = 0xFF9C7B45, accent = 0xFFD9C07A),
    )

    val MoonlitRobes = WardrobeItem(
        id = "robe_moon",
        slot = WardrobeSlot.ROBES,
        name = "Moonlit Occultist Robes",
        description = "Midnight velvet edged in cold silver.",
        shortLabel = "Moonlit Robes",
        rarity = WardrobeRarity.RELIC,
        cost = 340,
        palette = WardrobePalette(primary = 0xFF1B2350, trim = 0xFFC9D4F5, accent = 0xFF7EF0C0),
        hatStyle = HatStyle.CLASSIC,
    )

    val EmberwoodStaff = WardrobeItem(
        id = "staff_ember",
        slot = WardrobeSlot.STAFFS,
        name = "Emberwood Staff",
        description = "Charred wood crowned with a cluster of embers.",
        shortLabel = "Emberwood Staff",
        rarity = WardrobeRarity.ARCANE,
        cost = 160,
        palette = WardrobePalette(primary = 0xFF3A2418, trim = 0xFFE05338, accent = 0xFFF5A623),
        staffHead = StaffHead.CRYSTAL,
    )

    val VoidglassStaff = WardrobeItem(
        id = "staff_void",
        slot = WardrobeSlot.STAFFS,
        name = "Voidglass Staff",
        description = "A shaft of black glass that hums when held.",
        shortLabel = "Voidglass Staff",
        rarity = WardrobeRarity.MYTHIC,
        cost = 450,
        palette = WardrobePalette(primary = 0xFF15111F, trim = 0xFF8B5CF6, accent = 0xFF2CE6D6),
        staffHead = StaffHead.CRESCENT,
    )

    val StarPhial = WardrobeItem(
        id = "relic_phial",
        slot = WardrobeSlot.RELICS,
        name = "Phial of Liquid Star",
        description = "A stoppered vial of slow-drifting light.",
        shortLabel = "Star Phial",
        rarity = WardrobeRarity.ARCANE,
        cost = 130,
        palette = WardrobePalette(primary = 0xFFF4F1EA, trim = 0xFFB9B2C7, accent = 0xFF2CE6D6),
        relicShape = RelicShape.PHIAL,
    )

    val GraveLantern = WardrobeItem(
        id = "relic_lantern",
        slot = WardrobeSlot.RELICS,
        name = "Grave-Lantern",
        description = "An iron lantern burning with borrowed time.",
        shortLabel = "Grave-Lantern",
        rarity = WardrobeRarity.RELIC,
        cost = 300,
        palette = WardrobePalette(primary = 0xFF7EF0C0, trim = 0xFF4A4453, accent = 0xFF7EF0C0),
        relicShape = RelicShape.LANTERN,
    )

    /** Royal Alchemist Bundle exclusive: a gold crown ringed by floating gold $ signs. */
    val FortuneCrown = WardrobeItem(
        id = "hat_fortune_crown",
        slot = WardrobeSlot.HATS,
        name = "Crown of Fortune",
        description = "A gold crown ringed by glittering $ signs. Royal Bundle exclusive.",
        shortLabel = "Fortune Crown",
        rarity = WardrobeRarity.MYTHIC,
        // Never charged: exclusive pieces only come with the bundle.
        cost = 9_999,
        palette = WardrobePalette(primary = 0xFFE0A526, trim = 0xFFFFE066, accent = 0xFF3DDC84),
        hatStyle = HatStyle.FORTUNE_CROWN,
        exclusive = true,
    )

    /** Every cosmetic, in the order the wardrobe lists them: by slot, cheapest first. */
    val all: List<WardrobeItem> = listOf(
        NoviceHat, VoidCowl, AshenBrim, ArchmageMitre, HollowHood, FortuneCrown,
        AcolyteRobes, VerdantRobes, StarweaverVestments, MoonlitRobes, GildedCoat,
        OakStaff, EmberwoodStaff, AirBattlestaff, VoidglassStaff,
        DewdropOrb, StarPhial, GrimoireTome, GraveLantern,
    )

    /** Pieces sold for Essence: everything but the free starters and bundle exclusives. */
    val essenceItems: List<WardrobeItem> by lazy {
        all.filter { item -> item.id !in starterIds && !item.exclusive }
    }

    /** How many pieces are sold for Essence. */
    val essenceItemCount: Int get() = essenceItems.size

    /** The outfit every alchemist owns without spending Essence. */
    val starterIds: Set<String> = setOf(
        NoviceHat.id, VoidCowl.id, AcolyteRobes.id, OakStaff.id, DewdropOrb.id,
    )

    /** Slots worn at the start: a sensible piece from each category. */
    val starterEquipped: Map<String, String> = mapOf(
        WardrobeSlot.HATS.name to NoviceHat.id,
        WardrobeSlot.ROBES.name to AcolyteRobes.id,
        WardrobeSlot.STAFFS.name to OakStaff.id,
        WardrobeSlot.RELICS.name to DewdropOrb.id,
    )

    /** The cosmetic with [id], or null when the id is not in the catalogue. */
    fun byId(id: String): WardrobeItem? = all.firstOrNull { item -> item.id == id }

    /** Every cosmetic for one slot, in catalogue order. */
    fun inSlot(slot: WardrobeSlot): List<WardrobeItem> = all.filter { item -> item.slot == slot }
}

/**
 * The cosmetics an alchemist owns and wears. Saved with the rest of their progress.
 *
 * Both defaults are the starter outfit, so saves from before the wardrobe existed
 * open with the apprentice gear already owned.
 *
 * @property owned IDs bought (or given) to this alchemist.
 * @property equipped Item ID per [WardrobeSlot.name].
 */
@Serializable
data class WardrobeState(
    val owned: Set<String> = WardrobeItems.starterIds,
    val equipped: Map<String, String> = WardrobeItems.starterEquipped,
)

/** Whether this alchemist can wear [item]. Starter pieces are always owned. */
fun WardrobeState.owns(item: WardrobeItem): Boolean =
    item.id in owned || item.id in WardrobeItems.starterIds

/** The cosmetic worn in [slot], or null when the slot is empty. */
fun WardrobeState.equippedItem(slot: WardrobeSlot): WardrobeItem? =
    WardrobeItems.byId(equipped[slot.name] ?: "")
        ?: WardrobeItems.inSlot(slot).firstOrNull { item -> owns(item) }

/** Whether [item] is the piece currently worn in its slot. */
fun WardrobeState.isEquipped(item: WardrobeItem): Boolean =
    equippedItem(item.slot)?.id == item.id

/** How many catalogue cosmetics this alchemist owns. */
fun WardrobeState.ownedCount(): Int = WardrobeItems.all.count { item -> owns(item) }

/**
 * Flavour title for the current outfit, mirroring the stage header:
 * one relic or mythic piece outranks anything, two arcane pieces outrank the starter gear.
 */
fun WardrobeState.loadoutTitle(): String =
    loadoutTitleOf(WardrobeSlot.entries.mapNotNull { slot -> equippedItem(slot) })

/**
 * Flavour title for a set of worn pieces, including an outfit being previewed on the stage.
 *
 * @param items Pieces currently shown on the wizard.
 */
fun loadoutTitleOf(items: Collection<WardrobeItem?>): String {
    val legendary = items.any { item ->
        item != null && (item.rarity == WardrobeRarity.RELIC || item.rarity == WardrobeRarity.MYTHIC)
    }
    val arcane = items.count { item -> item?.rarity == WardrobeRarity.ARCANE }

    return when {
        legendary -> "High Archmage of the Crucible"
        arcane >= 2 -> "Void-Adept Transmuter"
        else -> "Apprentice Alchemist"
    }
}
