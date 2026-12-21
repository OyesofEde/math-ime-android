package com.mathime.keyboard.ui

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.util.TypedValue
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.PopupWindow
import android.widget.TextView
import com.mathime.keyboard.R
import com.mathime.keyboard.core.KeyAction
import com.mathime.keyboard.core.KeyDef
import com.mathime.keyboard.core.KeyRole
import com.mathime.keyboard.core.KeyboardHeight
import com.mathime.keyboard.core.KeyboardMode
import com.mathime.keyboard.core.KeyboardState
import com.mathime.keyboard.core.MathCatalog
import com.mathime.keyboard.core.ShiftState
import com.mathime.keyboard.core.TextKeymaps
import java.util.Locale

/**
 * V3 keyboard view: Samsung-style dark theme, one fixed height in every mode,
 * touch-down commit, pooled key views (bind-only render, no rebuilds),
 * backspace auto-repeat and long-press variant trays.
 *
 * It paints an immutable [KeyboardState] and reports semantic key ids.
 * It never calls InputConnection and never stores target text.
 */
class KeyboardRootView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : LinearLayout(context, attrs) {

    interface KeyEventListener {
        fun onKey(keyId: String)
        fun onVariant(baseText: String, variantText: String)
    }

    var keyEventListener: KeyEventListener? = null

    // Samsung One UI dark look-alike palette (worker spec, calm, no strokes).
    private object Palette {
        val BG = Color.parseColor("#171717")
        val KEY = Color.parseColor("#2B2B2B")
        val KEY_PRESSED = Color.parseColor("#3A3A3A")
        val FUNCTION = Color.parseColor("#222222")
        val FUNCTION_PRESSED = Color.parseColor("#303030")
        val CHIP_OFF = Color.parseColor("#1F1F1F")
        val CHIP_ON = Color.parseColor("#343434")
        val ACCENT = Color.parseColor("#6AA6FF")
        val RETURN_BG = Color.parseColor("#2F4A6B")
        val RETURN_PRESSED = Color.parseColor("#3A5A80")
        val TEXT = Color.parseColor("#F2F2F2")
        val TEXT_SECONDARY = Color.parseColor("#9E9E9E")
    }

    private val density = resources.displayMetrics.density
    private val bodyTypeface: Typeface by lazy { resources.getFont(R.font.noto_sans_variable) }
    private val mathTypeface: Typeface by lazy { resources.getFont(R.font.noto_sans_math_regular) }
    private val handler = Handler(Looper.getMainLooper())

    // Cached drawables: created once, shared by every pooled key.
    private val keyBg by lazy { stateBg(Palette.KEY, Palette.KEY_PRESSED, 8) }
    private val functionBg by lazy { stateBg(Palette.FUNCTION, Palette.FUNCTION_PRESSED, 8) }
    private val returnBg by lazy { stateBg(Palette.RETURN_BG, Palette.RETURN_PRESSED, 8) }
    private val chipOffBg by lazy { stateBg(Palette.CHIP_OFF, Palette.CHIP_ON, 14) }
    private val chipOnBg by lazy { stateBg(Palette.CHIP_ON, Palette.KEY_PRESSED, 14) }
    private val trayBg by lazy {
        GradientDrawable().apply {
            setColor(Color.parseColor("#242424"))
            cornerRadius = dp(12).toFloat()
        }
    }

    private var renderedState: KeyboardState? = null
    private var variantPopup: PopupWindow? = null

    // Pooled structure, built once: strip + 4 rows x up to 10 keys.
    private val stripScroll = HorizontalScrollView(context).apply {
        isHorizontalScrollBarEnabled = false
        overScrollMode = OVER_SCROLL_NEVER
    }
    private val stripRow = LinearLayout(context).apply { orientation = HORIZONTAL }
    private val searchButton: TextView
    private val chipPool = ArrayList<TextView>()
    private val rowViews = ArrayList<LinearLayout>()
    private val keyPool = ArrayList<ArrayList<TextView>>()

