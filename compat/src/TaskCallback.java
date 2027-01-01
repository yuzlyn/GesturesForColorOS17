package local.x7u.recentscompat;

import android.os.*;
import android.util.Log;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import java.lang.reflect.Method;

final class TaskCallback extends XC_MethodHook {
    private static final String RUNNER="com.android.wm.shell.recents.IRecentsAnimationRunner";
    private final Parcelable.Creator<?> creator;
    private final Method appeared, asInterface, finish, activityType;
    private final java.lang.reflect.Field config;
    private boolean loggedHome, loggedApp;

    static void install(ClassLoader loader) throws Exception {
        if (!"U.464db5a-1ec1815-1ecc294".equals(Build.VERSION.INCREMENTAL)) return;
        Class<?> stub=loader.loadClass("com.android.quickstep.SystemUiProxy$RecentsAnimationListenerStub");
        XposedHelpers.findAndHookMethod(stub,"onTransact",int.class,Parcel.class,Parcel.class,int.class,
                new TaskCallback(loader,stub));
    }
    private TaskCallback(ClassLoader loader,Class<?> stub) throws Exception {
        Class<?> target=loader.loadClass("android.view.RemoteAnimationTarget");
        creator=(Parcelable.Creator<?>)target.getField("CREATOR").get(null);
        config=target.getField("windowConfiguration");
        activityType=config.getType().getMethod("getActivityType");
        appeared=stub.getDeclaredMethod("onTasksAppeared",java.lang.reflect.Array.newInstance(target,0).getClass(),
                loader.loadClass("android.window.TransitionInfo"));
        appeared.setAccessible(true);
        String cb="android.window.IRemoteTransitionFinishedCallback";
        asInterface=loader.loadClass(cb+"$Stub").getMethod("asInterface",IBinder.class);
        finish=loader.loadClass(cb).getMethod("onTransitionFinished",
                loader.loadClass("android.window.WindowContainerTransaction"),
                loader.loadClass("android.view.SurfaceControl$Transaction"));
    }
    @Override protected void beforeHookedMethod(MethodHookParam p) {
        if ((Integer)p.args[0]!=6 || ((Integer)p.args[3]&IBinder.FLAG_ONEWAY)==0) return;
        Parcel data=(Parcel)p.args[1];
        int pos=data.dataPosition();
        try {
            data.enforceInterface(RUNNER);
            Object[] targets=data.createTypedArray(creator);
            IBinder token=data.readStrongBinder();
            if(data.dataAvail()!=0 || targets==null || targets.length!=1 || targets[0]==null) return;
            int kind=(Integer)activityType.invoke(config.get(targets[0]));
            if(kind!=1 && kind!=2) return; // Single standard app or Home only.
            Object callback=token==null?null:asInterface.invoke(null,token);
            // ColorOS supplies a finish callback instead of TransitionInfo for transaction 6.
            appeared.invoke(p.thisObject,targets,null);
            p.setResult(true);
            if(kind==1 && !loggedApp){Log.i("X7URecents","App target delivered");loggedApp=true;}
            if(kind==2 && !loggedHome){Log.i("X7URecents","Home target delivered");loggedHome=true;}
            if(callback!=null) finish.invoke(callback,null,null);
        } catch(Exception e) {
            Log.w("X7URecents","Cannot deliver ColorOS task target",e);
        } finally {data.setDataPosition(pos);}
    }
}
