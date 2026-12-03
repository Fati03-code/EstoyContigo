package mx.ipn.upiicsa.estoycontigo.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import mx.ipn.upiicsa.estoycontigo.MainActivity
import mx.ipn.upiicsa.estoycontigo.R
import mx.ipn.upiicsa.estoycontigo.domain.model.Emotion
import mx.ipn.upiicsa.estoycontigo.work.Notifications

/** Widget con las 5 caras de Leono: cada una abre el registro con esa emoción ya elegida. No muestra datos del diario. */
class MoodWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val views = RemoteViews(context.packageName, R.layout.widget_mood)
        val faces = mapOf(
            Emotion.MUY_BIEN to R.id.widget_muy_bien,
            Emotion.BIEN to R.id.widget_bien,
            Emotion.NEUTRAL to R.id.widget_neutral,
            Emotion.MAL to R.id.widget_mal,
            Emotion.MUY_MAL to R.id.widget_muy_mal,
        )
        faces.forEach { (emotion, viewId) ->
            views.setOnClickPendingIntent(viewId, open(context, "mood:${emotion.name}", emotion.ordinal))
        }
        views.setOnClickPendingIntent(R.id.widget_root, open(context, "mood", faces.size))
        ids.forEach { manager.updateAppWidget(it, views) }
    }

    private fun open(context: Context, destination: String, requestCode: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java)
            .setAction("mx.ipn.upiicsa.estoycontigo.WIDGET_$destination")
            .putExtra(Notifications.EXTRA_DESTINATION, destination)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        return PendingIntent.getActivity(context, 3000 + requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }
}
