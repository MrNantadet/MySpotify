package dev.mygo

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.MediaMetadataRetriever
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

/**
 * LocalMusic lists the music of a folder of the phone the listener picked
 * (a document tree, kept across launches by its persisted permission), for
 * the app to queue and play. The files play where they are, through their
 * content URIs: nothing is copied.
 */
object LocalMusic {
    private const val PREFS = "myspotify-local"
    private const val KEY = "tree"
    private val AUDIO = setOf("mp3", "flac", "m4a", "aac", "ogg", "oga", "opus", "wav", "wma", "mka", "mp4")

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** pick has the listener choose the folder; reply gets its listing, or cancelled. */
    fun pick(ctx: Context, reply: PluginReply) {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        try {
            PluginHost.startForResult(intent) { code, data ->
                val uri = data?.data
                if (code != Activity.RESULT_OK || uri == null) {
                    reply.success(JSONObject().put("cancelled", true))
                    return@startForResult
                }
                try {
                    ctx.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                } catch (_: Exception) {
                }
                prefs(ctx).edit().putString(KEY, uri.toString()).apply()
                listAsync(ctx, uri, reply)
            }
        } catch (e: Exception) {
            reply.failure(PluginFailure("Picker", e.toString()))
        }
    }

    /** folder lists the folder picked before; empty when none was. */
    fun folder(ctx: Context, reply: PluginReply) {
        val saved = prefs(ctx).getString(KEY, "") ?: ""
        if (saved.isEmpty()) {
            reply.success(JSONObject().put("name", "").put("tracks", JSONArray()))
            return
        }
        listAsync(ctx, Uri.parse(saved), reply)
    }

    /** forget drops the folder picked. */
    fun forget(ctx: Context, reply: PluginReply) {
        val saved = prefs(ctx).getString(KEY, "") ?: ""
        if (saved.isNotEmpty()) {
            try {
                ctx.contentResolver.releasePersistableUriPermission(Uri.parse(saved), Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: Exception) {
            }
        }
        prefs(ctx).edit().remove(KEY).apply()
        reply.success(null)
    }

    private fun listAsync(ctx: Context, tree: Uri, reply: PluginReply) {
        Thread {
            try {
                reply.success(list(ctx, tree))
            } catch (e: Exception) {
                reply.failure(PluginFailure("List", e.toString()))
            }
        }.start()
    }

    private fun list(ctx: Context, tree: Uri): JSONObject {
        val root = try {
            DocumentFile.fromTreeUri(ctx, tree)
        } catch (_: Exception) {
            null
        } ?: return JSONObject().put("name", "").put("tracks", JSONArray())
        val files = ArrayList<Triple<String, String, DocumentFile>>()
        fun walk(dir: DocumentFile, rel: String) {
            val children = try {
                dir.listFiles()
            } catch (_: Exception) {
                emptyArray()
            }
            for (d in children) {
                val name = d.name ?: continue
                if (d.isDirectory) {
                    walk(d, if (rel.isEmpty()) name else "$rel/$name")
                } else if (d.isFile && isAudio(d, name)) {
                    files.add(Triple(rel, name, d))
                }
            }
        }
        walk(root, "")
        files.sortWith(compareBy({ it.first.lowercase(Locale.ROOT) }, { it.second.lowercase(Locale.ROOT) }))
        val out = JSONArray()
        for ((folder, name, d) in files) {
            var durMs = 0L
            val r = MediaMetadataRetriever()
            try {
                r.setDataSource(ctx, d.uri)
                durMs = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
            } catch (_: Exception) {
            } finally {
                try {
                    r.release()
                } catch (_: Exception) {
                }
            }
            out.put(
                JSONObject()
                    .put("uri", d.uri.toString())
                    .put("name", name)
                    .put("folder", folder)
                    .put("durationMs", durMs),
            )
        }
        return JSONObject().put("name", root.name ?: "").put("uri", tree.toString()).put("tracks", out)
    }

    private fun isAudio(d: DocumentFile, name: String): Boolean {
        val type = d.type ?: ""
        if (type.startsWith("audio/")) return true
        val ext = name.substringAfterLast('.', "").lowercase(Locale.ROOT)
        return ext in AUDIO
    }
}
