package org.fossify.commons.sharedialog

import androidx.core.content.FileProvider

/** Hands out the small files a shared text is written to; a class of its own, so that it stands beside the app's own provider. */
class ShareFileProvider : FileProvider() {
    internal companion object {
        /** In the cache; the same as in res/xml/sk_share_paths.xml. */
        const val DIRECTORY = "sk_share"

        /** What follows the package name in the authority; the same as in the manifest. */
        const val AUTHORITY_END = ".sk_share"
    }
}
