# JNI 通过类名/方法名查找，必须完整保留
-keep class com.linkbridge.app.NativeBridge { *; }
-keep class com.linkbridge.app.SecretStore { *; }
-keep class com.linkbridge.app.ClipboardBridge { *; }
-keep class com.linkbridge.app.ScreenCaptureBridge { *; }
-keep class com.linkbridge.app.SyncFileObserver { *; }

# native 方法所在类的名字不能被改写，否则 JNI 注册会失败
-keepclasseswithmembernames,includedescriptorclasses class * {
    native <methods>;
}

# 由系统实例化的组件（通知监听、前台服务、透明 Activity、无障碍）
-keep class com.linkbridge.app.LinkBridgeNotificationListener { *; }
-keep class com.linkbridge.app.FloatingBallService { *; }
-keep class com.linkbridge.app.QuickClipActivity { *; }
-keep class com.linkbridge.app.InputBridge { *; }

# Shizuku 适配层全程反射，保留自身实现避免入口被裁剪
-keep class com.linkbridge.app.ShizukuBridge { *; }
