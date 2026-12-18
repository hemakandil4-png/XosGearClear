package com.xos.gearclear;

import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.ImageView;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.IXposedHookZygoteInit;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XModuleResources;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class XOSGearHook implements IXposedHookLoadPackage, IXposedHookZygoteInit {

    private static String MODULE_PATH = null;
    private static XModuleResources modRes = null;

    @Override
    public void initZygote(StartupParam startupParam) throws Throwable {
        MODULE_PATH = startupParam.modulePath;
        modRes = XModuleResources.createInstance(MODULE_PATH, null);
    }

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) throws Throwable {
        if (!lpparam.packageName.equals("com.transsion.XOSLauncher")
                && !lpparam.packageName.equals("com.transsion.hilauncher")
                && !lpparam.packageName.equals("com.android.launcher3")) {
            return;
        }

        XposedHelpers.findAndHookMethod(
                ImageView.class,
                "setImageResource",
                int.class,
                new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) throws Throwable {
                        ImageView iv = (ImageView) param.thisObject;
                        int resId = (int) param.args[0];
                        if (isClearAllButton(iv, resId)) {
                            Drawable gear = getGearDrawable();
                            if (gear != null) {
                                iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
                                iv.setImageDrawable(gear);
                                param.setResult(null);
                            }
                        }
                    }
                }
        );

        XposedHelpers.findAndHookMethod(
                ImageView.class,
                "setImageDrawable",
                Drawable.class,
                new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) throws Throwable {
                        ImageView iv = (ImageView) param.thisObject;
                        if (isClearAllViewById(iv)) {
                            Drawable gear = getGearDrawable();
                            if (gear != null) {
                                iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
                                param.args[0] = gear;
                            }
                        }
                    }
                }
        );

        XposedHelpers.findAndHookMethod(
                View.class,
                "setBackgroundResource",
                int.class,
                new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) throws Throwable {
                        View v = (View) param.thisObject;
                        int resId = (int) param.args[0];
                        if (isClearAllButton(v, resId)) {
                            Drawable gear = getGearDrawable();
                            if (gear != null) {
                                v.setBackground(gear);
                                param.setResult(null);
                            }
                        }
                    }
                }
        );
    }

    private Drawable getGearDrawable() {
        try {
            return modRes.getDrawable(R.drawable.ic_xos_clear_gear, null);
        } catch (Throwable t) {
            XposedBridge.log("XOSGearClear: getGearDrawable error: " + t);
            return null;
        }
    }

    private boolean isClearAllButton(View view, int resId) {
        if (isClearAllViewById(view)) return true;
        try {
            String resName = view.getResources().getResourceEntryName(resId).toLowerCase();
            if (matchesClearAllName(resName)) return true;
        } catch (Throwable ignored) {}
        return false;
    }

    private boolean isClearAllViewById(View view) {
        if (view == null) return false;
        try {
            if (view.getId() != View.NO_ID) {
                String idName = view.getResources().getResourceEntryName(view.getId()).toLowerCase();
                if (matchesClearAllName(idName)) return true;
            }
        } catch (Throwable ignored) {}
        CharSequence cd = view.getContentDescription();
        if (cd != null) {
            String text = cd.toString().toLowerCase();
            if (text.contains("clear all") || text.contains("مسح الكل")
                    || text.contains("حذف الكل") || text.contains("إغلاق الكل")) {
                return true;
            }
        }
        return false;
    }

    private boolean matchesClearAllName(String name) {
        return name.contains("clear_all") || name.contains("clearall")
                || name.contains("delete_all") || name.contains("remove_all")
                || name.contains("recents_clear") || name.contains("ic_delete")
                || name.contains("ic_trash") || name.contains("trash")
                || name.contains("clean_all");
    }
}
