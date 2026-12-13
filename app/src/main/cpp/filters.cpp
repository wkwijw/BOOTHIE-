#include <jni.h>
#include <android/bitmap.h>
#include <cstdint>

extern "C"
JNIEXPORT void JNICALL
Java_com_boothie_memories_NativeFilters_grayscaleNative(
    JNIEnv* env,
    jclass,
    jobject bitmap
) {
    AndroidBitmapInfo info;

    if (AndroidBitmap_getInfo(env, bitmap, &info) !=
        ANDROID_BITMAP_RESULT_SUCCESS) {
        return;
    }

    if (info.format != ANDROID_BITMAP_FORMAT_RGBA_8888) {
        return;
    }

    void* pixels = nullptr;

    if (AndroidBitmap_lockPixels(env, bitmap, &pixels) !=
        ANDROID_BITMAP_RESULT_SUCCESS) {
        return;
    }

    auto* data = static_cast<uint32_t*>(pixels);

    for (uint32_t y = 0; y < info.height; y++) {
        for (uint32_t x = 0; x < info.width; x++) {

            uint32_t& pixel =
                data[y * (info.stride / 4) + x];

            uint8_t r = (pixel >> 16) & 0xFF;
            uint8_t g = (pixel >> 8) & 0xFF;
            uint8_t b = pixel & 0xFF;

            uint8_t gray =
                static_cast<uint8_t>(
                    0.299 * r +
                    0.587 * g +
                    0.114 * b
                );

            pixel =
                (pixel & 0xFF000000) |
                (gray << 16) |
                (gray << 8) |
                gray;
        }
    }

    AndroidBitmap_unlockPixels(env, bitmap);
}