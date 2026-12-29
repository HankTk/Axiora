/*
 * Axiora | I18n.java
 * Resolves localized text and formats arguments for one reactive view.
 */

package io.axiora.i18n;

import io.axiora.core.Injectable;
import io.axiora.reactive.Signal;
import java.text.MessageFormat;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.Objects;
import java.util.ResourceBundle;
import static io.axiora.reactive.Signals.signal;

@Injectable
public final class I18n
{
    private static final ResourceBundle.Control CONTROL =
            ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES);

    private record Catalog(Locale locale, ResourceBundle messages)
    {
    }

    private final String baseName;
    private final ResourceBundle english;
    private final Signal<Catalog> catalog;

    public I18n()
    {
        this("i18n.messages", Locale.getDefault(Locale.Category.DISPLAY));
    }

    private I18n(String baseName, Locale locale)
    {
        this.baseName = Objects.requireNonNull(baseName);
        english = loadBundle(Locale.ENGLISH);
        catalog = signal(load(locale));
    }

    public static I18n of(String baseName, Locale locale)
    {
        return new I18n(baseName, locale);
    }

    private Catalog load(Locale locale)
    {
        Objects.requireNonNull(locale);
        return new Catalog(locale, Locale.ENGLISH.equals(locale) ? english : loadBundle(locale));
    }

    private ResourceBundle loadBundle(Locale locale)
    {
        try
        {
            return ResourceBundle.getBundle(baseName, locale, CONTROL);
        }
        catch (MissingResourceException missing)
        {
            // Applications without a bundle can still render their original HTML.
            return null;
        }
    }

    public Locale getLocale()
    {
        return catalog.get().locale();
    }

    public void setLocale(Locale locale)
    {
        catalog.set(load(locale));
    }

    public String translate(String key, Object... arguments)
    {
        return translateOrDefault(key, key, arguments);
    }

    public String translateOrDefault(String key, String fallback, Object... arguments)
    {
        Catalog current = catalog.get();
        ResourceBundle messages = current.messages();
        if (messages == null || !messages.containsKey(key))
        {
            if (english == null || !english.containsKey(key))
            {
                return fallback;
            }
            messages = english;
        }
        String pattern = messages.getString(key);
        return arguments.length == 0 ? pattern : new MessageFormat(pattern, current.locale()).format(arguments);
    }
}
