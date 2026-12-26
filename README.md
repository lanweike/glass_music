# 雾紫音乐小组件

一个适配浅紫色玻璃拟态桌面的 Android 网易云音乐小组件。

## 主要功能

- 浅紫半透明玻璃卡片
- 实时同步网易云音乐歌曲标题、歌手、播放状态和封面
- 直接调用网易云 MediaSession 控制播放、暂停、上一首和下一首
- 点击非控制按钮区域打开网易云音乐
- 兼容标准 Android AppWidget 和小米桌面

## 构建

本地 release 构建需要准备 `keystore.properties` 和对应的 release keystore。不要将签名文件或密码提交到 Git。

GitHub Actions 会在未配置签名 Secrets 时构建 debug APK。配置以下 Secrets 后会额外构建 release APK：

- `ANDROID_KEYSTORE_BASE64`
- `ANDROID_KEYSTORE_PASSWORD`
- `ANDROID_KEY_ALIAS`
- `ANDROID_KEY_PASSWORD`

## 权限

应用需要用户手动开启通知读取权限，才能同步网易云音乐通知中的歌曲信息和封面。

## 真机预览

以下截图来自小米手机桌面真机验证，展示了浅紫玻璃背景、网易云歌曲标题、歌手、实时封面和播放控制。

![小米手机桌面上的雾紫音乐小组件](docs/widget-preview.png)
