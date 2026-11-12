package net.galaxyy.chatgags.client

import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback
import net.fabricmc.fabric.api.client.command.v2.ClientCommands
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents
import net.fabricmc.fabric.api.command.v2.ArgumentTypeRegistry
import net.fabricmc.fabric.api.resource.v1.ResourceLoader
import net.galaxyy.chatgags.client.commands.GagArgumentType
import net.galaxyy.chatgags.client.commands.GagCommands
import net.galaxyy.chatgags.client.commands.GagSuggestionsClient
import net.galaxyy.chatgags.client.events.*
import net.galaxyy.chatgags.client.gags.GagReloadListener
import net.minecraft.commands.synchronization.SingletonArgumentInfo
import net.minecraft.resources.Identifier
import net.minecraft.server.packs.PackType
import org.slf4j.LoggerFactory

object ChatGagsClient : ClientModInitializer {
	const val MOD_ID: String = "chat_gags"

	val LOGGER = LoggerFactory.getLogger(MOD_ID)
	override fun onInitializeClient() {
		ArgumentTypeRegistry.registerArgumentType(
			id("gag"),
			GagArgumentType().javaClass,
			SingletonArgumentInfo.contextFree(::GagArgumentType)
		)
		ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(
			id("custom_gags"), GagReloadListener
		)

		ClientSendMessageEvents.ALLOW_CHAT.register(AllowChatMessageEvent())
		ClientSendMessageEvents.ALLOW_COMMAND.register(AllowCommandEvent())
		ClientSendMessageEvents.MODIFY_CHAT.register(ModifyChatMessageEvent())
		ClientSendMessageEvents.MODIFY_COMMAND.register(ModifyCommandEvent())
		ClientReceiveMessageEvents.ALLOW_CHAT.register(ReceiveChatMessageEvent())

		ClientCommandRegistrationCallback.EVENT.register { dispatcher, context ->
			dispatcher.register(ClientCommands.literal("gag")
				.executes(GagCommands::getGag)
				.then(ClientCommands.literal("set")
					.then(ClientCommands.argument("gag", GagArgumentType())
						.suggests(GagSuggestionsClient())
						.executes(GagCommands::setGag)
					)
				)
			)
		}
	}

	fun id(path: String): Identifier
			= Identifier.fromNamespaceAndPath(MOD_ID, path)

	//TODO: Setting for letting others gag you

}