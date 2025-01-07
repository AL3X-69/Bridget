package dev.alex6.bridget.util;

import com.google.common.collect.Lists;
import discord4j.core.object.component.ActionRow;
import discord4j.core.object.component.Button;

import java.text.Normalizer;
import java.util.List;

public class DiscordUtils {
    public static List<ActionRow> buildRowsForComponent(List<Button> buttons) {
        return Lists.partition(buttons, 5).stream().map(ActionRow::of).toList();
    }

    public static String sanitizeString(String s) {
        return Normalizer.normalize(s.toLowerCase().replace(" ", "_"), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }
}
