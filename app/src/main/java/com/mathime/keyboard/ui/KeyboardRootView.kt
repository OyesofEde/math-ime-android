package com.mathime.keyboard.ui

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.graphics.drawable.StateListDrawable
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.util.TypedValue
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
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
import com.mathime.keyboard.core.WordEngine
import java.util.Locale

/**
 * V4 keyboard view. Samsung-style dark, one fixed height, pooled views with
 * diff-only binding, feedback on touch-DOWN + commit on UP with slide-to-
 * adjacent correction (ACTION_CANCEL never commits), backspace on DOWN with
 * accelerating repeat, prebuilt long-press variant tray, adaptive spacing,
 * word-suggestion strip in letters mode, favorites pinning by long-press.
 * Never calls InputConnection; never stores target text.
 */
class KeyboardRootView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : LinearLayout(context, attrs) {

    interface KeyEventListener {
        fun onKey(keyId: String)
        fun onVariant(baseText: String, variantText: String)
        fun onToggleFavorite(sign: String)
    }

    var keyEventListener: KeyEventListener? = null

    private object Palette {
        val BG = Color.parseColor("#171717")
        val KEY = Color.parseColor("#2B2B2B")
        val KEY_PRESSED = Color.parseColor("#484848")
        val FUNCTION = Color.parseColor("#222222")
        val FUNCTION_PRESSED = Color.parseColor("#383838")
        val CHIP_OFF = Color.parseColor("#1F1F1F")
        val CHIP_ON = Color.parseColor("#343434")
        val ACCENT = Color.parseColor("#6AA6FF")
        val RETURN_BG = Color.parseColor("#2F4A6B")
        val RETURN_PRESSED = Color.parseColor("#3A5A80")
        val TEXT = Color.parseColor("#F2F2F2")
        val TEXT_SECONDARY = Color.parseColor("#9E9E9E")
    }

    private val density = resources.displayMetrics.density
    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop
    private val bodyTypeface: Typeface by lazy { resources.getFont(R.font.noto_sans_variable) }
    private val mathTypeface: Typeface by lazy { resources.getFont(R.font.noto_sans_math_regular) }
    private val handler = Handler(Looper.getMainLooper())

    private val keyBg by lazy { stateBg(Palette.KEY, Palette.KEY_PRESSED, 8) }
    private val functionBg by lazy { stateBg(Palette.FUNCTION, Palette.FUNCTION_PRESSED, 8) }
    private val returnBg by lazy { stateBg(Palette.RETURN_BG, Palette.RETURN_PRESSED, 8) }
    private val chipOffBg by lazy { stateBg(Palette.CHIP_OFF, Palette.CHIP_ON, 16) }
    private val chipOnBg by lazy { stateBg(Palette.CHIP_ON, Palette.KEY_PRESSED, 16) }
    private val trayBg by lazy {
        GradientDrawable().apply {
            setColor(Color.parseColor("#242424"))
            cornerRadius = dp(12).toFloat()
        }
    }

    private var renderedState: KeyboardState? = null
    private var gapPx = dp(3)
    private var landscape = false

    private val strip: LinearLayout
    private val stripScroll = HorizontalScrollView(context).apply {
        isHorizontalScrollBarEnabled = false
        overScrollMode = OVER_SCROLL_NEVER
    }
    private val stripRow = LinearLayout(context).apply { orientation = HORIZONTAL }
    private val searchButton: TextView
    private val chipPool = ArrayList<TextView>()
    private val rowViews = ArrayList<LinearLayout>()
    private val keyPool = ArrayList<ArrayList<TextView>>()
    private val boundSignature = HashMap<View, String>()

    // Prebuilt variant tray (bind only on long-press).
    private val trayCells = ArrayList<TextView>()
    private val tray: LinearLayout
    private val variantPopup: PopupWindow
    private var trayBaseText: String = ""

    private data class KeyBinding(val key: KeyDef, val displayText: String)

    private class Pending(
        var view: TextView,
        var binding: KeyBinding?,
        val isChip: Boolean,
        var downX: Float,
        var downY: Float,
        var longPressed: Boolean = false,
        var repeat: Runnable? = null,
        var variantTimer: Runnable? = null
    )

