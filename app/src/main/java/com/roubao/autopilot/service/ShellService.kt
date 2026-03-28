package com.roubao.autopilot.service

import com.roubao.autopilot.IShellService
import java.io.BufferedReader
import java.io.InputStreamReader
import kotlin.system.exitProcess

/**
 * Shizuku UserService - 在 shell/root 权限下执行命令
 */
class ShellService : IShellService.Stub() {

    override fun destroy() {
        exitProcess(0)
    }

    override fun exec(command: String, timeoutMs: Long): String {
        return try {
            val process = Runtime.getRuntime().exec(arrayOf("sh", "-c", command))
            val reader = BufferedReader(InputStreamReader(process.inputStream))
            val errorReader = BufferedReader(InputStreamReader(process.errorStream))
            val timeout = timeoutMs.coerceIn(500L, 30_000L)
            val finished = process.waitFor(timeout, java.util.concurrent.TimeUnit.MILLISECONDS)
            if (!finished) {
                process.destroy()
                process.destroyForcibly()
                reader.close()
                errorReader.close()
                return "Error: command timeout (${timeout}ms)"
            }

            val output = reader.readText()
            val error = errorReader.readText()
            reader.close()
            errorReader.close()

            if (output.isNotEmpty()) output else error
        } catch (e: Exception) {
            "Error: ${e.message}"
        }
    }
}
