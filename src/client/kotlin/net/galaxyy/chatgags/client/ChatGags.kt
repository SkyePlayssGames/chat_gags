package net.galaxyy.chatgags.client

import com.mojang.brigadier.arguments.StringArgumentType
import net.fabricmc.api.ModInitializer
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback
import net.galaxyy.chatgags.client.commands.GagArgumentType
import net.galaxyy.chatgags.client.commands.GagCommands
import net.galaxyy.chatgags.client.commands.GagSuggestionsClient
import net.galaxyy.chatgags.client.commands.GagSuggestionsServer
import net.minecraft.commands.Commands

object ChatGags : ModInitializer {

	override fun onInitialize() {
		CommandRegistrationCallback.EVENT.register { dispatcher, context, selection ->
			dispatcher.register(Commands.literal("generate")
				.then(Commands.literal("gag")
					.then(Commands.literal("create")
						.then(Commands.argument("namespace", StringArgumentType.word())
							.then(Commands.argument("name", StringArgumentType.word())
								.then(Commands.argument("words", StringArgumentType.greedyString())
									.executes(GagCommands::generateCreateGag)
								)
							)
						)
					)
					.then(Commands.literal("add")
						.then(Commands.argument("gag", GagArgumentType())
							.suggests(GagSuggestionsServer())
							.then(Commands.argument("words", StringArgumentType.greedyString())
								.executes(GagCommands::generateAddGag)
							)
						)
					)
					.then(Commands.literal("remove")
						.then(Commands.argument("gag", GagArgumentType())
							.suggests(GagSuggestionsServer())
							.then(Commands.argument("words", StringArgumentType.greedyString())
								.executes(GagCommands::generateRemoveGag)
							)
						)
					)
					.then(Commands.literal("replace")
						.then(Commands.argument("gag", GagArgumentType())
							.suggests(GagSuggestionsServer())
							.then(Commands.argument("words", StringArgumentType.greedyString())
								.executes(GagCommands::generateReplaceGag)
							)
						)
					)
					.then(Commands.literal("delete")
						.then(Commands.argument("gag", GagArgumentType())
							.suggests(GagSuggestionsServer())
							.executes(GagCommands::generateDeleteGag)
						)
					)
				)
			)
		}
	}
}