package com.mathime.keyboard.ui

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.AbsoluteSizeSpan
import android.text.style.RelativeSizeSpan
import android.util.AttributeSet
import android.util.TypedValue
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.widget.LinearLayout
import android.widget.TextView
import com.mathime.keyboard.R
import com.mathime.keyboard.core.KeyAction
import com.mathime.keyboard.core.KeyDef
import com.mathime.keyboard.core.KeyRole
import com.mathime.keyboard.core.KeyboardMode
import com.mathime.keyboard.core.KeyboardState
import com.mathime.keyboard.core.MathCatalog
import com.mathime.keyboard.core.MathTab
import com.mathime.keyboard.core.MorePalette
import com.mathime.keyboard.core.ShiftState
import com.mathime.keyboard.core.TextKeymaps
import java.util.Locale

/**
 * Data-driven Android View keyboard. It paints an immutable KeyboardState and
 * reports semantic key ids. It never calls InputConnection and never stores
 * target text; MathImeService owns that boundary.
 *
 * v0.1.0 adds the math workspace: dark six-tab rail, generated Basics and
 * Greek grids, one-tap Greek case key, and honest placeholders for tabs that
 * arrive in v0.2.0.
 */
class KeyboardRootView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : LinearLayout(context, attrs) {

    fun interface KeyEventListener {
        fun onKey(keyId: String)
    }

    var keyEventListener: KeyEventListener? = null

    private val density = resources.displayMetrics.density
    private val bodyTypeface: Typeface by lazy { resources.getFont(R.font.noto_sans_variable) }
    private val mathTypeface: Typeface by lazy { resources.getFont(R.font.noto_sans_math_regular) }
    private var renderedState: KeyboardState? = null

    init {
        orientation = VERTICAL
        background = GradientDrawable().apply {
            setColor(context.getColor(R.color.keyboard_base))
        }
        setPadding(dp(4), dp(5), dp(4), dp(6))
        isFocusable = false
        isFocusableInTouchMode = false
    }

    /** Rebuild rows only when the semantic layout changes. */
    fun render(state: KeyboardState) {
        if (state == renderedState) return
        renderedState = state
        removeAllViews()
        if (state.mode == KeyboardMode.MATH) {
            renderMath(state)
        } else {
            renderOrdinary(state)
        }
    }

    private fun renderOrdinary(state: KeyboardState) {
        TextKeymaps.rows(state).forEachIndexed { index, row ->
            addView(buildRow(row, state, if (index == 0) 2 else 4))
        }
    }

