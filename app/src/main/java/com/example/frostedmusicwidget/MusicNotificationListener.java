package com.example.frostedmusicwidget;

import android.app.Notification;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Icon;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;

public class MusicNotificationListener extends NotificationListenerService {
    static MediaController activeController;
    @Override public void onListenerConnected() {
        for (StatusBarNotification sbn : getActiveNotifications()) handle(sbn);
    }
    @Override public void onNotificationPosted(StatusBarNotification sbn) {
        handle(sbn);
    }
    private void handle(StatusBarNotification sbn) {
        if (!"com.netease.cloudmusic".equals(sbn.getPackageName())) return;
        Notification n = sbn.getNotification(); if (n == null || n.extras == null) return;
        updateFromMediaSession(n);
        CharSequence t = n.extras.getCharSequence(Notification.EXTRA_TITLE);
        CharSequence tx = n.extras.getCharSequence(Notification.EXTRA_TEXT);
        if (t != null && t.length() > 0) MusicWidgetProvider.title = t.toString();
        if (tx != null && tx.length() > 0) MusicWidgetProvider.artist = tx.toString();
        Bitmap b = iconToBitmap(n.extras.getParcelable(Notification.EXTRA_LARGE_ICON, Icon.class));
        if (b == null) b = iconToBitmap(n.extras.getParcelable(Notification.EXTRA_PICTURE, Icon.class));
        if (b != null) MusicWidgetProvider.artwork = b;
        MusicWidgetProvider.persist(this);
        // Notification delivery can happen for both play and pause states. Do not
        // overwrite the widget's local button state here, otherwise a pause tap
        // can immediately turn the icon back into the pause symbol.
        MusicWidgetProvider.updateAll(this);
    }

    private Bitmap iconToBitmap(Icon icon) {
        if (icon == null) return null;
        try {
            android.graphics.drawable.Drawable d = icon.loadDrawable(this);
            if (d == null) return null;
            Bitmap b = Bitmap.createBitmap(Math.max(1, d.getIntrinsicWidth()), Math.max(1, d.getIntrinsicHeight()), Bitmap.Config.ARGB_8888);
            d.setBounds(0, 0, b.getWidth(), b.getHeight()); d.draw(new Canvas(b)); return b;
        } catch (Exception ignored) { return null; }
    }

    private void updateFromMediaSession(Notification n) {
        try {
            MediaSession.Token token = n.extras.getParcelable(Notification.EXTRA_MEDIA_SESSION, MediaSession.Token.class);
            if (token == null) return;
            MediaController controller = new MediaController(this, token);
            activeController = controller;
            PlaybackState state = controller.getPlaybackState();
            if (state != null) {
                MusicWidgetProvider.playing = state.getState() == PlaybackState.STATE_PLAYING;
            }
            MediaMetadata metadata = controller.getMetadata();
            if (metadata == null) return;
            CharSequence title = metadata.getText(MediaMetadata.METADATA_KEY_TITLE);
            CharSequence artist = metadata.getText(MediaMetadata.METADATA_KEY_ARTIST);
            if (title != null && title.length() > 0) MusicWidgetProvider.title = title.toString();
            if (artist != null && artist.length() > 0) MusicWidgetProvider.artist = artist.toString();
            Bitmap cover = metadata.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART);
            if (cover == null) cover = metadata.getBitmap(MediaMetadata.METADATA_KEY_ART);
            if (cover != null) MusicWidgetProvider.artwork = cover;
            MusicWidgetProvider.persist(this);
        } catch (Exception ignored) {
            // Some player versions expose no readable MediaSession token.
        }
    }

    static boolean control(String action, Context context) {
        try {
            if (activeController != null) {
                PlaybackState s = activeController.getPlaybackState();
                if (MusicWidgetProvider.ACTION_PLAY.equals(action)) {
                    if (s != null && s.getState() == PlaybackState.STATE_PLAYING) activeController.getTransportControls().pause();
                    else activeController.getTransportControls().play();
                } else if (MusicWidgetProvider.ACTION_NEXT.equals(action)) activeController.getTransportControls().skipToNext();
                else if (MusicWidgetProvider.ACTION_PREV.equals(action)) activeController.getTransportControls().skipToPrevious();
                return true;
            }
        } catch (Exception ignored) { }
        return false;
    }
}
