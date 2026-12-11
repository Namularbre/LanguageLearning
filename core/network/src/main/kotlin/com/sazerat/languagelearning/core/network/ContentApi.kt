package com.sazerat.languagelearning.core.network

import retrofit2.http.GET
import retrofit2.http.Path

/**
 * The remote tier: where the app downloads the language packs.
 *
 * The server is a plain static file host. The packs are the JSON files of the content project
 * (github.com/Namularbre/languagelearningcontentgeneration, folder `packs/`), read through
 * raw.githubusercontent.com. No server to run or pay for, and the files have exactly the same format
 * as the packs bundled in the APK, so the existing parser reads them.
 *
 * How Retrofit works: we only write this interface. Retrofit writes the class behind it at runtime
 * (C# equivalent: Refit, `[Get("/packs/{languageCode}.json")]`). The base address is set once, in
 * `app/.../di/NetworkModule.kt`.
 */
interface ContentApi {
    /**
     * Downloads the pack of one language, e.g. "ro-RO", as JSON text.
     *
     * `suspend` = this call waits for the network without blocking the thread (C#: `async Task<string>`).
     * It throws an exception when there is no network or the server answers with an error (HTTP 404, 500…).
     */
    @GET("packs/{languageCode}.json")
    suspend fun downloadPack(@Path("languageCode") languageCode: String): String
}
