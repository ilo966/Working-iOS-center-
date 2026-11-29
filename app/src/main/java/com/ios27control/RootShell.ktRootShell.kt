package com.example.ios27control

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader

object RootShell {
    suspend fun exec(command: String): Pair<Int, String> = withContext(Dispatchers.IO) {
        try {
            val process = ProcessBuilder("su", "-c", command)
                .redirectErrorStream(true)
                .start()

            val output = BufferedReader(InputStreamReader(process.inputStream)).use { reader ->
                reader.readText().trim()
            }
            val exitCode = process.waitFor()
            exitCode to output
        } catch (e: Exception) {
            -1 to (e.message ?: "Failed to execute su")
        }
    }
}
