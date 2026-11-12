package net.galaxyy.chatgags.client.gags

import com.mojang.serialization.Codec
import com.mojang.serialization.JsonOps
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.galaxyy.chatgags.client.ChatGagsClient.LOGGER
import net.minecraft.commands.arguments.CompoundTagArgument
import net.minecraft.commands.arguments.NbtTagArgument
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.DummyFileAttributes
import net.minecraft.util.RandomSource
import net.minecraft.world.level.storage.LevelResource
import java.io.File
import java.nio.file.Path
import java.nio.file.attribute.BasicFileAttributes
import java.nio.file.attribute.FileAttribute
import java.util.Locale.getDefault
import kotlin.io.path.createDirectories
import kotlin.io.path.createDirectory

open class Gag(private val name: String, val covers: List<String>) {
    var PUNCTUATION: List<Char>

    init {
        Gags.NameToGagMap[name.lowercase(getDefault()).replace(" ", "_")] = this
        PUNCTUATION = listOf('?', '!', '.', ',', '~', '-', '"', '\'', ';', '<', '>', '@', '#')
    }

    open fun convertMessage(message: String, random: RandomSource): String {
        if (this == Gags.EMPTY) return message

        var newMessage: String = ""
        message.split(" ").forEach { string ->
            newMessage += " "
            var done = false
            string.forEach { char ->
                if (char in PUNCTUATION && !done) {
                    newMessage += char
                } else {
                    done = true
                }
            }
            if (string.filterNot { char -> char in PUNCTUATION }.isNotEmpty()) {
                newMessage += covers[random.nextInt(covers.size)]
                done = false
                string.reversed().forEach { char ->
                    if (char in PUNCTUATION && !done) {
                        newMessage += char
                    } else {
                        done = true
                    }
                }
            }
        }
        return if (newMessage.length > 255) newMessage.substring(0, 256).trim() else newMessage.trim()
    }

    fun getName(hasNameSpace: Boolean): String {
        return if (hasNameSpace) name
        else name.substring(name.indexOf('+') + 1)
    }

    class RandomGag(name: String) : EmptyGag(name) {
        override fun convertMessage(message: String, random: RandomSource): String {
            val gags: ArrayList<Gag> = ArrayList()
            Gags.NameToGagMap.values.forEach { gag ->
                if (gag !is EmptyGag) gags.add(gag)
            }
            return gags[random.nextInt(gags.size)].convertMessage(message, random)
        }
    }

    open class EmptyGag(name: String) : Gag(name, listOf()) {
        override fun convertMessage(message: String, random: RandomSource): String {
            return message
        }
    }

    data class CustomGag(val name: String, val covers: List<String>, val type: String) {
        companion object {
            val CODEC: Codec<CustomGag> = RecordCodecBuilder.create { builder -> builder.group(
                Codec.STRING.fieldOf("name").forGetter(CustomGag::name),
                Codec.list(Codec.STRING).fieldOf("words").forGetter(CustomGag::covers),
                Codec.STRING.fieldOf("type").forGetter(CustomGag::type)
            ).apply(builder, ::CustomGag) }
        }

        fun saveInGeneratedFolder(level: ServerLevel, namespace: String): Boolean {
            try {
                var path: Path = level.server.getWorldPath(LevelResource.GENERATED_DIR)
                path = path.resolve(namespace.lowercase(getDefault()).replace(" ", "_"))
                path = path.resolve("gags")
                path.createDirectories()
                path = path.resolve(name.lowercase(getDefault()).replace(" ", "_") + ".json")
                LOGGER.info(path.toString())

                val file = File(path.toUri())
                file.createNewFile()

                val json = CODEC.encodeStart(JsonOps.INSTANCE, this)
                if (json.isError) {
                    LOGGER.error(json.error().get().message()); return false
                }

                file.writeText(json.result().get().asJsonObject.toString())
                return true
            } catch (e: Exception) {
                LOGGER.error(e.toString())
                return false
            }
        }
    }
}