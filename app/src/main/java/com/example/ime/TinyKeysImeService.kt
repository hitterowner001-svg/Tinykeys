package com.example.ime

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.media.AudioManager
import android.text.InputType
import android.util.TypedValue
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.graphics.ColorUtils
import com.example.MainActivity
import com.example.R
import com.example.data.ActiveImeTheme
import com.example.data.ImePrefsStore
import com.example.data.TinyFontEngine

/**
 * Real Android system keyboard (InputMethodService) powered by the active
 * TinyKeys template and small Unicode character engine stored in ImePrefsStore.
 */
class TinyKeysImeService : InputMethodService() {

    private var theme: ActiveImeTheme = ActiveImeTheme()
    private var shifted = false
    private var symbolsMode = false
    private var tinyFontActive = true
    private var isSensitiveField = false
    private var rootFrame: FrameLayout? = null

    override fun onCreateInputView(): View {
        theme = ImePrefsStore.load(this)
        return buildKeyboardView()
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        theme = ImePrefsStore.load(this)
        isSensitiveField = isPasswordInput(info)
        if (isSensitiveField) {
            tinyFontActive = false
        }
        rebuildInPlace()
    }

    private fun isPasswordInput(info: EditorInfo?): Boolean {
        if (info == null) return false
        val inputClass = info.inputType and InputType.TYPE_MASK_CLASS
        val variation = info.inputType and InputType.TYPE_MASK_VARIATION
        return when (inputClass) {
            InputType.TYPE_CLASS_TEXT -> variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
            InputType.TYPE_CLASS_NUMBER -> variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD
            else -> false
        }
    }

    private fun rebuildInPlace() {
        val frame = rootFrame ?: return
        frame.removeAllViews()
        populateKeyboard(frame)
    }

