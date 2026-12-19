package org.hanayori.scilla.announce;

import com.google.common.io.ByteArrayDataInput;
import com.google.common.io.ByteStreams;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.hanayori.scilla.config.impl.MainConfig;
import org.hanayori.scilla.utils.TimeFormatUtils;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AnnounceServiceTest {

    @Test
    void payloadBroadcastsConfiguredMessageToWholeProxy() throws Exception {
        MainConfig.ProxyAnnounce config = new MainConfig.ProxyAnnounce();
        set(config, "message", List.of("<prefix> first", "<red><host> on <server>"));
        set(config, "command", "/join <server>");
        set(config, "hover", "Go to <server>");

        ByteArrayDataInput in = ByteStreams.newDataInput(AnnounceService.broadcastPayload(
                AnnounceService.joinMessage(config, "UHC", "Lotiny", "uhc-1", null)));

        assertEquals("MessageRaw", in.readUTF());
        assertEquals("ALL", in.readUTF());
        Component message = GsonComponentSerializer.gson().deserialize(in.readUTF());
        PlainTextComponentSerializer plain = PlainTextComponentSerializer.plainText();
        assertEquals("UHC first\nLotiny on uhc-1", plain.serialize(message));
        assertEquals(ClickEvent.runCommand("/join uhc-1"), message.clickEvent());
        assertEquals("Go to uhc-1", plain.serialize((Component) message.hoverEvent().value()));
    }

    @Test
    void timeLineOnlyShowsDuringCountdown() throws Exception {
        MainConfig.ProxyAnnounce config = new MainConfig.ProxyAnnounce();
        set(config, "message", List.of("open", "in <time>"));
        PlainTextComponentSerializer plain = PlainTextComponentSerializer.plainText();

        assertEquals(
                "open\nin 01:00",
                plain.serialize(AnnounceService.joinMessage(config, "", "", "", TimeFormatUtils.formatTime(60))));
        assertEquals("open", plain.serialize(AnnounceService.joinMessage(config, "", "", "", null)));
    }

    @Test
    void autoAnnouncesAtConfiguredSecondsBeforeStart() throws Exception {
        MainConfig.ProxyAnnounce.Auto auto = new MainConfig.ProxyAnnounce.Auto();
        assertFalse(AnnounceService.isAutoDue(auto, 60, false, 30_000L), "off by default");

        set(auto, "enabled", true);
        set(auto, "beforeStart", List.of(300, 60));
        assertTrue(AnnounceService.isAutoDue(auto, 300, false, 30_000L));
        assertTrue(AnnounceService.isAutoDue(auto, 60, false, 29_950L), "tolerates timer drift");
        assertFalse(AnnounceService.isAutoDue(auto, 61, false, 30_000L));
        assertFalse(AnnounceService.isAutoDue(auto, 60, false, 24_999L), "just announced");
        assertFalse(AnnounceService.isAutoDue(auto, 60, true, 30_000L), "skipped while whitelisted");
    }

    private static void set(Object target, String name, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        field.set(target, value);
    }
}
