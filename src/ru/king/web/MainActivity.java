package ru.king.web;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.DownloadManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Icon;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.format.DateUtils;
import android.text.format.Formatter;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.webkit.CookieManager;
import android.webkit.DownloadListener;
import android.webkit.GeolocationPermissions;
import android.webkit.PermissionRequest;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.CheckBox;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.json.JSONArray;
import org.json.JSONObject;

public class MainActivity extends Activity {
    static final int BG = Color.rgb(22, 22, 30);
    static final int BAR = Color.rgb(26, 27, 38);
    static final int FIELD = Color.rgb(36, 40, 59);
    static final int TEXT = Color.rgb(192, 202, 245);
    static final int MUTED = Color.rgb(122, 130, 160);
    static final int ACCENT = Color.rgb(224, 175, 104);
    static final int LINE = Color.rgb(41, 46, 66);
    static final int FIELD_ACTIVE = Color.rgb(58, 64, 92);
    static final int FIELD_ACTIVE_DARK = Color.rgb(38, 42, 62);

    static final String UA_MOBILE = "Mozilla/5.0 (Linux; Android 12; SM-A125F) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36";
    static final String UA_DESKTOP = "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36";

    static final String[] ENGINE_NAMES = {"Кинг веб", "Google", "Яндекс", "DuckDuckGo"};
    static final String[] ENGINE_SEARCH = {"", "https://www.google.com/search?q=", "https://yandex.ru/search/?text=", "https://duckduckgo.com/?q="};

    static final String[] BLOCKED_HOSTS = {
            "doubleclick.net", "googlesyndication.com", "googleadservices.com", "googletagmanager.com",
            "google-analytics.com", "adservice.google.com", "amazon-adsystem.com", "ads.yahoo.com",
            "adnxs.com", "rubiconproject.com", "pubmatic.com", "openx.net", "criteo.com", "criteo.net",
            "taboola.com", "outbrain.com", "zedo.com", "adform.net", "smartadserver.com", "adcolony.com",
            "applovin.com", "unityads.unity3d.com", "mopub.com", "inmobi.com", "ironsrc.com",
            "scorecardresearch.com", "quantserve.com", "hotjar.com", "mixpanel.com", "segment.io",
            "mc.yandex.ru", "an.yandex.ru", "ads.tiktok.com", "analytics.tiktok.com", "app-measurement.com"
    };

    private static final int SCREEN_HOME = 0;
    private static final int SCREEN_RESULTS = 1;
    private static final int SCREEN_WEB = 2;

