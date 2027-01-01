#!/system/bin/sh
cd "${0%/*}" || exit 1
exec >> trial.log 2>&1
[ -f pending ] || exit 0
for n in $(seq 1 120); do
  [ "$(getprop sys.boot_completed)" = 1 ] && break
  sleep 2
done
[ "$(getprop sys.boot_completed)" = 1 ] || exit 1
for n in $(seq 1 24); do
  sleep 5
  if sh ./verify.sh; then
    [ -f accepted ] && rm -f pending
    exit 0
  fi
done
echo "no verified gesture edge, stock on next boot"
