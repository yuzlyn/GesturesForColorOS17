[ "$KSU" = true ] || [ "$KSU" = 1 ] || abort "Requires KernelSU"
[ "$(getprop ro.product.model)" = PHY110 ] || abort "Unexpected model"
[ "$(getprop ro.build.version.incremental)" = U.464db5a-1ec1815-1ecc294 ] || abort "Unexpected firmware"
set_perm_recursive "$MODPATH" 0 0 0755 0644
for f in post-fs-data.sh service.sh verify.sh; do set_perm "$MODPATH/$f" 0 0 0755; done
