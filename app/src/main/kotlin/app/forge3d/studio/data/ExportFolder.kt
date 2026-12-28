package app.forge3d.studio.data

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.DocumentsContract.Document
import java.io.File

/** Copies exported files into a folder the user picked with the system folder chooser. */
object ExportFolder {
    fun label(tree: String): String = DocumentsContract.getTreeDocumentId(Uri.parse(tree)).substringAfter(':').ifBlank { "Storage root" }

    /** Writes [files] (kept relative to [from]) into <chosen folder>/[folder]/, replacing files of the same name. */
    fun copy(ctx: Context, tree: String, folder: String, from: File, files: List<File>) {
        val root = Uri.parse(tree)
        val top = DocumentsContract.buildDocumentUriUsingTree(root, DocumentsContract.getTreeDocumentId(root))
        val base = entry(ctx, root, top, folder, Document.MIME_TYPE_DIR)
        for (file in files) {
            val parts = file.relativeTo(from).invariantSeparatorsPath.split('/')
            var dir = base
            for (name in parts.dropLast(1)) dir = entry(ctx, root, dir, name, Document.MIME_TYPE_DIR)
            val target = entry(ctx, root, dir, parts.last(), "application/octet-stream")
            val out = ctx.contentResolver.openOutputStream(target, "wt") ?: error("Cannot write ${parts.last()}")
            out.use { stream -> file.inputStream().use { it.copyTo(stream) } }
        }
    }

    /** Finds a child by name, or creates it. */
    private fun entry(ctx: Context, tree: Uri, parent: Uri, name: String, mime: String): Uri {
        val children = DocumentsContract.buildChildDocumentsUriUsingTree(tree, DocumentsContract.getDocumentId(parent))
        ctx.contentResolver.query(children, arrayOf(Document.COLUMN_DOCUMENT_ID, Document.COLUMN_DISPLAY_NAME), null, null, null)?.use { c ->
            while (c.moveToNext()) if (c.getString(1) == name) return DocumentsContract.buildDocumentUriUsingTree(tree, c.getString(0))
        }
        return DocumentsContract.createDocument(ctx.contentResolver, parent, mime, name) ?: error("Cannot create $name")
    }
}
