package org.hanayori.scilla.utils;

import org.hanayori.scilla.config.impl.MainConfig;
import org.hanayori.scilla.config.impl.MessageConfig;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MessageTest {

    @Test
    void initPopulatesEveryMessageFieldAndResolvesPrefix() throws IllegalAccessException {
        MessageConfig messageConfig = new MessageConfig();
        String announceMessage = new MainConfig.AutoStart.Announce().getMessage();

        Message.init(messageConfig, announceMessage);

        for (Field field : Message.class.getDeclaredFields()) {
            if (!Modifier.isPublic(field.getModifiers())
                    || !Modifier.isStatic(field.getModifiers())
                    || field.getType() != String.class) {
                continue;
            }
            String value = (String) field.get(null);
            assertNotNull(value, "Message." + field.getName() + " must not be null");
            assertFalse(value.isEmpty(), "Message." + field.getName() + " must not be empty");
            assertFalse(
                    value.contains("<prefix>"),
                    "Message." + field.getName() + " must have <prefix> resolved");
        }

        assertTrue(Message.SET_SPAWN.contains(messageConfig.getPrefix()));
        assertNotNull(messageConfig.getScenario().getNoClean().getBossBar());
        assertNotNull(messageConfig.getScenario().getDoNotDisturb().getBossBar());
    }

    @Test
    void initHandlesNullNestedSectionGracefully() throws Exception {
        MessageConfig messageConfig = new MessageConfig();
        Field gameField = MessageConfig.class.getDeclaredField("game");
        gameField.setAccessible(true);
        gameField.set(messageConfig, null);

        Message.init(messageConfig, (MainConfig) null);

        assertNotNull(Message.GAME_WIN);
        assertFalse(Message.GAME_WIN.isEmpty());
    }
}
