package com.expressive.calc;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class PrefsStore {
    public static final int APPEARANCE_DARK = 2;
    public static final int APPEARANCE_LIGHT = 1;
    public static final int APPEARANCE_SYSTEM = 0;
    private static final String KEY_AMOLED = "amoled_black";
    private static final String KEY_APPEARANCE = "appearance_mode";
    private static final String KEY_DEG_MODE = "deg_mode";
    private static final String KEY_GROUPING = "grouping_enabled";
    private static final String KEY_HAPTICS = "haptics_enabled";
    private static final String KEY_HISTORY = "history_json";
    private static final String KEY_KEEP_AWAKE = "keep_screen_on";
    private static final String KEY_LAST_ANS = "last_ans";
    private static final String KEY_MEMORY = "memory_val";
    private static final String KEY_PRECISION = "decimal_precision";
    private static final String KEY_SCI_OPEN = "sci_open";
    private static final String KEY_SHAPE_STYLE = "shape_style";
    private static final String KEY_THEME_ID = "theme_id";
    private static final int MAX_HISTORY = 150;
    private static final String PREF_NAME = "expressive_calc_prefs";
    public static final int SHAPE_EXPRESSIVE = 0;
    public static final int SHAPE_PILL = 1;
    public static final int SHAPE_SQUIRCLE = 2;
    private final SharedPreferences prefs;

    public PrefsStore(Context context) {
        this.prefs = context.getSharedPreferences(PREF_NAME, 0);
    }

    public String getThemeId() {
        return this.prefs.getString(KEY_THEME_ID, ThemePalette.ID_LAVENDER);
    }

    public void setThemeId(String str) {
        this.prefs.edit().putString(KEY_THEME_ID, str).apply();
    }

    public int getAppearance() {
        return this.prefs.getInt(KEY_APPEARANCE, 0);
    }

    public void setAppearance(int i) {
        this.prefs.edit().putInt(KEY_APPEARANCE, i).apply();
    }

    public boolean isAmoled() {
        return this.prefs.getBoolean(KEY_AMOLED, false);
    }

    public void setAmoled(boolean z) {
        this.prefs.edit().putBoolean(KEY_AMOLED, z).apply();
    }

    public int getShapeStyle() {
        return this.prefs.getInt(KEY_SHAPE_STYLE, 0);
    }

    public void setShapeStyle(int i) {
        this.prefs.edit().putInt(KEY_SHAPE_STYLE, i).apply();
    }

    public boolean isHaptics() {
        return this.prefs.getBoolean(KEY_HAPTICS, true);
    }

    public void setHaptics(boolean z) {
        this.prefs.edit().putBoolean(KEY_HAPTICS, z).apply();
    }

    public boolean isGrouping() {
        return this.prefs.getBoolean(KEY_GROUPING, true);
    }

    public void setGrouping(boolean z) {
        this.prefs.edit().putBoolean(KEY_GROUPING, z).apply();
    }

    public int getPrecision() {
        return this.prefs.getInt(KEY_PRECISION, 10);
    }

    public void setPrecision(int i) {
        this.prefs.edit().putInt(KEY_PRECISION, Math.max(2, Math.min(12, i))).apply();
    }

    public boolean isKeepAwake() {
        return this.prefs.getBoolean(KEY_KEEP_AWAKE, false);
    }

    public void setKeepAwake(boolean z) {
        this.prefs.edit().putBoolean(KEY_KEEP_AWAKE, z).apply();
    }

    public boolean isDegMode() {
        return this.prefs.getBoolean(KEY_DEG_MODE, true);
    }

    public void setDegMode(boolean z) {
        this.prefs.edit().putBoolean(KEY_DEG_MODE, z).apply();
    }

    public boolean isSciOpen() {
        return this.prefs.getBoolean(KEY_SCI_OPEN, false);
    }

    public void setSciOpen(boolean z) {
        this.prefs.edit().putBoolean(KEY_SCI_OPEN, z).apply();
    }

    public double getMemory() {
        return Double.longBitsToDouble(this.prefs.getLong(KEY_MEMORY, Double.doubleToRawLongBits(0.0d)));
    }

    public void setMemory(double d) {
        this.prefs.edit().putLong(KEY_MEMORY, Double.doubleToRawLongBits(d)).apply();
    }

    public double getLastAns() {
        return Double.longBitsToDouble(this.prefs.getLong(KEY_LAST_ANS, Double.doubleToRawLongBits(0.0d)));
    }

    public void setLastAns(double d) {
        this.prefs.edit().putLong(KEY_LAST_ANS, Double.doubleToRawLongBits(d)).apply();
    }

    public List<HistoryEntry> loadHistory() {
        HistoryEntry fromJson;
        ArrayList arrayList = new ArrayList();
        try {
            JSONArray jSONArray = new JSONArray(this.prefs.getString(KEY_HISTORY, "[]"));
            for (int i = 0; i < jSONArray.length(); i++) {
                JSONObject optJSONObject = jSONArray.optJSONObject(i);
                if (optJSONObject != null && (fromJson = HistoryEntry.fromJson(optJSONObject)) != null) {
                    arrayList.add(fromJson);
                }
            }
        } catch (JSONException e) {
        }
        return arrayList;
    }

    public void saveHistory(List<HistoryEntry> list) {
        JSONArray jSONArray = new JSONArray();
        int min = Math.min(list.size(), MAX_HISTORY);
        for (int i = 0; i < min; i++) {
            try {
                jSONArray.put(list.get(i).toJson());
            } catch (JSONException e) {
            }
        }
        this.prefs.edit().putString(KEY_HISTORY, jSONArray.toString()).apply();
    }
}
