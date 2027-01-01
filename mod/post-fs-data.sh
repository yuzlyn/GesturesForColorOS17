#!/system/bin/sh
umask 022
MODDIR=${0%/*}
cd "$MODDIR" || exit 1
umask 022
MODDIR=$(pwd)
exec >> "$MODDIR/trial.log" 2>&1
echo "boot $(cat /proc/sys/kernel/random/boot_id)"
[ "$(getprop ro.product.model)" = PHY110 ] && [ "$(getprop ro.build.version.incremental)" = U.464db5a-1ec1815-1ecc294 ] || exit 1
# Pending survives failed boot. Only a verified installation can re-arm.
[ ! -e pending ] || { echo "restore stock"; touch disable; exit 0; }
touch pending || exit 1
L=$MODDIR/stage
mkdir -p "$L" || exit 1
/system/bin/mount -t tmpfs -o size=32m,mode=0755 tmpfs "$L" || exit 1
trap '/system/bin/umount "$L"' EXIT
cp -R "$MODDIR/layer/." "$L/" || exit 1
for d in apps permissions sysconfig overlay; do
  label=u:object_r:system_file:s0
  [ "$d" != overlay ] || label=u:object_r:vendor_overlay_file:s0
  chcon -R "$label" "$L/$d" || exit 1
done
[ -s "$L/apps/X7UExpressive/Expressive.apk" ] && [ -s "$L/overlay/X7URecents.apk" ] || exit 1
done_dirs=
layer() {
  if ! /system/bin/mount -t overlay -o "ro,lowerdir=$L/$1:$2" overlay "$2"; then
    for m in $done_dirs; do /system/bin/umount "$m"; done
    echo "mount failed $2"; exit 1
  fi
  done_dirs="$2 $done_dirs"
}
layer permissions /system/etc/permissions
layer sysconfig /system/etc/sysconfig
layer apps /system/priv-app
layer overlay /product/overlay
ls -Z /system/priv-app/X7UExpressive/Expressive.apk /product/overlay/X7URecents.apk
echo "mounted"
