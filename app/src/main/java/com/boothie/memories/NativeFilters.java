package com.boothie.memories;

import android.graphics.Bitmap;

public final class NativeFilters {

    static {
        System.loadLibrary("boothiefilters");
    }

    private NativeFilters() {}

    private static native void grayscaleNative(Bitmap bitmap);

    public static Bitmap grayscale(Bitmap source) {
        if (source == null) return null;

        Bitmap result = source.copy(
            Bitmap.Config.ARGB_8888,
            true
        );

        if (result != null) {
            grayscaleNative(result);
        }

        return result;
    }
}