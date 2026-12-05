package fuzs.iteminteractions.fabric.impl.client;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Sets {@code key = value} lines in a TOML config file's text, keeping comments and everything else as it is. The config
 * is written by Forge Config API Port, which watches the file and reloads it, so editing the text is how a screen saves.
 */
final class TomlValues {

    private TomlValues() {}

    /** Returns {@code text} with the value of {@code key} replaced; unchanged when the key is not there. */
    static String set(String text, String key, String value) {
        Pattern line = Pattern.compile("^(" + Pattern.quote(key) + "\\s*=\\s*)(.*)$", Pattern.MULTILINE);
        Matcher m = line.matcher(text);
        return m.find() ? m.replaceFirst(Matcher.quoteReplacement(m.group(1) + value)) : text;
    }

    /** Formats a value the way the config file stores it: enums as quoted names, everything else as is. */
    static String format(Object value) {
        return value instanceof Enum<?> e ? "\"" + e.name() + "\"" : String.valueOf(value);
    }

    static String setAll(String text, List<String> keys, List<Object> values) {
        for (int i = 0; i < keys.size(); i++) text = set(text, keys.get(i), format(values.get(i)));
        return text;
    }
}
