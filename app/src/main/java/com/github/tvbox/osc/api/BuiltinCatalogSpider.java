package com.github.tvbox.osc.api;

import android.content.Context;
import android.text.TextUtils;

import com.github.catvod.crawler.Spider;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 内置公开合规影视源 Spider：读取 assets/builtin/*.json，
 * 提供分类浏览、筛选、详情选集、多线路、关键词搜索与直链播放能力。
 */
public class BuiltinCatalogSpider extends Spider {

    private static final int PAGE_SIZE = 20;
    private final Gson gson = new Gson();
    private JsonObject catalogRoot = new JsonObject();

    @Override
    public void init(Context context, String extend) {
        try {
            super.init(context, extend);
        } catch (Throwable ignored) {
        }
        String assetPath = TextUtils.isEmpty(extend) ? "builtin/catalog_main.json" : extend.trim();
        if (assetPath.startsWith("assets://")) {
            assetPath = assetPath.substring("assets://".length());
        }
        try (InputStream is = context.getAssets().open(assetPath);
             BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append('\n');
            }
            JsonElement parsed = JsonParser.parseString(sb.toString());
            if (parsed != null && parsed.isJsonObject()) {
                catalogRoot = parsed.getAsJsonObject();
            }
        } catch (Throwable th) {
            th.printStackTrace();
            catalogRoot = new JsonObject();
        }
    }

    @Override
    public String homeContent(boolean filter) {
        JsonObject result = new JsonObject();
        JsonArray classes = catalogRoot.has("class") ? catalogRoot.getAsJsonArray("class") : new JsonArray();
        result.add("class", classes);
        if (filter && catalogRoot.has("filters")) {
            result.add("filters", catalogRoot.getAsJsonObject("filters"));
        }
        JsonArray list = new JsonArray();
        for (JsonObject item : getAllItems()) {
            list.add(toListSummary(item));
        }
        result.add("list", list);
        return gson.toJson(result);
    }

    @Override
    public String homeVideoContent() {
        JsonObject result = new JsonObject();
        JsonArray list = new JsonArray();
        for (JsonObject item : getAllItems()) {
            list.add(toListSummary(item));
        }
        result.add("list", list);
        return gson.toJson(result);
    }

    @Override
    public String categoryContent(String tid, String pg, boolean filter, HashMap<String, String> extend) {
        int page = 1;
        try {
            page = Math.max(1, Integer.parseInt(pg));
        } catch (Exception ignored) {
        }
        List<JsonObject> matched = new ArrayList<>();
        for (JsonObject item : getAllItems()) {
            String itemTid = getStr(item, "type_id");
            if (!TextUtils.isEmpty(tid) && !tid.equals(itemTid)) {
                continue;
            }
            if (extend != null && !extend.isEmpty() && !matchesFilters(item, extend)) {
                continue;
            }
            matched.add(item);
        }
        return buildPagedResponse(matched, page);
    }

    @Override
    public String detailContent(List<String> ids) {
        JsonObject result = new JsonObject();
        JsonArray list = new JsonArray();
        if (ids != null && !ids.isEmpty()) {
            for (String id : ids) {
                for (JsonObject item : getAllItems()) {
                    if (id.equals(getStr(item, "vod_id"))) {
                        list.add(item.deepCopy());
                        break;
                    }
                }
            }
        }
        result.add("list", list);
        return gson.toJson(result);
    }

    @Override
    public String searchContent(String key, boolean quick) {
        String keyword = key == null ? "" : key.trim().toLowerCase(Locale.ROOT);
        JsonObject result = new JsonObject();
        JsonArray list = new JsonArray();
        if (!keyword.isEmpty()) {
            String[] tokens = keyword.split("\\s+");
            for (JsonObject item : getAllItems()) {
                String haystack = (getStr(item, "vod_name") + " "
                        + getStr(item, "type_name") + " "
                        + getStr(item, "vod_remarks") + " "
                        + getStr(item, "vod_area") + " "
                        + getStr(item, "vod_actor") + " "
                        + getStr(item, "vod_director") + " "
                        + getStr(item, "vod_content") + " "
                        + getStr(item, "search_tags")).toLowerCase(Locale.ROOT);
                boolean allMatch = true;
                for (String token : tokens) {
                    if (!token.isEmpty() && !haystack.contains(token)) {
                        allMatch = false;
                        break;
                    }
                }
                if (allMatch) {
                    list.add(toListSummary(item));
                }
            }
        }
        result.add("list", list);
        return gson.toJson(result);
    }

    @Override
    public String playerContent(String flag, String id, List<String> vipFlags) {
        JSONObject result = new JSONObject();
        try {
            result.put("parse", 0);
            result.put("jx", 0);
            result.put("playUrl", "");
            result.put("url", id == null ? "" : id.trim());
        } catch (Throwable th) {
            th.printStackTrace();
        }
        return result.toString();
    }

    private List<JsonObject> getAllItems() {
        List<JsonObject> items = new ArrayList<>();
        if (catalogRoot != null && catalogRoot.has("list") && catalogRoot.get("list").isJsonArray()) {
            for (JsonElement element : catalogRoot.getAsJsonArray("list")) {
                if (element != null && element.isJsonObject()) {
                    items.add(element.getAsJsonObject());
                }
            }
        }
        return items;
    }

    private boolean matchesFilters(JsonObject item, HashMap<String, String> extend) {
        for (Map.Entry<String, String> entry : extend.entrySet()) {
            String filterKey = entry.getKey();
            String filterVal = entry.getValue();
            if (TextUtils.isEmpty(filterKey) || TextUtils.isEmpty(filterVal)) {
                continue;
            }
            String lowerVal = filterVal.toLowerCase(Locale.ROOT);
            switch (filterKey) {
                case "class":
                    if (!getStr(item, "type_name").toLowerCase(Locale.ROOT).contains(lowerVal)) {
                        return false;
                    }
                    break;
                case "format":
                    String formats = (getStr(item, "formats") + " " + getStr(item, "vod_play_from")).toLowerCase(Locale.ROOT);
                    if (!formats.contains(lowerVal)) {
                        return false;
                    }
                    break;
                case "quality":
                    String qualities = (getStr(item, "qualities") + " " + getStr(item, "vod_remarks")).toLowerCase(Locale.ROOT);
                    if (!qualities.contains(lowerVal)) {
                        return false;
                    }
                    break;
                case "year":
                    if (!getStr(item, "vod_year").equals(filterVal)) {
                        return false;
                    }
                    break;
                default:
                    if (!getStr(item, filterKey).toLowerCase(Locale.ROOT).contains(lowerVal)) {
                        return false;
                    }
                    break;
            }
        }
        return true;
    }

    private String buildPagedResponse(List<JsonObject> matched, int page) {
        int total = matched.size();
        int pageCount = Math.max(1, (total + PAGE_SIZE - 1) / PAGE_SIZE);
        int start = Math.min((page - 1) * PAGE_SIZE, total);
        int end = Math.min(start + PAGE_SIZE, total);
        JsonArray list = new JsonArray();
        for (int i = start; i < end; i++) {
            list.add(toListSummary(matched.get(i)));
        }
        JsonObject result = new JsonObject();
        result.addProperty("page", page);
        result.addProperty("pagecount", pageCount);
        result.addProperty("limit", PAGE_SIZE);
        result.addProperty("total", total);
        result.add("list", list);
        return gson.toJson(result);
    }

    private JsonObject toListSummary(JsonObject item) {
        JsonObject summary = new JsonObject();
        summary.addProperty("vod_id", getStr(item, "vod_id"));
        summary.addProperty("vod_name", getStr(item, "vod_name"));
        summary.addProperty("vod_pic", getStr(item, "vod_pic"));
        summary.addProperty("vod_remarks", getStr(item, "vod_remarks"));
        String typeName = getStr(item, "type_name");
        if (!typeName.isEmpty()) {
            summary.addProperty("type_name", typeName);
        }
        String year = getStr(item, "vod_year");
        if (!year.isEmpty()) {
            summary.addProperty("vod_year", year);
        }
        return summary;
    }

    private String getStr(JsonObject obj, String key) {
        if (obj == null || !obj.has(key) || obj.get(key).isJsonNull()) {
            return "";
        }
        try {
            return obj.get(key).getAsString().trim();
        } catch (Throwable th) {
            return "";
        }
    }
}
