package com.comphone.widget;

import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;
import android.widget.RemoteViewsService;
import org.json.JSONArray;
import org.json.JSONObject;

public class ListService extends RemoteViewsService {
    @Override
    public RemoteViewsFactory onGetViewFactory(Intent intent) {
        return new Factory(getApplicationContext(), "pin".equals(intent.getStringExtra("src")) ? "pitems" : "items");
    }

    static class Factory implements RemoteViewsFactory {
        final Context ctx;
        final String key;
        JSONArray items = new JSONArray();
        Factory(Context c, String k) { ctx = c; key = k; }
        public void onCreate() {}
        public void onDataSetChanged() {
            try { items = new JSONArray(Api.prefs(ctx).getString(key, "[]")); } catch (Exception e) { items = new JSONArray(); }
        }
        public void onDestroy() {}
        public int getCount() { return items.length(); }
        public RemoteViews getViewAt(int i) {
            JSONObject it = items.optJSONObject(i);
            if (it == null) return null;
            if ("header".equals(it.optString("type"))) {
                RemoteViews h = new RemoteViews(ctx.getPackageName(), R.layout.header);
                h.setTextViewText(R.id.h, it.optString("text"));
                return h;
            }
            if ("update".equals(it.optString("type"))) {
                RemoteViews u = new RemoteViews(ctx.getPackageName(), R.layout.header);
                u.setTextViewText(R.id.h, it.optString("text"));
                Intent ui = new Intent();
                ui.putExtra("url", it.optString("url"));
                u.setOnClickFillInIntent(R.id.h, ui);
                return u;
            }
            RemoteViews v = new RemoteViews(ctx.getPackageName(), R.layout.row);
            v.setTextViewText(R.id.text, it.optString("text"));
            v.setTextViewText(R.id.sub, it.optString("sub"));
            boolean info = !it.optString("icon").isEmpty();
            String btn = it.optString("btn");
            v.setTextViewText(R.id.check, info ? it.optString("icon") : it.optBoolean("pending") ? "◉" : !btn.isEmpty() ? btn : "◯");
            Intent fill = new Intent();
            fill.putExtra("type", it.optString("type"));
            fill.putExtra("id", it.optInt("id"));
            fill.putExtra("next", it.optString("next"));
            Intent open0 = new Intent();
            if (!it.optString("url").isEmpty()) open0.putExtra("url", it.optString("url")); else open0.putExtra("open", 1);
            v.setOnClickFillInIntent(R.id.check, info ? open0 : fill);
            Intent open = new Intent();
            if (!it.optString("url").isEmpty()) open.putExtra("url", it.optString("url"));
            else if (!info && it.optInt("id") > 0 && ("order".equals(it.optString("type")) || "task".equals(it.optString("type")))) { open.putExtra("detail", 1); open.putExtra("type", it.optString("type")); open.putExtra("id", it.optInt("id")); }
            else open.putExtra("open", 1);
            v.setOnClickFillInIntent(R.id.text, open);
            return v;
        }
        public RemoteViews getLoadingView() { return null; }
        public int getViewTypeCount() { return 2; }
        public long getItemId(int i) { return i; }
        public boolean hasStableIds() { return false; }
    }
}
