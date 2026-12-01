package dev.knthmn.herdr.core

import com.intellij.openapi.components.Service
import com.intellij.openapi.components.service
import dev.knthmn.herdr.settings.HerdrSettings
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

class HcException(message: String, cause: Throwable? = null) : Exception(message, cause)

/** One short-lived `hc --json <command>` process per call. */
@Service(Service.Level.APP)
class HcCommands {
    /** Starts [argv] in a new kept background terminal and returns its address. */
    suspend fun run(argv: List<String>, cwd: String): String {
        val result = call(listOf("run", "--bg", "--no-parent", "--cwd", cwd, "--keep", "--") + argv)
        return result["address"]?.jsonPrimitive?.contentOrNull
            ?: throw HcException("hc run returned no address")
    }

    suspend fun kill(terminal: String) {
        call(listOf("kill", terminal))
    }

    /** Sets [labels] on [terminal]. An empty value removes the label. */
    suspend fun label(terminal: String, labels: Map<String, String>) {
        call(listOf("label", "--", terminal) + labels.map { (k, v) -> "$k=$v" })
    }

    suspend fun rm(terminal: String) {
        call(listOf("rm", terminal))
    }

    private suspend fun call(args: List<String>): JsonObject =
        withContext(Dispatchers.IO) {
            val hc =
                HcLocator.locate(HerdrSettings.getInstance().hcPath)
                    ?: throw HcException("hc not found")
            val process = start(listOf(hc.toString(), "--json") + args)
            process.outputStream.close()
            val output = async { process.inputReader().readText() }
            if (!process.waitFor(TIMEOUT_S, TimeUnit.SECONDS)) {
                process.destroyForcibly()
                throw HcException("hc ${args.first()} did not answer")
            }
            val json =
                try {
                    output
                        .await()
                        .lines()
                        .lastOrNull { it.isNotBlank() }
                        ?.let {
                            HcJson.parseToJsonElement(it).jsonObject
                        }
                } catch (_: SerializationException) {
                    null
                } catch (_: IllegalArgumentException) {
                    null
                }
            val error = json?.get("error") as? JsonObject
            when {
                error != null ->
                    throw HcException(error["message"]?.jsonPrimitive?.contentOrNull ?: "hc failed")
                process.exitValue() != 0 ->
                    throw HcException("hc ${args.first()} exited ${process.exitValue()}")
                else -> json ?: JsonObject(emptyMap())
            }
        }

    private fun start(command: List<String>): Process =
        try {
            ProcessBuilder(command)
                .apply {
                    environment()["TERM_PROGRAM"] = TERM_PROGRAM
                    environment().remove("TERM_PROGRAM_VERSION")
                }
                .redirectError(ProcessBuilder.Redirect.DISCARD)
                .start()
        } catch (e: IOException) {
            throw HcException(e.message ?: "hc did not start", e)
        }

    companion object {
        private const val TIMEOUT_S = 30L
        private const val TERM_PROGRAM = "JetBrains-JediTerm"

        fun getInstance(): HcCommands = service()
    }
}
