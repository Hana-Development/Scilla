package org.hanayori.scilla.utils.chat.message;

import lombok.experimental.UtilityClass;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.entity.Player;
import org.hanayori.aster.util.text.TextUtil;

@UtilityClass
public class MessageUtils {

    private static final LegacyComponentSerializer LEGACY_SECTION = LegacyComponentSerializer.legacySection();

    public void sendCenteredMessage(Player player, String message) {
        if (message == null || message.isEmpty()) {
            player.sendRichMessage("");
            return;
        }

        int messageWidth = calculateTextWidth(LEGACY_SECTION.serialize(TextUtil.colorize(message)));
        String padding = getPadding(messageWidth);

        player.sendRichMessage(padding + message);
    }

    public String centeredMessage(String message) {
        if (message == null || message.isEmpty()) {
            return "";
        }

        int messageWidth = calculateTextWidth(LEGACY_SECTION.serialize(TextUtil.colorize(message)));
        String padding = getPadding(messageWidth);

        return padding + message;
    }

    public String getPadding(int messageWidth) {
        int halvedMessageWidth = messageWidth / 2;
        int totalPadding = 154 - halvedMessageWidth;
        int spaceLength = DefaultFontInfo.SPACE.getLength() + 1;
        int numSpaces = totalPadding / spaceLength;

        return " ".repeat(Math.max(0, numSpaces));
    }

    public int calculateTextWidth(String text) {
        int messageWidth = 0;
        boolean previousCode = false;
        boolean isBold = false;

        for (char c : text.toCharArray()) {
            if (c == '§') {
                previousCode = true;
            } else if (previousCode) {
                previousCode = false;
                isBold = (c == 'l' || c == 'L');
            } else {
                DefaultFontInfo dFI = DefaultFontInfo.getDefaultFontInfo(c);
                messageWidth += isBold ? dFI.getBoldLength() : dFI.getLength();
                messageWidth++;
            }
        }
        return messageWidth;
    }
}
