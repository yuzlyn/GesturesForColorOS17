# Gestures for ColorOS 17

保留 **Niagara Launcher** 作為預設桌面，由 **Expressive Launcher L3** 接管底部上滑、最近任務和卡片切換。左右側滑返回仍由 ColorOS 處理。桌面上滑採用 Android 17 公開的縮放與透明度曲線。

**[下載 v1.4.0](https://github.com/yuzlyn/GesturesForColorOS17/releases/tag/v1.4.0)** · [安裝](#安裝) · [驗證與保留](#驗證與保留) · [還原](#還原)

> [!WARNING]
> 僅在 OPPO Find X7 Ultra **PHY110**、ColorOS **17.0.2.300 CN01** 實測。模組會以系統特權載入第三方 APK，讓它管理最近任務並接收手勢輸入。若元件不相容，可能暫時失去手勢或遇到桌面崩潰。請先備份資料，確認電腦已獲 ADB 授權且能使用 root，再開始安裝。**不要凍結或移除原廠桌面**，系統解鎖仍會呼叫它的服務。

## v1.4.0 更新內容

- 從 Niagara 桌面上滑時，縮放限制在 90% 至 100%，拖動期間不透明度維持在 75% 至 100%。鬆手後沿用當下的不透明度，減少桌面突然消失再出現的情況。
- 返回桌面時延後繪製「最近沒有任何項目」。若停留在多工畫面且確實沒有任務，仍會顯示提示。
- 縮放與透明度參考 [Android 17 Launcher3](https://android.googlesource.com/platform/packages/apps/Launcher3/+/refs/tags/android-17.0.0_r1/quickstep/src/com/android/quickstep/FallbackSwipeHandler.java#97)。鬆手時的透明度銜接是本模組的相容修正。應用返回桌面的彈簧參數未改動，實際效果可能與 Pixel Launcher 不同。

## 安裝前檢查

| 項目 | 已驗證的環境 |
| --- | --- |
| 裝置與 Android | Find X7 Ultra（PHY110），Android 17 / API 37 |
| 韌體增量版本 | `U.464db5a-1ec1815-1ecc294` |
| Root 與框架 | KernelSU 3.3.1、LSPosed 2.2.3，核心支援 OverlayFS |
| 桌面與導航 | 主使用者 0、Niagara（`bitpit.launcher`）、全面屏手勢 |
| 最近任務 | [Expressive Launcher L3 5.3.2 Build 95](https://github.com/denson9874/ExpressiveLauncher/releases/tag/qa-v5.3.2-95) |

在已授權的電腦執行下列命令。前兩行必須分別輸出 `PHY110` 和上表的增量版本。最後一行應包含 `uid=0`。機型或韌體不同請停止安裝，其他 ColorOS 17 機型尚未驗證。

```sh
adb shell getprop ro.product.model
adb shell getprop ro.build.version.incremental
adb shell su -c id
```

## 安裝

首次安裝需要兩個檔案，版本號不同是正常的。請從 [Releases](https://github.com/yuzlyn/GesturesForColorOS17/releases/tag/v1.4.0) 下載，GitHub 自動產生的 Source code 壓縮檔不能刷入。可用同頁的 `SHA256SUMS.txt` 核對檔案。

| 檔案 | 用途 |
| --- | --- |
| [Expressive-ColorOS-1.4.0.apk](https://github.com/yuzlyn/GesturesForColorOS17/releases/download/v1.4.0/Expressive-ColorOS-1.4.0.apk) | LSPosed 相容模組。處理底部觸控、重複導航列，以及 ColorOS 的任務切換通知。 |
| [X7U-Recents-1.0.0.zip](https://github.com/yuzlyn/GesturesForColorOS17/releases/download/v1.4.0/X7U-Recents-1.0.0.zip) | KernelSU 模組。內含官方簽章的 Expressive APK，開機時掛載並指定最近任務提供者。 |

1. 將 Niagara 設為預設主畫面，開啟全面屏手勢。保留原廠桌面，停用其他會替換 Quickstep 的模組。若已自行安裝不同版本的 Expressive，請先備份其資料並處理版本衝突。
2. 安裝相容 APK，在 LSPosed 啟用 **Expressive 手勢相容修復**。作用域只勾 **Expressive Launcher L3**（`dev.launcher.expressive.l3`）。不要勾 Niagara、系統框架或系統介面。
3. 若作用域中還沒有 Expressive，可先安裝[相同 Build 95 的官方 APK](https://github.com/denson9874/ExpressiveLauncher/releases/download/qa-v5.3.2-95/ExpressiveLauncherL3.5.3.2.expressive.release.apk)，再回 LSPosed 勾選。保持 Niagara 為預設桌面。這個預先安裝順序尚未在全新環境實測。
4. 在 KernelSU 的「模組」頁選擇「從本機安裝」，刷入上表的 ZIP，成功後重新啟動。解鎖後檢查 LSPosed 的作用域仍然正確。
5. 先完成下方測試，再決定是否保留。若手勢失效或 Expressive 反覆崩潰，直接按[還原](#還原)處理。

**從相容模組 1.2.0 或 1.3.x 升級**時，若已使用本專案的 KernelSU 1.0.0 且已確認保留，只需覆蓋安裝相容 APK，檢查作用域並重啟。不需要另裝 QuickSwitch。

## 驗證與保留

先開啟「設定」，再開啟「計算機」。從螢幕底部上滑停住，橫滑到「設定」卡片，點一下應直接進入設定。再快速上滑，應回到 Niagara。最後測試鎖屏和解鎖。

在電腦執行以下命令，確認系統已綁定 Expressive、預設桌面仍是 Niagara，且底部觸控區已建立。

```sh
adb shell "su -c 'cd /data/adb/modules/x7u_recents && sh verify.sh'"
```

看到 `provider bound with gesture edge` 且手動測試通過後，執行以下命令保留設定。

```sh
adb shell "su -c 'cd /data/adb/modules/x7u_recents && sh verify.sh && touch accepted && rm -f pending'"
```

第一次預設只試用一次。若未確認保留，下一次重啟會略過掛載並停用此模組。確認後，每次開機仍會檢查服務和觸控區；若檢查失敗，下一次重啟會回退。這項檢查不能代替手動測試，也不能保證所有開機故障都能自動復原。

## 還原

**先停用 KernelSU 模組，再移除 LSPosed 相容模組。** 只關閉 LSPosed 可能讓 Expressive 嘗試建立第二條導航列並崩潰。

1. 在 KernelSU 停用「ColorOS 17 第三方最近任務」並重新啟動。若手勢失效，可用已授權的電腦執行下列命令。第一行可暫時返回主畫面。
   ```sh
   adb shell input keyevent HOME
   adb shell "su -c 'ksud module disable x7u_recents'"
   adb reboot
   ```
2. 開機後執行 `adb shell cmd overlay lookup android android:string/config_recentsComponentName`。原廠值應為 `com.android.launcher/com.android.quickstep.RecentsActivity`。
3. 確認原廠手勢恢復後，再停用並解除安裝「Expressive 手勢相容修復」。如曾手動安裝 Expressive，可自行決定是否移除。

## 已知限制

- 底部 12 dp 由相容模組接收觸控，可能影響貼邊按鈕。橫屏、分割畫面、遊戲及多使用者尚未完整測試。
- 只轉送單一主畫面或一般應用的目標。v1.3.0 實機測試中，設定與計算機連續切換 5 次均單點成功。其他應用與多目標轉場仍需驗證。
- 請勿自行更新 Expressive 或繞過韌體檢查。更新系統前先還原。若回報問題，請附機型、韌體、兩個模組版本、重現步驟及經過遮蔽的 `adb logcat -d -s X7URecents` 輸出，避免公開完整手機日誌。

## 從原始碼建置

使用 Windows、Python 3.10+、JDK 17、Android SDK Platform 35 和 37.0、Build Tools 35.0.0。設定 `ANDROID_HOME`，確保 `java`、`javac`、`keytool` 和 `curl.exe` 可從命令列執行。

```powershell
python compat/build.py
python build.py
```

第一步下載並核對 Xposed API 82，產生 `compat/Expressive-ColorOS-1.4.0.apk`。第二步核對官方 Expressive APK 的 SHA-256 與簽章，建置資源覆蓋並產生 `X7U-Recents-1.0.0.zip`。兩個腳本使用本機 Android debug 金鑰。自行建置的相容 APK 若簽章不同，不能直接覆蓋發布版。

## 來源與授權

本專案的相容程式碼採用 [GPL v3](LICENSE)。資源覆蓋方式參考 [QuickSwitch 的 KernelSU 分支](https://github.com/4osme/QuickSwitch)。隨 ZIP 提供的 [Expressive Launcher](https://github.com/denson9874/ExpressiveLauncher/tree/qa-v5.3.2-95) 保留原始簽章，相容模組在執行時調整桌面上滑和空白提示的顯示時機，沿用其[返回動畫的彈簧設定](https://github.com/denson9874/ExpressiveLauncher/blob/qa-v5.3.2-95/quickstep/src/com/android/quickstep/FallbackSwipeHandler.java)與[多工卡片動畫](https://github.com/denson9874/ExpressiveLauncher/blob/qa-v5.3.2-95/quickstep/src/com/android/quickstep/views/RecentsView.java)。第三方元件依[各自的授權](notices/Expressive-THIRD_PARTY_NOTICES.md)使用。
