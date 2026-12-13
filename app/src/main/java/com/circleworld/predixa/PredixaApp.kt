package com.circleworld.predixa
import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.decode.SvgDecoder
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.circleworld.predixa.data.Session

class PredixaApp : Application(), ImageLoaderFactory {
    override fun onCreate() { super.onCreate(); Session.init(this) }
    // Crests from the provider are mostly SVG; cache on disk for slow/offline connections.
    override fun newImageLoader() = ImageLoader.Builder(this).components { add(SvgDecoder.Factory()) }
        .memoryCache { MemoryCache.Builder(this).maxSizePercent(0.15).build() }
        .diskCache { DiskCache.Builder().directory(cacheDir.resolve("img")).maxSizeBytes(50L * 1024 * 1024).build() }.build()
}
