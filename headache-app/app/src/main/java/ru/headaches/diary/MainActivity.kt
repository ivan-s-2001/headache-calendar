package ru.headaches.diary

import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.os.Bundle
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.text.InputFilter
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import android.widget.*
import com.kizitonwose.calendar.core.CalendarDay
import com.kizitonwose.calendar.core.DayPosition
import com.kizitonwose.calendar.view.CalendarView
import com.kizitonwose.calendar.view.MonthDayBinder
import com.kizitonwose.calendar.view.ViewContainer
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

class MainActivity : Activity() {
    private val ru = Locale("ru", "RU")
    private val bg = Color.rgb(250,248,245)
    private val ink = Color.rgb(40,34,48)
    private val muted = Color.rgb(106,99,112)
    private val purple = Color.rgb(105,75,151)
    private val lilac = Color.rgb(237,230,248)
    private val mark = Color.rgb(172,61,83)
    private val markLight = Color.rgb(250,226,228)
    private val border = Color.rgb(224,217,225)
    private lateinit var storage: LocalDiary
    private var entries = mutableMapOf<LocalDate, Entry>()
    private lateinit var calendar: CalendarView
    private lateinit var monthTitle: TextView
    private lateinit var count: TextView
    private lateinit var summary: TextView
    private lateinit var todayButton: TextView
    private lateinit var prevButton: TextView
    private lateinit var nextButton: TextView
    private lateinit var latest: TextView
    private var visibleMonth = YearMonth.now()
    private var today = LocalDate.now()
    private var startMonth = YearMonth.of(1900, 1)
    private fun dp(value: Int) = (value * resources.displayMetrics.density + 0.5f).toInt()
    private fun text(value: String, size: Float, color: Int = ink, bold: Boolean = false): TextView =
        TextView(this).apply {
            this.text = value; textSize = size; setTextColor(color)
            typeface = if (bold) Typeface.create("sans-serif-medium", Typeface.NORMAL) else Typeface.create("sans-serif", Typeface.NORMAL)
            includeFontPadding = false
        }
    private fun round(color: Int, radius: Int, stroke: Int = Color.TRANSPARENT) = GradientDrawable().apply {
        setColor(color); cornerRadius = dp(radius).toFloat()
        if (stroke != Color.TRANSPARENT) setStroke(dp(1), stroke)
    }
    private fun touch(color: Int, radius: Int = 16, stroke: Int = Color.TRANSPARENT) =
        RippleDrawable(ColorStateList.valueOf(0x25000000), round(color, radius, stroke), round(Color.WHITE, radius))
    private fun stack() = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    private fun row() = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
    private fun add(p: LinearLayout, view: View, margin: Int = 0, h: Int = -2) {
        p.addView(view, LinearLayout.LayoutParams(-1, if (h > 0) dp(h) else h).apply { topMargin = dp(margin) })
    }
    private fun inset(p: LinearLayout, amount: Int = 20) { p.setPadding(dp(amount), 0, dp(amount), 0) }
    private fun button(label: String, color: Int, foreground: Int, action: () -> Unit): TextView =
        text(label, 15f, foreground, true).apply {
            gravity = Gravity.CENTER; minHeight = dp(48); setPadding(dp(13), dp(12), dp(13), dp(12))
            background = touch(color); isClickable = true; isFocusable = true; setOnClickListener { action() }
        }
    private fun monthName(month: YearMonth): String =
        month.month.getDisplayName(TextStyle.FULL_STANDALONE, ru).replaceFirstChar { it.titlecase(ru) } + " " + month.year
    private fun dateName(date: LocalDate): String = date.format(DateTimeFormatter.ofPattern("d MMMM yyyy", ru))
    private fun status(date: LocalDate): String {
        val e = entries[date] ?: return "не отмечено"
        return if (e.intensity == null) "болела голова" else "болела голова, интенсивность ${e.intensity} из 10"
    }
    inner class DayCell(view: View): ViewContainer(view) {
        val number: TextView = view.findViewById(R.id.day_number)
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        storage = LocalDiary(this)
        entries = try { storage.read() } catch (e: Exception) {
            Toast.makeText(this, "Не удалось прочитать записи", Toast.LENGTH_LONG).show()
            mutableMapOf()
        }
        visibleMonth = savedInstanceState?.getString("month")?.let { YearMonth.parse(it) } ?: YearMonth.now()
        build()
    }
    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("month", visibleMonth.toString())
        super.onSaveInstanceState(outState)
    }
    override fun onResume() {
        super.onResume()
        val actual = LocalDate.now()
        if (::calendar.isInitialized && today != actual) {
            today = actual
            calendar.setup(startMonth, YearMonth.from(today), DayOfWeek.MONDAY)
            visibleMonth = minOf(visibleMonth, YearMonth.from(today))
            calendar.scrollToMonth(visibleMonth)
            calendar.notifyCalendarChanged()
            refresh()
        }
    }

    private fun build() {
        val scroll = ScrollView(this).apply { isFillViewport = true; isVerticalScrollBarEnabled = false; setBackgroundColor(bg) }
        val root = stack().apply { setPadding(0, dp(22), 0, dp(24)) }
        scroll.addView(root, ViewGroup.LayoutParams(-1, -2))
        setContentView(scroll)

        val header = stack(); inset(header)
        add(header, text("Мои головные боли", 29f, ink, true))
        add(header, text("Отмечай самочувствие по дням", 15f, muted), 8)
        add(root, header)

        val card = stack().apply {
            background = round(lilac, 24)
            setPadding(dp(20),dp(17),dp(20),dp(17))
        }
        count = text("0 дней", 32f, purple, true)
        summary = text("с головной болью в этом месяце", 14f, muted)
        add(card, count); add(card, summary, 5)
        val cardWrap = stack(); inset(cardWrap); add(cardWrap, card)
        add(root, cardWrap, 23)

        val nav = row().apply { setPadding(dp(12),0,dp(12),0) }
        prevButton = button("‹", bg, purple) { moveMonth(-1) }.apply { textSize=30f; contentDescription="Предыдущий месяц" }
        nextButton = button("›", bg, purple) { moveMonth(1) }.apply { textSize=30f; contentDescription="Следующий месяц" }
        nav.addView(prevButton, LinearLayout.LayoutParams(dp(48),dp(48)))
        monthTitle = text(monthName(visibleMonth), 20f, ink, true).apply {
            gravity = Gravity.CENTER; minHeight=dp(48); background=touch(bg)
            setOnClickListener { chooseMonth() }
        }
        nav.addView(monthTitle, LinearLayout.LayoutParams(0,dp(48),1f))
        nav.addView(nextButton, LinearLayout.LayoutParams(dp(48),dp(48)))
        add(root, nav, 18)
        val week = row().apply { setPadding(dp(4),0,dp(4),0) }
        for (day in listOf("ПН","ВТ","СР","ЧТ","ПТ","СБ","ВС")) {
            val item = text(day, 12f, muted, true).apply { gravity=Gravity.CENTER; minHeight=dp(32) }
            week.addView(item, LinearLayout.LayoutParams(0,dp(32),1f))
        }
        add(root, week, 2)
        calendar = layoutInflater.inflate(R.layout.calendar, root, false) as CalendarView
        calendar.dayBinder = object : MonthDayBinder<DayCell> {
            override fun create(view: View) = DayCell(view)
            override fun bind(container: DayCell, data: CalendarDay) {
                val n = container.number
                val date = data.date
                val playable = data.position == DayPosition.MonthDate && Diary.dateAllowed(date,today)
                val entry = entries[date]
                n.text = if (data.position == DayPosition.MonthDate) date.dayOfMonth.toString() else ""
                val flagged = playable && entry != null
                n.setTextColor(if (flagged) mark else if (playable) ink else border)
                n.background = touch(if (flagged) markLight else if (date == today) lilac else bg, 14,
                        if (date == today && playable) purple else if(flagged) mark else Color.TRANSPARENT)
                n.contentDescription = if (data.position == DayPosition.MonthDate) dateName(date) + ", " + status(date) else ""
                n.importantForAccessibility = if (playable) View.IMPORTANT_FOR_ACCESSIBILITY_YES else View.IMPORTANT_FOR_ACCESSIBILITY_NO
                n.isClickable = playable
                n.isFocusable = playable
                n.setOnClickListener(if (playable) View.OnClickListener { onDay(date) } else null)
                n.setOnLongClickListener(if (playable && flagged) View.OnLongClickListener { edit(date); true } else null)
            }
        }
        calendar.setup(startMonth, YearMonth.from(today), DayOfWeek.MONDAY)
        calendar.monthScrollListener = { month -> visibleMonth=month.yearMonth; refresh() }
        add(root, calendar, 0, 288)
        calendar.scrollToMonth(visibleMonth)

        val legend = row().apply { setPadding(dp(20), dp(9), dp(20), 0) }
        val swatch = View(this).apply { background=round(markLight, 6, mark) }
        legend.addView(swatch, LinearLayout.LayoutParams(dp(20), dp(20)))
        legend.addView(text("Головная боль", 13f, muted), LinearLayout.LayoutParams(-2,-2).apply { leftMargin=dp(8) })
        val ring = View(this).apply { background=round(lilac,6,purple) }
        legend.addView(ring, LinearLayout.LayoutParams(dp(20),dp(20)).apply { leftMargin=dp(20) })
        legend.addView(text("Сегодня", 13f, muted), LinearLayout.LayoutParams(-2,-2).apply { leftMargin=dp(8) })
        add(root, legend)

        val footer = stack(); inset(footer)
        latest = text("Нажми на день, чтобы отметить боль. Повторное нажатие откроет запись.", 14f, muted)
        add(footer, latest, 15)
        todayButton = button("", purple, Color.WHITE) {
            if (visibleMonth != YearMonth.from(today)) {
                calendar.smoothScrollToMonth(YearMonth.from(today))
            } else onDay(today)
        }
        add(footer, todayButton, 18, 54)
        add(root, footer)
        refresh()
    }

    private fun refresh() {
        if (!::monthTitle.isInitialized || !::todayButton.isInitialized) return
        val current = YearMonth.from(today)
        monthTitle.text=monthName(visibleMonth)
        val total = Diary.count(entries,visibleMonth)
        count.text=Diary.daysText(total)
        summary.text="с головной болью в этом месяце"
        prevButton.isEnabled=visibleMonth > startMonth
        nextButton.isEnabled=visibleMonth < current
        prevButton.alpha=if(prevButton.isEnabled)1f else .3f
        nextButton.alpha=if(nextButton.isEnabled)1f else .3f
        todayButton.text=if(visibleMonth != current) "Вернуться к сегодняшнему дню" else if(entries.containsKey(today)) "Запись за сегодня" else "Отметить боль сегодня"
        val newest=entries.keys.filter { YearMonth.from(it)==visibleMonth }.maxOrNull()
        latest.text = if(newest==null) "Нажми на день, чтобы отметить боль. Повторное нажатие откроет запись." else "Последняя отметка: " + newest.format(DateTimeFormatter.ofPattern("d MMMM",ru)) + ". Нажми на дату для деталей."
    }
    private fun moveMonth(delta: Long) {
        val target=(visibleMonth.plusMonths(delta)).coerceIn(startMonth, YearMonth.from(today))
        calendar.smoothScrollToMonth(target)
    }
    private fun chooseMonth() {
        val picker=DatePicker(this).apply {
            maxDate=System.currentTimeMillis()
            val day=visibleMonth.atDay(1)
            init(day.year,day.monthValue-1,1,null)
        }
        AlertDialog.Builder(this).setTitle("Выбрать месяц").setView(picker).setNegativeButton("Отмена",null)
            .setPositiveButton("Перейти") { _,_ -> calendar.scrollToMonth(YearMonth.of(picker.year,picker.month+1).coerceIn(startMonth,YearMonth.from(today))) }.show()
    }
    private fun save(date: LocalDate, newEntry: Entry?): Boolean {
        val next=entries.toMutableMap()
        if(newEntry==null) next.remove(date) else next[date]=newEntry
        if(!storage.write(next)) {
            Toast.makeText(this,"Не удалось сохранить запись",Toast.LENGTH_LONG).show()
            return false
        }
        entries=next
        calendar.notifyDateChanged(date)
        refresh()
        return true
    }
    private fun onDay(date: LocalDate) {
        if (!Diary.dateAllowed(date,today)) return
        if (entries.containsKey(date)) edit(date)
        else if (save(date,Entry())) Toast.makeText(this,"Головная боль отмечена",Toast.LENGTH_SHORT).show()
    }

    private fun edit(date: LocalDate) {
        val original=entries[date] ?: return
        val dialog=Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        val panel=stack().apply { background=round(bg,28); setPadding(dp(24),dp(22),dp(24),dp(24)) }
        val grip=View(this).apply { background=round(border,3) }
        panel.addView(grip,LinearLayout.LayoutParams(dp(36),dp(4)).apply { gravity=Gravity.CENTER_HORIZONTAL;bottomMargin=dp(20) })
        add(panel,text(dateName(date),23f,ink,true))
        add(panel,text("Головная боль отмечена",15f,mark,true),8)
        add(panel,text("Интенсивность (необязательно)",16f,ink,true),24)
        var selected=original.intensity
        val selection=text(selected?.let { "$it из 10" } ?: "Не указана",15f,purple,true)
        add(panel,selection,8)
        val slider=SeekBar(this).apply {
            max=10; progress=selected ?: 0; minHeight=dp(48); contentDescription="Интенсивность боли от 1 до 10, ноль — не указана"
        }
        slider.setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener {
            override fun onStartTrackingTouch(bar:SeekBar?) {}
            override fun onStopTrackingTouch(bar:SeekBar?) {}
            override fun onProgressChanged(bar:SeekBar?,progress:Int,fromUser:Boolean) {
                selected=progress.takeIf{it>0};selection.text=selected?.let{"$it из 10"}?:"Не указана"
            }
        })
        add(panel,slider)
        add(panel,text("Заметка (необязательно)",16f,ink,true),16)
        val note=EditText(this).apply {
            setText(original.note); hint="Например, после работы"; setTextColor(ink); setHintTextColor(muted)
            textSize=16f; minLines=2; maxLines=4; filters=arrayOf(InputFilter.LengthFilter(500)); setPadding(dp(12),dp(12),dp(12),dp(12))
            background=round(Color.WHITE,14,border)
        }
        add(panel,note,8)
        add(panel,button("Сохранить",purple,Color.WHITE) { if(save(date,Entry(selected,note.text.toString().trim()))) dialog.dismiss() },18,50)
        add(panel,button("Удалить отметку",markLight,mark) {
            AlertDialog.Builder(this).setTitle("Удалить отметку?")
                .setMessage("Запись за ${dateName(date)} и её заметка будут удалены.")
                .setNegativeButton("Отмена",null).setPositiveButton("Удалить") { _,_ -> if(save(date,null)) dialog.dismiss() }.show()
        },10,48)
        val wrap=ScrollView(this).apply { addView(panel); isFillViewport=false }
        dialog.setContentView(wrap)
        dialog.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT)); setGravity(Gravity.BOTTOM)
            setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE or WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN)
        }
        dialog.show()
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT)
    }
}