    init {
        orientation = VERTICAL
        setBackgroundColor(Palette.BG)
        setPadding(dp(4), dp(4), dp(4), dp(6))
        isFocusable = false
        isFocusableInTouchMode = false

        // Strip: [search/close button][scrollable chips]
        val strip = LinearLayout(context).apply {
            orientation = HORIZONTAL
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, dp(KeyboardHeight.STRIP_DP))
            gravity = Gravity.CENTER_VERTICAL
        }
        searchButton = makeStripButton()
        strip.addView(searchButton)
        stripScroll.layoutParams = LayoutParams(0, LayoutParams.MATCH_PARENT, 1f)
        stripRow.gravity = Gravity.CENTER_VERTICAL
        stripScroll.addView(stripRow)
        strip.addView(stripScroll)
        addView(strip)

        repeat(24) {
            val chip = makeChip()
            chipPool += chip
            stripRow.addView(chip)
        }

        repeat(KeyboardHeight.ROW_COUNT) { rowIndex ->
            val row = LinearLayout(context).apply {
                orientation = HORIZONTAL
                layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f).apply {
                    topMargin = dp(5)
                }
            }
            val keys = ArrayList<TextView>()
            repeat(10) {
                val key = makeKey()
                keys += key
                row.addView(key)
            }
            keyPool += keys
            rowViews += row
            addView(row)
        }
    }

    /** Fixed total height: same in letters, numbers, math and search. */
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val metrics = resources.displayMetrics
        val screenHeightDp = (metrics.heightPixels / density).toInt()
        val landscape = metrics.widthPixels > metrics.heightPixels
        var totalPx = dp(KeyboardHeight.totalDp(screenHeightDp, landscape))
        // Never exceed the window the system actually gave us (split-screen,
        // multi-window): honour a bounded parent spec.
        val parentMode = MeasureSpec.getMode(heightMeasureSpec)
        val parentSize = MeasureSpec.getSize(heightMeasureSpec)
        if (parentMode != MeasureSpec.UNSPECIFIED && parentSize in 1 until totalPx) {
            totalPx = parentSize
        }
        val heightSpec = MeasureSpec.makeMeasureSpec(totalPx, MeasureSpec.EXACTLY)
        super.onMeasure(widthMeasureSpec, heightSpec)
    }

    override fun onDetachedFromWindow() {
        handler.removeCallbacksAndMessages(null)
        dismissVariants()
        super.onDetachedFromWindow()
    }

    /** Bind-only render: pooled views are relabelled, never rebuilt. */
    fun render(state: KeyboardState) {
        if (state == renderedState) return
        val previous = renderedState
        renderedState = state
        renderStrip(state, previous)
        val rows: List<List<KeyDef>> = when (state.mode) {
            KeyboardMode.MATH -> MathCatalog.symbolRows(state) + listOf(MathCatalog.bottomKeys(state))
            else -> TextKeymaps.rows(state)
        }
        for (r in 0 until KeyboardHeight.ROW_COUNT) {
            val rowKeys = rows.getOrNull(r).orEmpty()
            val pool = keyPool[r]
            for (c in pool.indices) {
                val view = pool[c]
                val key = rowKeys.getOrNull(c)
                if (key == null) {
                    view.visibility = GONE
                } else {
                    view.visibility = VISIBLE
                    bindKey(view, key, state, c == rowKeys.lastIndex)
                }
            }
        }
    }

    private fun renderStrip(state: KeyboardState, previous: KeyboardState?) {
        // Search button: magnifier normally, back arrow inside search.
        val inSearch = state.mode == KeyboardMode.SEARCH
        searchButton.text = if (inSearch) "←" else "⌕"
        searchButton.contentDescription = if (inSearch) "Close sign search" else "Search signs by name"
        searchButton.tag = if (inSearch) "strip.closeSearch" else "strip.search"

        data class Chip(val id: String, val label: String, val selected: Boolean, val desc: String)
        val chips: List<Chip> = when (state.mode) {
            KeyboardMode.MATH -> MathCatalog.categoryKeys().map { key ->
                val category = (key.action as KeyAction.SwitchCategory).category
                Chip(key.id, key.label, category == state.category, key.contentDescription)
            }
            KeyboardMode.SEARCH -> {
                val queryChip = Chip(
                    "strip.query",
                    if (state.searchQuery.isEmpty()) "type a sign name…" else "⌕ ${state.searchQuery}",
                    true,
                    "Search query ${state.searchQuery}"
                )
                val results = MathCatalog.search(state.searchQuery).mapIndexed { index, sign ->
                    Chip("search.$index", sign.text, false, "Insert ${sign.name}")
                }
                listOf(queryChip) + results
            }
            else -> {
                if (state.recents.isEmpty()) {
                    listOf(Chip("cat.basics", "∑  math signs", false, "Open math signs"))
                } else {
                    state.recents.mapIndexed { index, sign ->
                        Chip("recent.$index", sign, false, "Insert ${MathCatalog.nameOf(sign)}")
                    }
                }
            }
        }

        for (i in chipPool.indices) {
            val view = chipPool[i]
            val chip = chips.getOrNull(i)
            if (chip == null) {
                view.visibility = GONE
            } else {
                view.visibility = VISIBLE
                view.text = chip.label
                view.tag = chip.id
                view.contentDescription = chip.desc
                view.background = if (chip.selected) chipOnBg else chipOffBg
                view.setTextColor(
                    when {
                        chip.selected && state.mode == KeyboardMode.MATH -> Palette.ACCENT
                        chip.selected -> Palette.TEXT
                        state.mode == KeyboardMode.MATH -> Palette.TEXT_SECONDARY
                        else -> Palette.TEXT
                    }
                )
                view.setTextSize(
                    TypedValue.COMPLEX_UNIT_SP,
                    when {
                        state.mode == KeyboardMode.SEARCH && i > 0 -> 19f
                        state.mode != KeyboardMode.MATH && state.mode != KeyboardMode.SEARCH -> 18f
                        else -> 13f
                    }
                )
            }
        }

        // Keep the selected category visible without animating every render.
        if (state.mode == KeyboardMode.MATH && previous?.category != state.category) {
            val index = chips.indexOfFirst { it.selected }
            if (index >= 0) {
                stripScroll.post {
                    val chip = chipPool[index]
                    val target = chip.left - (stripScroll.width - chip.width) / 2
                    stripScroll.scrollTo(target.coerceAtLeast(0), 0)
                }
            }
        } else if (previous?.mode != state.mode) {
            stripScroll.scrollTo(0, 0)
        }
    }

    private fun bindKey(view: TextView, key: KeyDef, state: KeyboardState, isLast: Boolean) {
        val uppercase = state.mode == KeyboardMode.LETTERS &&
            state.lettersUppercase &&
            (key.action as? KeyAction.Insert)?.letter == true
        val displayText = if (uppercase) key.label.uppercase(Locale.ROOT) else key.label
        val isShift = key.action == KeyAction.Shift
        val isCase = key.action == KeyAction.ToggleGreekCase
        val shiftActive = isShift && state.shift != ShiftState.OFF
        val caseActive = isCase && state.greekUpper

        view.text = displayText
        view.tag = KeyBinding(key, displayText)
        view.contentDescription = when {
            uppercase -> "Capital letter $displayText"
            isShift && state.shift == ShiftState.ONCE -> "Shift on for one letter"
            isShift && state.shift == ShiftState.LOCKED -> "Caps lock on"
            else -> key.contentDescription
        }
        view.typeface = typefaceFor(displayText, state.mode == KeyboardMode.MATH)
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, textSizeFor(key, displayText, state))
        view.background = when (key.role) {
            KeyRole.RETURN -> returnBg
            KeyRole.ACTION, KeyRole.ACCENT -> functionBg
            KeyRole.INPUT -> keyBg
        }
        view.setTextColor(
            when {
                shiftActive || caseActive -> Palette.ACCENT
                key.role == KeyRole.ACCENT -> Palette.ACCENT
                key.label == "space" -> Palette.TEXT_SECONDARY
                else -> Palette.TEXT
            }
        )
        view.layoutParams = LinearLayout.LayoutParams(0, LayoutParams.MATCH_PARENT, key.weight).apply {
            marginEnd = if (isLast) 0 else dp(4)
        }
    }

    private data class KeyBinding(val key: KeyDef, val displayText: String)

    private fun makeKey(): TextView {
        val view = TextView(context).apply {
            gravity = Gravity.CENTER
            includeFontPadding = false
            isClickable = true
            isFocusable = true
            isLongClickable = false
            background = keyBg
            setTextColor(Palette.TEXT)
        }
        attachTouch(view, isChip = false)
        return view
    }

    private fun makeChip(): TextView {
        val view = TextView(context).apply {
            gravity = Gravity.CENTER
            includeFontPadding = false
            isClickable = true
            isFocusable = true
            setPadding(dp(12), 0, dp(12), 0)
            background = chipOffBg
            setTextColor(Palette.TEXT)
            layoutParams = LinearLayout.LayoutParams(
                LayoutParams.WRAP_CONTENT, dp(34)
            ).apply { marginEnd = dp(4) }
        }
        attachTouch(view, isChip = true)
        return view
    }

    private fun makeStripButton(): TextView {
        val view = TextView(context).apply {
            gravity = Gravity.CENTER
            includeFontPadding = false
            isClickable = true
            isFocusable = true
            text = "⌕"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
            setTextColor(Palette.TEXT_SECONDARY)
            background = chipOffBg
            layoutParams = LinearLayout.LayoutParams(dp(40), dp(34)).apply { marginEnd = dp(4) }
        }
        attachTouch(view, isChip = true)
        return view
    }

    /**
     * Touch-down commit: the key fires the moment the finger lands, like
     * Samsung/Gboard. Backspace repeats while held. Holding a key with
     * variants opens the variant tray; the base is already committed and
     * choosing a variant replaces it.
     */
    private fun attachTouch(view: TextView, isChip: Boolean) {
        var repeatRunnable: Runnable? = null
        var variantRunnable: Runnable? = null
        var lastTouchFireMs = 0L

        fun cancelTimers() {
            repeatRunnable?.let { handler.removeCallbacks(it) }
            variantRunnable?.let { handler.removeCallbacks(it) }
            repeatRunnable = null
            variantRunnable = null
        }

        view.setOnTouchListener { v, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    v.isPressed = true
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    lastTouchFireMs = System.currentTimeMillis()
                    if (isChip) {
                        (v.tag as? String)?.let { id ->
                            if (id != "strip.query") keyEventListener?.onKey(id)
                        }
                    } else {
                        val binding = v.tag as? KeyBinding
                        if (binding != null) {
                            keyEventListener?.onKey(binding.key.id)
                            if (binding.key.action == KeyAction.Backspace) {
                                val repeat = object : Runnable {
                                    override fun run() {
                                        keyEventListener?.onKey(binding.key.id)
                                        handler.postDelayed(this, REPEAT_INTERVAL_MS)
                                    }
                                }
                                repeatRunnable = repeat
                                handler.postDelayed(repeat, REPEAT_DELAY_MS)
                            }
                            val variants = variantsForBinding(binding)
                            if (variants.isNotEmpty()) {
                                val show = Runnable { showVariants(v, binding.displayText, variants) }
                                variantRunnable = show
                                handler.postDelayed(show, LONG_PRESS_MS)
                            }
                        }
                    }
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    v.isPressed = false
                    cancelTimers()
                    true
                }
                else -> false
            }
        }
        // Accessibility (TalkBack) activation arrives as a click, not a touch.
        view.setOnClickListener { v ->
            if (System.currentTimeMillis() - lastTouchFireMs < 300) return@setOnClickListener
            if (isChip) {
                (v.tag as? String)?.let { id ->
                    if (id != "strip.query") keyEventListener?.onKey(id)
                }
            } else {
                (v.tag as? KeyBinding)?.let { keyEventListener?.onKey(it.key.id) }
            }
        }
    }

    private fun variantsForBinding(binding: KeyBinding): List<String> {
        val base = when (val action = binding.key.action) {
            is KeyAction.Insert -> action.text
            is KeyAction.InsertSign -> action.text
            else -> return emptyList()
        }
        return MathCatalog.variantsFor(base)
    }

    private fun showVariants(anchor: View, baseText: String, variants: List<String>) {
        dismissVariants()
        anchor.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
        val tray = LinearLayout(context).apply {
            orientation = HORIZONTAL
            background = trayBg
            setPadding(dp(4), dp(4), dp(4), dp(4))
        }
        val popup = PopupWindow(
            tray,
            LayoutParams.WRAP_CONTENT,
            LayoutParams.WRAP_CONTENT,
            false
        ).apply {
            isOutsideTouchable = true
            inputMethodMode = PopupWindow.INPUT_METHOD_NOT_NEEDED
            elevation = dp(8).toFloat()
        }
        variants.forEach { variant ->
            val cell = TextView(context).apply {
                gravity = Gravity.CENTER
                includeFontPadding = false
                text = variant
                contentDescription = "Insert ${MathCatalog.nameOf(variant)}"
                typeface = typefaceFor(variant, true)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, if (variant.length == 1) 22f else 15f)
                setTextColor(Palette.TEXT)
                background = keyBg
                layoutParams = LinearLayout.LayoutParams(dp(46), dp(50)).apply {
                    marginEnd = dp(4)
                }
                setOnClickListener {
                    popup.dismiss()
                    keyEventListener?.onVariant(baseText, variant)
                }
            }
            tray.addView(cell)
        }
        variantPopup = popup
        // Show above the anchor key, clamped by the window manager.
        tray.measure(
            MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED),
            MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
        )
        val x = anchor.left - (tray.measuredWidth - anchor.width) / 2
        popup.showAsDropDown(anchor, x - anchor.left, -(anchor.height + tray.measuredHeight + dp(6)))
    }

    private fun dismissVariants() {
        variantPopup?.dismiss()
        variantPopup = null
    }

    private fun textSizeFor(key: KeyDef, displayText: String, state: KeyboardState): Float = when {
        key.action == KeyAction.Shift -> 20f
        key.action == KeyAction.Backspace -> 20f
        key.action == KeyAction.Return -> 21f
        key.label == "space" -> 11f
        key.action == KeyAction.ToggleGreekCase -> 15f
        state.mode == KeyboardMode.MATH -> when {
            displayText.length == 1 -> 23f
            displayText.length == 2 -> 18f
            else -> 13f
        }
        displayText.length > 1 -> 13f
        else -> 20f
    }

    private fun stateBg(normal: Int, pressed: Int, radiusDp: Int): StateListDrawable {
        fun shape(color: Int) = GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radiusDp).toFloat()
        }
        return StateListDrawable().apply {
            addState(intArrayOf(android.R.attr.state_pressed), shape(pressed))
            addState(intArrayOf(), shape(normal))
        }
    }

    /**
     * Bundled Noto fonts: Noto Sans Math draws mathematical symbols; Noto
     * Sans draws prose, tokens, scripts and fractions. Coverage of every
     * catalog glyph in at least one bundled font was verified offline.
     */
    private fun typefaceFor(text: String, mathStyle: Boolean): Typeface {
        if (!mathStyle || text.length != 1) return bodyTypeface
        val cp = text[0].code
        val isMathSymbol = cp in 0x0370..0x03FF || // Greek
            cp in 0x2190..0x2BFF ||               // arrows, operators, shapes
            cp in 0x2100..0x214F ||               // letterlike
            cp in 0x27C0..0x27EF                  // misc math (⟂ ⟦ ⟶ …)
        return if (isMathSymbol) mathTypeface else bodyTypeface
    }

    private fun dp(value: Int): Int = (value * density + 0.5f).toInt()

    private companion object {
        const val REPEAT_DELAY_MS = 400L
        const val REPEAT_INTERVAL_MS = 50L
        const val LONG_PRESS_MS = 350L
    }
}
