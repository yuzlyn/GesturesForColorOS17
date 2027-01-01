package local.x7u.recentscompat;
import android.app.KeyguardManager;
import android.app.Service;
import android.content.Context;
import android.graphics.PixelFormat;
import android.util.Log;
import android.view.*;
import de.robv.android.xposed.*;

final class Edge extends XC_MethodHook {
    private View strip;
    private WindowManager wm;
    private boolean tracking;
    @Override protected void afterHookedMethod(MethodHookParam p) {
        if (p.hasThrowable()) return;
        if (p.method.getName().equals("onDestroy")) {
            if (strip!=null && strip.isAttachedToWindow()) wm.removeViewImmediate(strip);
            strip=null;
            return;
        }
        Service service=(Service)p.thisObject;
        Context ctx=service.createWindowContext(service.getSystemService(android.hardware.display.DisplayManager.class).getDisplay(0),2024,null);
        wm=ctx.getSystemService(WindowManager.class);
        float d=ctx.getResources().getDisplayMetrics().density;
        WindowManager.LayoutParams lp=new WindowManager.LayoutParams(-1,Math.round(12*d),2024,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
            | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT);
        lp.setFitInsetsTypes(0);
        lp.gravity=Gravity.BOTTOM;
        lp.setTitle("X7U Quickstep Edge");
        strip=new View(ctx);
        java.lang.reflect.Method deliver=XposedHelpers.findMethodExact(service.getClass(),"onInputEvent",InputEvent.class);
        strip.setOnTouchListener((view,src)->{
            int action=src.getActionMasked();
            if (action==MotionEvent.ACTION_DOWN)
                tracking=!ctx.getSystemService(KeyguardManager.class).isKeyguardLocked();
            if (!tracking) return false;
            if (action==MotionEvent.ACTION_DOWN) view.requestUnbufferedDispatch(src);
            MotionEvent event=MotionEvent.obtain(src);
            try {
                event.setLocation(src.getRawX(),src.getRawY());
                deliver.invoke(service,event);
            } catch(Throwable err) {
                tracking=false;
                Log.e("X7URecents","Gesture delivery failed",err);
            } finally {event.recycle();}
            return true;
        });
        try {wm.addView(strip,lp); Log.i("X7URecents","Bottom edge ready");}
        catch(RuntimeException ex){Log.e("X7URecents","Edge unavailable",ex);}
    }
}
