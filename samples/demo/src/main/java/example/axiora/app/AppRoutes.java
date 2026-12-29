/*
 * Axiora | AppRoutes.java
 * Lists the demo's page components in matching order.
 */

package example.axiora.app;

import example.axiora.app.features.users.detail.UserDetail;
import example.axiora.app.features.users.list.UserList;
import example.axiora.app.pages.controls.Controls;
import example.axiora.app.pages.notfound.NotFound;
import example.axiora.app.pages.playground.Playground;
import io.axiora.router.Route;
import io.axiora.router.Routes;

@Routes(
{
    @Route(path = "/", component = Playground.class),
    @Route(path = "/users", component = UserList.class),
    @Route(path = "/users/:id", component = UserDetail.class),
    @Route(path = "/ui", component = Controls.class),
    @Route(path = "**", component = NotFound.class)
})
public class AppRoutes
{
}
