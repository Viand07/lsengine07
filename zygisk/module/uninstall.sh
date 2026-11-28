if [ -f /data/adb/modules/zygisk_lsengine/base_path.txt ]; then
  BASE_DIR=$(cat /data/adb/modules/zygisk_lsengine/base_path.txt)
  rm -rf "/data/adb/$BASE_DIR"
fi
rm -rf /data/adb/lspd
