package com.pennyflow.app

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max

private data class Expense(
    val id: Long,
    val title: String,
    val amount: Double,
    val category: String,
    val date: String
)

class MainActivity : Activity() {
    private val bg = Color.rgb(11, 16, 32)
    private val panel = Color.rgb(20, 30, 50)
    private val panel2 = Color.rgb(26, 40, 61)
    private val mint = Color.rgb(94, 234, 212)
    private val muted = Color.rgb(145, 160, 184)
    private val white = Color.rgb(238, 243, 251)
    private val red = Color.rgb(251, 113, 133)
    private val categories = listOf("Food", "Transport", "Shopping", "Bills", "Entertainment", "Health", "Education", "Other")
    private val prefs by lazy { getSharedPreferences("pennyflow_native", MODE_PRIVATE) }
    private val expenses = mutableListOf<Expense>()
    private var budget = 450.0
    private var goal = 600.0
    private var dailyTarget = 25.0
    private var currency = "EGP"
    private lateinit var root: LinearLayout
    private lateinit var content: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        window.decorView.systemUiVisibility = 0
        loadData()
        showDashboard()
    }

    private fun loadData() {
        budget = prefs.getString("budget", "450")?.toDoubleOrNull() ?: 450.0
        goal = prefs.getString("goal", "600")?.toDoubleOrNull() ?: 600.0
        dailyTarget = prefs.getString("daily", "25")?.toDoubleOrNull() ?: 25.0
        currency = prefs.getString("currency", "EGP") ?: "EGP"
        val raw = prefs.getString("expenses", null)
        if (raw != null) {
            try {
                val array = JSONArray(raw)
                for (i in 0 until array.length()) {
                    val o = array.getJSONObject(i)
                    expenses.add(Expense(o.getLong("id"), o.getString("title"), o.getDouble("amount"), o.getString("category"), o.getString("date")))
                }
            } catch (_: Exception) { expenses.clear() }
        } else {
            val today = today()
            expenses.addAll(listOf(
                Expense(1, "Groceries", 220.0, "Food", today),
                Expense(2, "Transport", 150.0, "Transport", today),
                Expense(3, "Coffee", 50.0, "Food", today),
                Expense(4, "Snacks", 150.0, "Food", today)
            ))
            persist()
        }
    }

    private fun persist() {
        val array = JSONArray()
        expenses.forEach {
            array.put(JSONObject().put("id", it.id).put("title", it.title).put("amount", it.amount).put("category", it.category).put("date", it.date))
        }
        prefs.edit().putString("expenses", array.toString())
            .putString("budget", budget.toString()).putString("goal", goal.toString())
            .putString("daily", dailyTarget.toString()).putString("currency", currency).apply()
    }

    private fun today(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    private fun currentMonth(): String = SimpleDateFormat("yyyy-MM", Locale.US).format(Date())
    private fun monthExpenses() = expenses.filter { it.date.startsWith(currentMonth()) }
    private fun spent() = monthExpenses().sumOf { it.amount }
    private fun money(value: Double): String = NumberFormat.getNumberInstance(Locale.US).apply { maximumFractionDigits = 2 }.format(value) + " " + currency

    private fun showDashboard() {
        root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(bg) }
        val scroll = ScrollView(this)
        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(20), dp(20), dp(32)) }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)

        val header = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL; orientation = LinearLayout.HORIZONTAL }
        val brand = text("₱", 25, mint, true)
        val logo = box(48, 48, panel2, 16)
        logo.gravity = Gravity.CENTER
        logo.addView(brand)
        header.addView(logo)
        val brandTexts = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(12), 0, 0, 0) }
        brandTexts.addView(text("PennyFlow", 21, white, true))
        brandTexts.addView(text("PERSONAL FINANCE", 10, muted, true))
        header.addView(brandTexts, LinearLayout.LayoutParams(0, -2, 1f))
        val settings = button("⚙", false) { showSettings() }
        header.addView(settings)
        content.addView(header)
        content.addView(space(25))
        content.addView(text("YOUR MONEY OVERVIEW", 11, mint, true))
        content.addView(text("Make every pound count.", 27, white, true))
        content.addView(text("A clearer picture of where your money goes.", 13, muted, false))
        content.addView(space(18))
        content.addView(button("＋   Add expense", true) { showAddExpense() }, LinearLayout.LayoutParams(-1, dp(50)))
        content.addView(space(18))

        val stats = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        stats.addView(statCard("MONTHLY BUDGET", money(budget), "Your spending limit"), LinearLayout.LayoutParams(0, dp(126), 1f))
        stats.addView(spaceWidth(12))
        stats.addView(statCard("TOTAL SPENT", money(spent()), monthExpenses().size.toString() + " expenses"), LinearLayout.LayoutParams(0, dp(126), 1f))
        content.addView(stats)
        content.addView(space(12))
        val stats2 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val remaining = budget - spent()
        stats2.addView(statCard("REMAINING", money(remaining), if (remaining < 0) "Over budget" else "Available to spend"), LinearLayout.LayoutParams(0, dp(126), 1f))
        stats2.addView(spaceWidth(12))
        stats2.addView(statCard("SAVINGS GOAL", money(goal), money(dailyTarget) + " daily"), LinearLayout.LayoutParams(0, dp(126), 1f))
        content.addView(stats2)
        content.addView(space(14))

        val budgetCard = card()
        budgetCard.addView(text("Budget health", 17, white, true))
        budgetCard.addView(space(12))
        budgetCard.addView(text(money(remaining) + " left", 25, if (remaining < 0) red else mint, true))
        budgetCard.addView(text("Spent " + money(spent()) + " of " + money(budget), 12, muted, false))
        val progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            progress = if (budget > 0) (spent() / budget * 100).toInt().coerceIn(0, 100) else 0
            progressTintList = android.content.res.ColorStateList.valueOf(if (remaining < 0) red else mint)
            progressBackgroundTintList = android.content.res.ColorStateList.valueOf(panel2)
        }
        val pp = LinearLayout.LayoutParams(-1, dp(9)); pp.topMargin = dp(15); pp.bottomMargin = dp(5)
        budgetCard.addView(progress, pp)
        budgetCard.addView(text((if (budget > 0) (spent() / budget * 100).toInt() else 0).toString() + "% of monthly budget used", 11, muted, false))
        content.addView(budgetCard)
        content.addView(space(14))

        val insightCard = card()
        insightCard.addView(text("✦  SMART INSIGHT", 12, mint, true))
        insightCard.addView(space(8))
        val insight = when {
            remaining < 0 -> "You are " + money(-remaining) + " over budget. Review recent purchases."
            budget > 0 && spent() / budget >= .8 -> "You have used " + (spent() / budget * 100).toInt() + "% of your monthly budget. Keep an eye on extra spending."
            monthExpenses().isNotEmpty() -> {
                val top = monthExpenses().groupBy { it.category }.maxByOrNull { e -> e.value.sumOf { it.amount } }
                if (top != null) "Your biggest category is " + top.key + " (" + money(top.value.sumOf { it.amount }) + ")." else "Add expenses to see your spending insights."
            }
            else -> "Add your first expense to start getting useful insights."
        }
        insightCard.addView(text(insight, 13, white, false))
        content.addView(insightCard)
        content.addView(space(18))
        content.addView(text("Recent transactions", 18, white, true))
        content.addView(space(8))
        val items = monthExpenses().sortedByDescending { it.id }
        if (items.isEmpty()) {
            content.addView(card().apply { addView(text("No expenses yet. Add one to get started.", 13, muted, false)) })
        } else {
            items.forEach { expense ->
                val row = card()
                val line = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
                val emoji = when (expense.category) {
                    "Food" -> "🥗"; "Transport" -> "🚕"; "Shopping" -> "🛍"; "Bills" -> "🧾"; "Entertainment" -> "🎬"; "Health" -> "✚"; "Education" -> "📚"; else -> "◈"
                }
                line.addView(text(emoji, 21, mint, false))
                val details = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(10), 0, 0, 0) }
                details.addView(text(expense.title, 14, white, true))
                details.addView(text(expense.category + "  ·  " + expense.date, 11, muted, false))
                line.addView(details, LinearLayout.LayoutParams(0, -2, 1f))
                val right = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.END }
                right.addView(text("− " + money(expense.amount), 13, red, true))
                right.addView(text("Tap to delete", 9, muted, false))
                line.addView(right)
                row.addView(line)
                row.setOnClickListener {
                    AlertDialog.Builder(this).setTitle("Delete expense?")
                        .setMessage("Remove " + expense.title + " from your transactions?")
                        .setNegativeButton("Cancel", null)
                        .setPositiveButton("Delete") { _, _ -> expenses.removeAll { it.id == expense.id }; persist(); showDashboard() }
                        .show()
                }
                content.addView(row)
                content.addView(space(8))
            }
        }
        content.addView(space(12))
        content.addView(text("Your data is saved on this device. No internet required.", 11, muted, false).apply { gravity = Gravity.CENTER })
    }

    private fun statCard(label: String, value: String, note: String): View {
        val c = card()
        c.addView(text(label, 10, muted, true))
        c.addView(space(12))
        c.addView(text(value, 19, white, true))
        c.addView(space(4))
        c.addView(text(note, 10, muted, false))
        return c
    }

    private fun showAddExpense() {
        val layout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(8), dp(20), 0) }
        val name = EditText(this).apply { hint = "Expense name"; setSingleLine(); setTextColor(white); setHintTextColor(muted) }
        val amount = EditText(this).apply { hint = "Amount"; inputType = 8194; setTextColor(white); setHintTextColor(muted) }
        val spinner = Spinner(this).apply { adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, categories) }
        layout.addView(name); layout.addView(amount); layout.addView(spinner)
        AlertDialog.Builder(this).setTitle("Add an expense").setView(layout)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save", null).create().also { dialog ->
                dialog.setOnShowListener {
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                        val title = name.text.toString().trim()
                        val value = amount.text.toString().toDoubleOrNull()
                        if (title.isBlank() || value == null || value <= 0) {
                            Toast.makeText(this, "Enter a name and a valid amount.", Toast.LENGTH_SHORT).show()
                        } else {
                            expenses.add(Expense(System.currentTimeMillis(), title, value, spinner.selectedItem.toString(), today()))
                            persist(); dialog.dismiss(); showDashboard()
                        }
                    }
                }
                dialog.show()
            }
    }

    private fun showSettings() {
        val layout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(8), dp(20), 0) }
        fun field(hintText: String, value: Double): EditText = EditText(this).apply {
            hint = hintText; setText(value.toString()); inputType = 8194; setTextColor(white); setHintTextColor(muted)
        }
        val budgetInput = field("Monthly budget", budget)
        val goalInput = field("Savings goal", goal)
        val dailyInput = field("Daily saving target", dailyTarget)
        val currencySpinner = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, listOf("EGP", "USD", "EUR", "GBP", "SAR"))
            setSelection(listOf("EGP", "USD", "EUR", "GBP", "SAR").indexOf(currency).coerceAtLeast(0))
        }
        layout.addView(budgetInput); layout.addView(goalInput); layout.addView(dailyInput); layout.addView(currencySpinner)
        AlertDialog.Builder(this).setTitle("Budget settings").setView(layout)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save", null).create().also { dialog ->
                dialog.setOnShowListener {
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                        val b = budgetInput.text.toString().toDoubleOrNull()
                        val g = goalInput.text.toString().toDoubleOrNull()
                        val d = dailyInput.text.toString().toDoubleOrNull()
                        if (b == null || g == null || d == null || b < 0 || g < 0 || d < 0) {
                            Toast.makeText(this, "Enter valid positive amounts.", Toast.LENGTH_SHORT).show()
                        } else {
                            budget = b; goal = g; dailyTarget = d; currency = currencySpinner.selectedItem.toString()
                            persist(); dialog.dismiss(); showDashboard()
                        }
                    }
                }
                dialog.show()
            }
    }

    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(16), dp(16), dp(16), dp(16))
        background = rounded(panel, 18)
        elevation = dp(2).toFloat()
    }

    private fun box(width: Int, height: Int, color: Int, radius: Int) = LinearLayout(this).apply {
        layoutParams = LinearLayout.LayoutParams(dp(width), dp(height))
        background = rounded(color, radius)
    }

    private fun text(value: String, size: Int, color: Int, bold: Boolean): TextView = TextView(this).apply {
        text = value; textSize = size.toFloat(); setTextColor(color)
        typeface = if (bold) Typeface.create("sans-serif", Typeface.BOLD) else Typeface.create("sans-serif", Typeface.NORMAL)
    }

    private fun button(label: String, primary: Boolean, action: () -> Unit): TextView = TextView(this).apply {
        text = label; textSize = 15f; gravity = Gravity.CENTER
        setTextColor(if (primary) bg else mint)
        typeface = Typeface.DEFAULT_BOLD
        setPadding(dp(16), dp(12), dp(16), dp(12))
        background = rounded(if (primary) mint else panel2, 14)
        setOnClickListener { action() }
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color); cornerRadius = dp(radius).toFloat()
    }

    private fun space(height: Int) = View(this).apply { layoutParams = LinearLayout.LayoutParams(1, dp(height)) }
    private fun spaceWidth(width: Int) = View(this).apply { layoutParams = LinearLayout.LayoutParams(dp(width), 1) }
    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
