package ru.king.web;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

public class SettingsActivity extends Activity {
    private static final int BG = MainActivity.BG;
    private static final int BAR = MainActivity.BAR;
    private static final int FIELD = MainActivity.FIELD;
    private static final int TEXT = MainActivity.TEXT;
    private static final int MUTED = MainActivity.MUTED;
    private static final int ACCENT = MainActivity.ACCENT;
    private static final int LINE = MainActivity.LINE;

    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);

        prefs = getSharedPreferences("browser", MODE_PRIVATE);

        getWindow().setBackgroundDrawable(new ColorDrawable(BG));
        getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        getWindow().setStatusBarColor(BAR);
        getWindow().setNavigationBarColor(BAR);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);

        root.addView(header("Настройки"));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(18), dp(8), dp(18), dp(32));
        scroll.addView(body, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        body.addView(section("Аккаунты"));

        final String[][] accs = {
            {"Google", "https://accounts.google.com/", "https://accounts.google.com/", "SID"},
            {"Яндекс", "https://passport.yandex.ru/auth", "https://yandex.ru/", "Session_id"},
            {"GitHub", "https://github.com/login", "https://github.com/", "user_session"},
            {"VK", "https://vk.com/login", "https://vk.com/", "remixsid"}
        };
        for (final String[] a : accs) {
            boolean bound = false;
            try {
                String ck = android.webkit.CookieManager.getInstance().getCookie(a[2]);
                bound = ck != null && ck.contains(a[3] + "=");
            } catch (Throwable ignored) { }
            body.addView(row(a[0], bound ? "привязан" : "войти", new View.OnClickListener() {
                @Override public void onClick(View v) {
                    Intent i = new Intent(SettingsActivity.this, MainActivity.class);
                    i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    i.putExtra("login", a[1]);
                    startActivity(i);
                    finish();
                }
            }));
        }

        body.addView(section("Разрешения сайтов"));

        Switch cam = new Switch(this);
        cam.setText("Камера");
        cam.setTextColor(TEXT);
        cam.setTextSize(15);
        cam.setPadding(dp(4), dp(6), dp(4), dp(6));
        cam.setChecked(prefs.getBoolean("perm_cam", false));
        cam.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(android.widget.CompoundButton buttonView, boolean isChecked) {
                prefs.edit().putBoolean("perm_cam", isChecked).apply();
            }
        });
        body.addView(cam);

        Switch mic = new Switch(this);
        mic.setText("Микрофон");
        mic.setTextColor(TEXT);
        mic.setTextSize(15);
        mic.setPadding(dp(4), dp(6), dp(4), dp(6));
        mic.setChecked(prefs.getBoolean("perm_mic", false));
        mic.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(android.widget.CompoundButton buttonView, boolean isChecked) {
                prefs.edit().putBoolean("perm_mic", isChecked).apply();
            }
        });
        body.addView(mic);

        Switch loc = new Switch(this);
        loc.setText("Геолокация");
        loc.setTextColor(TEXT);
        loc.setTextSize(15);
        loc.setPadding(dp(4), dp(6), dp(4), dp(6));
        loc.setChecked(prefs.getBoolean("perm_loc", false));
        loc.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(android.widget.CompoundButton buttonView, boolean isChecked) {
                prefs.edit().putBoolean("perm_loc", isChecked).apply();
            }
        });
        body.addView(loc);

        body.addView(section("Поиск"));

        RadioGroup engines = new RadioGroup(this);
        engines.setOrientation(RadioGroup.VERTICAL);
        engines.addView(radio("Кинг веб", 0));
        engines.addView(radio("Google", 1));
        engines.addView(radio("Яндекс", 2));
        engines.addView(radio("DuckDuckGo", 3));
        engines.check(prefs.getInt("engine", 0));
        engines.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(RadioGroup group, int checkedId) {
                prefs.edit().putInt("engine", checkedId).apply();
            }
        });
        body.addView(engines);

        body.addView(section("Как сайты видят Кинг"));

        RadioGroup ua = new RadioGroup(this);
        ua.setOrientation(RadioGroup.VERTICAL);
        ua.addView(radio("Телефон", 0));
        ua.addView(radio("Компьютер", 1));
        ua.addView(radio("По умолчанию", 2));
        ua.check(prefs.getInt("ua", 0));
        ua.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(RadioGroup group, int checkedId) {
                prefs.edit().putInt("ua", checkedId).apply();
            }
        });
        body.addView(ua);

        body.addView(section("Страницы"));

        Switch js = new Switch(this);
        js.setText("JavaScript");
        js.setTextColor(TEXT);
        js.setTextSize(15);
        js.setPadding(dp(4), dp(6), dp(4), dp(6));
        js.setChecked(prefs.getBoolean("js", true));
        js.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(android.widget.CompoundButton buttonView, boolean isChecked) {
                prefs.edit().putBoolean("js", isChecked).apply();
            }
        });
        body.addView(js);

        body.addView(section("Главная"));

        Switch favs = new Switch(this);
        favs.setText("Избранные сайты на главной");
        favs.setTextColor(TEXT);
        favs.setTextSize(15);
        favs.setPadding(dp(4), dp(6), dp(4), dp(6));
        favs.setChecked(prefs.getBoolean("home_fav", true));
        favs.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(android.widget.CompoundButton buttonView, boolean isChecked) {
                prefs.edit().putBoolean("home_fav", isChecked).apply();
            }
        });
        body.addView(favs);

        body.addView(section("Расширения"));

        Switch adblock = new Switch(this);
        adblock.setText("Блокировать рекламу и трекеры");
        adblock.setTextColor(TEXT);
        adblock.setTextSize(15);
        adblock.setPadding(dp(4), dp(6), dp(4), dp(6));
        adblock.setChecked(prefs.getBoolean("adblock", true));
        adblock.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(android.widget.CompoundButton buttonView, boolean isChecked) {
                prefs.edit().putBoolean("adblock", isChecked).apply();
            }
        });
        body.addView(adblock);

        Switch ads = new Switch(this);
        ads.setText("Показывать рекламу внизу экрана");
        ads.setTextColor(TEXT);
        ads.setTextSize(15);
        ads.setPadding(dp(4), dp(6), dp(4), dp(6));
        ads.setChecked(prefs.getBoolean("ads", true));
        ads.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(android.widget.CompoundButton buttonView, boolean isChecked) {
                prefs.edit().putBoolean("ads", isChecked).apply();
            }
        });
        body.addView(ads);

        TextView adsNote = new TextView(this);
        adsNote.setText("Реклама помогает развивать Кинг. Её можно выключить в любой момент.");
        adsNote.setTextColor(MUTED);
        adsNote.setTextSize(12);
        adsNote.setPadding(dp(4), 0, dp(4), dp(8));
        body.addView(adsNote);

        body.addView(row("Мои скрипты", scriptCount() + " шт.", new View.OnClickListener() {
            @Override public void onClick(View v) {
                startActivity(new Intent(SettingsActivity.this, ScriptsActivity.class));
            }
        }));

        body.addView(section("Данные"));

        body.addView(row("Очистить куки, кэш и историю", "", new View.OnClickListener() {
            @Override public void onClick(View v) {
                try {
                    android.webkit.CookieManager.getInstance().removeAllCookies(null);
                    android.webkit.CookieManager.getInstance().flush();
                    android.webkit.WebStorage.getInstance().deleteAllData();
                } catch (Throwable ignored) { }
                Toast.makeText(SettingsActivity.this, "Данные очищены", Toast.LENGTH_SHORT).show();
            }
        }));

        body.addView(section("Поддержать автора"));

        body.addView(row("Поддержать Кинг", "спасибо", new View.OnClickListener() {
            @Override public void onClick(View v) {
                startActivity(new Intent(SettingsActivity.this, DonateActivity.class));
            }
        }));

        body.addView(section("О программе"));

        TextView about = new TextView(this);
        about.setText(aboutText());
        about.setTextSize(13);
        about.setTextColor(MUTED);
        about.setPadding(dp(4), dp(4), dp(4), dp(4));
        body.addView(about);

        MainActivity.applyEdgeToEdge(this, root);
        MainActivity.applyFont(root);
        setContentView(root);
    }

    private String aboutText() {
        String version;
        try {
            android.content.pm.PackageInfo pi = getPackageManager().getPackageInfo(getPackageName(), 0);
            version = "Кинг " + pi.versionName + " (" + pi.versionCode + ")";
        } catch (Throwable t) {
            version = "Кинг";
        }

        String[] abis = new String[0];
        try {
            if (android.os.Build.SUPPORTED_ABIS != null) abis = android.os.Build.SUPPORTED_ABIS;
        } catch (Throwable ignored) { }

        String list = "неизвестно";
        if (abis.length > 0) list = android.text.TextUtils.join(", ", abis);

        boolean arm64 = false;
        boolean arm32 = false;
        for (String abi : abis) {
            if ("arm64-v8a".equals(abi)) arm64 = true;
            if ("armeabi-v7a".equals(abi) || "armeabi".equals(abi)) arm32 = true;
        }
        String bits = arm64 && arm32 ? "64 и 32 бита" : (arm64 ? "64 бита" : (arm32 ? "32 бита" : "—"));

        String support = "";
        if (arm64) support = "ARM64 (arm64-v8a)";
        if (arm32) {
            if (support.length() > 0) support += ", ";
            support += "ARMv7 и ARMv8 в 32-битном режиме (armeabi-v7a)";
        }
        if (support.length() == 0) support = "ARMv7, ARMv8 (32 бита) и ARM64";

        return version + "\n\n"
            + "Архитектура устройства: " + list + " — " + bits + ".\n"
            + "Поддерживаются: " + support + ".\n\n"
            + "Свой поиск «Кинг веб», тёмная тема, перевод сайтов, свои скрипты и блокировщик рекламы.";
    }

    private int dp(int v) {
        return Math.round(getResources().getDisplayMetrics().density * v);
    }

    private int scriptCount() {
        String ids = prefs.getString("script_ids", "");
        if (ids == null || ids.trim().length() == 0) return 0;
        return ids.split(",").length;
    }

    private View header(String title) {
        LinearLayout h = new LinearLayout(this);
        h.setOrientation(LinearLayout.HORIZONTAL);
        h.setGravity(Gravity.CENTER_VERTICAL);
        h.setBackgroundColor(BAR);
        h.setPadding(dp(6), dp(8), dp(6), dp(8));

        TextView back = new TextView(this);
        back.setText("\u2039");
        back.setTextSize(24);
        back.setTextColor(TEXT);
        back.setGravity(Gravity.CENTER);
        back.setLayoutParams(new LinearLayout.LayoutParams(dp(40), dp(40)));
        back.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { finish(); }
        });
        h.addView(back);

        TextView t = new TextView(this);
        t.setText(title);
        t.setTextSize(19);
        t.setTextColor(TEXT);
        t.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.leftMargin = dp(6);
        h.addView(t, lp);

        return h;
    }

    private View section(String title) {
        TextView t = new TextView(this);
        t.setText(title.toUpperCase());
        t.setTextSize(11);
        t.setTextColor(ACCENT);
        t.setLetterSpacing(0.12f);
        t.setPadding(dp(4), dp(18), dp(4), dp(6));
        return t;
    }

    private RadioButton radio(String label, int id) {
        RadioButton r = new RadioButton(this);
        r.setId(id);
        r.setText(label);
        r.setTextSize(15);
        r.setTextColor(TEXT);
        r.setPadding(dp(4), dp(6), dp(4), dp(6));
        return r;
    }

    private View row(String label, String value, View.OnClickListener listener) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(4), dp(14), dp(4), dp(14));
        row.setOnClickListener(listener);

        TextView l = new TextView(this);
        l.setText(label);
        l.setTextSize(15);
        l.setTextColor(TEXT);
        row.addView(l, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        if (value != null && value.length() > 0) {
            TextView v = new TextView(this);
            v.setText(value);
            v.setTextSize(13);
            v.setTextColor(MUTED);
            row.addView(v);
        }

        View divider = new View(this);
        divider.setBackgroundColor(LINE);
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.addView(row);
        wrap.addView(divider, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));
        return wrap;
    }
}
