package dev.alex6.bridget.util;

import com.google.common.collect.Lists;
import discord4j.core.object.component.ActionRow;
import discord4j.core.object.component.Button;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.NonNull;

import java.text.Normalizer;
import java.time.Instant;
import java.time.temporal.Temporal;
import java.util.List;

public class DiscordUtils {
    public static @NonNull @Unmodifiable List<ActionRow> buildRowsForComponent(List<Button> buttons) {
        return Lists.partition(buttons, 5).stream().map(ActionRow::of).toList();
    }

    public static @NonNull String sanitizeString(@NonNull String s) {
        return Normalizer.normalize(s.toLowerCase().replace(" ", "_"), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }

    public static @NonNull String getTimestamp(@NonNull Instant instant, String format) {
        return String.format("<t:%d:%s>", instant.getEpochSecond(), format);
    }

    public static @NonNull String getTimestamp(@NonNull Instant instant) {
        return getTimestamp(instant, "f");
    }
}
