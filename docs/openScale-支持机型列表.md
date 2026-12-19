## Scale support overview

<!--
  GENERATED FILE — do not edit the table by hand.
  Produced by ScaleCatalogTest from the handler registry (ScaleFactory.createHandlers).
  CI regenerates it on every push to master; edits made here are overwritten.
  To change a row, change the handler's supportFor(); to change a remark or the
  photo gallery, edit android_app/app/src/test/resources/scale_catalog_remarks.txt
  or scale_catalog_gallery.md. To render it locally:
    SCALE_CATALOG_OUT=<wiki>/Supported-scales-in-openScale.md ./gradlew testDebugUnitTest --tests '*ScaleCatalogTest'
-->

> [!IMPORTANT]
> - I do **not own** every scale.
> - openScale is an **open-source, community-driven project**.
> - Some scales may be **incompatible**, and I cannot guarantee that all features will work.
> - Please understand that this project is maintained **voluntarily**, and there is **no official warranty or support**.
> - Users should have **realistic expectations**: not every scale will work perfectly, and encountering issues is normal.
> - Bluetooth protocols can **change at any time**, and some cheap scales are **poorly implemented by the manufacturer**.
> - openScale relies on user contributions. If you can help test scales, improve support, or fix issues, **pull requests are very welcome**.

> [!NOTE]
> If you want to help support your Bluetooth scale, please read [How to support a new scale](How-to-support-a-new-scale) for further information.

