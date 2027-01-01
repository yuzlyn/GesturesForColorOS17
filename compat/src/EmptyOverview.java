package local.x7u.recentscompat;

import android.graphics.Canvas;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.view.ViewTreeObserver;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import java.lang.reflect.Field;

/** Keep the empty-state artwork out of transient, unfocused overview frames. */
final class EmptyOverview {
    private static final long SETTLE_MS = 350;
    private static final String KEY = "local.x7u.recentscompat.emptyState";

    static void install(ClassLoader loader) throws Exception {
        Class<?> type = loader.loadClass("com.android.quickstep.views.RecentsView");
        Field empty = type.getDeclaredField("mShowEmptyMessage");
        empty.setAccessible(true);
        // A departing RecentsActivity can retain focus while the Home spring settles.
        // Invalidate its cached drawing even when a previously empty list was visible.
        XposedHelpers.findAndHookMethod(type, "onPrepareGestureEndAnimation",
                android.animation.AnimatorSet.class, "com.android.quickstep.GestureState$GestureEndTarget",
                "[Lcom.android.quickstep.RemoteTargetGluer$RemoteTargetHandle;", boolean.class,
                new XC_MethodHook() {
            @Override protected void beforeHookedMethod(MethodHookParam p) {
                View view = (View) p.thisObject;
                if (!view.isAttachedToWindow()) return;
                State state = (State) XposedHelpers.getAdditionalInstanceField(view, KEY);
                boolean home = "HOME".equals(String.valueOf(p.args[1]));
                if (state == null && !home) return;
                if (state == null) {
                    state = new State(view);
                    XposedHelpers.setAdditionalInstanceField(view, KEY, state);
                }
                state.reset();
                state.departingUntil = home ? SystemClock.uptimeMillis() + 800 : 0;
                view.invalidate();
            }
        });
        XposedHelpers.findAndHookMethod(type, "maybeDrawEmptyMessage", Canvas.class,
                new XC_MethodHook() {
            private boolean logged;
            @Override protected void beforeHookedMethod(MethodHookParam p) throws Exception {
                View view = (View) p.thisObject;
                State state = (State) XposedHelpers.getAdditionalInstanceField(view, KEY);
                if (!empty.getBoolean(view)) {
                    if (state != null) state.reset();
                    return;
                }
                if (!view.isAttachedToWindow()) {
                    p.setResult(null);
                    return;
                }
                if (state == null) {
                    state = new State(view);
                    XposedHelpers.setAdditionalInstanceField(view, KEY, state);
                }
                if (!state.ready()) {
                    p.setResult(null);
                    if (!logged) {
                        logged = true;
                        Log.i("X7URecents", "Deferred transient empty overview");
                    }
                }
            }
        });
    }

    private static final class State implements ViewTreeObserver.OnWindowFocusChangeListener,
            View.OnAttachStateChangeListener, Runnable {
        final View view;
        long showAfter, departingUntil;
        State(View view) {
            this.view = view;
            view.getViewTreeObserver().addOnWindowFocusChangeListener(this);
            view.addOnAttachStateChangeListener(this);
        }
        boolean ready() {
            if (!view.hasWindowFocus() || !view.isShown()) {
                reset();
                return false;
            }
            if (showAfter == 0) {
                long now = SystemClock.uptimeMillis();
                showAfter = Math.max(now + SETTLE_MS, departingUntil);
                view.postDelayed(this, showAfter - now);
            }
            return SystemClock.uptimeMillis() >= showAfter;
        }
        void reset() {
            if (showAfter != 0) view.removeCallbacks(this);
            showAfter = 0;
        }
        @Override public void run() { view.invalidate(); }
        @Override public void onWindowFocusChanged(boolean focused) {
            reset();
            view.invalidate();
        }
        @Override public void onViewAttachedToWindow(View v) {}
        @Override public void onViewDetachedFromWindow(View v) {
            reset();
            ViewTreeObserver observer = v.getViewTreeObserver();
            if (observer.isAlive()) observer.removeOnWindowFocusChangeListener(this);
            v.removeOnAttachStateChangeListener(this);
            XposedHelpers.removeAdditionalInstanceField(v, KEY);
        }
    }
}
