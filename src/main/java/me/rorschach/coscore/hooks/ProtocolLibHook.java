package me.rorschach.coscore.hooks;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.reflect.StructureModifier;
import com.comphenix.protocol.wrappers.WrappedChatComponent;
import me.rorschach.coscore.CosConfig;
import me.rorschach.coscore.CubeOSlaviaCore;
import me.rorschach.coscore.classes.EmojiPacks;

import java.util.AbstractMap;
import java.util.List;

public final class ProtocolLibHook {

    public static void register() {
        ProtocolManager manager = ProtocolLibrary.getProtocolManager();
        CubeOSlaviaCore.getInstance().getLogger().info("ProtocolLib Hooked!");
        manager.addPacketListener(new PacketAdapter(CubeOSlaviaCore.getInstance(), PacketType.Play.Server.SYSTEM_CHAT) {

            @Override
            public void onPacketSending(PacketEvent event) {

                List<EmojiPacks> packs = CosConfig.getInstance().getEmojiPacks();

                StructureModifier<WrappedChatComponent> chatComponents = event.getPacket().getChatComponents();

                for (int i = 0; i < chatComponents.size(); i++) {
                    WrappedChatComponent component = chatComponents.read(i);

                    if (component != null) {
                        String json = component.getJson();

                        String finalJson = packs.stream()
                                .flatMap(pack -> pack.getEmojiList().stream()
                                        .flatMap(emoji -> pack.getEmojis().get(emoji).stream()
                                                .map(text -> new AbstractMap.SimpleEntry<>(":" + text + ":", emoji))))

                                .reduce(json,
                                        (currentJson, entry) -> currentJson.replace(entry.getKey(), entry.getValue()),
                                        (s1, s2) -> s1);

                        chatComponents.write(i, WrappedChatComponent.fromJson(finalJson));
                    }
                }

            }


        });
    }

}
