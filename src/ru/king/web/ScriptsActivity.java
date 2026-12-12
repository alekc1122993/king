package ru.king.web;

import android.app.Activity;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class ScriptsActivity extends Activity {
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
        showList();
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

    private List<Integer> scriptIds() {
        List<Integer> ids = new ArrayList<Integer>();
        String raw = prefs.getString("script_ids", "");
        if (raw == null || raw.trim().length() == 0) return ids;
        for (String part : raw.split(",")) {
            try { ids.add(Integer.parseInt(part.trim())); } catch (Exception ignored) { }
        }
        return ids;
    }

    private void storeIds(List<Integer> ids) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ids.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(ids.get(i));
        }
        prefs.edit().putString("script_ids", sb.toString()).apply();
    }

    private void showList() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.addView(header("Мои скрипты", null));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(18), dp(10), dp(18), dp(24));
        scroll.addView(body, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        TextView explain = new TextView(this);
        explain.setText("Свои скрипты — расширения Кинг. JavaScript выполняется на страницах, где адрес содержит «Совпадение».\n\nChrome и Firefox расширения (.crx/.xpi) не поддерживаются, зато подходят скрипты .user.js с Greasyfork, OpenUserJS и подобных сайтов.");
        explain.setTextSize(13);
        explain.setTextColor(MUTED);
        explain.setPadding(dp(4), 0, dp(4), dp(14));
        body.addView(explain);

        body.addView(action("Добавить скрипт", ACCENT, new View.OnClickListener() {
            @Override public void onClick(View v) { showEditor(-1); }
        }));

        List<Integer> ids = scriptIds();
        if (ids.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("Пока пусто");
            empty.setTextSize(14);
            empty.setTextColor(MUTED);
            empty.setPadding(dp(4), dp(20), dp(4), dp(4));
            body.addView(empty);
        } else {
            for (final int id : ids) {
                String name = prefs.getString("script_" + id + "_name", "Скрипт");
                String pattern = prefs.getString("script_" + id + "_pattern", "");
                body.addView(scriptRow(id, name, pattern));
            }
        }

        MainActivity.applyEdgeToEdge(this, root);
        MainActivity.applyFont(root);
        setContentView(root);
    }

    private View scriptRow(final int id, String name, String pattern) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(dp(12), dp(14), dp(12), dp(14));
        GradientDrawable mask = rounded(0xFFFFFFFF, 10);
        row.setBackground(new RippleDrawable(ColorStateList.valueOf(0x1AFFFFFF), rounded(0x00000000, 10), mask));
        row.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { showEditor(id); }
        });

        TextView title = new TextView(this);
        title.setText(name);
        title.setTextSize(16);
        title.setTextColor(TEXT);
        row.addView(title);

        TextView sub = new TextView(this);
        sub.setText(pattern == null || pattern.length() == 0 ? "на всех сайтах" : "на страницах с «" + pattern + "»");
        sub.setTextSize(12);
        sub.setTextColor(MUTED);
        row.addView(sub);

        View divider = new View(this);
        divider.setBackgroundColor(LINE);
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.addView(row);
        wrap.addView(divider, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));
        return wrap;
    }

    private void showEditor(final int id) {
        final boolean isNew = id < 0;
        String name = isNew ? "" : prefs.getString("script_" + id + "_name", "");
        String pattern = isNew ? "" : prefs.getString("script_" + id + "_pattern", "");
        String code = isNew ? "" : prefs.getString("script_" + id + "_code", "");

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.addView(header(isNew ? "Новый скрипт" : "Скрипт", new View.OnClickListener() {
            @Override public void onClick(View v) { showList(); }
        }));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(18), dp(10), dp(18), dp(10));
        scroll.addView(body, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        final EditText nameField = field("Название", name, false);
        body.addView(nameField);

        final EditText patternField = field("Совпадение: часть адреса, например youtube.com", pattern, false);
        body.addView(patternField);

        final EditText codeField = field("Код JavaScript", code, true);
        codeField.setTypeface(Typeface.MONOSPACE);
        codeField.setTextSize(13);
        LinearLayout.LayoutParams codeLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(240));
        codeLp.topMargin = dp(12);
        codeField.setLayoutParams(codeLp);
        body.addView(codeField);

        final EditText linkField = field("Ссылка на .js или .user.js", "", false);
        body.addView(linkField);

        LinearLayout importRow = new LinearLayout(this);
        importRow.setOrientation(LinearLayout.HORIZONTAL);
        importRow.setPadding(0, dp(10), 0, 0);
        importRow.addView(action("Загрузить по ссылке", ACCENT, new View.OnClickListener() {
            @Override public void onClick(View v) {
                String link = linkField.getText().toString().trim();
                if (link.length() == 0) { toast("Вставь ссылку"); return; }
                toast("Загружаю…");
                final String finalLink = link;
                new Thread(new Runnable() {
                    @Override public void run() {
                        String text = null;
                        try {
                            java.net.HttpURLConnection c = (java.net.HttpURLConnection) new java.net.URL(finalLink).openConnection();
                            c.setConnectTimeout(15000);
                            c.setReadTimeout(20000);
                            c.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 12; SM-A125F) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36");
                            java.io.InputStream in = c.getInputStream();
                            java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
                            byte[] buf = new byte[8192];
                            int n;
                            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                            in.close();
                            c.disconnect();
                            text = new String(out.toByteArray(), "UTF-8");
                        } catch (Throwable ignored) { }
                        final String result = text;
                        runOnUiThread(new Runnable() {
                            @Override public void run() {
                                if (result == null || result.trim().length() == 0) {
                                    toast("Не удалось скачать");
                                    return;
                                }
                                codeField.setText(result);
                                if (nameField.getText().toString().trim().length() == 0) {
                                    String host = "";
                                    try { host = new java.net.URL(finalLink).getHost(); } catch (Throwable ignored) { }
                                    String last = finalLink.substring(finalLink.lastIndexOf('/') + 1);
                                    nameField.setText(last.length() > 0 ? last : host);
                                }
                                toast("Скрипт загружен");
                            }
                        });
                    }
                }).start();
            }
        }));
        body.addView(importRow);

        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.setPadding(dp(18), dp(6), dp(18), dp(16));

        buttons.addView(action("Сохранить", ACCENT, new View.OnClickListener() {
            @Override public void onClick(View v) {
                String n = nameField.getText().toString().trim();
                String p = patternField.getText().toString().trim();
                String c = codeField.getText().toString().trim();
                if (n.length() == 0) { toast("Название пустое"); return; }
                if (c.length() == 0) { toast("Код пустой"); return; }
                save(isNew ? -1 : id, n, p, c);
            }
        }));

        if (!isNew) {
            LinearLayout.LayoutParams gap = new LinearLayout.LayoutParams(dp(10), dp(1));
            buttons.addView(new View(this), gap);
            buttons.addView(action("Удалить", Color.rgb(247, 118, 142), new View.OnClickListener() {
                @Override public void onClick(View v) {
                    delete(id);
                    toast("Скрипт удалён");
                    showList();
                }
            }));
        }

        root.addView(buttons);
        MainActivity.applyEdgeToEdge(this, root);
        MainActivity.applyFont(root);
        codeField.setTypeface(Typeface.MONOSPACE);
        setContentView(root);
    }

    private EditText field(String hint, String value, boolean multiline) {
        EditText f = new EditText(this);
        f.setHint(hint);
        f.setHintTextColor(MUTED);
        f.setTextColor(Color.WHITE);
        f.setTextSize(14);
        f.setBackground(rounded(FIELD, 12));
        f.setPadding(dp(14), dp(12), dp(14), dp(12));
        f.setText(value);
        if (multiline) {
            f.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
            f.setGravity(Gravity.TOP | Gravity.START);
            f.setSingleLine(false);
        } else {
            f.setSingleLine(true);
        }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(12);
        f.setLayoutParams(lp);
        return f;
    }

    private void save(int id, String name, String pattern, String code) {
        int target = id;
        List<Integer> ids = scriptIds();
        if (target < 0) {
            target = prefs.getInt("next_script_id", 1);
            prefs.edit().putInt("next_script_id", target + 1).apply();
            ids.add(target);
            storeIds(ids);
        }
        prefs.edit()
                .putString("script_" + target + "_name", name)
                .putString("script_" + target + "_pattern", pattern)
                .putString("script_" + target + "_code", code)
                .apply();
        toast("Сохранено");
        showList();
    }

    private void delete(int id) {
        List<Integer> ids = scriptIds();
        List<Integer> next = new ArrayList<Integer>();
        for (int i : ids) if (i != id) next.add(i);
        storeIds(next);
        prefs.edit()
                .remove("script_" + id + "_name")
                .remove("script_" + id + "_pattern")
                .remove("script_" + id + "_code")
                .apply();
    }

    private void toast(String text) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }

    private View header(String title, View.OnClickListener onBack) {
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
        back.setOnClickListener(onBack != null ? onBack : new View.OnClickListener() {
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

    private TextView action(String label, int color, View.OnClickListener listener) {
        TextView t = new TextView(this);
        t.setText(label);
        t.setTextSize(15);
        t.setTextColor(Color.rgb(20, 20, 26));
        t.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(18), dp(12), dp(18), dp(12));
        GradientDrawable content = rounded(color, 12);
        GradientDrawable mask = rounded(0xFFFFFFFF, 12);
        t.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33FFFFFF), content, mask));
        t.setOnClickListener(listener);
        return t;
    }
}
