package de.robv.android.xposed;
import de.robv.android.xposed.callbacks.XCallback;
public abstract class XC_MethodHook extends XCallback {
  public XC_MethodHook() {}
  protected void afterHookedMethod(MethodHookParam p) throws Throwable {}
  public static final class MethodHookParam extends XCallback.Param { public Object thisObject; public Object[] args; public Object getResult() { return null; } }
  public class Unhook {}
}
