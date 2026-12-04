package com.thelightphone.plugin

import java.io.File

/**
 * Local fork: which launcher icons a tool's resources hold.
 *
 * The generated manifest names an icon only when the tool has one. Light's example
 * tools have none, and a manifest that names a resource that is not there fails
 * the build.
 */
data class LauncherIcons(val icon: Boolean = false, val round: Boolean = false) {
    companion object {
        /** Looks in [resDir], a module's `src/main/res`, for the two mipmaps at any density. */
        fun of(resDir: File) = LauncherIcons(
            icon = hasMipmap(resDir, "ic_launcher"),
            round = hasMipmap(resDir, "ic_launcher_round"),
        )

        private fun hasMipmap(resDir: File, name: String): Boolean =
            resDir.listFiles { dir -> dir.isDirectory && dir.name.startsWith("mipmap") }
                .orEmpty()
                .any { dir -> dir.listFiles().orEmpty().any { it.nameWithoutExtension == name } }
    }
}
