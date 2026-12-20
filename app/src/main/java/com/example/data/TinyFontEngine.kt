package com.example.data

/**
 * Transforms standard ASCII letters & digits into tiny Unicode keyboard character styles.
 * Used in both the in-app Tiny Characters Studio and the real Android InputMethodService.
 */
data class TinyFontStyle(
    val id: String,
    val name: String,
    val badge: String,
    val samplePreview: String,
    val isTiny: Boolean = true,
    val transformChar: (Char) -> String
) {
    fun transform(text: String): String = buildString(text.length * 2) {
        text.forEach { append(transformChar(it)) }
    }
}

object TinyFontEngine {
    private val smallCapsMap = mapOf(
        'a' to "ᴀ", 'b' to "ʙ", 'c' to "ᴄ", 'd' to "ᴅ", 'e' to "ᴇ", 'f' to "ꜰ",
        'g' to "ɢ", 'h' to "ʜ", 'i' to "ɪ", 'j' to "ᴊ", 'k' to "ᴋ", 'l' to "ʟ",
        'm' to "ᴍ", 'n' to "ɴ", 'o' to "ᴏ", 'p' to "ᴘ", 'q' to "ǫ", 'r' to "ʀ",
        's' to "ꜱ", 't' to "ᴛ", 'u' to "ᴜ", 'v' to "ᴠ", 'w' to "ᴡ", 'x' to "x",
        'y' to "ʏ", 'z' to "ᴢ"
    )

    private val superscriptMap = mapOf(
        'a' to "ᵃ", 'b' to "ᵇ", 'c' to "ᶜ", 'd' to "ᵈ", 'e' to "ᵉ", 'f' to "ᶠ",
        'g' to "ᵍ", 'h' to "ʰ", 'i' to "ⁱ", 'j' to "ʲ", 'k' to "ᵏ", 'l' to "ˡ",
        'm' to "ᵐ", 'n' to "ⁿ", 'o' to "ᵒ", 'p' to "ᵖ", 'q' to "ᑫ", 'r' to "ʳ",
        's' to "ˢ", 't' to "ᵗ", 'u' to "ᵘ", 'v' to "ᵛ", 'w' to "ʷ", 'x' to "ˣ",
        'y' to "ʸ", 'z' to "ᶻ",
        'A' to "ᴬ", 'B' to "ᴮ", 'C' to "ᶜ", 'D' to "ᴰ", 'E' to "ᴱ", 'F' to "ᶠ",
        'G' to "ᴳ", 'H' to "ᴴ", 'I' to "ᴵ", 'J' to "ᴶ", 'K' to "ᴷ", 'L' to "ᴸ",
        'M' to "ᴹ", 'N' to "ᴺ", 'O' to "ᴼ", 'P' to "ᴾ", 'Q' to "ᑫ", 'R' to "ᴿ",
        'S' to "ˢ", 'T' to "ᵀ", 'U' to "ᵁ", 'V' to "ⱽ", 'W' to "ᵂ", 'X' to "ˣ",
        'Y' to "ʸ", 'Z' to "ᶻ",
        '0' to "⁰", '1' to "¹", '2' to "²", '3' to "³", '4' to "⁴",
        '5' to "⁵", '6' to "⁶", '7' to "⁷", '8' to "⁸", '9' to "⁹"
    )

    private val subscriptMap = mapOf(
        'a' to "ₐ", 'e' to "ₑ", 'h' to "ₕ", 'i' to "ᵢ", 'j' to "ⱼ", 'k' to "ₖ",
        'l' to "ₗ", 'm' to "ₘ", 'n' to "ₙ", 'o' to "ₒ", 'p' to "ₚ", 'r' to "ᵣ",
        's' to "ₛ", 't' to "ₜ", 'u' to "ᵤ", 'v' to "ᵥ", 'x' to "ₓ",
        '0' to "₀", '1' to "₁", '2' to "₂", '3' to "₃", '4' to "₄",
        '5' to "₅", '6' to "₆", '7' to "₇", '8' to "₈", '9' to "₉"
    )

