package net.galaxyy.chatgags.client.commands

import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.context.CommandContext
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource
import net.galaxyy.chatgags.client.ChatGagsClient.MOD_ID
import net.galaxyy.chatgags.client.gags.Gag
import net.galaxyy.chatgags.client.gags.Gags
import net.galaxyy.chatgags.client.interfaces.HasGags
import net.minecraft.client.Minecraft
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.arguments.EntityArgument
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.player.Player

object GagCommands {
    fun setGag(context: CommandContext<FabricClientCommandSource>): Int {
        if (!(Minecraft.getInstance() as HasGags).`chat_gags$canSelfGag`()) {
            context.source.sendError(Component.translatable("commands.chat_gags.gag.set.error.self"))
            return 0
        }
        val gag: Gag = context.getArgument("gag", Gag::class.java)
        (Minecraft.getInstance() as HasGags).`chat_gags$setGag`(gag)
        context.source.sendFeedback(Component.translatable("commands.chat_gags.gag.set.success", gag.getName(false)))
        return 1
    }

    fun getGag(context: CommandContext<FabricClientCommandSource>): Int {
        val gag: Gag = (Minecraft.getInstance() as HasGags).`chat_gags$getGag`()
        context.source.sendFeedback(Component.translatable("commands.chat_gags.gag.get.success", gag.getName(false)))
        return 1
    }

    fun generateCreateGag(context: CommandContext<CommandSourceStack>): Int {
        return generateGag(context, Gag.CustomGag(
            StringArgumentType.getString(context, "name"),
            StringArgumentType.getString(context, "words").split(';'),
            "create"
        ), StringArgumentType.getString(context, "namespace"))
    }

    fun generateAddGag(context: CommandContext<CommandSourceStack>): Int {
        val correctGag = Gags.NameToGagMap.filterValues{ gag ->
            gag == context.getArgument("gag", Gag::class.java)
        }.values.first()
        return generateGag(context, Gag.CustomGag(
            correctGag.getName(false),
            StringArgumentType.getString(context, "words").split(';'),
            "add"
        ), correctGag.getName(true).substringBefore('+', MOD_ID))
    }

    fun generateRemoveGag(context: CommandContext<CommandSourceStack>): Int {
        val correctGag = Gags.NameToGagMap.filterValues{ gag ->
            gag == context.getArgument("gag", Gag::class.java)
        }.values.first()
        return generateGag(context, Gag.CustomGag(
            correctGag.getName(false),
            StringArgumentType.getString(context, "words").split(';'),
            "remove"
        ), correctGag.getName(true).substringBefore('+', MOD_ID))
    }

    fun generateReplaceGag(context: CommandContext<CommandSourceStack>): Int {
        val correctGag = Gags.NameToGagMap.filterValues{ gag ->
            gag == context.getArgument("gag", Gag::class.java)
        }.values.first()
        return generateGag(context, Gag.CustomGag(
            correctGag.getName(false),
            StringArgumentType.getString(context, "words").split(';'),
            "replace"
        ), correctGag.getName(true).substringBefore('+', MOD_ID))
    }

    fun generateDeleteGag(context: CommandContext<CommandSourceStack>): Int {
        val correctGag = Gags.NameToGagMap.filterValues{ gag ->
            gag == context.getArgument("gag", Gag::class.java)
        }.values.first()
        return generateGag(context, Gag.CustomGag(
            correctGag.getName(false),
            listOf(),
            "delete"
        ), correctGag.getName(true).substringBefore('+', MOD_ID))
    }

    fun generateGag(context: CommandContext<CommandSourceStack>, customGag: Gag.CustomGag, namespace: String): Int {
        return if (!context.source.level.server.isSingleplayer) {
            context.source.sendFailure(Component.translatable("commands.chat_gags.generate.error.singleplayer"))
            1
        } else if (customGag.saveInGeneratedFolder(context.source.level, namespace)) {
            context.source.sendSuccess({ Component.translatable("commands.chat_gags.generate.success") }, false)
            0
        } else {
            context.source.sendFailure(Component.translatable("commands.chat_gags.generate.error.generic"))
            1
        }
    }
}