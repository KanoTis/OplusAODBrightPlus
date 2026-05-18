# OplusAODBrightPlus

![License](https://img.shields.io/github/license/KanoTis/OplusAODBrightPlus?style=flat-square)

OplusAOD亮度增强是面向 ColorOS / OPlus 系统的 AOD 亮度增强模块，基于 Xposed / LSPosed 环境工作。

本项目基于原作者 [Qjj7679/ColorOS_Aod_Enhance](https://github.com/Qjj7679/ColorOS_Aod_Enhance) 调整发布，感谢原项目提供的基础实现。

## 功能

- 调整 AOD 运行时自动亮度倍率，默认 `1.2x`
- 调整 AOD 壁纸亮度观感，默认 `0.2`
- 两个滑块均为越往右观感越亮
- App 内提供本仓库和原作者仓库跳转链接
- 配置修改后自动保存

## 模块信息

- 应用名：`OplusAOD亮度增强`
- 仓库名：`OplusAODBrightPlus`
- 包名：`io.github.kanotis.aodbrightplus`
- 作用域：`com.android.systemui`
- 配置 Provider：`io.github.kanotis.aodbrightplus.config`

## 构建

```bash
./gradlew assembleRelease
```

APK 输出示例：

```text
app/build/outputs/apk/release/OplusAOD亮度增强-release.apk
```

未配置 `keystore.properties` 时会生成未签名 release 包；正式发布前请使用自己的签名文件构建。

## 使用

1. 安装 APK。
2. 在 LSPosed 等 Xposed 管理器中启用模块。
3. 作用域选择 `系统界面 / com.android.systemui`。
4. 重启 SystemUI 或重启设备。
5. 打开 App 调整亮度倍率和壁纸亮度。

## 注意

- 该模块依赖 ColorOS / OPlus SystemUI 的内部实现，不同系统版本可能失效。
- 提高 AOD 亮度可能增加耗电，并可能提高屏幕老化风险。
- 修改配置后会自动保存，但 Hook 侧最终效果通常需要重启 SystemUI 或设备后确认。

## License

MIT