    private val pending = HashMap<Int, Pending>()
    private var lastTouchUpMs = 0L

    init {
        orientation = VERTICAL
        layoutDirection = LAYOUT_DIRECTION_LTR
        textDirection = TEXT_DIRECTION_LTR
        setBackgroundColor(Palette.BG)
        setPadding(dp(4), dp(4), dp(4), dp(6))
        isFocusable = false
        isFocusableInTouchMode = false

        strip = LinearLayout(context).apply {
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

        repeat(KeyboardHeight.ROW_COUNT) {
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

        tray = LinearLayout(context).apply {
            orientation = HORIZONTAL
            background = trayBg
            setPadding(dp(4), dp(4), dp(4), dp(4))
        }
        repeat(8) {
            val cell = TextView(context).apply {
                gravity = Gravity.CENTER
                includeFontPadding = false
                setTextColor(Palette.TEXT)
                background = keyBg
                layoutParams = LayoutParams(dp(48), dp(52)).apply { marginEnd = dp(4) }
                setOnClickListener {
                    val variant = text.toString()
                    dismissVariants()
                    keyEventListener?.onVariant(trayBaseText, variant)
                }
            }
            trayCells += cell
            tray.addView(cell)
        }
        variantPopup = PopupWindow(
            tray, LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT, false
        ).apply {
            isOutsideTouchable = true
            inputMethodMode = PopupWindow.INPUT_METHOD_NOT_NEEDED
            elevation = dp(8).toFloat()
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (Build.VERSION.SDK_INT >= 35) {
            runCatching { setRequestedFrameRate(display?.refreshRate ?: 60f) }
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val metrics = resources.displayMetrics
        val screenHeightDp = (metrics.heightPixels / density).toInt()
        landscape = metrics.widthPixels > metrics.heightPixels
        var totalPx = dp(KeyboardHeight.totalDp(screenHeightDp, landscape))
        val parentMode = MeasureSpec.getMode(heightMeasureSpec)
        val parentSize = MeasureSpec.getSize(heightMeasureSpec)
        if (parentMode != MeasureSpec.UNSPECIFIED && parentSize in 1 until totalPx) {
            totalPx = parentSize
        }
        val heightSpec = MeasureSpec.makeMeasureSpec(totalPx, MeasureSpec.EXACTLY)
        super.onMeasure(widthMeasureSpec, heightSpec)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w <= 0) return
        val widthDp = (w / density).toInt()
        gapPx = dp(KeyboardHeight.gapDp(widthDp))
        // Tablet/foldable: cap content at 620dp, centered via side padding.
        val capPad = maxOf(0, (widthDp - KeyboardHeight.MAX_CONTENT_WIDTH_DP) / 2)
        val side = dp(KeyboardHeight.sidePaddingDp(widthDp) + capPad)
        setPadding(side, dp(4), side, dp(6))
        strip.layoutParams = LayoutParams(
            LayoutParams.MATCH_PARENT, dp(KeyboardHeight.stripDp(landscape))
        )
        boundSignature.clear()
        renderedState?.let { val s = it; renderedState = null; render(s) }
    }

    override fun onDetachedFromWindow() {
        cancelTimers()
        super.onDetachedFromWindow()
    }

    fun cancelTimers() {
        handler.removeCallbacksAndMessages(null)
        pending.values.forEach { it.view.isPressed = false }
        pending.clear()
        dismissVariants()
    }

    /** Diff-only render: unchanged pooled views are not rebound. */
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
                    if (view.visibility != GONE) view.visibility = GONE
                } else {
                    if (view.visibility != VISIBLE) view.visibility = VISIBLE
                    bindKey(view, key, state, c == rowKeys.lastIndex)
                }
            }
        }
    }

    private data class Chip(
        val id: String, val label: String, val selected: Boolean,
        val desc: String, val textSp: Float, val pinSign: String? = null
    )

    private fun renderStrip(state: KeyboardState, previous: KeyboardState?) {
        val inSearch = state.mode == KeyboardMode.SEARCH
        searchButton.text = if (inSearch) "←" else "⌕"
        searchButton.contentDescription = if (inSearch) "Close sign search" else "Search signs by name"
        searchButton.tag = if (inSearch) "strip.closeSearch" else "strip.search"

        val chips: List<Chip> = when (state.mode) {
            KeyboardMode.MATH -> MathCatalog.categoryKeys().map { key ->
                val category = (key.action as KeyAction.SwitchCategory).category
                Chip(key.id, key.label, category == state.category, key.contentDescription, 13f)
            }
            KeyboardMode.SEARCH -> {
                val queryChip = Chip(
                    "strip.query",
                    if (state.searchQuery.isEmpty()) "type a sign name…" else "⌕ ${state.searchQuery}",
                    true, "Search query ${state.searchQuery}", 13f
                )
                val results = MathCatalog.search(state.searchQuery).mapIndexed { index, sign ->
                    Chip("search.$index", sign.text, false, "Insert ${sign.name}", 19f)
                }
                listOf(queryChip) + results
            }
            KeyboardMode.LETTERS -> {
                val out = ArrayList<Chip>()
                // Word suggestions first (English words only).
                WordEngine.suggest(state.currentWord, state.personalWords, state.privateMode)
                    .forEachIndexed { index, word ->
                        out += Chip("suggest.$index", word, index == 0, "Use word $word", 15f)
                    }
                state.favorites.forEachIndexed { index, sign ->
                    out += Chip("fav.$index", "★$sign", false,
                        "Insert favorite ${MathCatalog.nameOf(sign)}. Long-press to unpin", 16f, sign)
                }
                state.recents.forEachIndexed { index, sign ->
                    out += Chip("recent.$index", sign, false,
                        "Insert ${MathCatalog.nameOf(sign)}. Long-press to pin", 18f, sign)
                }
                if (out.isEmpty()) {
                    out += Chip("cat.basics", "∑  math signs", false, "Open math signs", 13f)
                }
                out
            }
            else -> {
                if (state.recents.isEmpty()) {
                    listOf(Chip("cat.basics", "∑  math signs", false, "Open math signs", 13f))
                } else {
                    state.recents.mapIndexed { index, sign ->
                        Chip("recent.$index", sign, false,
                            "Insert ${MathCatalog.nameOf(sign)}. Long-press to pin", 18f, sign)
                    }
                }
            }
        }

        for (i in chipPool.indices) {
            val view = chipPool[i]
            val chip = chips.getOrNull(i)
            if (chip == null) {
                if (view.visibility != GONE) view.visibility = GONE
                continue
            }
            if (view.visibility != VISIBLE) view.visibility = VISIBLE
            val signature = chip.id + "|" + chip.label + "|" + chip.selected + "|" + chip.textSp
            if (boundSignature[view] == signature) continue
            boundSignature[view] = signature
            view.text = chip.label
            view.tag = chip.id
            view.setTag(R.id.chip_pin_sign, chip.pinSign)
            view.contentDescription = chip.desc + if (chip.selected) ", selected" else ""
            view.isSelected = chip.selected
            view.background = if (chip.selected) chipOnBg else chipOffBg
            view.setTextColor(
                when {
                    chip.selected && state.mode == KeyboardMode.MATH -> Palette.ACCENT
                    chip.selected -> Palette.TEXT
                    state.mode == KeyboardMode.MATH -> Palette.TEXT_SECONDARY
                    else -> Palette.TEXT
                }
            )
            view.setTextSize(TypedValue.COMPLEX_UNIT_SP, chip.textSp)
        }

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
        val signature = key.id + "|" + displayText + "|" + key.role + "|" + key.weight +
            "|" + isLast + "|" + shiftActive + "|" + caseActive + "|" + key.hasVariants +
            "|" + gapPx
        if (boundSignature[view] == signature) return
        boundSignature[view] = signature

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
        view.foreground = if (key.hasVariants) variantDot() else null
        view.layoutParams = LayoutParams(0, LayoutParams.MATCH_PARENT, key.weight).apply {
            marginEnd = if (isLast) 0 else gapPx
        }
    }

    private fun variantDot(): LayerDrawable {
        val dot = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(Palette.TEXT_SECONDARY)
            setSize(dp(4), dp(4))
        }
        return LayerDrawable(arrayOf(dot)).apply {
            setLayerGravity(0, Gravity.TOP or Gravity.END)
            setLayerInset(0, 0, dp(5), dp(5), 0)
        }
    }

    private fun makeKey(): TextView {
        val view = TextView(context).apply {
            gravity = Gravity.CENTER
            includeFontPadding = false
            isClickable = true
            isFocusable = true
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
            setPadding(dp(11), 0, dp(11), 0)
            background = chipOffBg
            setTextColor(Palette.TEXT)
            layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, dp(32)).apply {
                marginEnd = dp(4)
            }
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
            layoutParams = LayoutParams(dp(44), dp(32)).apply { marginEnd = dp(4) }
        }
        attachTouch(view, isChip = true)
        return view
    }

    /**
     * Feedback DOWN, commit UP (Luna/Samsung semantics), slide-to-adjacent
     * correction across the visual gap (continuous hit regions), cancel
     * never commits, backspace commits DOWN and accelerates, long-press
     * opens the prebuilt variant tray without committing the base.
     * Per-pointer state for multi-touch.
     */
    private fun attachTouch(view: TextView, isChip: Boolean) {
        view.setOnTouchListener { v, event ->
            val pointerId = event.getPointerId(event.actionIndex)
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                    val p = Pending(
                        v as TextView,
                        if (isChip) null else v.tag as? KeyBinding,
                        isChip, event.rawX, event.rawY
                    )
                    pending[pointerId] = p
                    v.isPressed = true
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    if (!isChip && p.binding?.key?.action == KeyAction.Backspace) {
                        keyEventListener?.onKey(p.binding!!.key.id)
                        scheduleRepeat(pointerId, p, System.currentTimeMillis())
                    }
                    scheduleLongPress(pointerId, p)
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val p = pending[pointerId] ?: return@setOnTouchListener true
                    if (!p.isChip && !p.longPressed) slideToAdjacent(p, event.rawX, event.rawY)
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> {
                    val p = pending.remove(pointerId)
                    lastTouchUpMs = System.currentTimeMillis()
                    if (p != null) {
                        cancelPendingTimers(p)
                        p.view.isPressed = false
                        val moved = kotlin.math.abs(event.rawX - p.downX) > touchSlop * 3 ||
                            kotlin.math.abs(event.rawY - p.downY) > touchSlop * 3
                        if (!p.longPressed && !(p.isChip && moved)) {
                            if (p.isChip) {
                                (p.view.tag as? String)?.let { id ->
                                    if (id != "strip.query") keyEventListener?.onKey(id)
                                }
                            } else if (p.binding?.key?.action != KeyAction.Backspace) {
                                p.binding?.let { keyEventListener?.onKey(it.key.id) }
                            }
                        }
                    }
                    true
                }
                MotionEvent.ACTION_CANCEL -> {
                    val p = pending.remove(pointerId)
                    if (p != null) {
                        cancelPendingTimers(p)
                        p.view.isPressed = false
                    }
                    true
                }
                else -> false
            }
        }
        view.setOnClickListener { v ->
            if (System.currentTimeMillis() - lastTouchUpMs < 300) return@setOnClickListener
            if (isChip) {
                (v.tag as? String)?.let { id ->
                    if (id != "strip.query") keyEventListener?.onKey(id)
                }
            } else {
                (v.tag as? KeyBinding)?.let { keyEventListener?.onKey(it.key.id) }
            }
        }
    }

    private fun cancelPendingTimers(p: Pending) {
        p.repeat?.let { handler.removeCallbacks(it) }
        p.variantTimer?.let { handler.removeCallbacks(it) }
        p.repeat = null
        p.variantTimer = null
    }

    private fun scheduleRepeat(pointerId: Int, p: Pending, startMs: Long) {
        val repeat = object : Runnable {
            override fun run() {
                if (pending[pointerId] !== p) return
                p.binding?.let { keyEventListener?.onKey(it.key.id) }
                val elapsed = System.currentTimeMillis() - startMs
                val interval = when {
                    elapsed < 1500 -> 55L
                    elapsed < 3000 -> 40L
                    else -> 32L
                }
                handler.postDelayed(this, interval)
            }
        }
        p.repeat = repeat
        handler.postDelayed(repeat, REPEAT_DELAY_MS)
    }

    private fun scheduleLongPress(pointerId: Int, p: Pending) {
        val timer = Runnable {
            if (pending[pointerId] !== p) return@Runnable
            if (p.isChip) {
                val sign = p.view.getTag(R.id.chip_pin_sign) as? String
                if (sign != null) {
                    p.longPressed = true
                    p.view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                    keyEventListener?.onToggleFavorite(sign)
                }
            } else {
                val binding = p.binding ?: return@Runnable
                val variants = variantsForBinding(binding)
                if (variants.isNotEmpty()) {
                    p.longPressed = true
                    showVariants(p.view, binding.displayText, variants)
                }
            }
        }
        p.variantTimer = timer
        handler.postDelayed(timer, LONG_PRESS_MS)
    }

    /** Continuous hit region: gaps belong half to each neighbour. */
    private fun slideToAdjacent(p: Pending, rawX: Float, rawY: Float) {
        val row = p.view.parent as? LinearLayout ?: return
        val loc = IntArray(2)
        row.getLocationOnScreen(loc)
        val x = rawX - loc[0]
        val y = rawY - loc[1]
        if (y < -dp(10) || y > row.height + dp(10)) return
        for (i in 0 until row.childCount) {
            val child = row.getChildAt(i) as? TextView ?: continue
            if (child.visibility != VISIBLE) continue
            val left = child.left - gapPx / 2
            val right = child.right + gapPx / 2
            if (x >= left && x < right && child !== p.view) {
                val binding = child.tag as? KeyBinding ?: return
                p.view.isPressed = false
                cancelPendingTimers(p)
                p.view = child
                p.binding = binding
                child.isPressed = true
                child.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                val pointerId = pending.entries.firstOrNull { it.value === p }?.key ?: return
                scheduleLongPress(pointerId, p)
                return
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
        anchor.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
        trayBaseText = baseText
        for (i in trayCells.indices) {
            val cell = trayCells[i]
            val variant = variants.getOrNull(i)
            if (variant == null) {
                cell.visibility = GONE
            } else {
                cell.visibility = VISIBLE
                cell.text = variant
                cell.contentDescription = "Insert ${MathCatalog.nameOf(variant)}"
                cell.typeface = typefaceFor(variant, true)
                cell.setTextSize(TypedValue.COMPLEX_UNIT_SP, if (variant.length == 1) 22f else 15f)
                (cell.layoutParams as LayoutParams).marginEnd =
                    if (i == variants.lastIndex) 0 else dp(4)
            }
        }
        tray.measure(
            MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED),
            MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
        )
        val x = anchor.left - (tray.measuredWidth - anchor.width) / 2
        if (variantPopup.isShowing) variantPopup.dismiss()
        variantPopup.showAsDropDown(anchor, x - anchor.left, -(anchor.height + tray.measuredHeight + dp(6)))
    }

    private fun dismissVariants() {
        if (variantPopup.isShowing) variantPopup.dismiss()
    }

    private fun textSizeFor(key: KeyDef, displayText: String, state: KeyboardState): Float = when {
        key.action == KeyAction.Shift -> 20f
        key.action == KeyAction.Backspace -> 20f
        key.action == KeyAction.Return -> if (displayText.length > 1) 14f else 21f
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

    private fun typefaceFor(text: String, mathStyle: Boolean): Typeface {
        if (!mathStyle || text.length != 1) return bodyTypeface
        val cp = text[0].code
        val isMathSymbol = cp in 0x0370..0x03FF ||
            cp in 0x2190..0x2BFF ||
            cp in 0x2100..0x214F ||
            cp in 0x27C0..0x27EF
        return if (isMathSymbol) mathTypeface else bodyTypeface
    }

    private fun dp(value: Int): Int = (value * density + 0.5f).toInt()

    private companion object {
        const val REPEAT_DELAY_MS = 350L
        const val LONG_PRESS_MS = 350L
    }
}
