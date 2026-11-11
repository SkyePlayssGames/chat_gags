package net.galaxyy.chatgags.client

import com.mojang.brigadier.arguments.StringArgumentType
import net.fabricmc.api.ModInitializer
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback
import net.galaxyy.chatgags.client.commands.GagCommands
import net.galaxyy.chatgags.client.gags.Gag
import net.minecraft.commands.Commands

object ChatGags : ModInitializer {

	override fun onInitialize() {
		CommandRegistrationCallback.EVENT.register { dispatcher, context, selection ->
			dispatcher.register(Commands.literal("generate")
				.then(Commands.literal("gag")
					.then(Commands.argument("namespace", StringArgumentType.word())
						.then(Commands.argument("name", StringArgumentType.word())
							.then(Commands.argument("words", StringArgumentType.greedyString())
								.executes(GagCommands::generateGag)
							)
						)
					)
				)
			)
		}
	}
}