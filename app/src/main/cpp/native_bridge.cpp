#include <jni.h>
#include <android/native_window.h>
#include <android/native_window_jni.h>
#include <android/log.h>
#include <cstdlib>

#define LOG_TAG "MinxNativeEngine"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)

static ANativeWindow* g_GameWindow = nullptr;

extern "C" {

JNIEXPORT void JNICALL
Java_com_rustmc_launcher_GameActivity_nativeAttachSurface(
        JNIEnv* env,
        jobject /* this */,
        jobject surface) {
    if (g_GameWindow != nullptr) {
        ANativeWindow_release(g_GameWindow);
        g_GameWindow = nullptr;
    }
    if (surface != nullptr) {
        g_GameWindow = ANativeWindow_fromSurface(env, surface);
        LOGI("Minx Launcher: Native Window Attached (%dx%d)",
             ANativeWindow_getWidth(g_GameWindow),
             ANativeWindow_getHeight(g_GameWindow));
    }
}

JNIEXPORT void JNICALL
Java_com_rustmc_launcher_GameActivity_nativeDetachSurface(
        JNIEnv* env,
        jobject /* this */) {
    if (g_GameWindow != nullptr) {
        ANativeWindow_release(g_GameWindow);
        g_GameWindow = nullptr;
        LOGI("Minx Launcher: Native Window Detached");
    }
}

JNIEXPORT void JNICALL
Java_com_rustmc_launcher_GameActivity_nativeConfigurePowerVrEnv(
        JNIEnv* env,
        jobject /* this */) {
    setenv("LIBGL_ES", "2", 1);
    setenv("LIBGL_MIPMAP", "0", 1);
    setenv("LIBGL_NORMALIZE", "1", 1);
    setenv("LIBGL_VSYNC", "0", 1);
    setenv("MESA_GLSL_CACHE_DISABLE", "false", 1);
    LOGI("Minx Launcher: PowerVR Glitch-Free Env Configured");
}

}
