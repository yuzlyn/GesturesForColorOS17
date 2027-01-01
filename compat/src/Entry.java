package local.x7u.recentscompat;

import android.util.Log;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.XC_MethodReplacement;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

public final class Entry implements IXposedHookLoadPackage {
    public void handleLoadPackage(LoadPackageParam p) {
        if (!"dev.launcher.expressive.l3".equals(p.packageName)
                || !p.packageName.equals(p.processName)) return;
        String base = "com.android.launcher3.";
        try {
            XposedHelpers.findAndHookMethod(base+"taskbar.TaskbarManagerImpl",p.classLoader,
                "isTaskbarEnabled",base+"DeviceProfile",XC_MethodReplacement.returnConstant(false));
            Edge edge=new Edge();
            for (String method:new String[]{"onCreate","onDestroy"})
                XposedHelpers.findAndHookMethod("com.android.quickstep.TouchInteractionService",p.classLoader,method,edge);
            Class<?> flags=Class.forName(base+"config.FeatureFlags",true,p.classLoader);
            XposedHelpers.setStaticBooleanField(flags,"ENABLE_TASKBAR_NAVBAR_UNIFICATION",false);
            Log.i("X7URecents","Using ColorOS navigation bar");
            try { AospHome.install(p.classLoader); }
            catch (Throwable e) {Log.w("X7URecents","AOSP home transform unavailable",e);}
            try { EmptyOverview.install(p.classLoader); }
            catch (Throwable e) {Log.w("X7URecents","Empty overview hook unavailable",e);}
            try { TaskCallback.install(p.classLoader); }
            catch (Throwable e) {Log.w("X7URecents","Task callback unavailable",e);}
        } catch(Throwable t) {
            Log.e("X7URecents","Taskbar method unavailable",t);
        }
    }
}
