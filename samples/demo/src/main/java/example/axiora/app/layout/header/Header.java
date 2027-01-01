/*
 * Axiora | Header.java
 * Displays localized branding and changes the language of the current view.
 */

package example.axiora.app.layout.header;

import io.axiora.core.Component;
import io.axiora.core.Inject;
import io.axiora.core.InjectionToken;
import io.axiora.core.Provider;
import io.axiora.core.Self;
import io.axiora.i18n.I18n;
import io.axiora.reactive.Computed;
import io.axiora.reactive.Signal;
import io.axiora.ui.AxButton.AxButton;
import io.axiora.ui.AxButtonGroup.AxButtonGroup;
import io.axiora.ui.AxCloseButton.AxCloseButton;
import io.axiora.ui.AxModal.AxModal;
import java.util.Locale;
import static io.axiora.reactive.Signals.computed;
import static io.axiora.reactive.Signals.signal;

@Component(
    imports =
    {
        AxButtonGroup.class,
        AxCloseButton.class,
        AxButton.class,
        AxModal.class
    },
    selector = "app-header",
    templateUrl = "header.html",
    styleUrl = "header.css",
    providers =
    {
        @Provider(provide = Header.AppName.class, useValue = "Axiora"),
        @Provider(provide = Header.Subtitle.class, useValue = "header.subtitle")
    }
)
public class Header
{
    public interface AppName extends InjectionToken<String>
    {
    }

    public interface Subtitle extends InjectionToken<String>
    {
    }

    public final Signal<Boolean> settingsOpen = signal(false);
    private final I18n messages;
    public final Computed<Boolean> japanese;
    public final Signal<String> title;
    public final String subtitle;

    public Header(
            @Self @Inject(AppName.class) String name,
            @Self @Inject(Subtitle.class) String subtitle,
            I18n messages)
    {
        this.messages = messages;
        japanese = computed(() -> messages.getLocale().getLanguage().equals("ja"));
        title = signal(name);
        this.subtitle = subtitle;
    }

    public void setLanguage(String language)
    {
        messages.setLocale(Locale.forLanguageTag(language));
    }
}
