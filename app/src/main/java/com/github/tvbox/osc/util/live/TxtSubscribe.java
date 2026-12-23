package com.github.tvbox.osc.util.live;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.io.BufferedReader;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 直播源统一解析器：兼容标准 IPTV M3U/M3U8（含 #EXTM3U / #EXTINF / group-title / #EXTGRP / #EXTVLCOPT）
 * 以及传统 TVBox TXT（分组,#genre# + 频道名,URL#URL2）。
 */
public class TxtSubscribe {

    private static final Pattern ATTR_PATTERN = Pattern.compile("([a-zA-Z0-9_-]+)\\s*=\\s*(?:\"([^\"]*)\"|'([^']*)'|([^\\s,]+))");

    public static void parse(LinkedHashMap<String, LinkedHashMap<String, ArrayList<String>>> linkedHashMap, String str) {
        if (linkedHashMap == null || str == null || str.trim().isEmpty()) {
            return;
        }
        String cleaned = stripBom(str);
        if (isM3uContent(cleaned)) {
            parseM3u(linkedHashMap, cleaned);
        } else {
            parseTxt(linkedHashMap, cleaned);
        }
    }

    /** 判断文本是否为 M3U/M3U8 直播列表（兼容省略 #EXTM3U 直接以 #EXTINF 开头的常见写法） */
    public static boolean isM3uContent(String content) {
        if (content == null || content.isEmpty()) return false;
        try (BufferedReader reader = new BufferedReader(new StringReader(content))) {
            String line;
            int checked = 0;
            while ((line = reader.readLine()) != null && checked < 30) {
                String trimmed = stripBom(line).trim();
                if (trimmed.isEmpty()) continue;
                checked++;
                String upper = trimmed.toUpperCase(Locale.ROOT);
                if (upper.startsWith("#EXTM3U") || upper.startsWith("#EXTINF:")) {
                    return true;
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    /** 从 M3U 头部提取 x-tvg-url / url-tvg EPG 地址 */
    public static String extractEpgUrl(String content) {
        if (content == null || content.isEmpty()) return "";
        try (BufferedReader reader = new BufferedReader(new StringReader(stripBom(content)))) {
            String line;
            int checked = 0;
            while ((line = reader.readLine()) != null && checked < 10) {
                String trimmed = stripBom(line).trim();
                if (trimmed.isEmpty()) continue;
                checked++;
                if (trimmed.toUpperCase(Locale.ROOT).startsWith("#EXTM3U")) {
                    String epg = extractAttr(trimmed, "x-tvg-url");
                    if (epg.isEmpty()) {
                        epg = extractAttr(trimmed, "url-tvg");
                    }
                    if (!epg.isEmpty()) {
                        int comma = epg.indexOf(',');
                        return comma > 0 ? epg.substring(0, comma).trim() : epg.trim();
                    }
                    break;
                }
            }
        } catch (Throwable ignored) {
        }
        return "";
    }

    private static void parseM3u(LinkedHashMap<String, LinkedHashMap<String, ArrayList<String>>> result, String content) {
        LinkedHashMap<String, ArrayList<String>> ungrouped = new LinkedHashMap<>();
        try (BufferedReader reader = new BufferedReader(new StringReader(content))) {
            String pendingName = null;
            String pendingGroup = null;
            String pendingUserAgent = null;
            String pendingReferrer = null;
            String rawLine;
            while ((rawLine = reader.readLine()) != null) {
                String line = stripBom(rawLine).trim();
                if (line.isEmpty()) continue;

                if (line.startsWith("#")) {
                    String upper = line.toUpperCase(Locale.ROOT);
                    if (upper.startsWith("#EXTINF:")) {
                        String meta = line.substring("#EXTINF:".length());
                        String groupTitle = extractAttr(meta, "group-title");
                        String tvgName = extractAttr(meta, "tvg-name");
                        String tvgId = extractAttr(meta, "tvg-id");
                        String displayName = extractExtInfTitle(meta);
                        if (displayName.isEmpty()) {
                            displayName = !tvgName.isEmpty() ? tvgName : tvgId;
                        }
                        pendingName = displayName;
                        pendingGroup = groupTitle;
                        pendingUserAgent = null;
                        pendingReferrer = null;
                    } else if (upper.startsWith("#EXTGRP:")) {
                        String grp = line.substring("#EXTGRP:".length()).trim();
                        if (!grp.isEmpty()) {
                            pendingGroup = grp;
                        }
                    } else if (upper.startsWith("#EXTVLCOPT:")) {
                        String opt = line.substring("#EXTVLCOPT:".length()).trim();
                        String optLower = opt.toLowerCase(Locale.ROOT);
                        if (optLower.startsWith("http-user-agent=")) {
                            pendingUserAgent = opt.substring("http-user-agent=".length()).trim();
                        } else if (optLower.startsWith("http-referrer=")) {
                            pendingReferrer = opt.substring("http-referrer=".length()).trim();
                        }
                    }
                    continue;
                }

                if (!isSupportedStreamUrl(line)) {
                    continue;
                }

                String finalUrl = appendHeadersIfNeeded(line, pendingUserAgent, pendingReferrer);
                String channelName = (pendingName != null && !pendingName.isEmpty()) ? pendingName : fallbackNameFromUrl(line);
                String groupName = (pendingGroup != null && !pendingGroup.isEmpty()) ? pendingGroup : "";

                LinkedHashMap<String, ArrayList<String>> targetGroup;
                if (groupName.isEmpty()) {
                    targetGroup = ungrouped;
                } else {
                    targetGroup = result.get(groupName);
                    if (targetGroup == null) {
                        targetGroup = new LinkedHashMap<>();
                        result.put(groupName, targetGroup);
                    }
                }
                addChannelUrl(targetGroup, channelName, finalUrl);

                pendingName = null;
                pendingGroup = null;
                pendingUserAgent = null;
                pendingReferrer = null;
            }
            if (!ungrouped.isEmpty()) {
                LinkedHashMap<String, ArrayList<String>> existing = result.get("未分组");
                if (existing == null) {
                    result.put("未分组", ungrouped);
                } else {
                    for (String ch : ungrouped.keySet()) {
                        for (String u : ungrouped.get(ch)) {
                            addChannelUrl(existing, ch, u);
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void parseTxt(LinkedHashMap<String, LinkedHashMap<String, ArrayList<String>>> linkedHashMap, String str) {
        try (BufferedReader bufferedReader = new BufferedReader(new StringReader(str))) {
            String readLine = bufferedReader.readLine();
            LinkedHashMap<String, ArrayList<String>> ungrouped = new LinkedHashMap<>();
            LinkedHashMap<String, ArrayList<String>> currentGroup = ungrouped;
            while (readLine != null) {
                String trimmedLine = stripBom(readLine).trim();
                if (trimmedLine.isEmpty()) {
                    readLine = bufferedReader.readLine();
                    continue;
                }
                String[] split = trimmedLine.split(",", 2);
                if (split.length < 2) {
                    readLine = bufferedReader.readLine();
                    continue;
                }
                if (trimmedLine.contains("#genre#")) {
                    String groupName = split[0].trim();
                    if (!groupName.isEmpty()) {
                        if (!linkedHashMap.containsKey(groupName)) {
                            currentGroup = new LinkedHashMap<>();
                            linkedHashMap.put(groupName, currentGroup);
                        } else {
                            currentGroup = linkedHashMap.get(groupName);
                        }
                    }
                } else {
                    String channelName = split[0].trim();
                    if (!channelName.isEmpty()) {
                        for (String rawUrl : split[1].trim().split("#")) {
                            String url = rawUrl.trim();
                            if (isSupportedStreamUrl(url)) {
                                addChannelUrl(currentGroup, channelName, url);
                            }
                        }
                    }
                }
                readLine = bufferedReader.readLine();
            }
            if (!ungrouped.isEmpty()) {
                linkedHashMap.put("未分组", ungrouped);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void addChannelUrl(LinkedHashMap<String, ArrayList<String>> groupMap, String channelName, String url) {
        ArrayList<String> urls = groupMap.get(channelName);
        if (urls == null) {
            urls = new ArrayList<>();
            groupMap.put(channelName, urls);
        }
        if (!urls.contains(url)) {
            urls.add(url);
        }
    }

    private static boolean isSupportedStreamUrl(String url) {
        if (url == null || url.isEmpty()) return false;
        String lower = url.toLowerCase(Locale.ROOT);
        return lower.startsWith("http://")
                || lower.startsWith("https://")
                || lower.startsWith("rtmp://")
                || lower.startsWith("rtmpt://")
                || lower.startsWith("rtsp://")
                || lower.startsWith("rtp://")
                || lower.startsWith("udp://")
                || lower.startsWith("mms://")
                || lower.startsWith("mmsh://")
                || lower.startsWith("p3p://")
                || lower.startsWith("p2p://")
                || lower.startsWith("tvbus://")
                || lower.startsWith("mitv://");
    }

    private static String appendHeadersIfNeeded(String url, String ua, String referer) {
        if ((ua == null || ua.isEmpty()) && (referer == null || referer.isEmpty())) {
            return url;
        }
        if (url.contains("|")) {
            return url;
        }
        StringBuilder sb = new StringBuilder(url);
        String sep = "|";
        if (ua != null && !ua.isEmpty()) {
            sb.append(sep).append("User-Agent=").append(ua);
            sep = "&";
        }
        if (referer != null && !referer.isEmpty()) {
            sb.append(sep).append("Referer=").append(referer);
        }
        return sb.toString();
    }

    private static String extractAttr(String line, String attrName) {
        Matcher matcher = ATTR_PATTERN.matcher(line);
        while (matcher.find()) {
            String key = matcher.group(1);
            if (key != null && key.equalsIgnoreCase(attrName)) {
                String val = matcher.group(2);
                if (val == null) val = matcher.group(3);
                if (val == null) val = matcher.group(4);
                return val == null ? "" : val.trim();
            }
        }
        return "";
    }

    /** 提取 #EXTINF 行中引号外最后一个逗号之后的频道名称 */
    private static String extractExtInfTitle(String meta) {
        boolean inDoubleQuote = false;
        boolean inSingleQuote = false;
        int lastComma = -1;
        for (int i = 0; i < meta.length(); i++) {
            char c = meta.charAt(i);
            if (c == '"' && !inSingleQuote) {
                inDoubleQuote = !inDoubleQuote;
            } else if (c == '\'' && !inDoubleQuote) {
                inSingleQuote = !inSingleQuote;
            } else if (c == ',' && !inDoubleQuote && !inSingleQuote) {
                lastComma = i;
            }
        }
        if (lastComma >= 0 && lastComma + 1 < meta.length()) {
            return meta.substring(lastComma + 1).trim();
        }
        return "";
    }

    private static String fallbackNameFromUrl(String url) {
        int slash = url.lastIndexOf('/');
        if (slash >= 0 && slash + 1 < url.length()) {
            String tail = url.substring(slash + 1);
            int q = tail.indexOf('?');
            if (q > 0) tail = tail.substring(0, q);
            if (!tail.isEmpty()) return tail;
        }
        return "直播频道";
    }

    private static String stripBom(String text) {
        if (text != null && !text.isEmpty() && text.charAt(0) == '\uFEFF') {
            return text.substring(1);
        }
        return text == null ? "" : text;
    }

    public static JsonArray live2JsonArray(LinkedHashMap<String, LinkedHashMap<String, ArrayList<String>>> linkedHashMap) {
        JsonArray jsonarr = new JsonArray();
        for (String str : linkedHashMap.keySet()) {
            JsonArray jsonarr2 = new JsonArray();
            LinkedHashMap<String, ArrayList<String>> linkedHashMap2 = linkedHashMap.get(str);
            if (linkedHashMap2 != null && !linkedHashMap2.isEmpty()) {
                for (String str2 : linkedHashMap2.keySet()) {
                    ArrayList<String> arrayList = linkedHashMap2.get(str2);
                    if (arrayList != null && !arrayList.isEmpty()) {
                        JsonArray jsonarr3 = new JsonArray();
                        for (int i = 0; i < arrayList.size(); i++) {
                            jsonarr3.add(arrayList.get(i));
                        }
                        JsonObject jsonobj = new JsonObject();
                        try {
                            jsonobj.addProperty("name", str2);
                            jsonobj.add("urls", jsonarr3);
                        } catch (Throwable ignored) {
                        }
                        jsonarr2.add(jsonobj);
                    }
                }
                JsonObject jsonobj2 = new JsonObject();
                try {
                    jsonobj2.addProperty("group", str);
                    jsonobj2.add("channels", jsonarr2);
                } catch (Throwable ignored) {
                }
                jsonarr.add(jsonobj2);
            }
        }
        return jsonarr;
    }
}
