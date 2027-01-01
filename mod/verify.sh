#!/system/bin/sh
P=dev.launcher.expressive.l3
dumpsys activity recents | grep -F "mRecentsComponent=ComponentInfo{$P/com.android.quickstep.RecentsActivity}" || exit 1
if [ "$(getprop sys.user.0.ce_available)" = true ]; then
  dumpsys activity service "$P/com.android.quickstep.TouchInteractionService" | grep -F "homeIntent=" | grep -F "bitpit.launcher/" || exit 1
fi
dumpsys activity services "$P" | grep -F "$P/com.android.quickstep.TouchInteractionService:com.android.systemui" || exit 1
dumpsys input | grep -F "X7U Quickstep Edge" >/dev/null || exit 1
echo "provider bound with gesture edge"