    private val bubbleMap = mapOf(
        'a' to "ⓐ", 'b' to "ⓑ", 'c' to "ⓒ", 'd' to "ⓓ", 'e' to "ⓔ", 'f' to "ⓕ",
        'g' to "ⓖ", 'h' to "ⓗ", 'i' to "ⓘ", 'j' to "ⓙ", 'k' to "ⓚ", 'l' to "ⓛ",
        'm' to "ⓜ", 'n' to "ⓝ", 'o' to "ⓞ", 'p' to "ⓟ", 'q' to "ⓠ", 'r' to "ⓡ",
        's' to "ⓢ", 't' to "ⓣ", 'u' to "ⓤ", 'v' to "ⓥ", 'w' to "ⓦ", 'x' to "ⓧ",
        'y' to "ⓨ", 'z' to "ⓩ",
        'A' to "Ⓐ", 'B' to "Ⓑ", 'C' to "Ⓒ", 'D' to "Ⓓ", 'E' to "Ⓔ", 'F' to "Ⓕ",
        'G' to "Ⓖ", 'H' to "Ⓗ", 'I' to "Ⓘ", 'J' to "Ⓙ", 'K' to "Ⓚ", 'L' to "Ⓛ",
        'M' to "Ⓜ", 'N' to "Ⓝ", 'O' to "Ⓞ", 'P' to "Ⓟ", 'Q' to "Ⓠ", 'R' to "Ⓡ",
        'S' to "Ⓢ", 'T' to "Ⓣ", 'U' to "Ⓤ", 'V' to "Ⓥ", 'W' to "Ⓦ", 'X' to "Ⓧ",
        'Y' to "Ⓨ", 'Z' to "Ⓩ",
        '0' to "⓪", '1' to "①", '2' to "②", '3' to "③", '4' to "④",
        '5' to "⑤", '6' to "⑥", '7' to "⑦", '8' to "⑧", '9' to "⑨"
    )

    private val darkBubbleMap = mapOf(
        'a' to "🅐", 'b' to "🅑", 'c' to "🅒", 'd' to "🅓", 'e' to "🅔", 'f' to "🅕",
        'g' to "🅖", 'h' to "🅗", 'i' to "🅘", 'j' to "🅙", 'k' to "🅚", 'l' to "🅛",
        'm' to "🅜", 'n' to "🅝", 'o' to "🅞", 'p' to "🅟", 'q' to "🅠", 'r' to "🅡",
        's' to "🅢", 't' to "🅣", 'u' to "🅤", 'v' to "🅥", 'w' to "🅦", 'x' to "🅧",
        'y' to "🅨", 'z' to "🅩"
    )

    private val miniMonoMap = mapOf(
        'a' to "𝚊", 'b' to "𝚋", 'c' to "𝚌", 'd' to "𝚍", 'e' to "𝚎", 'f' to "𝚏",
        'g' to "𝚐", 'h' to "𝚑", 'i' to "𝚒", 'j' to "𝚓", 'k' to "𝚔", 'l' to "𝚕",
        'm' to "𝚖", 'n' to "𝚗", 'o' to "𝚘", 'p' to "𝚙", 'q' to "𝚚", 'r' to "𝚛",
        's' to "𝚜", 't' to "𝚝", 'u' to "𝚞", 'v' to "𝚟", 'w' to "𝚠", 'x' to "𝚡",
        'y' to "𝚢", 'z' to "𝚣",
        'A' to "𝙰", 'B' to "𝙱", 'C' to "𝙲", 'D' to "𝙳", 'E' to "𝙴", 'F' to "𝙵",
        'G' to "𝙶", 'H' to "𝙷", 'I' to "𝙸", 'J' to "𝙹", 'K' to "𝙺", 'L' to "𝙻",
        'M' to "𝙼", 'N' to "𝙽", 'O' to "𝙾", 'P' to "𝙿", 'Q' to "𝚀", 'R' to "𝚁",
        'S' to "𝚂", 'T' to "𝚃", 'U' to "𝚄", 'V' to "𝚅", 'W' to "𝚆", 'X' to "𝚇",
        'Y' to "𝚈", 'Z' to "𝚉",
        '0' to "𝟶", '1' to "𝟷", '2' to "𝟸", '3' to "𝟹", '4' to "𝟺",
        '5' to "𝟻", '6' to "𝟼", '7' to "𝟽", '8' to "𝟾", '9' to "𝟿"
    )