    private WebView web;
    private EditText address;
    private EditText homeSearch;
    private ProgressBar progress;
    private View toolbar;
    private EditText resultsSearch;
    private int resultsPage = 0;
    private int shownCount = 0;
    private boolean loadingMore = false;
    private WebView hiddenWeb;
    private int googleRequest = 0;
    private LinearLayout homeFavs;
    private LinearLayout homeSuggest;
    private LinearLayout resultsSuggest;
    private boolean desktop = false;
    private boolean dark = false;
    private long lastSubmitAt = 0;
    private int engine = 0;
    private FrameLayout stage;
    private FrameLayout adHost;
    private View homeView;
    private View resultsView;
    private LinearLayout resultsBox;
    private TextView resultsInfo;
    private SharedPreferences prefs;
    private int uaMode = 0;
    private boolean js = true;
    private boolean adblock = true;
    private int screen = SCREEN_HOME;
    private String query = "";
    private String currentUa = UA_MOBILE;
    // Вкладки: {url, title}; пустая — главная.
    private final ArrayList<String[]> tabs = new ArrayList<String[]>();
    private int tabIndex = 0;
    private View translateBar;
    private TextView translateText;
    private String translateDismissed = null;

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);

        prefs = getSharedPreferences("browser", MODE_PRIVATE);
        uaMode = prefs.getInt("ua", 0);
        js = prefs.getBoolean("js", true);
        adblock = prefs.getBoolean("adblock", true);
        desktop = prefs.getBoolean("desktop", false);
        dark = prefs.getBoolean("dark", false);
        engine = prefs.getInt("engine", 0);

        getWindow().setBackgroundDrawable(new ColorDrawable(BG));
        getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        getWindow().setStatusBarColor(BAR);
        getWindow().setNavigationBarColor(BAR);
        getWindow().getDecorView().setSystemUiVisibility(0);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);

        root.addView(buildToolbar());
        root.addView(buildProgress());

        stage = new FrameLayout(this);
        root.addView(stage, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        adHost = new FrameLayout(this);
        adHost.setBackgroundColor(BAR);
        adHost.setVisibility(View.GONE);
        root.addView(adHost, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        web = buildWeb();
        stage.addView(web, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        homeView = buildHome();
        stage.addView(homeView, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        resultsView = buildResults();
        stage.addView(resultsView, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        translateBar = buildTranslateBar();
        FrameLayout.LayoutParams tlp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        tlp.setMargins(dp(8), 0, dp(8), dp(8));
        stage.addView(translateBar, tlp);

        applyEdgeToEdge(this, root);
        applyFont(root);
        setContentView(root);
        showScreen(SCREEN_HOME);
        refreshFavorites();

        if (getIntent() != null && "ru.king.web.IMPORT_COOKIES".equals(getIntent().getAction())) {
            importChromeCookies();
        }

        if (tabs.isEmpty()) tabs.add(new String[]{null, null});
        handleIntent(getIntent());
    }

    private void handleIntent(Intent intent) {
        if (intent == null) return;
        String login = intent.getStringExtra("login");
        if (login != null && login.startsWith("http")) {
            if (tabs.isEmpty()) tabs.add(new String[]{null, null});
            openUrl(login);
            return;
        }
        String extra = intent.getStringExtra("q");
        if (extra != null && extra.trim().length() > 0) {
            final String q = extra.trim();
            homeSearch.post(new Runnable() {
                @Override public void run() { search(q); }
            });
        }
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleIntent(intent);
    }

    private int dp(int v) {
        return Math.round(getResources().getDisplayMetrics().density * v);
    }

    private GradientDrawable rounded(int color, int radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radiusDp));
        return d;
    }

    private GradientDrawable stroked(int fill, int stroke, int radiusDp) {
        GradientDrawable d = rounded(fill, radiusDp);
        d.setStroke(dp(1), stroke);
        return d;
    }

    private static Typeface cachedFont;
    private static Typeface cachedBrand;

    static Typeface systemFont() {
        if (cachedFont != null) return cachedFont;
        String[] paths = {"/system/fonts/Roboto-Regular.ttf", "/system/fonts/SECRobotoLight-Regular.ttf"};
        for (String path : paths) {
            try {
                File f = new File(path);
                if (f.exists()) {
                    cachedFont = Typeface.createFromFile(f);
                    return cachedFont;
                }
            } catch (Throwable ignored) { }
        }
        cachedFont = Typeface.SANS_SERIF;
        return cachedFont;
    }

    Typeface brandFont() {
        if (cachedBrand != null) return cachedBrand;
        try {
            if (Build.VERSION.SDK_INT >= 26) {
                cachedBrand = new Typeface.Builder(getAssets(), "fonts/PlayfairDisplay.ttf")
                        .setFontVariationSettings("'wght' 700")
                        .build();
            } else {
                cachedBrand = Typeface.createFromAsset(getAssets(), "fonts/PlayfairDisplay.ttf");
            }
        } catch (Throwable ignored) {
            cachedBrand = Typeface.create(systemFont(), Typeface.BOLD);
        }
        return cachedBrand;
    }

    /**
     * Edge-to-edge для targetSdk 35: рисуем под системными панелями и сами
     * добавляем отступы, чтобы шапка не уезжала под статус-бар.
     */
    static void applyEdgeToEdge(final android.app.Activity a, final View root) {
        android.view.Window w = a.getWindow();
        if (Build.VERSION.SDK_INT >= 30) {
            w.setDecorFitsSystemWindows(false);
        } else {
            w.getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        }
        root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override public android.view.WindowInsets onApplyWindowInsets(View v, android.view.WindowInsets insets) {
                int top;
                int bottom;
                if (Build.VERSION.SDK_INT >= 30) {
                    android.graphics.Insets i = insets.getInsets(
                            android.view.WindowInsets.Type.systemBars()
                                    | android.view.WindowInsets.Type.displayCutout());
                    top = i.top;
                    bottom = i.bottom;
                } else {
                    top = insets.getSystemWindowInsetTop();
                    bottom = insets.getSystemWindowInsetBottom();
                }
                v.setPadding(0, top, 0, bottom);
                return insets;
            }
        });
    }

    static void applyFont(View root) {
        if (root instanceof TextView) {
            TextView t = (TextView) root;
            if ("brand".equals(t.getTag())) return;
            Typeface cur = t.getTypeface();
            int style = cur == null ? Typeface.NORMAL : cur.getStyle();
            if (t instanceof EditText) style = Typeface.NORMAL;
            t.setTypeface(Typeface.create(systemFont(), style));
        }
        if (root instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) root;
            for (int i = 0; i < g.getChildCount(); i++) applyFont(g.getChildAt(i));
        }
    }

    private View buildToolbar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackgroundColor(BAR);
        bar.setPadding(dp(6), dp(6), dp(6), dp(6));

        bar.addView(icon("\u2039", "назад", new View.OnClickListener() {
            @Override public void onClick(View v) { goBack(); }
        }));

        address = new AddressBar(this);
        address.setSingleLine(true);
        address.setTextSize(15);
        address.setTextColor(Color.WHITE);
        address.setHintTextColor(MUTED);
        address.setTypeface(systemFont());
        address.setBackground(rounded(FIELD, 21));
        address.setPadding(dp(14), 0, dp(14), 0);
        address.setSelectAllOnFocus(true);
        address.setImeOptions(EditorInfo.IME_ACTION_GO);
        address.setInputType(android.text.InputType.TYPE_TEXT_VARIATION_URI | android.text.InputType.TYPE_CLASS_TEXT);
        address.setMaxLines(1);
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(0, dp(42), 1f);
        alp.setMargins(dp(6), 0, dp(6), 0);
        address.setLayoutParams(alp);
        address.setOnEditorActionListener(new EditText.OnEditorActionListener() {
            @Override public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_GO || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                    submit(address.getText().toString(), true);
                    return true;
                }
                return false;
            }
        });
        bar.addView(address);

        bar.addView(icon("+", "новая вкладка", new View.OnClickListener() {
            @Override public void onClick(View v) { newTab(); }
        }));

        bar.addView(icon("\u27f3", "обновить", new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (screen == SCREEN_WEB) web.reload();
                else if (screen == SCREEN_RESULTS) search(query);
                else loadHome();
            }
        }));

        bar.addView(icon("\u22ee", "меню", new View.OnClickListener() {
            @Override public void onClick(View v) { showMenu(v); }
        }));

        toolbar = bar;
        return bar;
    }

    private View buildProgress() {
        progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100);
        progress.setVisibility(View.GONE);
        progress.setProgressTintList(ColorStateList.valueOf(ACCENT));
        progress.setBackgroundColor(BAR);
        return progress;
    }

    private View buildHome() {
        FrameLayout layer = new FrameLayout(this);
        layer.setBackgroundColor(BG);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(BG);
        scroll.setFillViewport(true);

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        box.setPadding(dp(24), dp(84), dp(24), dp(24));
        scroll.addView(box, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        layer.addView(scroll, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        TextView logo = new TextView(this);
        logo.setText("Кинг");
        logo.setTextSize(56);
        logo.setTextColor(TEXT);
        logo.setTypeface(brandFont());
        logo.setTag("brand");
        logo.setGravity(Gravity.CENTER);
        box.addView(logo);

        TextView logoSub = new TextView(this);
        logoSub.setText("веб");
        logoSub.setTextSize(16);
        logoSub.setTextColor(ACCENT);
        logoSub.setTypeface(brandFont());
        logoSub.setTag("brand");
        logoSub.setLetterSpacing(0.35f);
        logoSub.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subLp.topMargin = -dp(16);
        box.addView(logoSub, subLp);

        TextView tagline = new TextView(this);
        tagline.setText("Поиск без лишнего шума");
        tagline.setTextSize(13);
        tagline.setTextColor(MUTED);
        tagline.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams tagLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tagLp.topMargin = dp(10);
        box.addView(tagline, tagLp);

        homeSearch = new EditText(this);
        homeSearch.setSingleLine(true);
        homeSearch.setTextSize(16);
        homeSearch.setTextColor(Color.WHITE);
        homeSearch.setHintTextColor(MUTED);
        homeSearch.setHint("Найти в Кинг веб");
        homeSearch.setTypeface(systemFont());
        homeSearch.setBackground(rounded(FIELD, 26));
        homeSearch.setPadding(dp(20), 0, dp(20), 0);
        homeSearch.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        homeSearch.setInputType(android.text.InputType.TYPE_TEXT_VARIATION_WEB_EDIT_TEXT | android.text.InputType.TYPE_CLASS_TEXT);
        homeSearch.setMaxLines(1);
        LinearLayout.LayoutParams searchLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        searchLp.topMargin = dp(28);
        homeSearch.setLayoutParams(searchLp);
        homeSearch.setOnEditorActionListener(new EditText.OnEditorActionListener() {
            @Override public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_GO
                        || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                    submit(homeSearch.getText().toString(), false);
                    return true;
                }
                return false;
            }
        });
        box.addView(homeSearch);

        homeSuggest = new LinearLayout(this);
        homeSuggest.setOrientation(LinearLayout.VERTICAL);
        homeSuggest.setVisibility(View.GONE);
        homeSuggest.setBackground(rounded(FIELD, 16));
        LinearLayout.LayoutParams sugLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sugLp.topMargin = dp(6);
        box.addView(homeSuggest, sugLp);

        homeFavs = new LinearLayout(this);
        homeFavs.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams favLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        favLp.topMargin = dp(28);
        box.addView(homeFavs, favLp);

        attachSuggestions(homeSearch, homeSuggest);

        return layer;
    }

    private TextView cornerButton(String label, String description, int size, View.OnClickListener listener) {
        TextView b = new TextView(this);
        b.setText(label);
        b.setTextSize(size);
        b.setTextColor(MUTED);
        b.setGravity(Gravity.CENTER);
        b.setContentDescription(description);
        b.setLayoutParams(new LinearLayout.LayoutParams(dp(40), dp(40)));
        GradientDrawable content = rounded(0x00000000, 20);
        GradientDrawable mask = rounded(0xFFFFFFFF, 20);
        b.setBackground(new RippleDrawable(ColorStateList.valueOf(0x22FFFFFF), content, mask));
        b.setOnClickListener(listener);
        return b;
    }

    private TextView chip(String label, View.OnClickListener listener) {
        TextView t = new TextView(this);
        t.setText(label);
        t.setTextSize(13);
        t.setTextColor(TEXT);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(16), dp(9), dp(16), dp(9));
        GradientDrawable content = stroked(0x00000000, LINE, 18);
        GradientDrawable mask = rounded(0xFFFFFFFF, 18);
        t.setBackground(new RippleDrawable(ColorStateList.valueOf(0x22FFFFFF), content, mask));
        t.setOnClickListener(listener);
        return t;
    }

    private View buildResults() {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setBackgroundColor(BG);

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.VERTICAL);
        head.setBackgroundColor(BAR);
        head.setPadding(dp(8), dp(30), dp(8), 0);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        TextView back = new TextView(this);
        back.setText("\u2039");
        back.setTextSize(24);
        back.setTextColor(TEXT);
        back.setGravity(Gravity.CENTER);
        back.setLayoutParams(new LinearLayout.LayoutParams(dp(36), dp(40)));
        back.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { loadHome(); }
        });
        row.addView(back);

        TextView brand = new TextView(this);
        brand.setText("Кинг");
        brand.setTextSize(21);
        brand.setTextColor(ACCENT);
        brand.setTypeface(brandFont());
        brand.setTag("brand");
        row.addView(brand);

        TextView brandSub = new TextView(this);
        brandSub.setText("веб");
        brandSub.setTextSize(11);
        brandSub.setTextColor(ACCENT);
        brandSub.setTypeface(brandFont());
        brandSub.setTag("brand");
        brandSub.setPadding(dp(3), dp(6), dp(6), 0);
        row.addView(brandSub);

        resultsSearch = new EditText(this);
        resultsSearch.setSingleLine(true);
        resultsSearch.setTextSize(14);
        resultsSearch.setTextColor(Color.WHITE);
        resultsSearch.setHintTextColor(MUTED);
        resultsSearch.setHint("Поиск");
        resultsSearch.setTypeface(systemFont());
        resultsSearch.setBackground(rounded(FIELD, 20));
        resultsSearch.setPadding(dp(14), 0, dp(14), 0);
        resultsSearch.setSelectAllOnFocus(true);
        resultsSearch.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        resultsSearch.setInputType(android.text.InputType.TYPE_TEXT_VARIATION_WEB_EDIT_TEXT | android.text.InputType.TYPE_CLASS_TEXT);
        resultsSearch.setMaxLines(1);
        LinearLayout.LayoutParams searchLp = new LinearLayout.LayoutParams(0, dp(40), 1f);
        searchLp.leftMargin = dp(8);
        searchLp.rightMargin = dp(4);
        resultsSearch.setLayoutParams(searchLp);
        resultsSearch.setOnEditorActionListener(new EditText.OnEditorActionListener() {
            @Override public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_GO
                        || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                    submit(resultsSearch.getText().toString(), false);
                    return true;
                }
                return false;
            }
        });
        row.addView(resultsSearch);

        TextView go = new TextView(this);
        go.setText("\u2192");
        go.setTextSize(20);
        go.setTextColor(ACCENT);
        go.setGravity(Gravity.CENTER);
        go.setLayoutParams(new LinearLayout.LayoutParams(dp(36), dp(40)));
        go.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { submit(resultsSearch.getText().toString(), false); }
        });
        row.addView(go);

        head.addView(row);

        resultsSuggest = new LinearLayout(this);
        resultsSuggest.setOrientation(LinearLayout.VERTICAL);
        resultsSuggest.setVisibility(View.GONE);
        resultsSuggest.setBackground(rounded(FIELD, 14));
        LinearLayout.LayoutParams rsLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rsLp.leftMargin = dp(46);
        rsLp.topMargin = dp(4);
        head.addView(resultsSuggest, rsLp);

        attachSuggestions(resultsSearch, resultsSuggest);

        resultsInfo = new TextView(this);
        resultsInfo.setTextSize(12);
        resultsInfo.setTextColor(MUTED);
        resultsInfo.setPadding(dp(14), dp(8), dp(14), dp(8));
        head.addView(resultsInfo);

        wrap.addView(head);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        resultsBox = new LinearLayout(this);
        resultsBox.setOrientation(LinearLayout.VERTICAL);
        resultsBox.setPadding(0, dp(4), 0, dp(28));
        scroll.addView(resultsBox, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        wrap.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        return wrap;
    }

    private WebView buildWeb() {
        WebView w = new WebView(this);
        w.setBackgroundColor(BG);
        w.setOverScrollMode(View.OVER_SCROLL_NEVER);

        WebSettings s = w.getSettings();
        currentUa = uaString();
        s.setUserAgentString(currentUa);
        s.setJavaScriptEnabled(js);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setLoadWithOverviewMode(true);
        s.setGeolocationEnabled(prefs.getBoolean("perm_loc", false));
        s.setUseWideViewPort(true);
        s.setBuiltInZoomControls(true);
        s.setDisplayZoomControls(false);
        s.setSupportZoom(true);
        s.setMediaPlaybackRequiresUserGesture(true);
        try { s.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW); } catch (Throwable ignored) { }

        w.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return handleUrl(url);
            }

            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return handleUrl(request.getUrl().toString());
            }

            @Override public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                if (adblock && isBlocked(request.getUrl().getHost())) {
                    return new WebResourceResponse("text/plain", "utf-8", new ByteArrayInputStream(new byte[0]));
                }
                return null;
            }

            @Override public void onPageStarted(WebView view, String url, Bitmap favicon) {
                if (screen == SCREEN_WEB && !address.hasFocus()) address.setText(url);
            }

            @Override public void onPageFinished(WebView view, String url) {
                injectScripts(url);
                applyDarkTheme(view);
                recordVisit(url);
                addHistory(url, view.getTitle());
                if (view == web) {
                    saveTabState(url, view.getTitle());
                    detectLanguage(view, url);
                }
            }
        });

        w.setWebChromeClient(new WebChromeClient() {
            @Override public void onProgressChanged(WebView view, int p) {
                if (p < 100) {
                    progress.setVisibility(View.VISIBLE);
                    progress.setProgress(p);
                } else {
                    progress.setVisibility(View.GONE);
                }
            }

            @Override public void onReceivedTitle(WebView view, String title) {
                if (screen == SCREEN_WEB) setTitle(title == null || title.length() == 0 ? "Кинг" : title);
            }

            @Override public void onPermissionRequest(final PermissionRequest request) {
                boolean allow = true;
                for (String res : request.getResources()) {
                    if (PermissionRequest.RESOURCE_VIDEO_CAPTURE.equals(res)) allow = allow && prefs.getBoolean("perm_cam", false);
                    else if (PermissionRequest.RESOURCE_AUDIO_CAPTURE.equals(res)) allow = allow && prefs.getBoolean("perm_mic", false);
                    else if (PermissionRequest.RESOURCE_PROTECTED_MEDIA_ID.equals(res)) allow = true;
                    else allow = false;
                }
                if (allow) request.grant(request.getResources());
                else request.deny();
            }

            @Override public void onGeolocationPermissionsShowPrompt(String origin, GeolocationPermissions.Callback cb) {
                cb.invoke(origin, prefs.getBoolean("perm_loc", false), false);
            }
        });

        w.setDownloadListener(new DownloadListener() {
            @Override public void onDownloadStart(String url, String userAgent, String contentDisposition, String mimeType, long len) {
                try {
                    String name = android.webkit.URLUtil.guessFileName(url, contentDisposition, mimeType);
                    DownloadManager dm = (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
                    if (dm == null) return;
                    DownloadManager.Request r = new DownloadManager.Request(Uri.parse(url));
                    r.setMimeType(mimeType);
                    if (userAgent != null) r.addRequestHeader("User-Agent", userAgent);
                    String cookie = CookieManager.getInstance().getCookie(url);
                    if (cookie != null && cookie.length() > 0) r.addRequestHeader("Cookie", cookie);
                    r.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
                    r.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, name);
                    r.setTitle(name);
                    long id = dm.enqueue(r);
                    addDownload(id, name, url);
                    Toast.makeText(MainActivity.this, "Загрузка: " + name, Toast.LENGTH_SHORT).show();
                } catch (Throwable t) {
                    Toast.makeText(MainActivity.this, "Не вышло скачать: " + t.getMessage(), Toast.LENGTH_LONG).show();
                }
            }
        });

        CookieManager.getInstance().setAcceptThirdPartyCookies(w, true);
        return w;
    }

    private boolean handleUrl(String url) {
        if (url == null) return true;
        if (url.startsWith("http://") || url.startsWith("https://")) {
            screen = SCREEN_WEB;
            return false;
        }
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Throwable ignored) { }
        return true;
    }

    private boolean isBlocked(String host) {
        if (host == null) return false;
        for (String blocked : BLOCKED_HOSTS) {
            if (host.equals(blocked) || host.endsWith("." + blocked)) return true;
        }
        return false;
    }

    private void injectScripts(String url) {
        if (!js || url == null || prefs == null) return;
        String ids = prefs.getString("script_ids", "");
        if (ids == null || ids.length() == 0) return;
        for (String part : ids.split(",")) {
            int id;
            try { id = Integer.parseInt(part.trim()); } catch (Exception e) { continue; }
            String pattern = prefs.getString("script_" + id + "_pattern", "");
            String code = prefs.getString("script_" + id + "_code", "");
            if (code == null || code.length() == 0) continue;
            if (pattern != null && pattern.length() > 0 && !url.toLowerCase().contains(pattern.toLowerCase())) continue;
            try { web.evaluateJavascript(code, null); } catch (Throwable ignored) { }
        }
    }

    private TextView icon(String label, String description, View.OnClickListener listener) {
        TextView b = new TextView(this);
        b.setText(label);
        b.setTextSize(20);
        b.setTextColor(TEXT);
        b.setGravity(Gravity.CENTER);
        b.setContentDescription(description);
        b.setLayoutParams(new LinearLayout.LayoutParams(dp(38), dp(38)));
        GradientDrawable content = rounded(0x00000000, 19);
        GradientDrawable mask = rounded(0xFFFFFFFF, 19);
        b.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33FFFFFF), content, mask));
        b.setOnClickListener(listener);
        return b;
    }

    private String uaString() {
        if (desktop || uaMode == 1) return UA_DESKTOP;
        if (uaMode == 2) return null;
        return UA_MOBILE;
    }

    // Поисковая строка: свайп вниз — история, влево-вправо — вкладки.
    private class AddressBar extends EditText {
        private float sx, sy;
        private long st;
        private boolean swiping;

        AddressBar(android.content.Context c) { super(c); }

        @Override public boolean onTouchEvent(MotionEvent e) {
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    sx = e.getX();
                    sy = e.getY();
                    st = SystemClock.uptimeMillis();
                    swiping = false;
                    break;
                case MotionEvent.ACTION_MOVE: {
                    float dx = e.getX() - sx, dy = e.getY() - sy;
                    if (swiping) return true;
                    if ((dy > dp(30) && Math.abs(dy) > Math.abs(dx) * 1.3f)
                            || (Math.abs(dx) > dp(36) && Math.abs(dx) > Math.abs(dy) * 1.3f)) {
                        swiping = true;
                        clearFocus();
                        hideKeyboard(this);
                        return true;
                    }
                    break;
                }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL: {
                    if (swiping) {
                        swiping = false;
                        float dx = e.getX() - sx, dy = e.getY() - sy;
                        if (e.getActionMasked() == MotionEvent.ACTION_UP
                                && SystemClock.uptimeMillis() - st < 900) {
                            if (dy > dp(30) && Math.abs(dy) > Math.abs(dx) * 1.3f) showHistory();
                            else if (dx > dp(36) && Math.abs(dx) > Math.abs(dy) * 1.3f) switchTab(-1);
                            else if (dx < -dp(36) && Math.abs(dx) > Math.abs(dy) * 1.3f) switchTab(1);
                        }
                        return true;
                    }
                    break;
                }
            }
            return super.onTouchEvent(e);
        }
    }

    private void saveCurrentTab() {
        String url = null, title = null;
        if (screen == SCREEN_WEB && web != null) {
            url = web.getUrl();
            title = web.getTitle();
        }
        saveTabState(url, title);
    }

    private void saveTabState(String url, String title) {
        if (tabs.isEmpty()) tabs.add(new String[]{null, null});
        if (tabIndex < 0 || tabIndex >= tabs.size()) tabIndex = 0;
        tabs.set(tabIndex, new String[]{url, title});
    }

    private void newTab() {
        saveCurrentTab();
        tabs.add(new String[]{null, null});
        tabIndex = tabs.size() - 1;
        hideKeyboard(address);
        address.clearFocus();
        address.setText("");
        loadHome();
    }

    private void switchTab(int step) {
        if (tabs.size() < 2) {
            Toast.makeText(this, "Одна вкладка — нажмите +", Toast.LENGTH_SHORT).show();
            return;
        }
        saveCurrentTab();
        tabIndex = (tabIndex + step + tabs.size()) % tabs.size();
        String[] t = tabs.get(tabIndex);
        hideKeyboard(address);
        address.clearFocus();
        if (t[0] == null || !t[0].startsWith("http")) {
            loadHome();
            address.setText("");
        } else {
            openUrl(t[0]);
        }
    }

    private void applyPreferences() {
        uaMode = prefs.getInt("ua", 0);
        js = prefs.getBoolean("js", true);
        adblock = prefs.getBoolean("adblock", true);
        desktop = prefs.getBoolean("desktop", false);
        dark = prefs.getBoolean("dark", false);
        engine = prefs.getInt("engine", 0);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(js);
        String ua = uaString();
        if (ua != null) s.setUserAgentString(ua);
    }

    private void hideSuggestions() {
        if (homeSuggest != null) { homeSuggest.setVisibility(View.GONE); homeSuggest.removeAllViews(); }
        if (resultsSuggest != null) { resultsSuggest.setVisibility(View.GONE); resultsSuggest.removeAllViews(); }
    }

    private void attachSuggestions(final EditText field, final LinearLayout box) {
        if (field == null || box == null) return;
        field.addTextChangedListener(new TextWatcher() {
            private final Handler handler = new Handler(Looper.getMainLooper());
            private Runnable pending;

            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }

            @Override public void afterTextChanged(Editable e) {
                final String q = e.toString().trim();
                if (pending != null) handler.removeCallbacks(pending);
                if (q.length() < 2) {
                    box.setVisibility(View.GONE);
                    box.removeAllViews();
                    return;
                }
                pending = new Runnable() {
                    @Override public void run() { loadSuggestions(q, field, box); }
                };
                handler.postDelayed(pending, 260);
            }
        });
    }

    private void loadSuggestions(final String q, final EditText field, final LinearLayout box) {
        new Thread(new Runnable() {
            @Override public void run() {
                final List<String> items = fetchSuggestions(q);
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        if (!field.hasFocus()) return;
                        if (android.os.SystemClock.uptimeMillis() - lastSubmitAt < 800) {
                            hideSuggestions();
                            return;
                        }
                        if (!q.equals(field.getText().toString().trim())) return;
                        renderSuggestions(field, box, items);
                    }
                });
            }
        }).start();
    }

    private List<String> fetchSuggestions(String q) {
        List<String> out = new ArrayList<String>();
        try {
            String body = httpGet("https://suggestqueries.google.com/complete/search?client=firefox&hl=ru&q=" + URLEncoder.encode(q, "UTF-8"));
            JSONArray arr = new JSONArray(body);
            JSONArray list = arr.getJSONArray(1);
            for (int i = 0; i < list.length() && out.size() < 6; i++) {
                String item = list.getString(i);
                if (item != null && item.length() > 0 && !out.contains(item)) out.add(item);
            }
        } catch (Throwable ignored) { }
        return out;
    }

    private void renderSuggestions(final EditText field, LinearLayout box, List<String> items) {
        box.removeAllViews();
        if (items.isEmpty()) {
            box.setVisibility(View.GONE);
            return;
        }
        box.setVisibility(View.VISIBLE);
        for (int i = 0; i < items.size(); i++) {
            final String suggestion = items.get(i);
            TextView row = new TextView(this);
            row.setText(suggestion);
            row.setTextSize(15);
            row.setTextColor(TEXT);
            row.setPadding(dp(18), dp(11), dp(18), dp(11));
            row.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    field.setText(suggestion);
                    hideSuggestions();
                    submit(suggestion, false);
                }
            });
            box.addView(row);
            if (i < items.size() - 1) {
                View divider = new View(this);
                divider.setBackgroundColor(LINE);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1));
                lp.leftMargin = dp(16);
                lp.rightMargin = dp(16);
                box.addView(divider, lp);
            }
        }
        applyFont(box);
    }

    private void recordVisit(String url) {
        if (url == null) return;
        try {
            String host = Uri.parse(url).getHost();
            if (host == null) return;
            host = host.toLowerCase();
            if (host.startsWith("www.")) host = host.substring(4);
            if (host.length() == 0) return;
            if (host.contains("bing.") || host.contains("google.") || host.contains("yandex")
                    || host.contains("duckduckgo") || host.contains("suggestqueries")) return;

            String raw = prefs.getString("favs", "");
            ArrayList<String> hosts = new ArrayList<String>();
            ArrayList<Integer> counts = new ArrayList<Integer>();
            if (raw != null) {
                for (String part : raw.split(";")) {
                    if (part.length() == 0) continue;
                    String[] kv = part.split("\\|");
                    if (kv.length == 2) {
                        hosts.add(kv[0]);
                        try { counts.add(Integer.parseInt(kv[1])); } catch (Exception e) { counts.add(1); }
                    }
                }
            }
            int idx = hosts.indexOf(host);
            if (idx >= 0) counts.set(idx, counts.get(idx) + 1);
            else { hosts.add(host); counts.add(1); }

            while (hosts.size() > 20) {
                int min = 0;
                for (int i = 1; i < counts.size(); i++) if (counts.get(i) < counts.get(min)) min = i;
                hosts.remove(min);
                counts.remove(min);
            }

            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < hosts.size(); i++) sb.append(hosts.get(i)).append('|').append(counts.get(i)).append(';');
            prefs.edit().putString("favs", sb.toString()).apply();
            refreshFavorites();
        } catch (Throwable ignored) { }
    }

    private void refreshFavorites() {
        if (homeFavs == null) return;
        homeFavs.removeAllViews();
        if (!prefs.getBoolean("home_fav", true)) return;

        String raw = prefs.getString("favs", "");
        if (raw == null || raw.length() == 0) return;

        ArrayList<String> hosts = new ArrayList<String>();
        ArrayList<Integer> counts = new ArrayList<Integer>();
        for (String part : raw.split(";")) {
            if (part.length() == 0) continue;
            String[] kv = part.split("\\|");
            if (kv.length == 2) {
                hosts.add(kv[0]);
                try { counts.add(Integer.parseInt(kv[1])); } catch (Exception e) { counts.add(1); }
            }
        }
        if (hosts.isEmpty()) return;

        for (int i = 0; i < hosts.size(); i++) {
            for (int j = i + 1; j < hosts.size(); j++) {
                if (counts.get(j) > counts.get(i)) {
                    String th = hosts.get(i); hosts.set(i, hosts.get(j)); hosts.set(j, th);
                    int tc = counts.get(i); counts.set(i, counts.get(j)); counts.set(j, tc);
                }
            }
        }

        TextView label = new TextView(this);
        label.setText("Избранные сайты");
        label.setTextSize(11);
        label.setTextColor(MUTED);
        label.setLetterSpacing(0.1f);
        homeFavs.addView(label);

        HorizontalScrollView scroll = new HorizontalScrollView(this);
        scroll.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, dp(8), 0, 0);
        int limit = Math.min(8, hosts.size());
        for (int i = 0; i < limit; i++) {
            final String host = hosts.get(i);
            TextView c = chip(host, new View.OnClickListener() {
                @Override public void onClick(View v) { openUrl("https://" + host); }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = dp(8);
            row.addView(c, lp);
        }
        scroll.addView(row);
        homeFavs.addView(scroll);
        applyFont(homeFavs);
    }

    private void showScreen(int target) {
        screen = target;
        if (target != SCREEN_WEB) hideTranslateBar();
        if (toolbar != null) toolbar.setVisibility(target == SCREEN_RESULTS ? View.GONE : View.VISIBLE);
        homeView.setVisibility(target == SCREEN_HOME ? View.VISIBLE : View.GONE);
        resultsView.setVisibility(target == SCREEN_RESULTS ? View.VISIBLE : View.GONE);
        web.setVisibility(target == SCREEN_WEB ? View.VISIBLE : View.GONE);
        if (target == SCREEN_HOME) {
            address.setHint("Поиск в Кинг веб");
            address.setText("");
            setTitle("Кинг");
        } else if (target == SCREEN_RESULTS) {
            address.setHint("Поиск в Кинг веб");
            setTitle("Кинг веб");
        }
    }

    private void loadHome() {
        web.stopLoading();
        showScreen(SCREEN_HOME);
        if (homeSearch != null) homeSearch.setText("");
    }

    private boolean looksLikeUrl(String t) {
        if (t.indexOf(' ') >= 0) return false;
        if (t.startsWith("http://") || t.startsWith("https://")) return true;
        return t.indexOf('.') > 0 && !t.endsWith(".");
    }

    private void submit(String text, boolean fromToolbar) {
        String t = text == null ? "" : text.trim();
        if (t.length() == 0) return;

        lastSubmitAt = android.os.SystemClock.uptimeMillis();
        hideSuggestions();
        hideKeyboard(fromToolbar ? address : homeSearch);
        if (looksLikeUrl(t)) {
            if (!t.startsWith("http")) t = "https://" + t;
            openUrl(t);
            return;
        }
        search(t);
    }

    private void search(String q) {
        q = q == null ? "" : q.trim();
        if (q.length() == 0) return;
        query = q;

        if (engine != 0) {
            openUrl(ENGINE_SEARCH[engine] + Uri.encode(q));
            return;
        }

        showScreen(SCREEN_RESULTS);
        address.setText(q);
        address.clearFocus();
        if (resultsSearch != null) resultsSearch.setText(q);
        resultsBox.removeAllViews();
        resultsInfo.setText("ищет…");
        resultsPage = 0;
        shownCount = 0;
        loadingMore = false;

        googleSearch(q, 0, false);
    }

    private void ensureHiddenWeb() {
        if (hiddenWeb != null) return;
        hiddenWeb = new WebView(this);
        WebSettings s = hiddenWeb.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setUserAgentString(UA_DESKTOP);
        s.setLoadsImagesAutomatically(false);
        hiddenWeb.setAlpha(0f);
        hiddenWeb.setFocusable(false);
        hiddenWeb.setClickable(false);
        stage.addView(hiddenWeb, new FrameLayout.LayoutParams(1, 1));
    }

    private String googleUrl(String q, int start) {
        String enc;
        try { enc = URLEncoder.encode(q, "UTF-8"); } catch (Throwable e) { enc = q; }
        return "https://www.google.com/search?q=" + enc + "&num=10&hl=ru&start=" + start + "&pws=0";
    }

    private static final String GOOGLE_JS = "(function(){"
        + "function abs(u){try{var a=new URL(u,location.href);"
        + "if(/(^|\\.)google\\./.test(a.hostname)){if(a.pathname==='/url'){var q=a.searchParams.get('q')||a.searchParams.get('url');return q?decodeURIComponent(q):'';}return '';}"
        + "return a.href;}catch(e){return '';}}"
        + "var b=document.body?document.body.innerText:'';"
        + "if(/Before you continue|Прежде чем перейти|Принять все/i.test(b)){"
        + "var bs=document.querySelectorAll('button');"
        + "for(var i=0;i<bs.length;i++){var t=bs[i].innerText||'';"
        + "if(/Accept all|Принять все|I agree|Согласен/i.test(t)){bs[i].click();return 'CONSENT';}}}"
        + "var out=[],seen={},blocks=document.querySelectorAll('div.MjjYud, div.g');"
        + "for(var j=0;j<blocks.length&&out.length<12;j++){"
        + "var blk=blocks[j],h=blk.querySelector('h3');if(!h)continue;"
        + "var a=h.closest('a');if(!a)continue;"
        + "var u=abs(a.getAttribute('href'));if(!/^https?:/.test(u))continue;"
        + "if(seen[u])continue;seen[u]=1;"
        + "var t=(h.innerText||'').trim();if(!t)continue;"
        + "var txt=(blk.innerText||'').replace(/\\s+/g,' ').trim();"
        + "out.push({t:t,u:u,s:txt});}"
        + "return JSON.stringify(out);})()";

    private void googleSearch(final String q, final int start, final boolean append) {
        final int id = ++googleRequest;
        ensureHiddenWeb();
        final boolean[] done = new boolean[1];

        final Runnable fallback = new Runnable() {
            @Override public void run() {
                if (done[0] || id != googleRequest) return;
                done[0] = true;
                Log.d("KingSearch", "google -> bing fallback");
                new Thread(new Runnable() {
                    @Override public void run() {
                        final List<Result> found = fetchResults(q, append ? start + 1 : 1);
                        runOnUiThread(new Runnable() {
                            @Override public void run() {
                                if (id != googleRequest) return;
                                if (append) {
                                    loadingMore = false;
                                    if (found.isEmpty()) {
                                        Toast.makeText(MainActivity.this, "Больше результатов нет", Toast.LENGTH_SHORT).show();
                                        return;
                                    }
                                    renderResults(q, found, start / 10);
                                } else {
                                    renderResults(q, found, 0);
                                }
                            }
                        });
                    }
                }).start();
            }
        };

        hiddenWeb.stopLoading();
        hiddenWeb.setWebViewClient(new WebViewClient() {
            @Override public void onReceivedError(WebView view, int code, String desc, String failingUrl) {
                if (done[0] || id != googleRequest) return;
                done[0] = true;
                Log.d("KingSearch", "google error " + code + " " + desc);
                new Thread(new Runnable() {
                    @Override public void run() {
                        final List<Result> found = fetchResults(q, append ? start + 1 : 1);
                        runOnUiThread(new Runnable() {
                            @Override public void run() {
                                if (id != googleRequest) return;
                                if (append) { loadingMore = false; if (!found.isEmpty()) renderResults(q, found, start / 10); }
                                else renderResults(q, found, 0);
                            }
                        });
                    }
                }).start();
            }

            @Override public void onPageFinished(final WebView view, String url) {
                if (done[0] || id != googleRequest) return;
                view.postDelayed(new Runnable() {
                    @Override public void run() {
                        if (done[0] || id != googleRequest) return;
                        view.evaluateJavascript(GOOGLE_JS, new ValueCallback<String>() {
                            @Override public void onReceiveValue(String raw) {
                                if (done[0] || id != googleRequest) return;
                                if (raw != null && raw.indexOf("CONSENT") >= 0) return;
                                final List<Result> found = parseGoogleJson(raw);
                                Log.d("KingSearch", "google n=" + found.size());
                                if (found.isEmpty()) { fallback.run(); return; }
                                done[0] = true;
                                if (append) {
                                    loadingMore = false;
                                    if (!q.equals(query) || screen != SCREEN_RESULTS) return;
                                    renderResults(q, found, start / 10);
                                } else {
                                    renderResults(q, found, 0);
                                }
                            }
                        });
                    }
                }, 700);
            }
        });
        hiddenWeb.postDelayed(new Runnable() {
            @Override public void run() { fallback.run(); }
        }, 6000);
        hiddenWeb.loadUrl(googleUrl(q, start));
    }

    private List<Result> parseGoogleJson(String raw) {
        List<Result> out = new ArrayList<Result>();
        if (raw == null || raw.length() < 4 || "null".equals(raw)) return out;
        try {
            String json = raw;
            if (json.startsWith("\"")) json = new JSONArray("[" + json + "]").getString(0);
            JSONArray arr = new JSONArray(json);
            for (int i = 0; i < arr.length() && out.size() < 12; i++) {
                org.json.JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                String title = o.optString("t", "").trim();
                String url = o.optString("u", "").trim();
                String snippet = o.optString("s", "").trim();
                if (title.length() == 0 || !url.startsWith("http")) continue;
                if (snippet.startsWith(title)) snippet = snippet.substring(title.length()).trim();
                if (snippet.length() > 240) snippet = snippet.substring(0, 240) + "…";
                Result r = new Result();
                r.title = title;
                r.url = url;
                r.snippet = snippet;
                out.add(r);
            }
        } catch (Throwable e) {
            Log.d("KingSearch", "google json error " + e);
        }
        return out;
    }

    private static class Result {
        String title;
        String url;
        String snippet;
    }

    private List<Result> fetchResults(String q, int first) {
        List<Result> list = new ArrayList<Result>();
        String bingUrl;
        try {
            bingUrl = "https://www.bing.com/search?q=" + URLEncoder.encode(q, "UTF-8") + "&setlang=ru&count=20&first=" + first;
        } catch (Throwable e) {
            return list;
        }
        try {
            String html = httpGet(bingUrl);
            if (html != null) list = parseBing(html);
            Log.d("KingSearch", "bing len=" + (html == null ? -1 : html.length()) + " n=" + list.size() + " algo=" + (html == null ? -1 : html.split("b_algo", -1).length - 1));
            if (html != null && list.isEmpty()) dumpHtml("bing.html", html);
        } catch (Throwable e) {
            Log.d("KingSearch", "bing error " + e);
        }
        if (list.isEmpty() && first <= 1) {
            try {
                String html = httpGet(bingUrl, "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:131.0) Gecko/20100101 Firefox/131.0");
                if (html != null) list = parseBing(html);
                Log.d("KingSearch", "bing2 len=" + (html == null ? -1 : html.length()) + " n=" + list.size());
            } catch (Throwable e) {
                Log.d("KingSearch", "bing2 error " + e);
            }
        }
        if (list.isEmpty() && first <= 1) {
            try {
                String html = httpGet("https://www.google.com/search?q=" + URLEncoder.encode(q, "UTF-8") + "&num=10&hl=ru");
                if (html != null) list = parseGoogle(html);
            } catch (Throwable ignored) { }
        }
        return list;
    }

    private String httpGet(String url) throws Exception {
        return httpGet(url, uaMode == 1 ? UA_DESKTOP : UA_MOBILE);
    }

    private String httpGet(String url, String userAgent) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(15000);
        c.setReadTimeout(20000);
        c.setRequestProperty("User-Agent", userAgent);
        c.setRequestProperty("Accept-Language", "ru-RU,ru;q=0.9,en;q=0.6");
        c.setRequestProperty("Accept", "text/html,application/xhtml+xml");
        InputStream in = c.getInputStream();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
        in.close();
        c.disconnect();
        return new String(out.toByteArray(), "UTF-8");
    }

    private static final Pattern BING_ITEM = Pattern.compile("<li class=\"b_algo\".*?</li>", Pattern.DOTALL);
    private static final Pattern BING_LINK = Pattern.compile("href=\"(https?://[^\"]+)\"");
    private static final Pattern BING_TITLE = Pattern.compile("<h2[^>]*>(.*?)</h2>", Pattern.DOTALL);
    private static final Pattern BING_SNIPPET = Pattern.compile("<p[^>]*class=\"[^\"]*b_lineclamp[^\"]*\"[^>]*>(.*?)</p>", Pattern.DOTALL);
    private static final Pattern BING_SNIPPET2 = Pattern.compile("<p[^>]*>(.*?)</p>", Pattern.DOTALL);

    private void dumpHtml(String name, String html) {
        try {
            File dir = getExternalFilesDir(null);
            if (dir == null) return;
            dir.mkdirs();
            java.io.FileOutputStream out = new java.io.FileOutputStream(new File(dir, name));
            out.write(html.getBytes("UTF-8"));
            out.close();
            Log.d("KingSearch", "dumped " + new File(dir, name).getAbsolutePath());
        } catch (Throwable e) {
            Log.d("KingSearch", "dump error " + e);
        }
    }

    private String resolveBingLink(String candidate) {
        try {
            int i = candidate.indexOf("u=a1");
            if (i < 0) return null;
            String b64 = candidate.substring(i + 4);
            int amp = b64.indexOf('&');
            if (amp >= 0) b64 = b64.substring(0, amp);
            b64 = b64.replace('-', '+').replace('_', '/');
            while (b64.length() % 4 != 0) b64 += "=";
            byte[] data = android.util.Base64.decode(b64, android.util.Base64.NO_WRAP);
            String url = new String(data, "UTF-8");
            return url.startsWith("http") ? url : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private List<Result> parseBing(String html) {
        List<Result> out = new ArrayList<Result>();
        Matcher items = BING_ITEM.matcher(html);
        while (items.find() && out.size() < 20) {
            String block = items.group();
            String url = null;
            Matcher lm = BING_LINK.matcher(block);
            while (lm.find()) {
                String candidate = lm.group(1).replace("&amp;", "&");
                String resolved = resolveBingLink(candidate);
                if (resolved != null) { url = resolved; break; }
                String lower = candidate.toLowerCase();
                if (lower.contains("bing.com") || lower.contains("microsoft.com") || lower.contains("msn.com")) continue;
                url = candidate;
                break;
            }
            if (url == null) continue;

            String title = null;
            Matcher tm = BING_TITLE.matcher(block);
            if (tm.find()) title = clean(tm.group(1));
            if (title == null || title.length() == 0) continue;

            String snippet = "";
            Matcher sm = BING_SNIPPET.matcher(block);
            if (sm.find()) snippet = clean(sm.group(1));
            if (snippet.length() == 0) {
                Matcher sm2 = BING_SNIPPET2.matcher(block);
                if (sm2.find()) snippet = clean(sm2.group(1));
            }

            Result r = new Result();
            r.title = title;
            r.url = url;
            r.snippet = snippet;
            out.add(r);
        }
        return out;
    }

    private List<Result> parseGoogle(String html) {
        List<Result> out = new ArrayList<Result>();
        Pattern link = Pattern.compile("<a[^>]+href=\"/url\\?q=(https?://[^&\"]+)");
        Matcher lm = link.matcher(html);
        while (lm.find() && out.size() < 15) {
            String url = Uri.decode(lm.group(1));
            if (url.contains("google.com/search")) continue;
            int from = lm.end();
            int to = Math.min(html.length(), from + 3000);
            String tail = html.substring(from, to);

            Matcher tm = Pattern.compile("<h3[^>]*>(.*?)</h3>", Pattern.DOTALL).matcher(tail);
            if (!tm.find()) continue;
            String title = clean(tm.group(1));
            if (title.length() == 0) continue;

            String snippet = "";
            Matcher sm = Pattern.compile("<div[^>]*class=\"[^\"]*(VwiC3b|IsZvec)[^\"]*\"[^>]*>(.*?)</div>", Pattern.DOTALL).matcher(tail);
            if (sm.find()) snippet = clean(sm.group(2));

            Result r = new Result();
            r.title = title;
            r.url = url;
            r.snippet = snippet;
            out.add(r);
        }
        return out;
    }

    private static String clean(String html) {
        if (html == null) return "";
        String s = html.replaceAll("(?s)<script.*?</script>", " ")
                .replaceAll("(?s)<style.*?</style>", " ")
                .replaceAll("<[^>]+>", " ");
        s = s.replace("&nbsp;", " ").replace("&amp;", "&").replace("&lt;", "<")
                .replace("&gt;", ">").replace("&quot;", "\"").replace("&#39;", "'")
                .replace("&apos;", "'").replace("&mdash;", "—").replace("&ndash;", "–")
                .replace("&laquo;", "«").replace("&raquo;", "»").replace("&hellip;", "…");
        s = s.replaceAll("&#(\\d+);", "");
        s = s.replaceAll("(?i)\\s*Подробнее\\s*$", "");
        s = s.replaceAll("(?i)\\s*Ещё\\s*$", "");
        return s.replaceAll("\\s+", " ").trim();
    }

    private void renderResults(String q, List<Result> list, int page) {
        if (!q.equals(query) || screen != SCREEN_RESULTS) return;
        loadingMore = false;

        for (int i = resultsBox.getChildCount() - 1; i >= 0; i--) {
            View child = resultsBox.getChildAt(i);
            if ("more".equals(child.getTag())) resultsBox.removeViewAt(i);
        }

        if (page == 0) {
            resultsBox.removeAllViews();
            if (list.isEmpty()) {
                resultsInfo.setText("«" + q + "» · ничего не нашёл");
                TextView retry = (TextView) note("Повторить", false);
                retry.setTextColor(ACCENT);
                retry.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) { search(query); }
                });
                resultsBox.addView(retry);
                return;
            }
        }

        resultsPage = page;
        shownCount += list.size();
        resultsInfo.setText("«" + q + "» · найдено " + shownCount);

        for (Result r : list) resultsBox.addView(resultRow(r));

        if (!list.isEmpty()) {
            resultsBox.addView(moreRow());
        }
    }

    private View moreRow() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.HORIZONTAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(0, dp(10), 0, dp(10));
        box.setTag("more");

        TextView more = new TextView(this);
        more.setText("Ещё результаты");
        more.setTextSize(14);
        more.setTextColor(ACCENT);
        more.setPadding(dp(20), dp(10), dp(20), dp(10));
        GradientDrawable content = stroked(0x00000000, LINE, 18);
        GradientDrawable mask = rounded(0xFFFFFFFF, 18);
        more.setBackground(new RippleDrawable(ColorStateList.valueOf(0x1AFFFFFF), content, mask));
        more.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { loadMore(); }
        });
        box.addView(more);
        applyFont(box);
        return box;
    }

    private void loadMore() {
        if (loadingMore) return;
        loadingMore = true;
        final int next = resultsPage + 1;
        final String q = query;
        if (engine == 0) { googleSearch(q, next * 10, true); return; }
        new Thread(new Runnable() {
            @Override public void run() {
                final List<Result> found = fetchResults(q, next * 10 + 1);
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        if (!q.equals(query) || screen != SCREEN_RESULTS) { loadingMore = false; return; }
                        if (found.isEmpty()) {
                            loadingMore = false;
                            Toast.makeText(MainActivity.this, "Больше результатов нет", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        renderResults(q, found, next);
                    }
                });
            }
        }).start();
    }

    private View resultRow(final Result r) {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(dp(18), dp(12), dp(18), dp(10));
        GradientDrawable content = rounded(0x00000000, 8);
        GradientDrawable mask = rounded(0xFFFFFFFF, 8);
        row.setBackground(new RippleDrawable(ColorStateList.valueOf(0x14FFFFFF), content, mask));
        row.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { openUrl(r.url); }
        });

        TextView title = new TextView(this);
        title.setText(r.title);
        title.setTextSize(17);
        title.setTextColor(Color.rgb(169, 193, 248));
        title.setTypeface(Typeface.create(systemFont(), Typeface.NORMAL));
        row.addView(title);

        TextView url = new TextView(this);
        String host = "";
        try { host = Uri.parse(r.url).getHost(); } catch (Throwable ignored) { }
        url.setText(host == null ? r.url : host);
        url.setTextSize(12);
        url.setTextColor(Color.rgb(110, 214, 183));
        LinearLayout.LayoutParams urlLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        urlLp.topMargin = dp(3);
        row.addView(url, urlLp);

        if (r.snippet != null && r.snippet.length() > 0) {
            TextView snip = new TextView(this);
            snip.setText(r.snippet);
            snip.setTextSize(14);
            snip.setTextColor(Color.rgb(154, 163, 192));
            snip.setMaxLines(4);
            LinearLayout.LayoutParams snipLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            snipLp.topMargin = dp(6);
            row.addView(snip, snipLp);
        }

        wrap.addView(row);

        View divider = new View(this);
        divider.setBackgroundColor(LINE);
        LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1));
        divLp.leftMargin = dp(18);
        divLp.rightMargin = dp(18);
        wrap.addView(divider, divLp);

        applyFont(wrap);
        return wrap;
    }

    private View note(String text, boolean error) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(14);
        t.setTextColor(error ? Color.rgb(247, 118, 142) : MUTED);
        t.setPadding(dp(16), dp(16), dp(16), dp(16));
        applyFont(t);
        return t;
    }

    private void openUrl(String url) {
        hideSuggestions();
        saveTabState(url, null);
        showScreen(SCREEN_WEB);
        address.setText(url);
        address.clearFocus();
        web.loadUrl(url);
        setTitle("Кинг");
    }

    private void goBack() {
        if (screen == SCREEN_WEB && web.canGoBack()) {
            web.goBack();
            return;
        }
        if (screen != SCREEN_HOME) {
            loadHome();
        }
    }

    private void hideKeyboard(View v) {
        if (v == null) return;
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
    }

    private void showMenu(View anchor) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(6), dp(6), dp(6), dp(6));
        GradientDrawable bg = rounded(Color.rgb(36, 40, 59), 18);
        bg.setStroke(dp(1), LINE);
        box.setBackground(bg);

        ScrollView sc = new ScrollView(this);
        sc.setVerticalScrollBarEnabled(false);
        sc.addView(box);
        int maxH = (int) (getResources().getDisplayMetrics().heightPixels * 0.72f);
        final PopupWindow popup = new PopupWindow(sc, dp(230), ViewGroup.LayoutParams.WRAP_CONTENT, true);
        popup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        popup.setOutsideTouchable(true);
        popup.setElevation(dp(10));

        box.addView(menuItem("Новая вкладка", true, new View.OnClickListener() {
            @Override public void onClick(View v) { popup.dismiss(); newTab(); }
        }));
        box.addView(menuItem("История", true, new View.OnClickListener() {
            @Override public void onClick(View v) { popup.dismiss(); showHistory(); }
        }));
        box.addView(menuItem("Закладки", true, new View.OnClickListener() {
            @Override public void onClick(View v) { popup.dismiss(); showBookmarks(); }
        }));
        box.addView(menuItem("Загрузки", true, new View.OnClickListener() {
            @Override public void onClick(View v) { popup.dismiss(); showDownloads(); }
        }));
        box.addView(menuDivider());
        box.addView(menuItem("Поделиться", true, new View.OnClickListener() {
            @Override public void onClick(View v) { popup.dismiss(); sharePage(); }
        }));
        box.addView(menuItem("Найти на странице", true, new View.OnClickListener() {
            @Override public void onClick(View v) { popup.dismiss(); findInPage(); }
        }));
        box.addView(menuItem("Перевести сайт", true, new View.OnClickListener() {
            @Override public void onClick(View v) { popup.dismiss(); translateDialog(); }
        }));
        box.addView(menuDivider());
        box.addView(menuItemCheck("Тёмная тема", dark, new View.OnClickListener() {
            @Override public void onClick(View v) {
                popup.dismiss();
                dark = !dark;
                prefs.edit().putBoolean("dark", dark).apply();
                applyDarkTheme(web);
            }
        }));
        box.addView(menuItemCheck("Версия для ПК", desktop, new View.OnClickListener() {
            @Override public void onClick(View v) {
                popup.dismiss();
                desktop = !desktop;
                prefs.edit().putBoolean("desktop", desktop).apply();
                applyPreferences();
                if (screen == SCREEN_WEB) web.reload();
            }
        }));
        box.addView(menuDivider());
        box.addView(menuItem("Добавить ярлык на рабочий стол", true, new View.OnClickListener() {
            @Override public void onClick(View v) { popup.dismiss(); addToHome(); }
        }));
        box.addView(menuItem("Настройки", true, new View.OnClickListener() {
            @Override public void onClick(View v) { popup.dismiss(); openSettings(); }
        }));
        box.addView(menuItem("Справка", true, new View.OnClickListener() {
            @Override public void onClick(View v) { popup.dismiss(); showHelp(); }
        }));
        box.addView(menuItem("Очистить данные", true, new View.OnClickListener() {
            @Override public void onClick(View v) { popup.dismiss(); clearData(); }
        }));

        applyFont(box);
        box.measure(View.MeasureSpec.makeMeasureSpec(dp(230), View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        popup.setHeight(Math.min(box.getMeasuredHeight(), maxH));
        popup.showAsDropDown(anchor, -dp(170), dp(4));
    }

    private void addHistory(String url, String title) {
        if (url == null || !(url.startsWith("http://") || url.startsWith("https://"))) return;
        try {
            JSONArray arr = new JSONArray(prefs.getString("history", "[]"));
            JSONObject o = new JSONObject();
            o.put("u", url);
            o.put("n", title == null || title.length() == 0 ? url : title);
            o.put("t", System.currentTimeMillis());
            JSONArray out = new JSONArray();
            out.put(o);
            for (int i = 0; i < arr.length() && out.length() < 200; i++) {
                JSONObject e = arr.optJSONObject(i);
                if (e != null && !url.equals(e.optString("u"))) out.put(e);
            }
            prefs.edit().putString("history", out.toString()).apply();
        } catch (Throwable ignored) { }
    }

    private void showHistory() {
        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dlg.getWindow().setBackgroundDrawable(new ColorDrawable(BG));
        dlg.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.setBackgroundColor(BAR);
        head.setPadding(dp(6), dp(8), dp(10), dp(8));

        TextView back = new TextView(this);
        back.setText("\u2039");
        back.setTextSize(24);
        back.setTextColor(TEXT);
        back.setGravity(Gravity.CENTER);
        back.setLayoutParams(new LinearLayout.LayoutParams(dp(40), dp(40)));
        back.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { dlg.dismiss(); }
        });
        head.addView(back);

        TextView title = new TextView(this);
        title.setText("История");
        title.setTextSize(19);
        title.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        title.setTextColor(TEXT);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tlp.leftMargin = dp(6);
        head.addView(title, tlp);

        TextView clear = new TextView(this);
        clear.setText("Очистить");
        clear.setTextSize(13);
        clear.setTextColor(MUTED);
        clear.setPadding(dp(10), dp(8), dp(10), dp(8));
        clear.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                new AlertDialog.Builder(MainActivity.this)
                    .setTitle("Очистить историю?")
                    .setPositiveButton("Очистить", new android.content.DialogInterface.OnClickListener() {
                        @Override public void onClick(android.content.DialogInterface d, int w) {
                            prefs.edit().putString("history", "[]").apply();
                            Toast.makeText(MainActivity.this, "История очищена", Toast.LENGTH_SHORT).show();
                            dlg.dismiss();
                        }
                    })
                    .setNegativeButton("Отмена", null)
                    .show();
            }
        });
        head.addView(clear);
        root.addView(head);

        ScrollView sc = new ScrollView(this);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(dp(14), dp(10), dp(14), dp(30));
        sc.addView(list);
        root.addView(sc, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        fillHistory(list, dlg);

        dlg.setContentView(root);
        dlg.show();
        dlg.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
    }

    private void fillHistory(LinearLayout list, final Dialog dlg) {
        list.removeAllViews();
        JSONArray arr;
        try {
            arr = new JSONArray(prefs.getString("history", "[]"));
        } catch (Throwable t) {
            arr = new JSONArray();
        }

        Calendar now = Calendar.getInstance();
        int shown = 0;
        String lastDay = "";

        for (int i = 0; i < arr.length(); i++) {
            final JSONObject e = arr.optJSONObject(i);
            if (e == null) continue;
            final String url = e.optString("u");
            if (url == null || !url.startsWith("http")) continue;
            String name = e.optString("n", e.optString("u"));
            long t = e.optLong("t", 0);
            Calendar c = Calendar.getInstance();
            if (t > 0) c.setTimeInMillis(t);

            String day = c.get(Calendar.YEAR) + "/" + c.get(Calendar.DAY_OF_YEAR);
            if (!day.equals(lastDay)) {
                lastDay = day;
                TextView h = new TextView(this);
                h.setText(dayLabel(c, now));
                h.setTextSize(12);
                h.setTextColor(ACCENT);
                h.setLetterSpacing(0.08f);
                h.setPadding(dp(4), shown == 0 ? dp(2) : dp(20), dp(4), dp(8));
                list.addView(h);
            }

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(4), dp(8), dp(4), dp(8));
            GradientDrawable content = rounded(0x00000000, 12);
            GradientDrawable mask = rounded(0xFFFFFFFF, 12);
            row.setBackground(new RippleDrawable(ColorStateList.valueOf(0x1AFFFFFF), content, mask));

            String host = Uri.parse(url).getHost();
            if (host == null) host = url;
            if (host.startsWith("www.")) host = host.substring(4);
            TextView avatar = new TextView(this);
            avatar.setText(host.length() > 0 ? host.substring(0, 1).toUpperCase() : "?");
            avatar.setTextSize(15);
            avatar.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
            avatar.setTextColor(ACCENT);
            avatar.setGravity(Gravity.CENTER);
            avatar.setBackground(rounded(FIELD, 18));
            avatar.setLayoutParams(new LinearLayout.LayoutParams(dp(36), dp(36)));
            row.addView(avatar);

            LinearLayout col = new LinearLayout(this);
            col.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            clp.leftMargin = dp(12);
            clp.rightMargin = dp(8);
            row.addView(col, clp);

            TextView t1 = new TextView(this);
            t1.setText(name);
            t1.setTextSize(15);
            t1.setTextColor(TEXT);
            t1.setMaxLines(1);
            t1.setEllipsize(TextUtils.TruncateAt.END);
            col.addView(t1);

            TextView t2 = new TextView(this);
            String time = String.format("%02d:%02d", c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE));
            t2.setText(host + " · " + time);
            t2.setTextSize(12);
            t2.setTextColor(MUTED);
            t2.setMaxLines(1);
            t2.setEllipsize(TextUtils.TruncateAt.END);
            col.addView(t2);

            final TextView more = new TextView(this);
            more.setText("\u22ee");
            more.setTextSize(18);
            more.setTextColor(MUTED);
            more.setGravity(Gravity.CENTER);
            more.setLayoutParams(new LinearLayout.LayoutParams(dp(32), dp(36)));
            more.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    new AlertDialog.Builder(MainActivity.this)
                        .setItems(new String[]{"Удалить из истории"}, new android.content.DialogInterface.OnClickListener() {
                            @Override public void onClick(android.content.DialogInterface d, int w) {
                                removeHistory(url);
                                if (dlg.isShowing()) fillHistory(list, dlg);
                            }
                        })
                        .show();
                }
            });
            row.addView(more);

            row.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    dlg.dismiss();
                    openUrl(url);
                }
            });
            list.addView(row);
            shown++;
        }

        if (shown == 0) {
            TextView empty = new TextView(this);
            empty.setText("Пока пусто.\nЗдесь появятся сайты, которые вы откроете.");
            empty.setTextSize(14);
            empty.setTextColor(MUTED);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(20), dp(60), dp(20), dp(20));
            list.addView(empty);
        }
    }

    private void removeHistory(String url) {
        try {
            JSONArray arr = new JSONArray(prefs.getString("history", "[]"));
            JSONArray out = new JSONArray();
            for (int i = 0; i < arr.length(); i++) {
                JSONObject e = arr.optJSONObject(i);
                if (e != null && !url.equals(e.optString("u"))) out.put(e);
            }
            prefs.edit().putString("history", out.toString()).apply();
        } catch (Throwable ignored) { }
    }

    private String dayLabel(Calendar c, Calendar now) {
        if (c.get(Calendar.YEAR) == now.get(Calendar.YEAR)
                && c.get(Calendar.DAY_OF_YEAR) == now.get(Calendar.DAY_OF_YEAR)) return "Сегодня";
        Calendar y = (Calendar) now.clone();
        y.add(Calendar.DAY_OF_YEAR, -1);
        if (c.get(Calendar.YEAR) == y.get(Calendar.YEAR)
                && c.get(Calendar.DAY_OF_YEAR) == y.get(Calendar.DAY_OF_YEAR)) return "Вчера";
        String[] months = {"января", "февраля", "марта", "апреля", "мая", "июня", "июля",
                "августа", "сентября", "октября", "ноября", "декабря"};
        String s = c.get(Calendar.DAY_OF_MONTH) + " " + months[c.get(Calendar.MONTH)];
        if (c.get(Calendar.YEAR) != now.get(Calendar.YEAR)) s = s + " " + c.get(Calendar.YEAR);
        return s;
    }

    private boolean isBookmarked(String url) {
        if (url == null) return false;
        try {
            JSONArray arr = new JSONArray(prefs.getString("bookmarks", "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject e = arr.optJSONObject(i);
                if (e != null && url.equals(e.optString("u"))) return true;
            }
        } catch (Throwable ignored) { }
        return false;
    }

    private void toggleBookmark() {
        String url = web == null ? null : web.getUrl();
        if (url == null || !(url.startsWith("http://") || url.startsWith("https://"))) {
            Toast.makeText(this, "Сначала откройте сайт", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            JSONArray arr = new JSONArray(prefs.getString("bookmarks", "[]"));
            JSONArray out = new JSONArray();
            boolean removed = false;
            for (int i = 0; i < arr.length(); i++) {
                JSONObject e = arr.optJSONObject(i);
                if (e == null) continue;
                if (url.equals(e.optString("u"))) { removed = true; continue; }
                out.put(e);
            }
            if (!removed) {
                JSONObject o = new JSONObject();
                o.put("u", url);
                String title = web.getTitle();
                o.put("n", title == null || title.length() == 0 ? url : title);
                out.put(o);
            }
            prefs.edit().putString("bookmarks", out.toString()).apply();
            Toast.makeText(this, removed ? "Убрано из закладок" : "В закладках", Toast.LENGTH_SHORT).show();
        } catch (Throwable t) {
            Toast.makeText(this, "Не вышло: " + t.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void showBookmarks() {
        try {
            JSONArray arr = new JSONArray(prefs.getString("bookmarks", "[]"));
            final java.util.ArrayList<String> urls = new java.util.ArrayList<String>();
            java.util.ArrayList<String> names = new java.util.ArrayList<String>();
            boolean onPage = web != null && screen == SCREEN_WEB && web.getUrl() != null
                    && web.getUrl().startsWith("http");
            String cur = web == null ? null : web.getUrl();
            if (onPage) {
                urls.add("");
                names.add(isBookmarked(cur) ? "★ Убрать эту страницу" : "★ Добавить эту страницу");
            }
            for (int i = 0; i < arr.length() && names.size() < 80; i++) {
                JSONObject e = arr.optJSONObject(i);
                if (e == null) continue;
                urls.add(e.optString("u"));
                names.add(e.optString("n", e.optString("u")));
            }
            if (names.isEmpty()) {
                new AlertDialog.Builder(this).setTitle("Закладки").setMessage("Пока пусто").setPositiveButton("Ок", null).show();
                return;
            }
            final String[] items = names.toArray(new String[0]);
            new AlertDialog.Builder(this)
                .setTitle("Закладки")
                .setItems(items, new android.content.DialogInterface.OnClickListener() {
                    @Override public void onClick(android.content.DialogInterface d, int w) {
                        String u = urls.get(w);
                        if (u.length() == 0) toggleBookmark();
                        else openUrl(u);
                    }
                })
                .setNegativeButton("Закрыть", null)
                .show();
        } catch (Throwable t) {
            Toast.makeText(this, "Не вышло: " + t.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void addDownload(long id, String name, String url) {
        try {
            JSONArray arr = new JSONArray(prefs.getString("downloads", "[]"));
            JSONObject o = new JSONObject();
            o.put("id", id);
            o.put("n", name == null ? "файл" : name);
            o.put("u", url == null ? "" : url);
            o.put("t", System.currentTimeMillis());
            JSONArray out = new JSONArray();
            out.put(o);
            for (int i = 0; i < arr.length() && out.length() < 100; i++) out.put(arr.get(i));
            prefs.edit().putString("downloads", out.toString()).apply();
        } catch (Throwable ignored) { }
    }

    private void showDownloads() {
        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dlg.getWindow().setBackgroundDrawable(new ColorDrawable(BG));
        dlg.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.setBackgroundColor(BAR);
        head.setPadding(dp(6), dp(8), dp(10), dp(8));

        TextView back = new TextView(this);
        back.setText("\u2039");
        back.setTextSize(24);
        back.setTextColor(TEXT);
        back.setGravity(Gravity.CENTER);
        back.setLayoutParams(new LinearLayout.LayoutParams(dp(40), dp(40)));
        back.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { dlg.dismiss(); }
        });
        head.addView(back);

        TextView title = new TextView(this);
        title.setText("Загрузки");
        title.setTextSize(19);
        title.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        title.setTextColor(TEXT);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tlp.leftMargin = dp(6);
        head.addView(title, tlp);
        root.addView(head);

        ScrollView sc = new ScrollView(this);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(dp(14), dp(10), dp(14), dp(30));
        sc.addView(list);
        root.addView(sc, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        fillDownloads(list, dlg);

        dlg.setContentView(root);
        dlg.show();
        dlg.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
    }

    private void fillDownloads(LinearLayout list, final Dialog dlg) {
        list.removeAllViews();
        JSONArray arr;
        try {
            arr = new JSONArray(prefs.getString("downloads", "[]"));
        } catch (Throwable t) {
            arr = new JSONArray();
        }
        DownloadManager dm = (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
        int shown = 0;

        for (int i = 0; i < arr.length(); i++) {
            final JSONObject e = arr.optJSONObject(i);
            if (e == null) continue;
            final long id = e.optLong("id", -1);
            String name = e.optString("n", "файл");
            int status = -1;
            long size = 0, when = e.optLong("t", 0);
            if (dm != null && id > 0) {
                try {
                    android.database.Cursor c = dm.query(new DownloadManager.Query().setFilterById(id));
                    if (c != null) {
                        if (c.moveToFirst()) {
                            status = c.getInt(c.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS));
                            size = c.getLong(c.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES));
                            when = c.getLong(c.getColumnIndexOrThrow(DownloadManager.COLUMN_LAST_MODIFIED_TIMESTAMP));
                        }
                        c.close();
                    }
                } catch (Throwable ignored) { }
            }

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(4), dp(10), dp(4), dp(10));
            GradientDrawable content = rounded(0x00000000, 12);
            GradientDrawable mask = rounded(0xFFFFFFFF, 12);
            row.setBackground(new RippleDrawable(ColorStateList.valueOf(0x1AFFFFFF), content, mask));

            TextView icon = new TextView(this);
            icon.setText("\u2193");
            icon.setTextSize(18);
            icon.setTextColor(ACCENT);
            icon.setGravity(Gravity.CENTER);
            icon.setBackground(rounded(FIELD, 18));
            icon.setLayoutParams(new LinearLayout.LayoutParams(dp(36), dp(36)));
            row.addView(icon);

            LinearLayout col = new LinearLayout(this);
            col.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            clp.leftMargin = dp(12);
            clp.rightMargin = dp(8);
            row.addView(col, clp);

            TextView t1 = new TextView(this);
            t1.setText(name);
            t1.setTextSize(15);
            t1.setTextColor(TEXT);
            t1.setMaxLines(1);
            t1.setEllipsize(TextUtils.TruncateAt.END);
            col.addView(t1);

            String line;
            if (status == DownloadManager.STATUS_SUCCESSFUL) {
                String sizeText = size > 0 ? Formatter.formatShortFileSize(this, size) + " · " : "";
                line = sizeText + (when > 0
                        ? DateUtils.getRelativeTimeSpanString(when, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS)
                        : "готово");
            } else if (status == DownloadManager.STATUS_FAILED) {
                line = "Не удалось скачать";
            } else if (status >= 0) {
                line = "Качается…";
            } else {
                line = "Нет файла";
            }
            TextView t2 = new TextView(this);
            t2.setText(line);
            t2.setTextSize(12);
            t2.setTextColor(status == DownloadManager.STATUS_FAILED ? Color.rgb(220, 90, 90) : MUTED);
            t2.setMaxLines(1);
            col.addView(t2);

            TextView more = new TextView(this);
            more.setText("\u22ee");
            more.setTextSize(18);
            more.setTextColor(MUTED);
            more.setGravity(Gravity.CENTER);
            more.setLayoutParams(new LinearLayout.LayoutParams(dp(32), dp(36)));
            more.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    new AlertDialog.Builder(MainActivity.this)
                        .setItems(new String[]{"Удалить файл", "Убрать из списка"}, new android.content.DialogInterface.OnClickListener() {
                            @Override public void onClick(android.content.DialogInterface d, int w) {
                                DownloadManager manager = (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
                                if (manager != null && id > 0) {
                                    try {
                                        if (w == 0) manager.remove(id);
                                    } catch (Throwable ignored) { }
                                }
                                removeDownload(id);
                                if (dlg.isShowing()) fillDownloads(list, dlg);
                            }
                        })
                        .show();
                }
            });
            row.addView(more);

            row.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    DownloadManager manager = (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
                    if (manager == null || id <= 0) return;
                    try {
                        Uri file = manager.getUriForDownloadedFile(id);
                        if (file == null) {
                            Toast.makeText(MainActivity.this, "Файл ещё качается", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        String type = manager.getMimeTypeForDownloadedFile(id);
                        Intent view = new Intent(Intent.ACTION_VIEW);
                        view.setDataAndType(file, type == null ? "*/*" : type);
                        view.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(view);
                    } catch (Throwable t) {
                        Toast.makeText(MainActivity.this, "Не открыть: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }
            });
            list.addView(row);
            shown++;
        }

        if (shown == 0) {
            TextView empty = new TextView(this);
            empty.setText("Пока нет загрузок.\nФайлы со страниц будут здесь.");
            empty.setTextSize(14);
            empty.setTextColor(MUTED);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(20), dp(60), dp(20), dp(20));
            list.addView(empty);
        }
    }

    private void removeDownload(long id) {
        try {
            JSONArray arr = new JSONArray(prefs.getString("downloads", "[]"));
            JSONArray out = new JSONArray();
            for (int i = 0; i < arr.length(); i++) {
                JSONObject e = arr.optJSONObject(i);
                if (e != null && e.optLong("id", -1) != id) out.put(e);
            }
            prefs.edit().putString("downloads", out.toString()).apply();
        } catch (Throwable ignored) { }
    }

    private void addToHome() {
        String url = web == null ? null : web.getUrl();
        if (url == null || !(url.startsWith("http://") || url.startsWith("https://"))) {
            Toast.makeText(this, "Сначала откройте сайт", Toast.LENGTH_SHORT).show();
            return;
        }
        if (Build.VERSION.SDK_INT < 26) {
            Toast.makeText(this, "Нужен Android 8 или новее", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            ShortcutManager sm = (ShortcutManager) getSystemService(SHORTCUT_SERVICE);
            if (sm == null || !sm.isRequestPinShortcutSupported()) {
                Toast.makeText(this, "Лаунчер не делает ярлыки", Toast.LENGTH_SHORT).show();
                return;
            }
            String title = web.getTitle();
            if (title == null || title.length() == 0) title = Uri.parse(url).getHost();
            if (title == null || title.length() == 0) title = url;
            if (title.length() > 30) title = title.substring(0, 30).trim();
            Intent open = new Intent(this, MainActivity.class);
            open.setAction(Intent.ACTION_VIEW);
            open.putExtra("q", url);
            ShortcutInfo si = new ShortcutInfo.Builder(this, "site-" + Math.abs(url.hashCode()))
                .setShortLabel(title)
                .setLongLabel(title)
                .setIcon(Icon.createWithResource(this, getApplicationInfo().icon))
                .setIntent(open)
                .build();
            sm.requestPinShortcut(si, null);
            Toast.makeText(this, "Ярлык: подтвердите на экране", Toast.LENGTH_LONG).show();
        } catch (Throwable t) {
            Toast.makeText(this, "Не вышло: " + t.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void showHelp() {
        new AlertDialog.Builder(this)
            .setTitle("Справка")
            .setMessage("Кинг 2.3 — простой браузер.\n\n"
                + "• Три точки: вкладки, история, закладки, перевод, тёмная тема, версия для ПК.\n"
                + "• «Перевести сайт» открывает страницу через Яндекс.Переводчик.\n"
                + "• «Тёмная тема» перекрашивает сайты на лету.\n"
                + "• «Перенести из Chrome» — куки из файла chrome-cookies.json.\n"
                + "• Свои скрипты и блокировщик рекламы — в настройках.")
            .setPositiveButton("Ок", null)
            .show();
    }

    private TextView menuItem(String label, boolean enabled, View.OnClickListener listener) {
        TextView t = new TextView(this);
        t.setText(label);
        t.setTextSize(15);
        t.setTextColor(enabled ? TEXT : Color.rgb(90, 96, 120));
        t.setPadding(dp(16), dp(12), dp(16), dp(12));
        GradientDrawable content = rounded(0x00000000, 12);
        GradientDrawable mask = rounded(0xFFFFFFFF, 12);
        t.setBackground(new RippleDrawable(ColorStateList.valueOf(0x1AFFFFFF), content, mask));
        if (enabled) t.setOnClickListener(listener);
        return t;
    }

    private View menuItemCheck(String label, boolean checked, View.OnClickListener listener) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(8), dp(12), dp(8));
        GradientDrawable content = rounded(0x00000000, 12);
        GradientDrawable mask = rounded(0xFFFFFFFF, 12);
        row.setBackground(new RippleDrawable(ColorStateList.valueOf(0x1AFFFFFF), content, mask));

        TextView t = new TextView(this);
        t.setText(label);
        t.setTextSize(15);
        t.setTextColor(TEXT);
        t.setPadding(0, dp(4), 0, dp(4));
        row.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        CheckBox cb = new CheckBox(this);
        cb.setChecked(checked);
        cb.setClickable(false);
        cb.setFocusable(false);
        cb.setPadding(0, 0, 0, 0);
        cb.setButtonTintList(ColorStateList.valueOf(MUTED));
        row.addView(cb, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        row.setOnClickListener(listener);
        return row;
    }

    private View menuDivider() {
        View v = new View(this);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1));
        lp.leftMargin = dp(10);
        lp.rightMargin = dp(10);
        v.setLayoutParams(lp);
        v.setBackgroundColor(LINE);
        return v;
    }

    private void sharePage() {
        String url = web == null ? null : web.getUrl();
        if (url == null || url.length() == 0) {
            Toast.makeText(this, "Сначала откройте сайт", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_SUBJECT, web.getTitle());
        send.putExtra(Intent.EXTRA_TEXT, url);
        startActivity(Intent.createChooser(send, "Поделиться"));
    }

    private void findInPage() {
        if (web == null) return;
        final EditText input = new EditText(this);
        input.setHint("Слово или фраза");
        input.setTextColor(TEXT);
        input.setHintTextColor(MUTED);
        input.setSingleLine(true);
        FrameLayout wrap = new FrameLayout(this);
        wrap.setPadding(dp(18), dp(4), dp(18), 0);
        wrap.addView(input);
        new AlertDialog.Builder(this)
            .setTitle("Найти на странице")
            .setView(wrap)
            .setPositiveButton("Найти", new android.content.DialogInterface.OnClickListener() {
                @Override public void onClick(android.content.DialogInterface d, int w) {
                    web.findAllAsync(input.getText().toString());
                }
            })
            .setNeutralButton("Сброс", new android.content.DialogInterface.OnClickListener() {
                @Override public void onClick(android.content.DialogInterface d, int w) {
                    web.clearMatches();
                }
            })
            .setNegativeButton("Закрыть", null)
            .show();
    }

    private View buildTranslateBar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(14), dp(8), dp(6), dp(8));
        GradientDrawable bg = rounded(FIELD, 12);
        bg.setStroke(dp(1), LINE);
        bar.setBackground(bg);
        bar.setElevation(dp(8));
        bar.setVisibility(View.GONE);

        translateText = new TextView(this);
        translateText.setText("Перевести страницу?");
        translateText.setTextSize(14);
        translateText.setTextColor(TEXT);
        translateText.setMaxLines(1);
        translateText.setEllipsize(TextUtils.TruncateAt.END);
        bar.addView(translateText, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView go = new TextView(this);
        go.setText("Перевести");
        go.setTextSize(14);
        go.setTextColor(ACCENT);
        go.setPadding(dp(12), dp(8), dp(12), dp(8));
        go.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                translateTo("ru");
                hideTranslateBar();
            }
        });
        bar.addView(go);

        TextView opts = new TextView(this);
        opts.setText("\u22ee");
        opts.setTextSize(18);
        opts.setTextColor(MUTED);
        opts.setGravity(Gravity.CENTER);
        opts.setLayoutParams(new LinearLayout.LayoutParams(dp(32), dp(36)));
        opts.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { translateDialog(); }
        });
        bar.addView(opts);

        TextView close = new TextView(this);
        close.setText("\u00d7");
        close.setTextSize(20);
        close.setTextColor(MUTED);
        close.setGravity(Gravity.CENTER);
        close.setLayoutParams(new LinearLayout.LayoutParams(dp(36), dp(36)));
        close.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (web != null) translateDismissed = web.getUrl();
                hideTranslateBar();
            }
        });
        bar.addView(close);
        return bar;
    }

    private void detectLanguage(WebView view, final String url) {
        if (translateBar == null || url == null || !(url.startsWith("http://") || url.startsWith("https://"))) {
            hideTranslateBar();
            return;
        }
        if (url.equals(translateDismissed) || url.startsWith("https://translate.yandex.")
                || url.indexOf("accounts.google.") >= 0 || url.indexOf("login.") >= 0) {
            hideTranslateBar();
            return;
        }
        view.evaluateJavascript(
            "(function(){return (document.documentElement.getAttribute('lang')||document.documentElement.lang||'').toLowerCase().slice(0,2);})()",
            new ValueCallback<String>() {
                @Override public void onReceiveValue(String v) {
                    String lang = v == null ? "" : v.replace("\"", "").replace("\\", "").trim();
                    if (lang.length() == 0 || "ru".equals(lang) || "un".equals(lang) || "und".equals(lang)
                            || web == null || !url.equals(web.getUrl())) {
                        hideTranslateBar();
                    } else {
                        showTranslateBar();
                    }
                }
            });
    }

    private void showTranslateBar() {
        if (translateBar == null) return;
        if (translateText != null) translateText.setText("Перевести страницу?");
        translateBar.setVisibility(View.VISIBLE);
        translateBar.bringToFront();
    }

    private void hideTranslateBar() {
        if (translateBar != null) translateBar.setVisibility(View.GONE);
    }

    private void translateDialog() {
        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dlg.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dlg.getWindow().setGravity(Gravity.BOTTOM);
        dlg.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(18), dp(14), dp(18), dp(20));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(FIELD);
        float r = dp(18);
        bg.setCornerRadii(new float[]{r, r, r, r, 0, 0, 0, 0});
        box.setBackground(bg);

        TextView title = new TextView(this);
        title.setText("Перевести страницу");
        title.setTextSize(18);
        title.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        title.setTextColor(TEXT);
        box.addView(title);

        String host = web == null ? "" : (Uri.parse(web.getUrl()).getHost() == null ? "" : Uri.parse(web.getUrl()).getHost());
        TextView sub = new TextView(this);
        sub.setText(host.length() > 0 ? host + " · откроется в переводчике Яндекса" : "Откроется в переводчике Яндекса");
        sub.setTextSize(12);
        sub.setTextColor(MUTED);
        sub.setPadding(0, dp(2), 0, dp(10));
        box.addView(sub);

        final String[][] langs = {
            {"ru", "Русский"}, {"en", "English"}, {"de", "Deutsch"}, {"fr", "Français"},
            {"es", "Español"}, {"uk", "Українська"}, {"tr", "Türkçe"}, {"zh", "中文"}
        };
        final String[] chosen = {"ru"};

        LinearLayout chips = new LinearLayout(this);
        chips.setOrientation(LinearLayout.VERTICAL);
        for (int i = 0; i < langs.length; i += 2) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(0, dp(4), 0, dp(4));
            for (int j = i; j < Math.min(i + 2, langs.length); j++) {
                final TextView chip = new TextView(this);
                chip.setText(langs[j][1]);
                chip.setTextSize(14);
                chip.setGravity(Gravity.CENTER);
                chip.setPadding(dp(10), dp(10), dp(10), dp(10));
                chip.setTextColor(TEXT);
                chip.setBackground(rounded(i == j || (j == 0 && i == 0) ? FIELD_ACTIVE : FIELD_ACTIVE_DARK, 10));
                final int idx = j;
                chip.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        chosen[0] = langs[idx][0];
                        for (int k = 0; k < chips.getChildCount(); k++) {
                            LinearLayout rr = (LinearLayout) chips.getChildAt(k);
                            for (int m = 0; m < rr.getChildCount(); m++) {
                                TextView c = (TextView) rr.getChildAt(m);
                                int global = k * 2 + m;
                                c.setBackground(rounded(global == idx ? FIELD_ACTIVE : FIELD_ACTIVE_DARK, 10));
                                c.setTextColor(global == idx ? ACCENT : TEXT);
                            }
                        }
                    }
                });
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                lp.rightMargin = dp(8);
                row.addView(chip, lp);
            }
            chips.addView(row);
        }
        box.addView(chips);

        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.setGravity(Gravity.END);
        buttons.setPadding(0, dp(14), 0, 0);

        TextView cancel = new TextView(this);
        cancel.setText("Отмена");
        cancel.setTextSize(14);
        cancel.setTextColor(MUTED);
        cancel.setPadding(dp(14), dp(10), dp(14), dp(10));
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { dlg.dismiss(); }
        });
        buttons.addView(cancel);

        TextView go = new TextView(this);
        go.setText("Перевести");
        go.setTextSize(14);
        go.setTextColor(BG);
        go.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        go.setGravity(Gravity.CENTER);
        go.setPadding(dp(18), dp(10), dp(18), dp(10));
        go.setBackground(rounded(ACCENT, 12));
        go.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                dlg.dismiss();
                translateTo(chosen[0]);
            }
        });
        buttons.addView(go);
        box.addView(buttons);

        dlg.setContentView(box);
        dlg.show();
        dlg.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private void translateTo(String lang) {
        String url = web == null ? null : web.getUrl();
        if (url == null || !(url.startsWith("http://") || url.startsWith("https://"))) {
            Toast.makeText(this, "Сначала откройте сайт", Toast.LENGTH_SHORT).show();
            return;
        }
        if (url.startsWith("https://translate.yandex.ru/")) {
            Toast.makeText(this, "Сайт уже переведён", Toast.LENGTH_SHORT).show();
            return;
        }
        openUrl("https://translate.yandex.ru/translate?url=" + Uri.encode(url) + "&lang=" + lang);
    }

    private void applyDarkTheme(WebView view) {
        if (view == null) return;
        String css = "html{filter:invert(1) hue-rotate(180deg);background:#111!important}"
                + "img,video,picture,canvas,svg,iframe,[style*='background-image']{filter:invert(1) hue-rotate(180deg)!important}";
        String code = "(function(){var id='king-dark';var el=document.getElementById(id);"
                + (dark
                    ? "if(!el){var s=document.createElement('style');s.id=id;s.textContent=" + JSONObject.quote(css) + ";document.documentElement.appendChild(s);}"
                    : "if(el){el.remove();}")
                + "})();";
        view.evaluateJavascript(code, null);
    }

    private void importChromeCookies() {
        File dir = getExternalFilesDir(null);
        File f = dir == null ? null : new File(dir, "chrome-cookies.json");
        if (f == null || !f.exists()) {
            Toast.makeText(this, "Нет файла chrome-cookies.json", Toast.LENGTH_LONG).show();
            return;
        }
        try {
            FileInputStream in = new FileInputStream(f);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            in.close();
            JSONArray arr = new JSONArray(new String(out.toByteArray(), "UTF-8"));
            CookieManager cm = CookieManager.getInstance();
            cm.setAcceptCookie(true);
            long now = System.currentTimeMillis() / 1000L;
            int done = 0;
            for (int i = 0; i < arr.length(); i++) {
                JSONObject c = arr.optJSONObject(i);
                if (c == null) continue;
                String name = c.optString("name", "");
                String value = c.optString("value", "");
                String domain = c.optString("domain", "");
                if (name.length() == 0 || domain.length() == 0) continue;
                boolean secure = c.optBoolean("secure", false);
                boolean httpOnly = c.optBoolean("httpOnly", false);
                double expires = c.optDouble("expires", -1);
                if (expires > 0 && expires <= now) continue;
                String host = domain.startsWith(".") ? domain.substring(1) : domain;
                String path = c.optString("path", "/");
                if (path.length() == 0 || !path.startsWith("/")) path = "/" + path;
                boolean hostOnly = name.startsWith("__Host-");
                String url = (secure ? "https://" : "http://") + host + (hostOnly ? "/" : path);
                StringBuilder v = new StringBuilder();
                v.append(name).append('=').append(value);
                if (!hostOnly) v.append("; domain=").append(domain);
                v.append("; path=").append(hostOnly ? "/" : path);
                if (expires > 0) v.append("; max-age=").append((long) expires - now);
                if (secure) v.append("; secure");
                if (httpOnly) v.append("; httponly");
                String same = c.optString("sameSite", "");
                if (same.length() > 0 && !"unspecified".equalsIgnoreCase(same)) {
                    v.append("; samesite=").append(same);
                }
                cm.setCookie(url, v.toString());
                done++;
            }
            cm.flush();
            f.delete();
            Toast.makeText(this, "Перенесено cookies: " + done, Toast.LENGTH_LONG).show();
            if (screen == SCREEN_WEB && web != null) web.reload();
        } catch (Throwable t) {
            Toast.makeText(this, "Не вышло: " + t.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void openSettings() {
        startActivity(new Intent(this, SettingsActivity.class));
    }

    private void clearData() {
        try {
            android.webkit.CookieManager.getInstance().removeAllCookies(null);
            android.webkit.CookieManager.getInstance().flush();
            android.webkit.WebStorage.getInstance().deleteAllData();
        } catch (Throwable ignored) { }
        web.clearHistory();
        web.clearCache(true);
        Toast.makeText(this, "Данные браузера очищены", Toast.LENGTH_SHORT).show();
        loadHome();
    }

    @Override
    protected void onResume() {
        super.onResume();
        applyPreferences();
        refreshFavorites();
        if (screen == SCREEN_HOME) address.setHint("Поиск в Кинг веб");

        boolean adsOn = prefs.getBoolean("ads", true);
        if (adsOn) Ads.attach(this, adHost);
        else Ads.setVisible(adHost, false);
        Ads.resume();
    }

    @Override
    protected void onPause() {
        Ads.pause();
        super.onPause();
    }

    @Override
    public void onBackPressed() {
        if (screen == SCREEN_WEB && web != null && web.canGoBack()) {
            web.goBack();
        } else if (screen != SCREEN_HOME) {
            loadHome();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        if (web != null) web.saveState(out);
    }

    @Override
    protected void onDestroy() {
        if (web != null) web.destroy();
        Ads.destroy();
        super.onDestroy();
    }
}
