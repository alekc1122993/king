package ru.king.web;

import android.app.Activity;
import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * Рекламный баннер AdMob внизу браузера.
 *
 * SDK подключается только в Gradle-сборке (CI). Здесь всё вызывается через
 * reflection, чтобы обычная сборка без Google Mobile Ads собиралась и работала:
 * если SDK нет, баннер просто не показывается.
 *
 * ca-app-pub-3940256099942544 — тестовые ID Google. После регистрации в AdMob
 * заменить APP_ID и BANNER_UNIT на свои.
 */
final class Ads {
    /** ID приложения AdMob (сейчас тестовый). */
    static final String APP_ID = "ca-app-pub-3940256099942544~3347511713";
    /** Блок баннера 320x50 / адаптивный (сейчас тестовый). */
    static final String BANNER_UNIT = "ca-app-pub-3940256099942544/6300978111";

    private static Object banner;
    private static boolean initialized;
    private static boolean failed;

    private Ads() { }

    /** Есть ли в сборке Google Mobile Ads. */
    static boolean present() {
        try {
            Class.forName("com.google.android.gms.ads.MobileAds");
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    /** Инициализация SDK; повторные вызовы игнорируются. */
    static void init(final Activity activity) {
        if (initialized || failed || !present()) return;
        initialized = true;
        try {
            Class<?> mobileAds = Class.forName("com.google.android.gms.ads.MobileAds");
            Class<?> listenerClass = Class.forName(
                    "com.google.android.gms.ads.initialization.OnInitializationCompleteListener");
            Object listener = Proxy.newProxyInstance(
                    listenerClass.getClassLoader(),
                    new Class<?>[]{listenerClass},
                    new InvocationHandler() {
                        @Override public Object invoke(Object proxy, Method method, Object[] args) {
                            return null;
                        }
                    });
            mobileAds.getMethod("initialize", Context.class, listenerClass)
                    .invoke(null, activity, listener);
        } catch (Throwable t) {
            failed = true;
            android.util.Log.w("KingAds", "SDK не инициализировался", t);
        }
    }

    /**
     * Создаёт баннер в переданном контейнере (если ещё не создан) и показывает его.
     * Контейнер должен быть уже прикреплён к окну, чтобы знать ширину.
     */
    static void attach(final Activity activity, final FrameLayout host) {
        if (host == null) return;
        if (failed || !present()) {
            host.setVisibility(View.GONE);
            return;
        }
        if (banner != null) {
            host.setVisibility(View.VISIBLE);
            return;
        }
        init(activity);
        host.post(new Runnable() {
            @Override public void run() {
                try {
                    int widthPx = host.getWidth();
                    if (widthPx <= 0) {
                        widthPx = activity.getResources().getDisplayMetrics().widthPixels;
                    }
                    int widthDp = Math.round(widthPx / activity.getResources().getDisplayMetrics().density);
                    widthDp = Math.max(200, widthDp);

                    Class<?> adViewClass = Class.forName("com.google.android.gms.ads.AdView");
                    Class<?> adSizeClass = Class.forName("com.google.android.gms.ads.AdSize");
                    Class<?> requestClass = Class.forName("com.google.android.gms.ads.AdRequest");

                    Object adView = adViewClass.getConstructor(Context.class).newInstance(activity);
                    Object size = adSizeClass
                            .getMethod("getCurrentOrientationAnchoredAdaptiveBannerAdSize",
                                    Context.class, int.class)
                            .invoke(null, activity, widthDp);

                    adViewClass.getMethod("setAdSize", adSizeClass).invoke(adView, size);
                    adViewClass.getMethod("setAdUnitId", String.class).invoke(adView, BANNER_UNIT);

                    Class<?> builderClass = Class.forName("com.google.android.gms.ads.AdRequest$Builder");
                    Object builder = builderClass.getConstructor().newInstance();
                    Object request = builderClass.getMethod("build").invoke(builder);

                    host.addView((View) adView, new FrameLayout.LayoutParams(
                            FrameLayout.LayoutParams.MATCH_PARENT,
                            FrameLayout.LayoutParams.WRAP_CONTENT,
                            Gravity.CENTER_HORIZONTAL));
                    host.setVisibility(View.VISIBLE);

                    adViewClass.getMethod("loadAd", requestClass).invoke(adView, request);
                    banner = adView;
                    android.util.Log.i("KingAds", "баннер создан");
                } catch (Throwable t) {
                    failed = true;
                    host.setVisibility(View.GONE);
                    android.util.Log.w("KingAds", "баннер не создан", t);
                }
            }
        });
    }

    /** Скрыть (false) или показать (true) уже созданный баннер. */
    static void setVisible(FrameLayout host, boolean visible) {
        if (host == null) return;
        host.setVisibility(visible && banner != null ? View.VISIBLE : View.GONE);
    }

    static void pause() {
        call("pause");
    }

    static void resume() {
        call("resume");
    }

    static void destroy() {
        call("destroy");
        banner = null;
    }

    private static void call(String method) {
        if (banner == null) return;
        try {
            banner.getClass().getMethod(method).invoke(banner);
        } catch (Throwable ignored) { }
    }
}
