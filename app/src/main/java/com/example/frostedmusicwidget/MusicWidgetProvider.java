package com.example.frostedmusicwidget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import android.media.AudioManager;
import android.view.KeyEvent;
import android.widget.RemoteViews;

public class MusicWidgetProvider extends AppWidgetProvider {
    static final String ACTION_PREV = "com.example.frostedmusicwidget.PREV";
    static final String ACTION_PLAY = "com.example.frostedmusicwidget.PLAY";
    static final String ACTION_NEXT = "com.example.frostedmusicwidget.NEXT";
    static final String ACTION_OPEN = "com.example.frostedmusicwidget.OPEN";
    static String title = "等待播放音乐";
    static String artist = "网易云音乐 · 雾紫玻璃";
    static Bitmap artwork;
    static boolean playing;

    static void persist(Context c) {
        c.getSharedPreferences("music_state", Context.MODE_PRIVATE).edit()
                .putString("title", title).putString("artist", artist).putBoolean("playing", playing).apply();
        if (artwork != null) try (FileOutputStream out = c.openFileOutput("cover.png", Context.MODE_PRIVATE)) { artwork.compress(Bitmap.CompressFormat.PNG, 100, out); } catch (Exception ignored) { }
    }
    static void restore(Context c) {
        android.content.SharedPreferences p = c.getSharedPreferences("music_state", Context.MODE_PRIVATE);
        title = p.getString("title", title); artist = p.getString("artist", artist); playing = p.getBoolean("playing", playing);
        if (artwork == null) try (FileInputStream in = c.openFileInput("cover.png")) { artwork = BitmapFactory.decodeStream(in); } catch (Exception ignored) { }
    }

    @Override public void onUpdate(Context c, AppWidgetManager mgr, int[] ids) { for (int id : ids) render(c, mgr, id); }
    @Override public void onReceive(Context c, Intent i) {
        super.onReceive(c, i);
        String a = i.getAction();
        if (ACTION_OPEN.equals(a)) { try { c.startActivity(c.getPackageManager().getLaunchIntentForPackage("com.netease.cloudmusic").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); } catch (Exception ignored) {} }
        else if (ACTION_PREV.equals(a) || ACTION_NEXT.equals(a) || ACTION_PLAY.equals(a)) {
            c.sendBroadcast(new Intent(c, MusicControlReceiver.class).setAction(a));
            if (ACTION_PLAY.equals(a)) { playing = !playing; persist(c); updateAll(c); }
        }
    }
    static void dispatch(Context c, int code) {
        AudioManager am = (AudioManager)c.getSystemService(Context.AUDIO_SERVICE);
        am.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, code));
        am.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, code));
    }
    static PendingIntent action(Context c, String a) { return PendingIntent.getBroadcast(c, a.hashCode(), new Intent(c, MusicWidgetProvider.class).setAction(a), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE); }
    static void render(Context c, AppWidgetManager mgr, int id) {
        restore(c);
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget_music);
        v.setTextViewText(R.id.song_title, title); v.setTextViewText(R.id.song_artist, artist);
        v.setImageViewResource(R.id.cover, R.drawable.cover_placeholder);
        if (artwork != null) v.setImageViewBitmap(R.id.cover, artwork);
        v.setImageViewResource(R.id.play, playing ? R.drawable.ic_pause : R.drawable.ic_play);
        v.setOnClickPendingIntent(R.id.widget_root, action(c, ACTION_OPEN));
        v.setOnClickPendingIntent(R.id.prev, action(c, ACTION_PREV)); v.setOnClickPendingIntent(R.id.play, action(c, ACTION_PLAY));
        v.setOnClickPendingIntent(R.id.next, action(c, ACTION_NEXT));
        mgr.updateAppWidget(id, v);
    }
    static void updateAll(Context c) { AppWidgetManager m = AppWidgetManager.getInstance(c); int[] ids = m.getAppWidgetIds(new android.content.ComponentName(c, MusicWidgetProvider.class)); for (int id:ids) render(c,m,id); }
}
