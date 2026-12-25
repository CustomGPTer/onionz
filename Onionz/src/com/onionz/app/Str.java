// SPDX-License-Identifier: GPL-3.0-only
// Onionz – Copyright (C) 2026 Jonathan Jackson – torusapps.com
// Forks must keep the torusapps.com credit. See NOTICE.
package com.onionz.app;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.os.LocaleList;

/** On-screen text, read from res/values/strings.xml in the phone's language or the one chosen in the app. */
public final class Str {
  private static final String PREFS = "settings", KEY = "app_language";
  private static volatile Context app, fixed;
  private static volatile String fixedTag = "";

  /** Languages the app has text for, in the order shown. Keep res/xml/locales_config.xml in step. */
  static final String[] LANGUAGES = {"en", "zh-CN", "de", "es", "fr", "pt-BR", "ru", "hi"};
  /** Each language's name written in that language, matching LANGUAGES. */
  private static final String[] NAMES = {"English", "简体中文", "Deutsch", "Español", "Français", "Português (Brasil)", "Русский", "हिन्दी"};

  private Str() {}

  public static void init(Context c) { app = c; }

  public static String t(int id) { return context().getString(id); }

  public static String f(int id, Object... args) { return context().getString(id, args); }

  /** Counted text, with the right plural form for the language. */
  public static String q(int id, int n, Object... args) { return context().getResources().getQuantityString(id, n, args); }

  /** The in-app choice: "" follows the phone (and Android's App languages); a tag from LANGUAGES fixes the language. */
  public static String language() {
    String tag = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "");
    for (String l : LANGUAGES) if (l.equals(tag)) return tag;
    return "";
  }

  public static void choose(String tag) { app.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, tag).commit(); }

  /** The name shown in Settings, written in its own language. */
  public static String name(String tag) {
    for (int i = 0; i < LANGUAGES.length; i++) if (LANGUAGES[i].equals(tag)) return NAMES[i];
    return t(R.string.language_automatic);
  }

  /** Call from attachBaseContext so a screen, its dialogs and its layouts all use the chosen language. */
  public static void apply(Activity a) {
    String tag = language();
    if (!tag.isEmpty()) a.applyOverrideConfiguration(only(tag));
  }

  private static Configuration only(String tag) {
    Configuration c = new Configuration();
    c.setLocales(LocaleList.forLanguageTags(tag));
    return c;
  }

  /** Every word on the main page, for its script. */
  static String page() throws Exception {
    org.json.JSONObject o = new org.json.JSONObject();
    for (java.lang.reflect.Field f : R.string.class.getFields()) if (f.getName().startsWith("w_")) o.put(f.getName(), t(f.getInt(null)));
    String shown = context().getResources().getConfiguration().getLocales().get(0).toLanguageTag();
    return o.put("lang", "en".equals(t(R.string.language_code)) ? "en-GB" : shown).toString();
  }

  static String plural(String key, int n) throws Exception { return context().getResources().getQuantityText(R.plurals.class.getField(key).getInt(null), n).toString(); }

  /** The crawler keeps its states and reasons in English, and they are saved in the index. This is how they are shown. */
  static String known(String s) {
    String[][] keys = {STATE_KEYS, REASON_KEYS, STAGE_KEYS};
    int[][] texts = {STATES, REASONS, STAGES};
    for (int k = 0; k < keys.length; k++) for (int i = 0; i < keys[k].length; i++) if (keys[k][i].equals(s)) return t(texts[k][i]);
    java.util.regex.Matcher m = java.util.regex.Pattern.compile("robots\\.txt unavailable \\((\\d+)\\)").matcher(s);
    if (m.matches()) return f(R.string.reason_robots_unavailable, m.group(1));
    m = java.util.regex.Pattern.compile("Paused · worker error \\((.*)\\)").matcher(s);
    if (m.matches()) return f(R.string.state_worker_error, m.group(1));
    if (s.startsWith("Paused · ")) return f(R.string.state_paused_reason, reason(s.substring(9)));
    return s;
  }
  /** A reason saved with a failed address. Network errors come from Android in English, so other languages say it plainly. */
  static String reason(String s) {
    String k = known(s);
    boolean technical = k.equals(s) && !s.isEmpty() && !s.contains(".onion") && !s.startsWith("HTTP ");
    return technical && !"en".equals(t(R.string.language_code)) ? t(R.string.reason_connection) : k;
  }

  private static final String[] STATE_KEYS = {"Offline · local search ready", "Tor disconnected", "Connection failed · try again", "Connecting to Tor", "Connected through Tor", "Add or enable a starting address", "Paused · progress saved", "Crawling", "Page limit reached", "Paused · storage limit or low device space", "Crawl complete"};
  private static final int[] STATES = {R.string.state_offline, R.string.state_disconnected, R.string.state_failed, R.string.state_connecting, R.string.state_connected, R.string.state_no_source, R.string.state_paused_saved, R.string.state_crawling, R.string.state_page_limit, R.string.state_storage, R.string.state_complete};
  private static final String[] STAGE_KEYS = {"Preparing local storage", "Loading encrypted database library", "Opening encrypted database", "Configuring database journal", "Configuring private temporary storage", "Configuring secure deletion", "Preparing encrypted search tables"};
  private static final int[] STAGES = {R.string.stage_storage, R.string.stage_library, R.string.stage_opening, R.string.stage_journal, R.string.stage_temporary, R.string.stage_deletion, R.string.stage_tables};
  private static final String[] REASON_KEYS = {"Tor could not start", "Stopped", "Tor connection timed out. Check your internet connection; this build does not include censorship bridges.", "Tor is unavailable", "Non-text content skipped", "Page requests no indexing", "Excluded by robots.txt", "Tor SOCKS port unavailable", "Direct DNS is disabled", "Blocked non-onion address", "Blocked non-onion redirect", "Redirect has no destination", "Page exceeds size limit", "Too many redirects", "Robots lookup failed", "Tor Project directory", "Ahmia discovery list", "SecureDrop directory"};
  private static final int[] REASONS = {R.string.reason_tor_start, R.string.reason_stopped, R.string.reason_tor_timeout, R.string.reason_tor_unavailable, R.string.reason_not_text, R.string.reason_noindex, R.string.reason_robots, R.string.reason_socks, R.string.reason_dns, R.string.reason_blocked_address, R.string.reason_blocked_redirect, R.string.reason_no_destination, R.string.reason_size, R.string.reason_redirects, R.string.reason_robots_lookup, R.string.source_tor_project, R.string.source_ahmia, R.string.source_securedrop};

  /** The app's context in the language being shown. */
  public static Context context() {
    String tag = language();
    if (tag.isEmpty()) return app;
    Context c = fixed;
    if (c == null || !tag.equals(fixedTag)) { c = app.createConfigurationContext(only(tag)); fixed = c; fixedTag = tag; }
    return c;
  }
}
