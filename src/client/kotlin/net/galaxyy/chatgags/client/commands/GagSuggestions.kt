package net.galaxyy.chatgags.client.commands

import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.suggestion.SuggestionProvider
import com.mojang.brigadier.suggestion.Suggestions
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource
import net.galaxyy.chatgags.client.gags.Gags
import net.minecraft.commands.CommandSourceStack
import java.util.concurrent.CompletableFuture

class GagSuggestions {
    class Client : SuggestionProvider<FabricClientCommandSource> {
        override fun getSuggestions(
            context: CommandContext<FabricClientCommandSource>,
            builder: SuggestionsBuilder
        ): CompletableFuture<Suggestions> {
            Gags.NameToGagMap.keys.forEach { string -> builder.suggest(string) }

            return builder.buildFuture()
        }
    }

    class Server : SuggestionProvider<CommandSourceStack> {
        override fun getSuggestions(
            context: CommandContext<CommandSourceStack>,
            builder: SuggestionsBuilder
        ): CompletableFuture<Suggestions> {
            Gags.NameToGagMap.keys.forEach { string -> builder.suggest(string) }

            return builder.buildFuture()
        }
    }
}