    private val scriptMap = mapOf(
        'a' to "𝒶", 'b' to "𝒷", 'c' to "𝒸", 'd' to "𝒹", 'e' to "ℯ", 'f' to "𝒻",
        'g' to "ℊ", 'h' to "𝒽", 'i' to "𝒾", 'j' to "𝒿", 'k' to "𝓀", 'l' to "𝓁",
        'm' to "𝓂", 'n' to "𝓃", 'o' to "ℴ", 'p' to "𝓅", 'q' to "𝓆", 'r' to "𝓇",
        's' to "𝓈", 't' to "𝓉", 'u' to "𝓊", 'v' to "𝓋", 'w' to "𝓌", 'x' to "𝓍",
        'y' to "𝓎", 'z' to "𝓏",
        'A' to "𝒜", 'B' to "ℬ", 'C' to "𝒞", 'D' to "𝒟", 'E' to "ℰ", 'F' to "ℱ",
        'G' to "𝒢", 'H' to "ℋ", 'I' to "ℐ", 'J' to "𝒥", 'K' to "𝒦", 'L' to "ℒ",
        'M' to "ℳ", 'N' to "𝒩", 'O' to "𝒪", 'P' to "𝒫", 'Q' to "𝒬", 'R' to "ℛ",
        'S' to "𝒮", 'T' to "𝒯", 'U' to "𝒰", 'V' to "𝒱", 'W' to "𝒲", 'X' to "𝒳",
        'Y' to "𝒴", 'Z' to "𝒵"
    )

    private val italicSerifMap = mapOf(
        'a' to "𝑎", 'b' to "𝑏", 'c' to "𝑐", 'd' to "𝑑", 'e' to "𝑒", 'f' to "𝑓",
        'g' to "𝑔", 'h' to "ℎ", 'i' to "𝑖", 'j' to "𝑗", 'k' to "𝑘", 'l' to "𝑙",
        'm' to "𝑚", 'n' to "𝑛", 'o' to "𝑜", 'p' to "𝑝", 'q' to "𝑞", 'r' to "𝑟",
        's' to "𝑠", 't' to "𝑡", 'u' to "𝑢", 'v' to "𝑣", 'w' to "𝑤", 'x' to "𝑥",
        'y' to "𝑦", 'z' to "𝑧",
        'A' to "𝐴", 'B' to "𝐵", 'C' to "𝐶", 'D' to "𝐷", 'E' to "𝐸", 'F' to "𝐹",
        'G' to "𝐺", 'H' to "𝐻", 'I' to "𝐼", 'J' to "𝐽", 'K' to "𝐾", 'L' to "𝐿",
        'M' to "𝑀", 'N' to "𝑁", 'O' to "𝑂", 'P' to "𝑃", 'Q' to "𝑄", 'R' to "𝑅",
        'S' to "𝑆", 'T' to "𝑇", 'U' to "𝑈", 'V' to "𝑉", 'W' to "𝑊", 'X' to "𝑋",
        'Y' to "𝑌", 'Z' to "𝑍"
    )

