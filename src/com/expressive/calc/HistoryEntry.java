package com.expressive.calc;

import org.json.JSONException;
import org.json.JSONObject;

public class HistoryEntry {
    public final String expression;
    public final String result;
    public final long timestamp;
    public final boolean isDeg;

    public HistoryEntry(String expression, String result, long timestamp, boolean isDeg) {
        this.expression = expression;
        this.result = result;
        this.timestamp = timestamp;
        this.isDeg = isDeg;
    }

    public JSONObject toJson() throws JSONException {
        JSONObject o = new JSONObject();
        o.put("expr", expression);
        o.put("res", result);
        o.put("ts", timestamp);
        o.put("deg", isDeg);
        return o;
    }

    public static HistoryEntry fromJson(JSONObject o) {
        try {
            return new HistoryEntry(
                    o.getString("expr"),
                    o.getString("res"),
                    o.optLong("ts", System.currentTimeMillis()),
                    o.optBoolean("deg", true)
            );
        } catch (JSONException e) {
            return null;
        }
    }
}
