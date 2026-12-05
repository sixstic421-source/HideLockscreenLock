package com.custom.hidelock;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class HideLockHook implements IXposedHookLoadPackage {

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) throws Throwable {
        if (!lpparam.packageName.equals("com.android.systemui")) return;

        // 1. Хук на корневые контейнеры экрана блокировки (Android 13–16)
        String[] rootClasses = {
                "com.android.systemui.shade.NotificationShadeWindowView",
                "com.android.systemui.keyguard.ui.view.KeyguardRootView"
        };

        for (String clsName : rootClasses) {
            try {
                Class<?> clazz = XposedHelpers.findClass(clsName, lpparam.classLoader);
                XposedBridge.hookAllMethods(clazz, "onAttachedToWindow", new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        if (param.thisObject instanceof ViewGroup) {
                            attachLockHider((ViewGroup) param.thisObject);
                        }
                    }
                });
            } catch (Throwable ignored) {
            }
        }

        // 2. Прямой перехват классов иконки замка
        String[] iconClasses = {
                "com.android.systemui.keyguard.ui.view.DeviceEntryIconView",
                "com.android.keyguard.LockIconView"
        };

        for (String clsName : iconClasses) {
            try {
                Class<?> clazz = XposedHelpers.findClass(clsName, lpparam.classLoader);
                XposedBridge.hookAllMethods(clazz, "onAttachedToWindow", new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        if (param.thisObject instanceof View) {
                            suppressView((View) param.thisObject);
                        }
                    }
                });
                XposedBridge.hookAllMethods(clazz, "onFinishInflate", new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        if (param.thisObject instanceof View) {
                            suppressView((View) param.thisObject);
                        }
                    }
                });
            } catch (Throwable ignored) {
            }
        }

        // 3. Не даём системе снова сделать замок VISIBLE, но сохраняем INVISIBLE, чтобы не ломать разметку уведомлений
        XposedBridge.hookAllMethods(View.class, "setVisibility", new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) {
                if (param.thisObject instanceof View) {
                    View v = (View) param.thisObject;
                    if ("ios8_hidden_lock".equals(v.getTag()) && (Integer) param.args[0] == View.VISIBLE) {
                        param.args[0] = View.INVISIBLE;
                    }
                }
            }
        });
    }

    private void attachLockHider(final ViewGroup root) {
        if ("hidelock_attached".equals(root.getTag())) return;
        root.setTag("hidelock_attached");
        final Context context = root.getContext();

        final int newLockId = context.getResources().getIdentifier("device_entry_icon_view", "id", "com.android.systemui");
        final int oldLockId = context.getResources().getIdentifier("lock_icon_view", "id", "com.android.systemui");

        root.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                if (newLockId != 0) {
                    View v = root.findViewById(newLockId);
                    if (v != null) suppressView(v);
                }
                if (oldLockId != 0) {
                    View v = root.findViewById(oldLockId);
                    if (v != null) suppressView(v);
                }
                return true;
            }
        });
    }

    private void suppressView(View v) {
        if (!"ios8_hidden_lock".equals(v.getTag())) {
            v.setTag("ios8_hidden_lock");
        }
        // Используем INVISIBLE вместо GONE, чтобы ConstraintLayout не сдвигал уведомления в левый верхний угол
        if (v.getVisibility() == View.VISIBLE) v.setVisibility(View.INVISIBLE);
        if (v.getAlpha() != 0f) v.setAlpha(0f);
    }
}