    private val sansBoldMap = mapOf(
        'a' to "𝗮", 'b' to "𝗯", 'c' to "𝗰", 'd' to "𝗱", 'e' to "𝗲", 'f' to "𝗳",
        'g' to "𝗴", 'h' to "𝗵", 'i' to "𝗶", 'j' to "𝗷", 'k' to "𝗸", 'l' to "𝗹",
        'm' to "𝗺", 'n' to "𝗻", 'o' to "𝗼", 'p' to "𝗽", 'q' to "𝗾", 'r' to "𝗿",
        's' to "𝘀", 't' to "𝘁", 'u' to "𝘂", 'v' to "𝘃", 'w' to "𝘄", 'x' to "𝘅",
        'y' to "𝘆", 'z' to "𝘇",
        'A' to "𝗔", 'B' to "𝗕", 'C' to "𝗖", 'D' to "𝗗", 'E' to "𝗘", 'F' to "𝗙",
        'G' to "𝗚", 'H' to "𝗛", 'I' to "𝗜", 'J' to "𝗝", 'K' to "𝗞", 'L' to "𝗟",
        'M' to "𝗠", 'N' to "𝗡", 'O' to "𝗢", 'P' to "𝗣", 'Q' to "𝗤", 'R' to "𝗥",
        'S' to "𝗦", 'T' to "𝗧", 'U' to "𝗨", 'V' to "𝗩", 'W' to "𝗪", 'X' to "𝗫",
        'Y' to "𝗬", 'Z' to "𝗭",
        '0' to "𝟬", '1' to "𝟭", '2' to "𝟮", '3' to "𝟯", '4' to "𝟰",
        '5' to "𝟱", '6' to "𝟲", '7' to "𝟳", '8' to "𝟴", '9' to "𝟵"
    )

    private val wideMap = mapOf(
        'a' to "ａ", 'b' to "ｂ", 'c' to "ｃ", 'd' to "ｄ", 'e' to "ｅ", 'f' to "ｆ",
        'g' to "ｇ", 'h' to "ｈ", 'i' to "ｉ", 'j' to "ｊ", 'k' to "ｋ", 'l' to "ｌ",
        'm' to "ｍ", 'n' to "ｎ", 'o' to "ｏ", 'p' to "ｐ", 'q' to "ｑ", 'r' to "ｒ",
        's' to "ｓ", 't' to "ｔ", 'u' to "ｕ", 'v' to "ｖ", 'w' to "ｗ", 'x' to "ｘ",
        'y' to "ｙ", 'z' to "ｚ",
        'A' to "Ａ", 'B' to "Ｂ", 'C' to "Ｃ", 'D' to "Ｄ", 'E' to "Ｅ", 'F' to "Ｆ",
        'G' to "Ｇ", 'H' to "Ｈ", 'I' to "Ｉ", 'J' to "Ｊ", 'K' to "Ｋ", 'L' to "Ｌ",
        'M' to "Ｍ", 'N' to "Ｎ", 'O' to "Ｏ", 'P' to "Ｐ", 'Q' to "Ｑ", 'R' to "Ｒ",
        'S' to "Ｓ", 'T' to "Ｔ", 'U' to "Ｕ", 'V' to "Ｖ", 'W' to "Ｗ", 'X' to "Ｘ",
        'Y' to "Ｙ", 'Z' to "Ｚ",
        '0' to "０", '1' to "１", '2' to "２", '3' to "３", '4' to "４",
        '5' to "５", '6' to "６", '7' to "７", '8' to "８", '9' to "９"
    )

    private val tinySlashMap = mapOf(
        'a' to "a", 'b' to "b", 'c' to "c", 'd' to "d", 'e' to "e", 'f' to "f",
        'g' to "g", 'h' to "h", 'i' to "i", 'j' to "j", 'k' to "k", 'l' to "l",
        'm' to "m", 'n' to "n", 'o' to "o", 'p' to "p", 'q' to "q", 'r' to "r",
        's' to "s", 't' to "t", 'u' to "u", 'v' to "v", 'w' to "w", 'x' to "x",
        'y' to "y", 'z' to "z"
    )

