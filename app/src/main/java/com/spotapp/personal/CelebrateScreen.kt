package com.spotapp.personal

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate

private val GOLD = Color(0xFFE3A71F)
private val GOLD_EDGE = Color(0xFF7A5300)

// Where each coin sits in the jar (x, y, radius on a 170 by 170 picture), from the bottom up.
// More coins than spots still count; the jar just looks full. Same spots as the iPhone app.
private val SPOTS = listOf(
    Triple(60f, 142f, 17f), Triple(95f, 144f, 17f), Triple(124f, 140f, 15f), Triple(76f, 128f, 17f), Triple(108f, 126f, 17f),
    Triple(50f, 124f, 14f), Triple(90f, 112f, 17f), Triple(62f, 108f, 15f), Triple(120f, 110f, 14f), Triple(80f, 96f, 16f),
    Triple(104f, 94f, 15f), Triple(70f, 82f, 15f), Triple(96f, 80f, 15f), Triple(118f, 90f, 13f), Triple(54f, 94f, 13f),
    Triple(84f, 68f, 14f), Triple(106f, 66f, 13f), Triple(68f, 56f, 13f), Triple(92f, 54f, 13f),
)

private class CelebrateData(val coins: Long, val goals: List<GoalProgress>)

// Celebrate: a jar that fills with a gold coin for every finished workout, and goals to fill.
@Composable
fun CelebrateScreen() {
    val app = LocalApp.current
    val c = colors()
    val state = load("celebrate") { CelebrateData(coinsThisYear(), goalProgress(listGoals())) }
    var editing by remember { mutableStateOf<Goal?>(null) }
    var isNew by remember { mutableStateOf(false) }
    var kind by remember { mutableStateOf("workouts") }
    var period by remember { mutableStateOf("year") }
    var target by remember { mutableStateOf("100") }

    fun open(g: Goal?) {
        isNew = g == null
        editing = g ?: Goal(0, "workouts", "year", 100)
        kind = g?.kind ?: "workouts"
        period = g?.period ?: "year"
        target = (g?.target ?: 100L).toString()
    }
    fun close() { editing = null }
    fun bump(d: Long) {
        val n = target.toLongOrNull() ?: 0L
        target = (n + d).coerceIn(1L, Limits.MAX_GOAL_TARGET).toString()
    }

    ScreenFrame("Celebrate", back = false, help = "celebrate", cog = true, bottom = { TabBar(Route.Celebrate) }) {
        Loaded(state) { d ->
            val year = LocalDate.now().year
            val shown = minOf(d.coins, SPOTS.size.toLong()).toInt()
            Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(c.card).padding(16.dp)
                        .semantics(mergeDescendants = true) { contentDescription = "${d.coins} gold coins in the jar this year" },
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Canvas(Modifier.size(170.dp)) {
                        val k = size.width / 170f
                        val jar = Path().apply {
                            moveTo(45f * k, 20f * k); lineTo(125f * k, 20f * k); lineTo(125f * k, 34f * k)
                            cubicTo(139f * k, 40f * k, 145f * k, 50f * k, 145f * k, 64f * k)
                            lineTo(145f * k, 136f * k)
                            cubicTo(145f * k, 150f * k, 135f * k, 160f * k, 121f * k, 160f * k)
                            lineTo(49f * k, 160f * k)
                            cubicTo(35f * k, 160f * k, 25f * k, 150f * k, 25f * k, 136f * k)
                            lineTo(25f * k, 64f * k)
                            cubicTo(25f * k, 50f * k, 31f * k, 40f * k, 45f * k, 34f * k)
                            close()
                        }
                        drawPath(jar, c.bg)
                        drawPath(jar, c.muted, style = Stroke(width = 4f * k))
                        drawRoundRect(c.line, Offset(40f * k, 10f * k), Size(90f * k, 16f * k), CornerRadius(6f * k))
                        drawRoundRect(c.muted, Offset(40f * k, 10f * k), Size(90f * k, 16f * k), CornerRadius(6f * k), style = Stroke(width = 3f * k))
                        for (i in 0 until shown) {
                            val (x, y, r) = SPOTS[i]
                            drawOval(GOLD, Offset((x - r) * k, (y - r / 2) * k), Size(2 * r * k, r * k))
                            drawOval(GOLD_EDGE, Offset((x - r) * k, (y - r / 2) * k), Size(2 * r * k, r * k), style = Stroke(width = 2f * k))
                        }
                    }
                    Text(if (d.coins == 1L) "1 coin" else "${d.coins} coins", color = c.ink, fontFamily = Serif, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                    Text("One coin for every workout you finish. $year so far.", color = c.muted, fontSize = 15.sp)
                }

                Caption("Goals")
                if (d.goals.isEmpty()) Text("No goals yet. Try 100 workouts this year, or 2 a week.", color = c.muted, fontSize = 16.sp)
                for (p in d.goals) {
                    val frac = minOf(1f, p.current.toFloat() / maxOf(1L, p.goal.target).toFloat())
                    val pace = paceLine(p)
                    val unit = if (p.goal.kind == "minutes") " min" else ""
                    Column(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(c.card)
                            .clickable(role = Role.Button, onClickLabel = "Edit goal") { open(p.goal) }
                            .semantics(mergeDescendants = true) { contentDescription = "${goalTitle(p.goal)}. ${p.current} of ${p.goal.target}. Tap to edit." }
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(goalTitle(p.goal), Modifier.weight(1f), color = c.ink, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                            Text("${p.current} / ${p.goal.target}$unit", color = c.ink, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Box(Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp)).background(c.chip)) {
                            Box(Modifier.fillMaxWidth(frac).height(12.dp).background(GOLD))
                        }
                        if (p.goal.period == "week") {
                            Text(
                                if (p.weeksInARow > 0) "${p.weeksInARow} ${if (p.weeksInARow == 1) "week" else "weeks"} in a row" else "A new week starts fresh every Monday.",
                                color = c.muted, fontSize = 14.sp,
                            )
                        } else if (pace.isNotEmpty()) Text(pace, color = c.muted, fontSize = 14.sp)
                    }
                }
                Row { BigBtn("+ Add a goal", { open(null) }, Modifier.weight(1f), secondary = true) }
                Box(Modifier.height(16.dp))
            }
        }
    }

    val e = editing
    if (e != null) SpotSheet(if (isNew) "Add a goal" else "Edit goal", onClose = { close() }) {
        Column(Modifier.padding(top = 4.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Caption("What to count")
            ChipRows { for (k in GOAL_KINDS) Chip(GOAL_KIND_LABELS[k] ?: k, kind == k, { kind = k }) }
            Box(Modifier.height(6.dp))
            Caption("How often")
            ChipRows { for (p in GOAL_PERIODS) Chip(GOAL_PERIOD_LABELS[p] ?: p, period == p, { period = p }) }
            Field("Target", target, { target = it.filter { ch -> ch.isDigit() }.take(6) }, max = 6, keyboard = KeyboardType.Number)
            Row(Modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CircleBtn("minus", "Target minus 1", { bump(-1) }, size = 52.dp)
                CircleBtn("plus", "Target plus 1", { bump(1) }, size = 52.dp)
            }
        }
        Row(Modifier.padding(top = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            BigBtn("Cancel", { close() }, Modifier.weight(1f), secondary = true)
            BigBtn("Save goal", {
                val n = target.toLongOrNull()
                if (n == null) app.fail(InputError("The target must be a number."))
                else app.write({ saveGoal(if (isNew) null else e.id, kind, period, n) }, then = { close() })
            }, Modifier.weight(1f), enabled = target.isNotEmpty())
        }
        if (!isNew) Row(Modifier.padding(top = 12.dp)) {
            BigBtn("Delete", {
                app.ask("Delete this goal?", "Your workouts and coins stay.", "Delete", true) {
                    app.write({ deleteGoal(e.id) }, then = { close() })
                }
            }, Modifier.weight(1f), secondary = true)
        }
    }
}
