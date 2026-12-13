package ru.king.web;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/**
 * «Поддержать автора»: способы отблагодарить без рекламы и подписок.
 *
 * Реквизиты ниже. Пустая строка — способ не показывается.
 */
public class DonateActivity extends Activity {
    private static final int BG = MainActivity.BG;
    private static final int BAR = MainActivity.BAR;
    private static final int FIELD = MainActivity.FIELD;
    private static final int TEXT = MainActivity.TEXT;
    private static final int MUTED = MainActivity.MUTED;
    private static final int ACCENT = MainActivity.ACCENT;
    private static final int LINE = MainActivity.LINE;

    /** Ссылка на Boosty, например https://boosty.to/king */
    static final String BOOSTY = "https://boosty.to/aelekc961";
    /** DonationAlerts, например https://www.donationalerts.com/r/king */
    static final String DONATION_ALERTS = "https://www.donationalerts.com/r/Kingston";
    /** ЮMoney, например https://yoomoney.ru/to/410011234567890 */
    static final String YOOMONEY = "https://yoomoney.ru/to/4100119708973376";
    /** Цель сбора: аккаунт разработчика Google Play. */
    static final int GOAL_USD = 25;
    /** Сколько уже собрано, в долларах — обновляется перед сборкой. */
    static final int RAISED_USD = 0;