| Scale | Handler | Connection | Body metrics | History data | Live weight | Time sync | User sync | Unit config | Battery | Remarks |
|---|---|---|---|---|---|---|---|---|---|---|
| 1BODY CONNECT | [BodyConnectHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/BodyConnectHandler.kt) | BLE GATT | &#10003; | &#10003; | n/a | &#10003; | &#10003; | n/a | n/a | - |
| 1byone (classic) | [OneByoneHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/OneByoneHandler.kt) | BLE GATT | &#10003; | &#10003; | &#10003; | &#10003; | n/a | &#10003; | n/a | - |
| 1byone (new) | [OneByoneNewHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/OneByoneNewHandler.kt) | BLE GATT | &#10003; | &#10003; | &#10003; | n/a | n/a | &#10003; | n/a | - |
| 1X-LINE | [BodyConnectHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/BodyConnectHandler.kt) | BLE GATT | &#10003; | &#10003; | n/a | &#10003; | &#10003; | n/a | n/a | - |
| A&D UC-352BLE | [PlainSigScaleHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/PlainSigScaleHandler.kt) | BLE GATT | n/a | n/a | n/a | &#10003; | &#10003; | n/a | &#10003; | - |
| AAA-series Broadcast Scale | [AAAxHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/AAAxHandler.kt) | BLE Broadcast | n/a | n/a | &#10003; | n/a | n/a | n/a | n/a | No pairing needed: the Icomon/Fitdays "AAA" boards only broadcast. Weight only; the impedance frame is not decoded. Newer boards (e.g. "AAA07A", Posture FG220LB) are recognised by their advertisement, not just by name. |
| Active Era BF-06 | [ActiveEraBF06Handler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/ActiveEraBF06Handler.kt) | BLE GATT | &#10003; | &#10003; | &#10003; | &#10003; | n/a | n/a | n/a | - |
| AFU-BH-TZ-B1 | [AfuB1Handler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/AfuB1Handler.kt) | BLE GATT | &#10003; | &#10003; | &#10003; | &#10003; | &#10003; | n/a | n/a | - |
| AFU-WL-TZ-A1 | [AfuA1Handler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/AfuA1Handler.kt) | BLE GATT | n/a | n/a | &#10003; | &#10003; | n/a | n/a | n/a | Stay barefoot on the scale until the measurement completes; stepping off before the impedance frame arrives saves weight only. |
| AiLink Body Fat Scale | [AiLinkBroadcastHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/AiLinkBroadcastHandler.kt) | BLE Broadcast | &#10003; | n/a | &#10003; | n/a | n/a | n/a | n/a | Non-connectable: the whole measurement is TEA-encrypted inside the advertisement, so no pairing is needed and the vendor "AiLink" app can be removed. Covers the AiLink/eLink broadcast family (advertises service 0xF0A0, often named "EL1") |
| ALPHA Smart Scale PRO 3 | [TaylorBIAHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/TaylorBIAHandler.kt) | BLE GATT | &#10003; | &#10003; | &#10003; | &#10003; | &#10003; | n/a | n/a | - |
| Belter / Ebelter Body Fat-B2 (EF-916B4) | [EbelterBodyFatB2Handler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/EbelterBodyFatB2Handler.kt) | BLE GATT | &#10003; | n/a | &#10003; | n/a | n/a | n/a | n/a | - |
| Beurer BF1000 | [StandardBeurerSanitasHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/StandardBeurerSanitasHandler.kt) | BLE GATT | &#10003; | n/a | &#10003; | &#10003; | &#10003; | n/a | &#10003; | - |
| Beurer BF105/720 | [StandardBeurerSanitasHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/StandardBeurerSanitasHandler.kt) | BLE GATT | &#10003; | n/a | &#10003; | &#10003; | &#10003; | n/a | &#10003; | - |
| Beurer BF450 | [BeurerBF450Handler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/BeurerBF450Handler.kt) | BLE GATT | &#10003; | &#10003; | &#10003; | o | o | o | o | - |
| Beurer BF500 | [StandardBeurerSanitasHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/StandardBeurerSanitasHandler.kt) | BLE GATT | &#10003; | &#10003; | &#10003; | &#10003; | &#10003; | n/a | &#10003; | - |
| Beurer BF600 | [StandardBeurerSanitasHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/StandardBeurerSanitasHandler.kt) | BLE GATT | &#10003; | n/a | &#10003; | &#10003; | &#10003; | n/a | &#10003; | - |
| Beurer BF700/800 / Runtastic Libra | [BeurerSanitasHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/BeurerSanitasHandler.kt) | BLE GATT | &#10003; | &#10003; | &#10003; | &#10003; | &#10003; | &#10003; | &#10003; | - |
| Beurer BF710 | [BeurerSanitasHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/BeurerSanitasHandler.kt) | BLE GATT | &#10003; | &#10003; | &#10003; | &#10003; | &#10003; | &#10003; | &#10003; | - |
| Beurer BF915 | [SanitasSbf72Handler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/SanitasSbf72Handler.kt) | BLE GATT | &#10003; | n/a | n/a | &#10003; | &#10003; | n/a | &#10003; | - |
| Beurer BF950 | [StandardBeurerSanitasHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/StandardBeurerSanitasHandler.kt) | BLE GATT | &#10003; | n/a | &#10003; | &#10003; | &#10003; | n/a | &#10003; | - |
| Body Pod 2 | [BodyPod2Handler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/BodyPod2Handler.kt) | BLE GATT | o | n/a | &#10003; | n/a | &#10003; | n/a | n/a | - |
| Chipsea-BLE | [ChipseaBleHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/ChipseaBleHandler.kt) | BLE GATT | &#10003; | n/a | &#10003; | &#10003; | &#10003; | n/a | n/a | Chipsea GATT body-fat scale (service 0xFFF0, vendor app "OKOK International") — not the broadcast OKOK protocol |
| Cult Smart Scale Pro | [CultSmartScaleProHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/CultSmartScaleProHandler.kt) | BLE GATT | &#10003; | n/a | &#10003; | n/a | n/a | n/a | o | - |
| Custom openScale | [CustomOpenScaleHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/CustomOpenScaleHandler.kt) | BLE GATT | &#10003; | &#10003; | &#10003; | &#10003; | n/a | n/a | n/a | See [here](Custom-Bluetooth-Scale) for a tutorial |
| Digoo DG-SO38H (Mengii) | [DigooDGSO38HHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/DigooDGSO38HHandler.kt) | BLE GATT | &#10003; | n/a | &#10003; | n/a | &#10003; | &#10003; | n/a | Initialisation process needs to be reverse engineered. Currently you have to use the vendor's app once to initialise the scale. |
| Dr. Trust SSW526 | [TaylorBIAHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/TaylorBIAHandler.kt) | BLE GATT | &#10003; | n/a | &#10003; | &#10003; | &#10003; | n/a | n/a | Body composition is computed by openScale from the measured impedance with standard BIA formulas, so it differs from the Dr Trust 360 app's (closed) figures; weight, BMI and impedance match. See [#1257](https://github.com/oliexdev/openScale/issues/1257) |
| Dr. Trust SSW532 | [DrTrustSSW532Handler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/DrTrustSSW532Handler.kt) | BLE GATT | &#10003; | n/a | &#10003; | n/a | &#10003; | n/a | n/a | - |
| EEBBL Body Fat Scale (P1) - 8-electrode | [EEBBLHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/EEBBLHandler.kt) | BLE GATT | o | n/a | &#10003; | &#10003; | &#10003; | &#10003; | n/a | - |
| ES-CS20M / ES-32MD | [ESCS20MHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/ESCS20MHandler.kt) | BLE GATT | &#10003; | n/a | &#10003; | n/a | n/a | n/a | n/a | Uses the Trisa Body Analyze body measurement library until the original [QN scale library](https://github.com/oliexdev/openScale/issues/373) is fully reverse engineered |
| Etekcity Fit 8S | [EtekcityFit8SHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/EtekcityFit8SHandler.kt) | BLE Broadcast | &#10003; | n/a | &#10003; | n/a | n/a | n/a | n/a | - |
| Etekcity Smart Fitness Scale | [EtekcityESF551Handler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/EtekcityESF551Handler.kt) | BLE GATT | &#10003; | n/a | &#10003; | n/a | n/a | &#10003; | n/a | - |
| Eufy A1 | [OneByoneHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/OneByoneHandler.kt) | BLE GATT | &#10003; | &#10003; | &#10003; | &#10003; | n/a | &#10003; | n/a | - |
| Eufy C1 | [OneByoneHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/OneByoneHandler.kt) | BLE GATT | &#10003; | &#10003; | &#10003; | &#10003; | n/a | &#10003; | n/a | - |
| Eufy C20 (T9130) | [EufyC20Handler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/EufyC20Handler.kt) | BLE Broadcast | &#10003; | o | &#10003; | n/a | n/a | n/a | n/a | - |
| Eufy P1 | [OneByoneHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/OneByoneHandler.kt) | BLE GATT | &#10003; | &#10003; | &#10003; | &#10003; | n/a | &#10003; | n/a | - |
| Eufy Smart Scale P2/P2 Pro | [EufyP2Handler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/EufyP2Handler.kt) | BLE GATT | &#10003; | n/a | &#10003; | n/a | n/a | n/a | n/a | - |
| Excelvan CF36xBLE | [ExcelvanCF36xHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/ExcelvanCF36xHandler.kt) | BLE GATT | &#10003; | n/a | &#10003; | n/a | &#10003; | &#10003; | n/a | - |
| Exingtech Y1 (VScale) | [ExingtechY1Handler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/ExingtechY1Handler.kt) | BLE GATT | &#10003; | n/a | n/a | n/a | &#10003; | n/a | n/a | - |
| Fitdays FG2202WB | [RunstarR6Handler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/RunstarR6Handler.kt) | BLE GATT | &#10003; | &#10003; | &#10003; | n/a | n/a | n/a | n/a | Body composition needs the handlebar held during the weigh-in; with feet only the scale measures no impedance |
| FitTrack Dara 2.0 | [FitTrackDaraHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/FitTrackDaraHandler.kt) | BLE GATT | &#10003; | n/a | &#10003; | o | o | o | n/a | - |
| Healthkeep Smart Scale | [HealthKeep280Handler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/HealthKeep280Handler.kt) | BLE GATT | &#10003; | n/a | &#10003; | n/a | n/a | n/a | n/a | - |
| Hesley (YunChen) | [HesleyHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/HesleyHandler.kt) | BLE GATT | &#10003; | n/a | n/a | n/a | n/a | n/a | n/a | - |
| Hoffen BBS-8107 | [HoffenBbs8107Handler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/HoffenBbs8107Handler.kt) | BLE GATT | &#10003; | n/a | n/a | n/a | &#10003; | &#10003; | n/a | - |
| Hoffen HO-36 | [RunstarR6Handler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/RunstarR6Handler.kt) | BLE GATT | &#10003; | &#10003; | &#10003; | n/a | n/a | n/a | n/a | - |
| HONOR Scale 2 | [HuaweiHagridWspHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/HuaweiHagridWspHandler.kt) | BLE GATT | &#10003; | &#10003; | &#10003; | &#10003; | o | o | n/a | The scale only answers after a Huawei Hagrid handshake, so CAK, C1 and C2 (32 hex characters each) have to be entered in the device settings first |
| Honor Smart Scale (CH100S) | [HuaweiCH100SHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/HuaweiCH100SHandler.kt) | BLE GATT | &#10003; | &#10003; | n/a | &#10003; | &#10003; | n/a | n/a | - |
| Huawei AH100 | [HuaweiAhCh100Handler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/HuaweiAhCh100Handler.kt) | BLE GATT | &#10003; | o | n/a | &#10003; | &#10003; | n/a | n/a | - |
| Huawei CH100 | [HuaweiAhCh100Handler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/HuaweiAhCh100Handler.kt) | BLE GATT | &#10003; | o | n/a | &#10003; | &#10003; | n/a | n/a | - |
| HUAWEI Scale 2 Pro | [HuaweiHagridWspHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/HuaweiHagridWspHandler.kt) | BLE GATT | &#10003; | &#10003; | &#10003; | &#10003; | o | o | n/a | The scale only answers after a Huawei Hagrid handshake, so CAK, C1 and C2 (32 hex characters each) have to be entered in the device settings first |
| HUAWEI Scale 3 | [HuaweiHagridWspHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/HuaweiHagridWspHandler.kt) | BLE GATT | &#10003; | &#10003; | &#10003; | &#10003; | o | o | n/a | The scale only answers after a Huawei Hagrid handshake, so CAK, C1 and C2 (32 hex characters each) have to be entered in the device settings first |
| HUAWEI Scale 3 Pro | [HuaweiHagridWspHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/HuaweiHagridWspHandler.kt) | BLE GATT | &#10003; | &#10003; | &#10003; | &#10003; | o | o | n/a | The scale only answers after a Huawei Hagrid handshake, so CAK, C1 and C2 (32 hex characters each) have to be entered in the device settings first |
| Huawei/Honor WSP Scale | [HuaweiHagridWspHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/HuaweiHagridWspHandler.kt) | BLE GATT | &#10003; | &#10003; | &#10003; | &#10003; | o | o | n/a | The scale only answers after a Huawei Hagrid handshake, so CAK, C1 and C2 (32 hex characters each) have to be entered in the device settings first |
| Hume Health Dara 2.0 | [HumeDara2Handler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/HumeDara2Handler.kt) | BLE GATT | &#10003; | n/a | &#10003; | n/a | &#10003; | &#10003; | n/a | - |
| IFIT | [SinocareHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/SinocareHandler.kt) | BLE Broadcast | n/a | n/a | n/a | n/a | n/a | n/a | n/a | - |
| iHealth HS2S | [IHealthHs2sHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/IHealthHs2sHandler.kt) | BLE GATT | &#10003; | &#10003; | &#10003; | &#10003; | &#10003; | n/a | n/a | Untested on hardware, see [#853](https://github.com/oliexdev/openScale/issues/853) |
| iHealth HS2S Pro | [IHealthHs2sHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/IHealthHs2sHandler.kt) | BLE GATT | &#10003; | &#10003; | &#10003; | &#10003; | &#10003; | n/a | n/a | Untested on hardware, see [#853](https://github.com/oliexdev/openScale/issues/853) |
| iHealth HS3 | [IHealthHS3Handler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/IHealthHS3Handler.kt) | Classic SPP | n/a | n/a | &#10003; | n/a | n/a | n/a | n/a | - |
| Inlife | [InlifeHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/InlifeHandler.kt) | BLE GATT | &#10003; | n/a | &#10003; | n/a | &#10003; | n/a | n/a | - |
| Keep S3 | [KeepS3Handler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/KeepS3Handler.kt) | BLE GATT | &#10003; | n/a | &#10003; | &#10003; | &#10003; | &#10003; | o | - |
| Lescale F4P | [RunstarR6Handler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/RunstarR6Handler.kt) | BLE GATT | &#10003; | &#10003; | &#10003; | n/a | n/a | n/a | n/a | - |
| Medisana BS430 | [MedisanaBs44xHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/MedisanaBs44xHandler.kt) | BLE GATT | &#10003; | n/a | &#10003; | &#10003; | n/a | n/a | n/a | - |
| Medisana BS444/BS440 | [MedisanaBs44xHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/MedisanaBs44xHandler.kt) | BLE GATT | &#10003; | n/a | &#10003; | &#10003; | n/a | n/a | n/a | - |
| Medisana BS44x | [MedisanaBs44xHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/MedisanaBs44xHandler.kt) | BLE GATT | &#10003; | n/a | &#10003; | &#10003; | n/a | n/a | n/a | - |
| Meditive Smart Scale UIP-50 | [TaylorBIAHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/TaylorBIAHandler.kt) | BLE GATT | &#10003; | &#10003; | &#10003; | &#10003; | &#10003; | n/a | n/a | - |
| OKOK C0 | [OkOkHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/OkOkHandler.kt) | BLE Broadcast | n/a | n/a | &#10003; | n/a | n/a | n/a | n/a | - |
| OKOK V11 | [OkOkHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/OkOkHandler.kt) | BLE Broadcast | n/a | n/a | &#10003; | n/a | n/a | n/a | n/a | - |
| OKOK V20 | [OkOkHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/OkOkHandler.kt) | BLE Broadcast | o | n/a | &#10003; | n/a | n/a | n/a | n/a | - |
| OKOK VF0 | [OkOkHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/OkOkHandler.kt) | BLE Broadcast | n/a | n/a | &#10003; | n/a | n/a | n/a | n/a | - |
| Omron BCM-500 | [OmronWlcHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/OmronWlcHandler.kt) | BLE GATT | &#10003; | &#10003; | n/a | n/a | n/a | n/a | n/a | - |
| Omron HBF-222T | [OmronWlcHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/OmronWlcHandler.kt) | BLE GATT | &#10003; | &#10003; | n/a | n/a | n/a | n/a | n/a | - |
| Omron HBF-227T | [OmronWlcHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/OmronWlcHandler.kt) | BLE GATT | &#10003; | &#10003; | n/a | n/a | n/a | n/a | n/a | - |
| Omron HBF-228T | [OmronWlcHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/OmronWlcHandler.kt) | BLE GATT | &#10003; | &#10003; | n/a | n/a | n/a | n/a | n/a | - |
| Omron HBF-230T | [OmronWlcHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/OmronWlcHandler.kt) | BLE GATT | &#10003; | &#10003; | n/a | n/a | n/a | n/a | n/a | - |
| Omron HBF-702T | [OmronWlcHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/OmronWlcHandler.kt) | BLE GATT | &#10003; | &#10003; | n/a | n/a | n/a | n/a | n/a | - |
| Omron KRD-703T | [OmronWlcHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/OmronWlcHandler.kt) | BLE GATT | &#10003; | &#10003; | n/a | n/a | n/a | n/a | n/a | - |
| Omron VIVA | [OmronWlcHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/OmronWlcHandler.kt) | BLE GATT | &#10003; | &#10003; | n/a | n/a | n/a | n/a | n/a | - |
| PICOOC | [PicoocHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/PicoocHandler.kt) | BLE GATT | &#10003; | o | &#10003; | &#10003; | &#10003; | &#10003; | o | Includes Mini Pro (13-byte measurement frames) and S3 Lite V2.0 (16-byte frames). Weight and impedance are recorded; missing body-composition values are estimated by openScale's StandardImpedanceLib. |
| PICOOC Mini Lite | [PicoocBroadcastHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/PicoocBroadcastHandler.kt) | BLE Broadcast | &#10003; | n/a | &#10003; | n/a | n/a | n/a | n/a | Tested with the PICOOC-L broadcast protocol. Weight and impedance are recorded, and the adult Caucasian/White body-composition path is a clean-room port of the PICOOC 4.3.0 ARM64 implementation. |
| ProfiCare PC-PW 3008 BT | [HoffenBbs8107Handler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/HoffenBbs8107Handler.kt) | BLE GATT | &#10003; | n/a | n/a | n/a | &#10003; | &#10003; | n/a | Same Chipsea "WeChat scale" firmware as the Hoffen BBS-8107, so it is driven by the same handler |
| Qardio QardioBase / QardioBase 2 | [QardioBaseHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/QardioBaseHandler.kt) | BLE GATT | &#10003; | n/a | n/a | &#10003; | &#10003; | &#10003; | &#10003; | Works without the defunct Qardio cloud. openScale stores each app user as a profile on the scale (several phones can share one scale; names are shown lowercase, max 6 characters). Body composition (fat, water, skeletal muscle, bone) is the scale's own and needs a recognised profile; lean body mass and BMI come from openScale. The QardioBase 2 identifies who is on it and learns from the first 1-3 weigh-ins; weigh-ins it assigns to someone else or to guest are not saved (guest saving can be enabled). The scale cannot delete a single user; use the reset in the device settings. Wi-Fi upload, goal and display modes are not used. QardioBase X is a different device and is not supported. |
| QN Scale | [QNHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/QNHandler.kt) | BLE GATT | &#10003; | n/a | &#10003; | &#10003; | n/a | n/a | n/a | - |
| QN Scale (Broadcast) | [QNHandlerBroadcast](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/QNHandlerBroadcast.kt) | BLE Broadcast | n/a | n/a | &#10003; | n/a | n/a | n/a | n/a | No pairing needed. Tested with the FITINDEX FT-26R-W, which reports weight only (no body composition — these units have no electrodes). Stay on the scale until the display stops changing, around six seconds; it only reports a reading once it settles, so stepping off earlier records nothing. |
| Realme Smart Scale | [RealmeSmartScaleHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/RealmeSmartScaleHandler.kt) | BLE GATT | &#10003; | &#10003; | &#10003; | n/a | n/a | n/a | n/a | - |
| REDMOND RS-73S | [RedmondSkybalanceHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/RedmondSkybalanceHandler.kt) | BLE GATT | n/a | o | &#10003; | o | n/a | n/a | n/a | - |
| REDMOND RS-744S | [RedmondSkybalanceHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/RedmondSkybalanceHandler.kt) | BLE GATT | n/a | o | &#10003; | o | n/a | n/a | n/a | - |
| REDMOND RS-745S | [RedmondSkybalanceHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/RedmondSkybalanceHandler.kt) | BLE GATT | n/a | o | &#10003; | o | n/a | n/a | n/a | - |
| REDMOND RS-762S | [RedmondSkybalanceHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/RedmondSkybalanceHandler.kt) | BLE GATT | n/a | o | &#10003; | o | n/a | n/a | n/a | - |
| REDMOND RS-773S | [RedmondSkybalanceHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/RedmondSkybalanceHandler.kt) | BLE GATT | n/a | o | &#10003; | o | n/a | n/a | n/a | - |
| REDMOND RS-78S | [RedmondSkybalanceHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/RedmondSkybalanceHandler.kt) | BLE GATT | n/a | o | &#10003; | o | n/a | n/a | n/a | - |
| Relaxmedic | [RelaxmedicHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/RelaxmedicHandler.kt) | BLE GATT | &#10003; | n/a | &#10003; | n/a | &#10003; | n/a | n/a | - |
| RENPHO Elis Solar (R-A012) | [RenphoES26BBHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/RenphoES26BBHandler.kt) | BLE GATT | &#10003; | &#10003; | &#10003; | n/a | n/a | n/a | n/a | - |
| RENPHO Elis Solar (R-A020) | [RenphoES26BBHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/RenphoES26BBHandler.kt) | BLE GATT | &#10003; | &#10003; | &#10003; | n/a | n/a | n/a | n/a | - |
| RENPHO ES-26BB-B | [RenphoES26BBHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/RenphoES26BBHandler.kt) | BLE GATT | &#10003; | &#10003; | &#10003; | n/a | n/a | n/a | n/a | - |
| RENPHO ES-WBE28 | [RenphoHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/RenphoHandler.kt) | BLE GATT | o | n/a | n/a | &#10003; | &#10003; | n/a | n/a | - |
| RENPHO ES-WBE28 (QN-Scale) | [RenphoHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/RenphoHandler.kt) | BLE GATT | o | n/a | n/a | n/a | n/a | n/a | n/a | - |
| RENPHO Scale (QN) | [QNHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/QNHandler.kt) | BLE GATT | &#10003; | n/a | &#10003; | &#10003; | n/a | n/a | n/a | - |
| Robi S9 | [RobiS9Handler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/RobiS9Handler.kt) | BLE GATT | n/a | n/a | &#10003; | n/a | n/a | n/a | n/a | - |
| Runstar R5 | [RunstarR5Handler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/RunstarR5Handler.kt) | BLE GATT | o | n/a | &#10003; | &#10003; | &#10003; | &#10003; | n/a | - |
| Runstar R6 | [RunstarR6Handler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/RunstarR6Handler.kt) | BLE GATT | &#10003; | &#10003; | &#10003; | n/a | n/a | n/a | n/a | - |
| RyFit (云悦) Smart Scale | [RyFitHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/RyFitHandler.kt) | BLE GATT | &#10003; | n/a | &#10003; | &#10003; | n/a | n/a | n/a | - |
| Sacoma Ultra | [RunstarR6Handler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/RunstarR6Handler.kt) | BLE GATT | &#10003; | &#10003; | &#10003; | n/a | n/a | n/a | n/a | Body composition needs the handlebar held during the weigh-in; with feet only the scale measures no impedance |
| Salente SlimFit | [SalenteSlimFitHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/SalenteSlimFitHandler.kt) | BLE Broadcast | &#10003; | n/a | &#10003; | n/a | n/a | n/a | n/a | - |
| Samsung Smart Scale (GP-BELAD001BP0) | [PlainSigScaleHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/PlainSigScaleHandler.kt) | BLE GATT | n/a | n/a | n/a | &#10003; | &#10003; | n/a | &#10003; | - |
| Sanitas SBF70 / SilverCrest SBF75 / Crane | [BeurerSanitasHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/BeurerSanitasHandler.kt) | BLE GATT | &#10003; | &#10003; | &#10003; | &#10003; | &#10003; | &#10003; | &#10003; | The assigned user name on the scale and in openScale have to be the same, see [FAQ](Frequently-Asked-Questions-(FAQ)#how-do-i-get-the-body-metrics-water-muscle-fat-percentage-on-my-sbf70-scale) |
| Sanitas SBF72 | [SanitasSbf72Handler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/SanitasSbf72Handler.kt) | BLE GATT | &#10003; | n/a | n/a | &#10003; | &#10003; | n/a | &#10003; | - |
| Sanitas SBF73 | [SanitasSbf72Handler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/SanitasSbf72Handler.kt) | BLE GATT | &#10003; | n/a | n/a | &#10003; | &#10003; | n/a | &#10003; | - |
| Scale Up | [ScaleupHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/ScaleupHandler.kt) | BLE Broadcast | n/a | n/a | &#10003; | n/a | n/a | n/a | n/a | - |
| Senssun Fat | [SenssunHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/SenssunHandler.kt) | BLE GATT | &#10003; | n/a | n/a | &#10003; | &#10003; | n/a | n/a | - |
| Sinocare | [SinocareHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/SinocareHandler.kt) | BLE Broadcast | n/a | n/a | n/a | n/a | n/a | n/a | n/a | - |
| Soehnle Scale | [SoehnleHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/SoehnleHandler.kt) | BLE GATT | &#10003; | &#10003; | &#10003; | &#10003; | &#10003; | n/a | &#10003; | - |
| SWAN | [MGBHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/MGBHandler.kt) | BLE GATT | &#10003; | n/a | &#10003; | &#10003; | &#10003; | &#10003; | n/a | - |
| SWAN / Icomon (MGB) | [MGBHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/MGBHandler.kt) | BLE GATT | &#10003; | n/a | &#10003; | &#10003; | &#10003; | &#10003; | n/a | - |
| Taylor 5331891 BIA Scale | [TaylorBIAHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/TaylorBIAHandler.kt) | BLE GATT | &#10003; | n/a | &#10003; | o | o | o | n/a | - |
| Trisa Body Analyze 4.0 | [TrisaBodyAnalyzeHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/TrisaBodyAnalyzeHandler.kt) | BLE GATT | &#10003; | n/a | n/a | &#10003; | n/a | n/a | n/a | See [Trisa Body Analyze](Trisa-Body-Analyze) for the protocol |
| Urikar Aero I | [TaylorBIAHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/TaylorBIAHandler.kt) | BLE GATT | &#10003; | &#10003; | &#10003; | &#10003; | &#10003; | &#10003; | n/a | Sold with the Fitdays app (the label reads "Urikar APP"). The display unit (kg, lb, st) follows the weight unit set in openScale. Body composition needs bare feet on the electrodes; without contact only the weight is recorded. |
| Vitafit VT701 | [VitafitVT701Handler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/VitafitVT701Handler.kt) | BLE GATT | &#10003; | n/a | &#10003; | n/a | n/a | n/a | n/a | - |
| Weight Gurus Smart Scale 0376 | [WeightGurusA3Handler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/WeightGurusA3Handler.kt) | BLE GATT | &#10003; | &#10003; | n/a | &#10003; | &#10003; | n/a | o | - |
| Wyze Scale (WHSCL1) | [IHealthHs2sHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/IHealthHs2sHandler.kt) | BLE GATT | &#10003; | &#10003; | &#10003; | &#10003; | &#10003; | n/a | n/a | Needs the scale's 32-character device key from the Wyze cloud. See [#853](https://github.com/oliexdev/openScale/issues/853) |
| Wyze Scale X | [WyzeScaleXHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/WyzeScaleXHandler.kt) | BLE GATT | &#10003; | &#10003; | &#10003; | &#10003; | &#10003; | &#10003; | o | No Wyze account or key needed. The scale keeps using the weight unit openScale is set to. See [#853](https://github.com/oliexdev/openScale/issues/853) |
| Xiaomi Body Composition Scale S400 | [MiScaleS400Handler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/MiScaleS400Handler.kt) | BLE Broadcast | &#10003; | n/a | &#10003; | n/a | n/a | n/a | n/a | See [#1297](https://github.com/oliexdev/openScale/pull/1297) for more details |
| Xiaomi Body Composition Scale S800 | [XiaomiS800Handler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/XiaomiS800Handler.kt) | BLE Broadcast | o | n/a | n/a | n/a | n/a | n/a | n/a | - |
| Xiaomi Mi Scale v1 | [MiScaleHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/MiScaleHandler.kt) | BLE GATT | n/a | &#10003; | &#10003; | &#10003; | n/a | n/a | n/a | No data on the scale is ever deleted |
| Xiaomi Mi Scale v2 | [MiScaleHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/MiScaleHandler.kt) | BLE GATT | &#10003; | &#10003; | &#10003; | &#10003; | n/a | &#10003; | n/a | - |
| Xiaomi Smart Scale S200 | [XiaomiS800Handler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/XiaomiS800Handler.kt) | BLE Broadcast | n/a | n/a | n/a | n/a | n/a | n/a | n/a | - |
| Yunmai Mini | [YunmaiHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/YunmaiHandler.kt) | BLE GATT | &#10003; | o | n/a | o | o | o | n/a | - |
| Yunmai SE | [YunmaiHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/YunmaiHandler.kt) | BLE GATT | &#10003; | o | n/a | o | o | o | n/a | - |
| Yunmai X | [YunmaiXHandler](https://github.com/oliexdev/openScale/blob/master/android_app/app/src/main/java/com/health/openscale/core/bluetooth/scales/YunmaiXHandler.kt) | BLE Broadcast | &#10003; | n/a | o | n/a | n/a | n/a | n/a | - |

&#10003; : supported in openScale <br>
o : supported by the scale but still needs to be reverse engineered<br>
n/a : not available on the scale

_128 scales, generated from 73 registered handlers._

## Detailed information

_Please select a scale for further information_

<table border="0" align="center">
  <tr>

<th>
<a href="Custom-Bluetooth-Scale">
<img src='../raw/master/docs/custom_scale/parts/scale_hacked_front.JPG' width='270px' alt='image missing' /> </a> <br>
<sub><a href="Custom-Bluetooth-Scale">Custom Bluetooth scale</a></sub>
</th>

<th>
<a href="Xiaomi-Bluetooth-Mi-Scale">
<img src='../raw/master/docs/scales/miscale.jpg' width='200px' alt='image missing' /> </a> <br>
<sub><a href="Xiaomi-Bluetooth-Mi-Scale">Xiaomi Mi scale v1</a></sub>
</th>

  </tr>

  <tr>

<th>
<a href="Medisana-BS444">
<img src='../raw/master/docs/scales/medisana_bs444.jpg' width='250px' alt='image missing' /> </a> <br>
<sub><a href="Medisana-BS444">Medisana BS444 scale</a></sub>
</th>

<th>
<a href="Beurer-Sanitas">
<img src='../raw/master/docs/scales/sanitas_sbf70.jpg' width='280px' alt='image missing' /></a> <br>
<sub><a href="Beurer-Sanitas">Sanitas SBF70</a></sub>
</th>

  </tr>

  <tr>

<th>
<img src='../raw/master/docs/scales/Digoo%20DG-S038H.jpeg' width='250px' alt='image missing' /> <br>
<sub>Digoo DG-S038H</sub>
</th>

<th>
<img src='../raw/master/docs/scales/yunmai_mini.jpg' width='250px' alt='image missing' /> <br>
<sub>Yunmai Mini</sub>
</th>
</tr>

<tr>
<th>
<img src='../raw/master/docs/scales/excelvan_cf369ble.jpg' width='250px' alt='image missing' /> <br>
<sub>Excelvan CF369BLE</sub>
</th>

<th>
<img src='../raw/master/docs/scales/yunmai_se.jpeg' width='250px' alt='image missing' /> <br>
<sub>Yunmai SE</sub>
</th>

  </tr>

<tr>
<th>
<img src='../raw/master/docs/scales/mgb.jpg' width='250px' alt='image missing' /> <br>
<sub>MGB</sub>
</th>

<th>
<br>
<img src='../raw/master/docs/scales/mi_scalev2.jpg' width='250px' alt='image missing' /> <br>
<sub>Xiaomi Mi Body Composition Scale 2</sub>
</th>

  </tr>
<tr>
<th>
<img src='../raw/master/docs/scales/exingtech_y1.jpg' width='250px' alt='image missing' /> <br>
<sub>Exingtech Y1</sub>
</th>

<th>
<a href="Beurer-Sanitas">
<img src='../raw/master/docs/scales/beurer_bf700.jpg' width='300px' alt='image missing' /></a> <br>
<sub><a href="Beurer-Sanitas">Beurer BF700/800</a></sub>
</th>

  </tr>

<tr>
<th>
<a href="Beurer-Sanitas">
<img src='../raw/master/docs/scales/silvercrest_sbf75.jpg' width='250px' alt='image missing' /></a> <br>
<sub><a href="Beurer-Sanitas">Silvercrest SBF75</a></sub>
</th>

<th>
<img src='../raw/master/docs/scales/runtastic.jpg' width='300px' alt='image missing' /> <br>
<sub>Runtastic Libra</sub>
</th>

  </tr>

<tr>
<th>
<img src='../raw/master/docs/scales/hesley.jpg' width='250px' alt='image missing' /> <br>
<sub>Hesley (Yunchen) scale</sub>
</th>

<th>
<img src='../raw/master/docs/scales/ihealth_hs3.jpg' width='300px' alt='image missing' /> <br>
<sub>iHealth HS3</sub>
</th>

  </tr>
<tr>
<th>
<img src='../raw/master/docs/scales/beurer_bf710.jpg' width='300px' alt='image missing' /> <br>
<sub>Beurer BF710</sub>
</th>

<th>
<img src='../raw/master/docs/scales/easy_home_64050.jpg' width='300px' alt='image missing' /> <br>
<sub>Easy Home 64050</sub>
</th>
  </tr>

<tr>
<th>
<img src='../raw/master/docs/scales/medisana_bs440.jpg' width='300px' alt='image missing' /> <br>
<sub>Medisana BS440</sub>
</th>

<th>
<img src='../raw/master/docs/scales/accuway.jpg' width='300px' alt='image missing' /> <br>
<sub>Accuway</sub>
</th>

</tr>

<tr>
<th>
<img src='../raw/master/docs/scales/excelvan_cf366ble.jpg' width='300px' alt='image missing' /> <br>
<sub>Excelvan CF366BLE</sub>
</th>

<th>
<a href="Trisa-Body-Analyze">
<img src='../raw/master/docs/scales/trisa_body_analyze.jpg' width='300px' alt='image missing' /></a><br>
<sub><a href="Trisa-Body-Analyze">Trisa Body Analyze 4.0</a></sub>
</th>

</tr>

<tr>

<th>
<img src='../raw/master/docs/scales/inlife.jpg' width='300px' alt='image missing' /> <br>
<sub>Inlife</sub>
</th>
<th>
<img src='../raw/master/docs/scales/fitindex_es26m.jpg' width='300px' alt='image missing' /> <br>
<sub>FitIndex ES-26M</sub>
</th>
</tr>

<tr>
<th>
<img src='../raw/master/docs/scales/elektra_care.jpg' width='300px' alt='image missing' /> <br>
<sub>Elektra Care</sub>
</th>
<th>
<img src='../raw/master/docs/scales/vigorun.jpg' width='300px' alt='image missing' /> <br>
<sub>Vigorun</sub>
</th>
</tr>

<tr>
<th>
<img src='../raw/master/docs/scales/quanta_qtbl10.jpeg' width='300px' alt='image missing' /> <br>
<sub>Quanta QTBL10</sub>
</th>
<th>
<img src='../raw/master/docs/scales/renpho_es-cs20m.jpg' width='300px' alt='image missing' /> <br>
<sub>Renpho ES-CS20M</sub>
</th>
</tr>

<tr>
<th>
<img src='../raw/master/docs/scales/kamtrom_cs20m.jpg' width='300px' alt='image missing' /> <br>
<sub>Kamtron CS20M</sub>
</th>
<th>
<img src='../raw/master/docs/scales/sanitas_sbf72.jpg' width='300px' alt='image missing' /> <br>
<sub>Sanitas SBF 72</sub>
</th>
</tr>

<tr>
<th>
<img src='../raw/master/docs/scales/beurer_bf500.jpg' width='300px' alt='image missing' /> <br>
<sub>Beurer BF500</sub>
</th>
<th>
<img src='../raw/master/docs/scales/qardio_qardiobase2.jpg' width='300px' alt='image missing' /> <br>
<sub>Qardio QardioBase 2</sub>
</th>
</tr>

</table>
