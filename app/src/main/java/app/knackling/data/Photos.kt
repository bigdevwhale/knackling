package app.knackling.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.exifinterface.media.ExifInterface
import java.io.File
import java.util.UUID

/** Photos of the work: kept in filesDir/photos as JPEGs no bigger than 1600 px, upright. */
object Photos {
    private const val MAX = 1600

    fun dir(ctx: Context) = File(ctx.filesDir, "photos").apply { mkdirs() }
    fun file(ctx: Context, name: String) = File(dir(ctx), name)

    /** A file for the system camera to write into, and its content uri. */
    fun camera(ctx: Context): Pair<File, Uri>? = runCatching {
        val f = File(File(ctx.cacheDir, "camera").apply { mkdirs() }, "shot.jpg")
        f to FileProvider.getUriForFile(ctx, "${ctx.packageName}.files", f)
    }.getOrNull()

    /** Copies a picked or shot picture in, scaled down and turned upright; the new file name, or null. */
    fun take(ctx: Context, uri: Uri): String? = runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= MAX) sample *= 2
        val raw = ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample }) } ?: return null
        val turn = ctx.contentResolver.openInputStream(uri)?.use {
            when (ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f; ExifInterface.ORIENTATION_ROTATE_180 -> 180f; ExifInterface.ORIENTATION_ROTATE_270 -> 270f; else -> 0f
            }
        } ?: 0f
        val s = minOf(1f, MAX.toFloat() / maxOf(raw.width, raw.height))
        val m = Matrix().apply { postScale(s, s); postRotate(turn) }
        val bmp = Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, m, true)
        val name = UUID.randomUUID().toString().take(12) + ".jpg"
        file(ctx, name).outputStream().use { bmp.compress(Bitmap.CompressFormat.JPEG, 88, it) }
        name
    }.getOrNull()

    /** How many photos one session may hold (#17). */
    const val PER_SESSION = 8

    /** A session's photos: file names kept comma-separated in one field, so older records (one name) read as they are. */
    fun split(names: String): List<String> = names.split(',').map { it.trim() }.filter { it.isNotEmpty() }
    fun join(names: List<String>): String = names.filter { it.isNotEmpty() }.distinct().joinToString(",")

    /** Deletes a photo, or every photo of a comma-separated list. */
    fun delete(ctx: Context, name: String) { split(name).forEach { n -> if (!n.contains('/')) file(ctx, n).delete() } }

    /**
     * Cuts a photo to [l],[t]–[r],[b] (fractions of its width and height) into a new file (#18); the original stays,
     * so a session left unsaved keeps its picture. The new name, or null.
     */
    fun crop(ctx: Context, name: String, l: Float, t: Float, r: Float, b: Float): String? = runCatching {
        val src = BitmapFactory.decodeFile(file(ctx, name).path) ?: return null
        val x = (l.coerceIn(0f, 1f) * src.width).toInt(); val y = (t.coerceIn(0f, 1f) * src.height).toInt()
        val w = ((r.coerceIn(0f, 1f) - l.coerceIn(0f, 1f)) * src.width).toInt().coerceIn(1, src.width - x)
        val h = ((b.coerceIn(0f, 1f) - t.coerceIn(0f, 1f)) * src.height).toInt().coerceIn(1, src.height - y)
        val out = Bitmap.createBitmap(src, x, y, w, h)
        val fresh = UUID.randomUUID().toString().take(12) + ".jpg"
        file(ctx, fresh).outputStream().use { out.compress(Bitmap.CompressFormat.JPEG, 90, it) }
        fresh
    }.getOrNull()

    /** A small decoded copy for lists and cards. */
    fun load(ctx: Context, name: String, max: Int = 600): Bitmap? {
        if (name.isEmpty()) return null
        val f = file(ctx, name); if (!f.exists()) return null
        val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }; BitmapFactory.decodeFile(f.path, o)
        var sample = 1; while (maxOf(o.outWidth, o.outHeight) / (sample * 2) >= max) sample *= 2
        return BitmapFactory.decodeFile(f.path, BitmapFactory.Options().apply { inSampleSize = sample })
    }
}
