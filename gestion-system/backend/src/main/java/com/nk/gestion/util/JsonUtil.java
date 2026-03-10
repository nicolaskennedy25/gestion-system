package com.nk.gestion.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class JsonUtil {

    private static final Gson gson = new GsonBuilder().serializeNulls().create();

    public static void send(HttpServletResponse res, Object data) throws IOException {
        res.setContentType("application/json;charset=UTF-8");
        res.setHeader("Access-Control-Allow-Origin", "*");
        res.getWriter().write(gson.toJson(data));
    }

    public static void ok(HttpServletResponse res, String msg) throws IOException {
        Map<String, Object> m = new HashMap<>();
        m.put("success", true);
        m.put("message", msg);
        send(res, m);
    }

    public static void ok(HttpServletResponse res, String msg, Object data) throws IOException {
        Map<String, Object> m = new HashMap<>();
        m.put("success", true);
        m.put("message", msg);
        m.put("data", data);
        send(res, m);
    }

    public static void error(HttpServletResponse res, int status, String msg) throws IOException {
        res.setStatus(status);
        Map<String, Object> m = new HashMap<>();
        m.put("success", false);
        m.put("message", msg);
        send(res, m);
    }

    public static Gson getGson() { return gson; }
}