    private fun buildKeyboardView(): View {
        val frame = FrameLayout(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        rootFrame = frame
        populateKeyboard(frame)
        return frame
    }

    private fun populateKeyboard(frame: FrameLayout) {
        val bgColor = safeColor(theme.bgColorHex, "#11131B")
        val keyBase = safeColor(theme.keyColorHex, "#222636")
        val specialBase = safeColor(theme.specialKeyColorHex, "#191D2A")
        val fgColor = safeColor(theme.textColorHex, "#F7F3EF")
        val accentColor = safeColor(theme.accentColorHex, "#FF7A66")
        val borderColor = safeColor(theme.borderColorHex, "#343B52")
        val alphaInt = (theme.keyOverlayAlpha.coerceIn(0.45f, 1f) * 255).toInt()
        val keyColor = ColorUtils.setAlphaComponent(keyBase, alphaInt)
        val specialColor = ColorUtils.setAlphaComponent(specialBase, (alphaInt + 20).coerceAtMost(255))
        val accentFg = if (ColorUtils.calculateLuminance(accentColor) > 0.55) Color.parseColor("#141620") else Color.WHITE

        frame.setBackgroundColor(bgColor)

        val backdropRes = when {
            theme.isBackdropSakura -> R.drawable.img_tpl_sakura_1797746816011
            theme.isBackdropAurora -> R.drawable.img_tpl_aurora_1797746816154
            theme.isBackdropSunset -> R.drawable.img_tpl_sunset_1797746816020
            else -> null
        }
        if (backdropRes != null) {
            val bgImg = ImageView(this).apply {
                setImageResource(backdropRes)
                scaleType = ImageView.ScaleType.CENTER_CROP
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            }
            frame.addView(bgImg)
        }

        val scale = theme.keyHeightScale / 100f
        val rowHeightPx = dp((44f * scale).toInt())
        val gapPx = dp(4)
        val radiusPx = dp(theme.cornerRadiusDp.coerceIn(2, 20)).toFloat()
        val font = if (tinyFontActive) TinyFontEngine.byId(theme.fontId) else TinyFontEngine.byId("classic")

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(5), dp(6), dp(5), dp(14))
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        // Toolbar strip: Font toggle pill + tiny symbols scroll + studio settings button
        val toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(3), dp(0), dp(3), dp(6))
        }

        val fontPill = TextView(this).apply {
            text = when {
                isSensitiveField -> "🔒 Safe Input"
                tinyFontActive -> TinyFontEngine.byId(theme.fontId).samplePreview
                else -> "Standard"
            }
            setTextColor(if (tinyFontActive && !isSensitiveField) accentFg else fgColor)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(10), dp(6), dp(10), dp(6))
            background = keyDrawable(
                if (tinyFontActive && !isSensitiveField) accentColor else specialColor,
                Color.TRANSPARENT,
                dp(16).toFloat(),
                false
            )
            setOnClickListener {
                playFeedback(it)
                if (!isSensitiveField) {
                    tinyFontActive = !tinyFontActive
                    rebuildInPlace()
                }
            }
        }
        toolbar.addView(fontPill)

        val symbolsScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginStart = dp(6)
                marginEnd = dp(6)
            }
        }
        val symbolsRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val quickItems = TinyFontEngine.miniSymbols.take(12) + TinyFontEngine.miniKaomoji.take(4)
        quickItems.forEach { item ->
            val chip = TextView(this).apply {
                text = item
                setTextColor(fgColor)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
                setPadding(dp(8), dp(5), dp(8), dp(5))
                setOnClickListener {
                    playFeedback(it)
                    currentInputConnection?.commitText(item, 1)
                }
            }
            symbolsRow.addView(chip)
        }
        symbolsScroll.addView(symbolsRow)
        toolbar.addView(symbolsScroll)

        val studioBtn = TextView(this).apply {
            text = "✦"
            setTextColor(fgColor)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            gravity = Gravity.CENTER
            background = keyDrawable(specialColor, borderColor, dp(12).toFloat(), theme.borderEnabled)
            layoutParams = LinearLayout.LayoutParams(dp(34), dp(30))
            setOnClickListener {
                playFeedback(it)
                val launch = Intent(this@TinyKeysImeService, MainActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                startActivity(launch)
            }
        }
        toolbar.addView(studioBtn)
        container.addView(toolbar)

        if (theme.showNumberRow && !symbolsMode) {
            container.addView(
                makeCharRow(
                    listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"),
                    font,
                    keyColor,
                    fgColor,
                    borderColor,
                    radiusPx,
                    dp((34f * scale).toInt()),
                    gapPx,
                    0
                )
            )
        }

        if (!symbolsMode) {
            container.addView(
                makeCharRow(
                    listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
                    font,
                    keyColor,
                    fgColor,
                    borderColor,
                    radiusPx,
                    rowHeightPx,
                    gapPx,
                    0
                )
            )
            container.addView(
                makeCharRow(
                    listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
                    font,
                    keyColor,
                    fgColor,
                    borderColor,
                    radiusPx,
                    rowHeightPx,
                    gapPx,
                    dp(14)
                )
            )
            container.addView(
                makeThirdRow(
                    listOf("z", "x", "c", "v", "b", "n", "m"),
                    font,
                    keyColor,
                    specialColor,
                    accentColor,
                    fgColor,
                    accentFg,
                    borderColor,
                    radiusPx,
                    rowHeightPx,
                    gapPx
                )
            )
        } else {
            container.addView(
                makeCharRow(
                    listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"),
                    TinyFontEngine.byId("classic"),
                    keyColor,
                    fgColor,
                    borderColor,
                    radiusPx,
                    rowHeightPx,
                    gapPx,
                    0
                )
            )
            container.addView(
                makeCharRow(
                    listOf("@", "#", "$", "_", "&", "-", "+", "(", ")", "/"),
                    TinyFontEngine.byId("classic"),
                    keyColor,
                    fgColor,
                    borderColor,
                    radiusPx,
                    rowHeightPx,
                    gapPx,
                    0
                )
            )
            container.addView(
                makeThirdRow(
                    listOf("*", "\"", "'", ":", ";", "!", "?"),
                    TinyFontEngine.byId("classic"),
                    keyColor,
                    specialColor,
                    accentColor,
                    fgColor,
                    accentFg,
                    borderColor,
                    radiusPx,
                    rowHeightPx,
                    gapPx
                )
            )
        }

        // Bottom row: ?123 | , | Space | . | Enter
        val bottomRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                rowHeightPx
            ).apply { topMargin = gapPx }
        }
        bottomRow.addView(
            makeActionKey(
                label = if (symbolsMode) "ABC" else "?123",
                bg = specialColor,
                fg = fgColor,
                border = borderColor,
                radius = radiusPx,
                weight = 1.5f,
                gapPx = gapPx
            ) {
                symbolsMode = !symbolsMode
                rebuildInPlace()
            }
        )
        bottomRow.addView(
            makeActionKey(
                label = "♡",
                bg = specialColor,
                fg = fgColor,
                border = borderColor,
                radius = radiusPx,
                weight = 1.0f,
                gapPx = gapPx
            ) {
                currentInputConnection?.commitText("♡", 1)
            }
        )
        bottomRow.addView(
            makeActionKey(
                label = font.name,
                bg = keyColor,
                fg = ColorUtils.setAlphaComponent(fgColor, 180),
                border = borderColor,
                radius = radiusPx,
                weight = 4.3f,
                gapPx = gapPx,
                textSizeSp = 12f
            ) {
                currentInputConnection?.commitText(" ", 1)
            }
        )
        bottomRow.addView(
            makeActionKey(
                label = ".",
                bg = specialColor,
                fg = fgColor,
                border = borderColor,
                radius = radiusPx,
                weight = 1.0f,
                gapPx = gapPx
            ) {
                currentInputConnection?.commitText(".", 1)
            }
        )
        bottomRow.addView(
            makeActionKey(
                label = "↵",
                bg = accentColor,
                fg = accentFg,
                border = Color.TRANSPARENT,
                radius = radiusPx,
                weight = 1.6f,
                gapPx = gapPx,
                drawBorder = false
            ) {
                val ic = currentInputConnection
                if (ic != null) {
                    val handled = ic.performEditorAction(android.view.inputmethod.EditorInfo.IME_ACTION_SEND)
                    if (!handled) {
                        ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
                        ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
                    }
                }
            }
        )
        container.addView(bottomRow)
        frame.addView(container)
    }

    private fun makeCharRow(
        keys: List<String>,
        font: com.example.data.TinyFontStyle,
        keyColor: Int,
        fgColor: Int,
        borderColor: Int,
        radiusPx: Float,
        heightPx: Int,
        gapPx: Int,
        horizontalPadPx: Int
    ): LinearLayout {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(horizontalPadPx, 0, horizontalPadPx, 0)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                heightPx
            ).apply { topMargin = gapPx }
        }
        keys.forEachIndexed { idx, ch ->
            val raw = if (shifted) ch.uppercase() else ch
            val output = font.transform(raw)
            val tv = TextView(this).apply {
                text = output
                setTextColor(fgColor)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f)
                gravity = Gravity.CENTER
                background = keyDrawable(keyColor, borderColor, radiusPx, theme.borderEnabled)
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f).apply {
                    if (idx > 0) marginStart = gapPx
                }
                setOnClickListener {
                    playFeedback(it)
                    currentInputConnection?.commitText(output, 1)
                    if (shifted) {
                        shifted = false
                        rebuildInPlace()
                    }
                }
            }
            row.addView(tv)
        }
        return row
    }

    private fun makeThirdRow(
        keys: List<String>,
        font: com.example.data.TinyFontStyle,
        keyColor: Int,
        specialColor: Int,
        accentColor: Int,
        fgColor: Int,
        accentFg: Int,
        borderColor: Int,
        radiusPx: Float,
        heightPx: Int,
        gapPx: Int
    ): LinearLayout {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                heightPx
            ).apply { topMargin = gapPx }
        }
        row.addView(
            makeActionKey(
                label = if (shifted) "⬆" else "⇧",
                bg = if (shifted) accentColor else specialColor,
                fg = if (shifted) accentFg else fgColor,
                border = borderColor,
                radius = radiusPx,
                weight = 1.45f,
                gapPx = gapPx,
                includeStartGap = false,
                drawBorder = theme.borderEnabled && !shifted
            ) {
                shifted = !shifted
                rebuildInPlace()
            }
        )
        keys.forEach { ch ->
            val raw = if (shifted) ch.uppercase() else ch
            val output = font.transform(raw)
            val tv = TextView(this).apply {
                text = output
                setTextColor(fgColor)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f)
                gravity = Gravity.CENTER
                background = keyDrawable(keyColor, borderColor, radiusPx, theme.borderEnabled)
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f).apply {
                    marginStart = gapPx
                }
                setOnClickListener {
                    playFeedback(it)
                    currentInputConnection?.commitText(output, 1)
                    if (shifted) {
                        shifted = false
                        rebuildInPlace()
                    }
                }
            }
            row.addView(tv)
        }
        row.addView(
            makeActionKey(
                label = "⌫",
                bg = specialColor,
                fg = fgColor,
                border = borderColor,
                radius = radiusPx,
                weight = 1.45f,
                gapPx = gapPx
            ) {
                val ic = currentInputConnection ?: return@makeActionKey
                val selected = ic.getSelectedText(0)
                if (!selected.isNullOrEmpty()) {
                    ic.commitText("", 1)
                } else {
                    ic.deleteSurroundingText(1, 0)
                }
            }
        )
        return row
    }

    private fun makeActionKey(
        label: String,
        bg: Int,
        fg: Int,
        border: Int,
        radius: Float,
        weight: Float,
        gapPx: Int,
        textSizeSp: Float = 14f,
        includeStartGap: Boolean = true,
        drawBorder: Boolean = theme.borderEnabled,
        onClick: () -> Unit
    ): TextView = TextView(this).apply {
        text = label
        setTextColor(fg)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, textSizeSp)
        gravity = Gravity.CENTER
        background = keyDrawable(bg, border, radius, drawBorder)
        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, weight).apply {
            if (includeStartGap) marginStart = gapPx
        }
        setOnClickListener {
            playFeedback(it)
            onClick()
        }
    }

    private fun keyDrawable(fill: Int, stroke: Int, radiusPx: Float, showBorder: Boolean): GradientDrawable =
        GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = radiusPx
            setColor(fill)
            if (showBorder && stroke != Color.TRANSPARENT) {
                setStroke(dp(1), stroke)
            }
        }

    private fun playFeedback(view: View) {
        if (theme.hapticsEnabled) {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        }
        if (theme.soundEnabled) {
            val am = getSystemService(AUDIO_SERVICE) as? AudioManager
            am?.playSoundEffect(AudioManager.FX_KEY_CLICK, 0.4f)
        }
    }

    private fun safeColor(hex: String, fallback: String): Int = try {
        Color.parseColor(hex)
    } catch (_: IllegalArgumentException) {
        Color.parseColor(fallback)
    }

    private fun dp(value: Int): Int =
        TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics
        ).toInt()
}
