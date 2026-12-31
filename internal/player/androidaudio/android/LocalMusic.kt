package dev.mygo

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale
import java.util.TreeSet

/**
 * LocalMusic lists the music of the phone for the app to queue and play.
 * It asks for the audio permission and reads the audio files MediaStore
 * knows, which works for any folder of the phone, including those (the
 * root of storage, Download) Android's folder picker refuses for privacy.
 * The folder to play is chosen among the folders with music; the files
 * play where they are, through their content URIs: nothing is copied.
 */
object LocalMusic {
    private const val PREFS = "myspotify-local"
    private const val KEY = "tree" // the folder the old picker saved, dropped on forget
    private const val KEY_MEDIA = "media"
    private const val KEY_FOLDER = "folder"
    private val AUDIO = setOf("mp3", "flac", "m4a", "aac", "ogg", "oga", "opus", "wav", "wma", "mka", "mp4")
    private val IGNORED = setOf("ringtones", "notifications", "alarms", "android")
    private data class Entry(val folder: String, val name: String, val uri: Uri, val durationMs: Long)

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun permission(): String =
        if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO else Manifest.permission.READ_EXTERNAL_STORAGE

    private fun granted(ctx: Context): Boolean =
        ctx.checkSelfPermission(permission()) == PackageManager.PERMISSION_GRANTED

    /** pick asks for the audio permission and offers the folders that have music. */
    fun pick(ctx: Context, reply: PluginReply) {
        PluginHost.requestPermissions(arrayOf(permission())) { ok ->
            if (!ok) {
                reply.failure(PluginFailure("Permission", "audio permission denied"))
                return@requestPermissions
            }
            dropOldFolder(ctx)
            prefs(ctx).edit().putBoolean(KEY_MEDIA, true).apply()
            Thread {
                try {
                    val entries = query(ctx)
                    val folders = JSONArray()
                    folders.put("")
                    val names = TreeSet<String>(String.CASE_INSENSITIVE_ORDER)
                    for (e in entries) {
                        if (e.folder.isNotEmpty()) names.add(e.folder)
                    }
                    for (name in names) folders.put(name)
                    reply.success(
                        JSONObject()
                            .put("choosing", true)
                            .put("name", "")
                            .put("folders", folders)
                            .put("tracks", JSONArray()),
                    )
                } catch (e: Exception) {
                    reply.failure(PluginFailure("List", e.toString()))
                }
            }.start()
        }
    }

    /** choose plays the music of folder ("" for all of it) and remembers it. */
    fun choose(ctx: Context, folder: String, reply: PluginReply) {
        prefs(ctx).edit().putString(KEY_FOLDER, folder).apply()
        listAsync(ctx, folder, reply)
    }

    /** folder lists the music of the folder chosen before, or nothing when none was. */
    fun folder(ctx: Context, reply: PluginReply) {
        if (!prefs(ctx).getBoolean(KEY_MEDIA, false) || !granted(ctx)) {
            reply.success(JSONObject().put("name", "").put("tracks", JSONArray()))
            return
        }
        val folder = prefs(ctx).getString(KEY_FOLDER, "") ?: ""
        listAsync(ctx, folder, reply)
    }

    /** forget stops showing the phone's music. */
    fun forget(ctx: Context, reply: PluginReply) {
        dropOldFolder(ctx)
        prefs(ctx).edit().remove(KEY_MEDIA).remove(KEY).remove(KEY_FOLDER).apply()
        reply.success(null)
    }

    private fun dropOldFolder(ctx: Context) {
        val saved = prefs(ctx).getString(KEY, "") ?: ""
        if (saved.isNotEmpty()) {
            try {
                ctx.contentResolver.releasePersistableUriPermission(Uri.parse(saved), Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: Exception) {
            }
        }
    }

    private fun listAsync(ctx: Context, folder: String, reply: PluginReply) {
        Thread {
            try {
                reply.success(list(ctx, folder))
            } catch (e: Exception) {
                reply.failure(PluginFailure("List", e.toString()))
            }
        }.start()
    }

    private fun query(ctx: Context): List<Entry> {
        val collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val modern = Build.VERSION.SDK_INT >= 29
        val cols = arrayListOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.DISPLAY_NAME,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.MIME_TYPE,
        )
        if (modern) cols.add(MediaStore.Audio.Media.RELATIVE_PATH) else cols.add(MediaStore.Audio.Media.DATA)
        val files = ArrayList<Entry>()
        val rootPath = Environment.getExternalStorageDirectory().absolutePath.trimEnd('/') + "/"
        val cursor = try {
            ctx.contentResolver.query(collection, cols.toTypedArray(), null, null, null)
        } catch (_: Exception) {
            null
        }
        cursor?.use { c ->
            val idI = c.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val nameI = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME)
            val durI = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val mimeI = c.getColumnIndexOrThrow(MediaStore.Audio.Media.MIME_TYPE)
            val folderI = c.getColumnIndexOrThrow(if (modern) MediaStore.Audio.Media.RELATIVE_PATH else MediaStore.Audio.Media.DATA)
            while (c.moveToNext()) {
                val name = c.getString(nameI) ?: continue
                val mime = c.getString(mimeI) ?: ""
                val dur = if (c.isNull(durI)) 0L else c.getLong(durI)
                // Short clips are notification and alarm sounds, not songs.
                if (dur > 0 && dur < 1000) continue
                val ext = name.substringAfterLast('.', "").lowercase(Locale.ROOT)
                if (!mime.startsWith("audio/") && ext !in AUDIO) continue
                val raw = c.getString(folderI) ?: ""
                val folder = if (modern) {
                    raw.trim('/')
                } else if (raw.startsWith(rootPath)) {
                    raw.removePrefix(rootPath).substringBeforeLast('/', "")
                } else {
                    raw.substringBeforeLast('/', "")
                }
                if (folder.substringBefore('/').lowercase(Locale.ROOT) in IGNORED) continue
                val id = c.getLong(idI)
                files.add(Entry(folder, name, ContentUris.withAppendedId(collection, id), dur))
            }
        }
        return files
    }

    private fun list(ctx: Context, folder: String): JSONObject {
        val files = query(ctx).filter { folder.isEmpty() || it.folder == folder }
        files.sortedWith(compareBy({ it.folder.lowercase(Locale.ROOT) }, { it.name.lowercase(Locale.ROOT) }))
        val out = JSONArray()
        for (f in files) {
            out.put(
                JSONObject()
                    .put("uri", f.uri.toString())
                    .put("name", f.name)
                    .put("folder", f.folder)
                    .put("durationMs", f.durationMs),
            )
        }
        val name = if (folder.isEmpty()) "Música del teléfono" else folder
        return JSONObject()
            .put("name", name)
            .put("uri", MediaStore.Audio.Media.EXTERNAL_CONTENT_URI.toString())
            .put("tracks", out)
    }
}