    val styles: List<TinyFontStyle> = listOf(
        TinyFontStyle(
            id = "small_caps",
            name = "Small Caps",
            badge = "TINY",
            samplePreview = "ᴛɪɴʏ ᴋᴇʏꜱ",
            transformChar = { ch -> smallCapsMap[ch.lowercaseChar()] ?: ch.toString() }
        ),
        TinyFontStyle(
            id = "superscript",
            name = "Micro Raised",
            badge = "MINI",
            samplePreview = "ᵗⁱⁿʸ ᵏᵉʸˢ",
            transformChar = { ch -> superscriptMap[ch] ?: superscriptMap[ch.lowercaseChar()] ?: ch.toString() }
        ),
        TinyFontStyle(
            id = "subscript",
            name = "Micro Low",
            badge = "MINI",
            samplePreview = "ₜᵢₙᵧ ₖₑᵧₛ",
            transformChar = { ch -> subscriptMap[ch.lowercaseChar()] ?: smallCapsMap[ch.lowercaseChar()] ?: ch.toString() }
        ),
        TinyFontStyle(
            id = "bubble",
            name = "Air Bubbles",
            badge = "CUTE",
            samplePreview = "ⓣⓘⓝⓨ",
            transformChar = { ch -> bubbleMap[ch] ?: ch.toString() }
        ),
        TinyFontStyle(
            id = "dark_bubble",
            name = "Ink Bubbles",
            badge = "BOLD",
            samplePreview = "🅣🅘🅝🅨",
            transformChar = { ch -> darkBubbleMap[ch.lowercaseChar()] ?: ch.toString() }
        ),
        TinyFontStyle(
            id = "mini_mono",
            name = "Typewriter",
            badge = "MONO",
            samplePreview = "𝚝𝚒𝚗𝚢 𝚔𝚎𝚢𝚜",
            transformChar = { ch -> miniMonoMap[ch] ?: ch.toString() }
        ),
        TinyFontStyle(
            id = "script",
            name = "Tiny Script",
            badge = "SOFT",
            samplePreview = "𝓉𝒾𝓃𝓎 𝓀ℯ𝓎𝓈",
            transformChar = { ch -> scriptMap[ch] ?: ch.toString() }
        ),
        TinyFontStyle(
            id = "italic_serif",
            name = "Editorial",
            badge = "CHIC",
            samplePreview = "𝑡𝑖𝑛𝑦 𝑘𝑒𝑦𝑠",
            transformChar = { ch -> italicSerifMap[ch] ?: ch.toString() }
        ),
        TinyFontStyle(
            id = "sans_bold",
            name = "Bold Sans",
            badge = "POP",
            samplePreview = "𝘁𝗶𝗻𝘆 𝗸𝗲𝘆𝘀",
            transformChar = { ch -> sansBoldMap[ch] ?: ch.toString() }
        ),
        TinyFontStyle(
            id = "wide",
            name = "Aesthetic Wide",
            badge = "VIBE",
            samplePreview = "ｔｉｎｙ",
            transformChar = { ch -> wideMap[ch] ?: ch.toString() }
        ),
        TinyFontStyle(
            id = "dot_tiny",
            name = "Mini Spaced",
            badge = "AIRY",
            samplePreview = "ᵗ·ⁱ·ⁿ·ʸ",
            transformChar = { ch ->
                val mapped = superscriptMap[ch.lowercaseChar()] ?: tinySlashMap[ch.lowercaseChar()]
                if (mapped != null) "$mapped\u0307" else ch.toString()
            }
        ),
        TinyFontStyle(
            id = "classic",
            name = "Classic",
            badge = "STD",
            samplePreview = "tiny keys",
            isTiny = false,
            transformChar = { ch -> ch.toString() }
        )
    )

    val miniSymbols: List<String> = listOf(
        "♡", "⋆", "✧", "✿", "☾", "♪", "⊹", "˖", "°", "·",
        "˘", "→", "✦", "❀", "☁", "⚡", "★", "∞", "₍ᐢ", "ᐢ₎",
        "˘͈", "༊", "⁺", "₊", "˚", "｡", "୨", "୧", "ᰔ", "ෆ"
    )

    val miniKaomoji: List<String> = listOf(
        "(｡•ᴗ•｡)",
        "⋆˙⟡ ♡ ⟡˙⋆",
        "ʕ•ᴥ•ʔ",
        "°•*⁀➷",
        "( ˘ ³˘)♥",
        "⊹ ࣪ ˖ ✦",
        "✧( ु•⌄• )",
        "(づ｡◕‿‿◕｡)づ",
        "♪(´▽｀)",
        "ᰔᩚ ♡ ⋆｡˚"
    )

    fun byId(id: String): TinyFontStyle =
        styles.firstOrNull { it.id == id } ?: styles.first()
}
