/*
 * Axiora | UiExecutor.java
 * Schedules background completions on the JavaFX Application Thread.
 */

package io.axiora.async;

import io.axiora.core.Injectable;
import javafx.application.Platform;
import java.util.Objects;
import java.util.concurrent.Executor;

@Injectable
public final class UiExecutor implements Executor
{
    @Override
    public void execute(Runnable command)
    {
        Platform.runLater(Objects.requireNonNull(command));
    }
}
