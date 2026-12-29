/*
 * Axiora | NotFound.java
 * Provides a fallback for unknown application routes.
 */

package example.axiora.app.pages.notfound;

import io.axiora.core.Component;
import io.axiora.ui.AxCard.AxCard;

@Component(
    selector = "app-not-found",
    templateUrl = "not-found.html",
    imports = AxCard.class
)
public class NotFound
{
}
