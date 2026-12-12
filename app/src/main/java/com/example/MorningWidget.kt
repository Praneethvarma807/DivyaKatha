package com.example

import android.app.PendingIntent
import android.appwidget.*
import android.content.*
import android.widget.RemoteViews
import com.example.service.TeluguPanchangamEngine
import java.util.Calendar
import java.util.TimeZone

val portraits = linkedMapOf(
    "గణపతి" to R.drawable.img_deity_ganesha_1795255342132,
    "హనుమంతుడు" to R.drawable.img_deity_hanuman_1795255342124,
    "లక్ష్మీదేవి" to R.drawable.img_deity_lakshmi_1795255408015,
    "సరస్వతి" to R.drawable.img_deity_saraswati_1795255408541,
    "దుర్గమ్మ" to R.drawable.img_deity_durga_1795255341355,
    "శ్రీవారు" to R.drawable.img_deity_venkateswara_1795255435024
)
val verses = listOf(
    listOf("వక్రతుండ మహాకాయ", "సూర్యకోటి సమప్రభ", "నిర్విఘ్నం కురు మే దేవ", "సర్వకార్యేషు సర్వదా"),
    listOf("మనోజవం మారుతతుల్యవేగం","జితేంద్రియం బుద్ధిమతాం వరిష్ఠం","వాతాత్మజం వానరయూథముఖ్యం","శ్రీరామదూతం శిరసా నమామి"),
    listOf("సరస్వతి నమస్తుభ్యం","వరదే కామరూపిణి","విద్యారంభం కరిష్యామి","సిద్ధిర్భవతు మే సదా")
)
class MorningWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val day = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata")).get(Calendar.DAY_OF_YEAR)
        val p = TeluguPanchangamEngine.calculate(System.currentTimeMillis(), TeluguPanchangamEngine.supportedCities.first())
        val v = RemoteViews(context.packageName, R.layout.morning)
        v.setImageViewResource(R.id.morning_image, portraits.values.elementAt(listOf(0,1,3)[day%3]))
        v.setTextViewText(R.id.morning_text, "హైదరాబాద్ • ${p.vaaramTelugu} • ${p.tithiTelugu}\n"+verses[day%3].joinToString(" "))
        v.setOnClickPendingIntent(R.id.morning_root, PendingIntent.getActivity(context,0,Intent(context, MainActivity::class.java),PendingIntent.FLAG_IMMUTABLE))
        manager.updateAppWidget(ids,v)
    }
}