    private fun renderMath(state: KeyboardState) {
        addView(buildTabRail(state.mathTab))
        if (state.mathTab == MathTab.MORE) {
            addView(buildPaletteBar(state.morePalette))
        }
        val rows = MathCatalog.symbolRows(state)
        rows.forEachIndexed { index, row ->
            addView(buildRow(row, state, if (index == 0) 5 else 4, mathStyle = true))
        }
        if (state.mathTab == MathTab.MORE) {
            // Keep the More workspace a stable three-row height even when a
            // palette (Linear, Fractions) contains only one row of keys.
            repeat((3 - rows.size).coerceAtLeast(0)) {
                addView(LinearLayout(context).apply {
                    layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, dp(46)).apply { topMargin = dp(4) }
                })
            }
        }
        addView(buildRow(MathCatalog.bottomKeys(state), state, 5))
    }

    private fun buildTabRail(activeTab: MathTab): LinearLayout {
        val rail = LinearLayout(context).apply {
            orientation = HORIZONTAL
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, dp(50))
            gravity = Gravity.CENTER_VERTICAL
            background = GradientDrawable().apply {
                setColor(context.getColor(R.color.ink))
                cornerRadius = dp(10).toFloat()
            }
            setPadding(dp(2), dp(2), dp(2), dp(2))
        }
        MathCatalog.tabs.forEachIndexed { index, spec ->
            val active = spec.tab == activeTab
            val styled = SpannableStringBuilder().apply {
                append(spec.glyph)
                setSpan(
                    AbsoluteSizeSpan(21, true),
                    0,
                    spec.glyph.length,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
                append("\n")
                val labelStart = length
                append(spec.shortLabel)
                setSpan(
                    RelativeSizeSpan(0.46f),
                    labelStart,
                    length,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
            val tab = TextView(context).apply {
                layoutParams = LayoutParams(0, LayoutParams.MATCH_PARENT, 1f).apply {
                    marginStart = if (index == 0) 0 else dp(1)
                    marginEnd = if (index == MathCatalog.tabs.lastIndex) 0 else dp(1)
                }
                gravity = Gravity.CENTER
                includeFontPadding = false
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
                setTextColor(context.getColor(if (active) R.color.white else R.color.key_surface))
                isClickable = true
                isFocusable = true
                isLongClickable = false
                contentDescription = spec.accessibleName + if (active) ", selected" else ""
                text = styled
                background = tabBackground(if (active) R.color.accent else R.color.ink, active)
                setOnClickListener { tapped ->
                    tapped.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    keyEventListener?.onKey("tab.${spec.tab.key}")
                }
            }
            rail.addView(tab)
        }
        return rail
    }

    private fun buildPaletteBar(active: MorePalette): LinearLayout {
        val bar = LinearLayout(context).apply {
            orientation = HORIZONTAL
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, dp(35)).apply { topMargin = dp(5) }
            gravity = Gravity.CENTER_VERTICAL
            background = roundedContent(
                fill = context.getColor(R.color.ink_soft),
                stroke = context.getColor(R.color.ink_soft),
                radiusPx = dp(8),
                strokeWidthPx = 0
            )
            setPadding(dp(3), dp(3), dp(3), dp(3))
        }
        MathCatalog.morePalettes.forEachIndexed { index, spec ->
            val selected = spec.palette == active
            val chip = TextView(context).apply {
                layoutParams = LayoutParams(0, LayoutParams.MATCH_PARENT, 1f).apply {
                    marginStart = if (index == 0) 0 else dp(2)
                }
                gravity = Gravity.CENTER
                includeFontPadding = false
                text = spec.label
                setTextSize(TypedValue.COMPLEX_UNIT_SP, if (spec.label.length > 8) 9.5f else 11f)
                typeface = bodyTypeface
                setTextColor(context.getColor(if (selected) R.color.ink else R.color.key_surface))
                isClickable = true
                isFocusable = true
                isLongClickable = false
                contentDescription = spec.accessibleName + if (selected) ", selected" else ""
                background = roundedContent(
                    fill = context.getColor(if (selected) R.color.key_surface else R.color.ink_soft),
                    stroke = context.getColor(if (selected) R.color.key_surface else R.color.ink_soft),
                    radiusPx = dp(6),
                    strokeWidthPx = 0
                )
                setOnClickListener { tapped ->
                    tapped.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    keyEventListener?.onKey("palette.${spec.palette.key}")
                }
            }
            bar.addView(chip)
        }
        return bar
    }

    private fun buildRow(
        items: List<KeyDef>,
        state: KeyboardState,
        topMarginDp: Int,
        mathStyle: Boolean = false
    ): LinearLayout {
        val row = LinearLayout(context).apply {
            orientation = HORIZONTAL
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, dp(46)).apply {
                topMargin = dp(topMarginDp)
            }
            gravity = Gravity.CENTER_VERTICAL
        }
        items.forEachIndexed { index, key ->
            val uppercase = state.mode == KeyboardMode.LETTERS &&
                state.lettersUppercase &&
                (key.action as? KeyAction.Insert)?.letter == true
            val displayText = if (uppercase) key.label.uppercase(Locale.ROOT) else key.label
            val isShift = key.action == KeyAction.Shift
            val isCase = key.action == KeyAction.ToggleGreekCase
            val colors = when {
                isShift && state.shift == ShiftState.ONCE -> Pair(R.color.accent, R.color.white)
                isShift && state.shift == ShiftState.LOCKED -> Pair(R.color.accent_dark, R.color.white)
                isCase && state.greekUpper -> Pair(R.color.accent, R.color.white)
                key.role == KeyRole.INPUT -> Pair(R.color.key_surface, R.color.ink)
                key.role == KeyRole.ACTION -> Pair(R.color.teal_soft, R.color.ink)
                key.role == KeyRole.ACCENT -> Pair(R.color.accent, R.color.white)
                key.role == KeyRole.RETURN -> Pair(R.color.ink, R.color.white)
                else -> Pair(R.color.key_surface, R.color.ink)
            }
            val description = when {
                uppercase -> "Capital letter $displayText"
                isShift && state.shift == ShiftState.ONCE -> "Shift on for one letter"
                isShift && state.shift == ShiftState.LOCKED -> "Caps lock on"
                else -> key.contentDescription
            }
            val keyView = TextView(context).apply {
                includeFontPadding = false
                gravity = Gravity.CENTER
                text = displayText
                isClickable = true
                isLongClickable = false
                isFocusable = true
                contentDescription = description
                typeface = typefaceFor(displayText, mathStyle)
                setTextSize(
                    TypedValue.COMPLEX_UNIT_SP,
                    textSizeFor(key, displayText, mathStyle)
                )
                setTextColor(context.getColor(colors.second))
                background = keyBackground(
                    fill = context.getColor(colors.first),
                    ripple = if (colors.second == R.color.white) 0x55FFFFFF else 0x33142A32
                )
                setOnClickListener { tapped ->
                    tapped.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    keyEventListener?.onKey(key.id)
                }
            }
            val params = LayoutParams(0, LayoutParams.MATCH_PARENT, key.weight).apply {
                marginEnd = if (index == items.lastIndex) 0 else dp(4)
            }
            row.addView(keyView, params)
        }
        return row
    }

    private fun textSizeFor(key: KeyDef, displayText: String, mathStyle: Boolean): Float = when {
        key.action == KeyAction.Shift -> 22f
        key.action == KeyAction.Backspace -> 21f
        key.action == KeyAction.Return -> 23f
        key.label == "space" -> 11f
        mathStyle -> when {
            displayText.length == 1 -> 25f
            displayText.length == 2 -> 21f
            else -> 13.5f
        }
        key.action == KeyAction.ToggleGreekCase -> 16f
        displayText.length > 1 -> 13f
        else -> 20f
    }

    private fun roundedContent(fill: Int, stroke: Int, radiusPx: Int, strokeWidthPx: Int): GradientDrawable =
        GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setColor(fill)
            cornerRadius = radiusPx.toFloat()
            if (strokeWidthPx > 0) setStroke(strokeWidthPx, stroke)
        }

    private fun keyBackground(fill: Int, ripple: Int): RippleDrawable {
        val content = roundedContent(
            fill = fill,
            stroke = context.getColor(R.color.ink),
            radiusPx = dp(8),
            strokeWidthPx = dp(1)
        )
        return RippleDrawable(ColorStateList.valueOf(ripple), content, null)
    }

    private fun tabBackground(fill: Int, active: Boolean): RippleDrawable {
        val content = roundedContent(
            fill = fill,
            stroke = fill,
            radiusPx = dp(8),
            strokeWidthPx = 0
        )
        val ripple = if (active) 0x55FFFFFF else 0x33FFFFFF
        return RippleDrawable(ColorStateList.valueOf(ripple), content, null)
    }

    /**
     * Bundled Noto fonts: Noto Sans Math draws the mathematical symbols; Noto
     * Sans variable draws prose, physics tokens, sub/superscripts and fractions.
     * Coverage was audited in research: every key label used on these pages is
     * present in one of these two files.
     */
    private fun typefaceFor(text: String, mathStyle: Boolean): Typeface {
        if (!mathStyle) return bodyTypeface
        if (text.length != 1) return bodyTypeface
        val cp = text[0].code
        val isMathSymbol = cp in 0x0370..0x03FF || // Greek
            cp in 0x2190..0x2BFF ||               // arrows, operators, shapes
            cp in 0x2100..0x214F                  // letterlike (ℏ, ℓ, ℝ ...)
        return if (isMathSymbol) mathTypeface else bodyTypeface
    }

    private fun dp(value: Int): Int = (value * density + 0.5f).toInt()
}