    /** USDT TRC-20: адрес кошелька */
    static final String USDT_TRC20 = "";
    /** USDT в сети TON: адрес кошелька */
    static final String USDT_TON = "UQAmgaVu-0ZCr-1OKsI3nDlIoIbOYl_xYnGfnITrkK7ju_il";
    /** TON: адрес кошелька */
    static final String TON = "UQAmgaVu-0ZCr-1OKsI3nDlIoIbOYl_xYnGfnITrkK7ju_il";

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);

        getWindow().setBackgroundDrawable(new ColorDrawable(BG));
        getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        getWindow().setStatusBarColor(BAR);
        getWindow().setNavigationBarColor(BAR);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);

        root.addView(header("Поддержать автора"));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(18), dp(8), dp(18), dp(32));
        scroll.addView(body, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        TextView intro = new TextView(this);
        intro.setText("Кинг бесплатный: без рекламы, подписок и сбора данных.\n\n"
                + "Если хочется сказать спасибо — выбери удобный способ. Деньги идут на серверы, "
                + "сборки и новые функции.");
        intro.setTextSize(14);
        intro.setTextColor(MUTED);
        intro.setLineSpacing(dp(2), 1f);
        intro.setPadding(dp(4), dp(4), dp(4), dp(10));
        body.addView(intro);

        if (RAISED_USD < GOAL_USD) body.addView(goalCard());

        boolean any = false;

        if (BOOSTY.length() > 0) {
            any = true;
            body.addView(item("Boosty", "подписка и разовые донаты", new View.OnClickListener() {
                @Override public void onClick(View v) { open(BOOSTY); }
            }));
        }
        if (DONATION_ALERTS.length() > 0) {
            any = true;
            body.addView(item("DonationAlerts", "донат с сообщением", new View.OnClickListener() {
                @Override public void onClick(View v) { open(DONATION_ALERTS); }
            }));
        }
        if (YOOMONEY.length() > 0) {
            any = true;
            body.addView(item("ЮMoney", "карта или кошелёк", new View.OnClickListener() {
                @Override public void onClick(View v) { open(YOOMONEY); }
            }));
        }
        if (USDT_TRC20.length() > 0) {
            any = true;
            body.addView(item("USDT (TRC-20)", shortAddr(USDT_TRC20), new View.OnClickListener() {
                @Override public void onClick(View v) { copy("Адрес USDT", USDT_TRC20); }
            }));
        }
        if (USDT_TON.length() > 0) {
            any = true;
            body.addView(item("USDT (TON)", shortAddr(USDT_TON), new View.OnClickListener() {
                @Override public void onClick(View v) { copy("Адрес USDT (TON)", USDT_TON); }
            }));
        }
        if (TON.length() > 0) {
            any = true;
            body.addView(item("TON", shortAddr(TON), new View.OnClickListener() {
                @Override public void onClick(View v) { copy("Адрес TON", TON); }
            }));
        }

        if (!any) {
            TextView empty = new TextView(this);
            empty.setText("Реквизиты появятся в следующем обновлении.");
            empty.setTextSize(14);
            empty.setTextColor(MUTED);
            empty.setPadding(dp(4), dp(10), dp(4), dp(10));
            body.addView(empty);
        }

        TextView note = new TextView(this);
        note.setText("\nСпасибо, что пользуешься Кингом.");
        note.setTextSize(13);
        note.setTextColor(MUTED);
        note.setPadding(dp(4), dp(12), dp(4), 0);
        body.addView(note);

        MainActivity.applyEdgeToEdge(this, root);
        MainActivity.applyFont(root);
        setContentView(root);
    }

    private View goalCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(rounded(FIELD, 14));
        card.setPadding(dp(14), dp(12), dp(14), dp(14));

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(16);
        card.setLayoutParams(lp);

        TextView title = new TextView(this);
        title.setText("Цель: аккаунт разработчика Google Play");
        title.setTextSize(15);
        title.setTextColor(TEXT);
        title.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        card.addView(title);

        int left = Math.max(0, GOAL_USD - RAISED_USD);
        TextView sum = new TextView(this);
        sum.setText("Собрано $" + RAISED_USD + " из $" + GOAL_USD + " · осталось $" + left);
        sum.setTextSize(13);
        sum.setTextColor(MUTED);
        sum.setPadding(0, dp(4), 0, dp(10));
        card.addView(sum);

        android.widget.ProgressBar bar = new android.widget.ProgressBar(
                this, null, android.R.attr.progressBarStyleHorizontal);
        bar.setMax(GOAL_USD);
        bar.setProgress(Math.min(RAISED_USD, GOAL_USD));
        bar.setProgressTintList(android.content.res.ColorStateList.valueOf(ACCENT));
        bar.setBackgroundTintList(android.content.res.ColorStateList.valueOf(LINE));
        card.addView(bar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(6)));

        TextView note = new TextView(this);
        note.setText("Когда наберём — Кинг выйдет в Play и будет обновляться из магазина.");
        note.setTextSize(12);
        note.setTextColor(MUTED);
        note.setPadding(0, dp(10), 0, 0);
        card.addView(note);

        return card;
    }

    private GradientDrawable rounded(int color, int radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(radiusDp));
        return g;
    }

    private void open(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Throwable t) {
            Toast.makeText(this, "Не удалось открыть ссылку", Toast.LENGTH_SHORT).show();
        }
    }

    private void copy(String label, String value) {
        try {
            ClipboardManager cm = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
            cm.setPrimaryClip(ClipData.newPlainText(label, value));
            Toast.makeText(this, label + " скопирован", Toast.LENGTH_SHORT).show();
        } catch (Throwable t) {
            Toast.makeText(this, "Не удалось скопировать", Toast.LENGTH_SHORT).show();
        }
    }

    private String shortAddr(String addr) {
        if (addr.length() <= 16) return addr;
        return addr.substring(0, 8) + "…" + addr.substring(addr.length() - 6);
    }

    private int dp(int v) {
        return Math.round(getResources().getDisplayMetrics().density * v);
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

    private View item(String title, String subtitle, View.OnClickListener listener) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(dp(4), dp(14), dp(4), dp(14));
        row.setOnClickListener(listener);

        TextView t = new TextView(this);
        t.setText(title);
        t.setTextSize(16);
        t.setTextColor(ACCENT);
        row.addView(t);

        TextView s = new TextView(this);
        s.setText(subtitle);
        s.setTextSize(13);
        s.setTextColor(MUTED);
        s.setPadding(0, dp(2), 0, 0);
        row.addView(s);

        View divider = new View(this);
        divider.setBackgroundColor(LINE);

        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.addView(row);
        wrap.addView(divider, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));
        return wrap;
    }
}
