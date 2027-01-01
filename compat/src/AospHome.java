package local.x7u.recentscompat;

import android.util.Log;
import android.view.animation.DecelerateInterpolator;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

// Launcher3 android-17.0.0_r1, FallbackSwipeHandler (lines 97, 143-185).
// Keep Expressive's transaction, pivot and release animations intact.
final class AospHome {
    static void install(ClassLoader loader) throws Exception {
        Class<?> handler = loader.loadClass("com.android.quickstep.FallbackSwipeHandler");
        Class<?> surface = loader.loadClass("com.android.quickstep.util.SurfaceTransaction$SurfaceProperties");
        Class<?> target = loader.loadClass("android.view.RemoteAnimationTarget");
        Class<?> params = loader.loadClass("com.android.quickstep.util.TransformParams");
        Field config = target.getField("windowConfiguration");
        Method type = config.getType().getMethod("getActivityType");
        Field overHome = XposedHelpers.findField(handler, "mRunningOverHome");
        Field limit = XposedHelpers.findField(handler, "mDragLengthFactor");
        Field endScale = XposedHelpers.findField(handler, "mMaxLauncherScale");
        Field active = XposedHelpers.findField(handler, "mActiveAnimationFactory");
        DecelerateInterpolator curve = new DecelerateInterpolator();
        Class<?> factory = loader.loadClass(handler.getName() + "$FallbackHomeAnimationFactory");
        Field shift = XposedHelpers.findField(factory, "mVerticalShiftForScale");
        Field alpha = XposedHelpers.findField(factory, "mHomeAlpha");
        Field value = XposedHelpers.findField(alpha.getType(), "value");
        // Niagara can reach shift >= 1. Starting the release at 1 - shift
        // would blank the home surface for a frame. Continue the drag's alpha.
        XposedHelpers.findAndHookConstructor(factory, handler, long.class, new XC_MethodHook() {
            protected void afterHookedMethod(MethodHookParam p) throws Throwable {
                if (p.hasThrowable() || !overHome.getBoolean(p.args[0])) return;
                float length = limit.getFloat(p.args[0]);
                if (!(length > 0f)) return;
                float start = value.getFloat(shift.get(p.thisObject));
                value.setFloat(alpha.get(p.thisObject), 1f - .25f * progress(curve, start, length));
            }
        });
        ThreadLocal<Object> drag = new ThreadLocal<>();
        XposedHelpers.findAndHookMethod(handler, "setHomeScaleAndAlpha", surface, target,
                float.class, float.class, new XC_MethodHook() {
            private boolean logged;
            protected void beforeHookedMethod(MethodHookParam p) throws Throwable {
                Object h = p.thisObject;
                if ((int) type.invoke(config.get(p.args[1])) != 2) {
                    p.setResult(null);
                    return;
                }
                boolean home = overHome.getBoolean(h);
                float length = limit.getFloat(h);
                if (home && !(length > 0f)) return;
                float progress = home ? progress(curve, (float) p.args[2], length) : 0f;
                if (home) {
                    if (!logged) {
                        logged = true;
                        Log.i("X7URecents", "AOSP home scale endpoint " + endScale.getFloat(h)
                                + " -> 0.9, drag factor " + length);
                    }
                    // Expressive maps the supplied progress from 1 to mMaxLauncherScale.
                    endScale.setFloat(h, .9f);
                }
                p.args[2] = progress;
                if (drag.get() == h) p.args[3] = home ? 1f - .25f * progress : 0f;
            }
        });
        XposedHelpers.findAndHookMethod(handler, "updateHomeActivityTransformDuringSwipeUp",
                surface, target, params, new XC_MethodHook() {
            protected void beforeHookedMethod(MethodHookParam p) throws Throwable {
                if (active.get(p.thisObject) != null) p.setResult(null);
                else drag.set(p.thisObject);
            }
            protected void afterHookedMethod(MethodHookParam p) {
                drag.remove();
            }
        });
    }

    private static float progress(DecelerateInterpolator curve, float shift, float length) {
        return curve.getInterpolation(Math.max(0f, Math.min(1f, shift / length)));
    }
}
