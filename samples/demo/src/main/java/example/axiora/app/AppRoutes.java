/*
 * Axiora | AppRoutes.java
 * Lists the demo's page components in matching order.
 */

package example.axiora.app;

import example.axiora.app.features.users.detail.UserDetail;
import example.axiora.app.features.users.list.UserList;
import example.axiora.app.pages.controls.AccordionExample.AccordionExample;
import example.axiora.app.pages.controls.AlertExample.AlertExample;
import example.axiora.app.pages.controls.BadgeExample.BadgeExample;
import example.axiora.app.pages.controls.BreadcrumbExample.BreadcrumbExample;
import example.axiora.app.pages.controls.ButtonExample.ButtonExample;
import example.axiora.app.pages.controls.ButtonGroupExample.ButtonGroupExample;
import example.axiora.app.pages.controls.CardExample.CardExample;
import example.axiora.app.pages.controls.CarouselExample.CarouselExample;
import example.axiora.app.pages.controls.ChartExample.ChartExample;
import example.axiora.app.pages.controls.CheckboxExample.CheckboxExample;
import example.axiora.app.pages.controls.CloseButtonExample.CloseButtonExample;
import example.axiora.app.pages.controls.CollapseExample.CollapseExample;
import example.axiora.app.pages.controls.CombinedExample.CombinedExample;
import example.axiora.app.pages.controls.DataGridExample.DataGridExample;
import example.axiora.app.pages.controls.DatePickerExample.DatePickerExample;
import example.axiora.app.pages.controls.DialogExample.DialogExample;
import example.axiora.app.pages.controls.DropdownExample.DropdownExample;
import example.axiora.app.pages.controls.ListGroupExample.ListGroupExample;
import example.axiora.app.pages.controls.ModalExample.ModalExample;
import example.axiora.app.pages.controls.NavExample.NavExample;
import example.axiora.app.pages.controls.NavbarExample.NavbarExample;
import example.axiora.app.pages.controls.OffcanvasExample.OffcanvasExample;
import example.axiora.app.pages.controls.PaginationExample.PaginationExample;
import example.axiora.app.pages.controls.PlaceholderExample.PlaceholderExample;
import example.axiora.app.pages.controls.PopoverExample.PopoverExample;
import example.axiora.app.pages.controls.ProgressExample.ProgressExample;
import example.axiora.app.pages.controls.RadioButtonExample.RadioButtonExample;
import example.axiora.app.pages.controls.ScrollspyExample.ScrollspyExample;
import example.axiora.app.pages.controls.SelectExample.SelectExample;
import example.axiora.app.pages.controls.SpinnerExample.SpinnerExample;
import example.axiora.app.pages.controls.TableExample.TableExample;
import example.axiora.app.pages.controls.TabsExample.TabsExample;
import example.axiora.app.pages.controls.TextFieldExample.TextFieldExample;
import example.axiora.app.pages.controls.ToastExample.ToastExample;
import example.axiora.app.pages.controls.TooltipExample.TooltipExample;
import example.axiora.app.pages.controls.TreeViewExample.TreeViewExample;
import example.axiora.app.pages.notfound.NotFound;
import example.axiora.app.pages.playground.Playground;
import io.axiora.router.Route;
import io.axiora.router.Routes;

@Routes(
{
    @Route(path = "/", component = Playground.class),
    @Route(path = "/users", component = UserList.class),
    @Route(path = "/users/:id", component = UserDetail.class),
    @Route(path = "/ui", component = ButtonExample.class),
    @Route(path = "/ui/examples", component = CombinedExample.class),
    @Route(path = "/ui/accordion", component = AccordionExample.class),
    @Route(path = "/ui/alert", component = AlertExample.class),
    @Route(path = "/ui/badge", component = BadgeExample.class),
    @Route(path = "/ui/breadcrumb", component = BreadcrumbExample.class),
    @Route(path = "/ui/button", component = ButtonExample.class),
    @Route(path = "/ui/button-group", component = ButtonGroupExample.class),
    @Route(path = "/ui/card", component = CardExample.class),
    @Route(path = "/ui/carousel", component = CarouselExample.class),
    @Route(path = "/ui/chart", component = ChartExample.class),
    @Route(path = "/ui/checkbox", component = CheckboxExample.class),
    @Route(path = "/ui/close-button", component = CloseButtonExample.class),
    @Route(path = "/ui/collapse", component = CollapseExample.class),
    @Route(path = "/ui/data-grid", component = DataGridExample.class),
    @Route(path = "/ui/date-picker", component = DatePickerExample.class),
    @Route(path = "/ui/dialog", component = DialogExample.class),
    @Route(path = "/ui/dropdown", component = DropdownExample.class),
    @Route(path = "/ui/list-group", component = ListGroupExample.class),
    @Route(path = "/ui/modal", component = ModalExample.class),
    @Route(path = "/ui/nav", component = NavExample.class),
    @Route(path = "/ui/navbar", component = NavbarExample.class),
    @Route(path = "/ui/offcanvas", component = OffcanvasExample.class),
    @Route(path = "/ui/pagination", component = PaginationExample.class),
    @Route(path = "/ui/placeholder", component = PlaceholderExample.class),
    @Route(path = "/ui/popover", component = PopoverExample.class),
    @Route(path = "/ui/progress", component = ProgressExample.class),
    @Route(path = "/ui/radio-button", component = RadioButtonExample.class),
    @Route(path = "/ui/scrollspy", component = ScrollspyExample.class),
    @Route(path = "/ui/select", component = SelectExample.class),
    @Route(path = "/ui/spinner", component = SpinnerExample.class),
    @Route(path = "/ui/table", component = TableExample.class),
    @Route(path = "/ui/tabs", component = TabsExample.class),
    @Route(path = "/ui/text-field", component = TextFieldExample.class),
    @Route(path = "/ui/toast", component = ToastExample.class),
    @Route(path = "/ui/tooltip", component = TooltipExample.class),
    @Route(path = "/ui/tree-view", component = TreeViewExample.class),
    @Route(path = "**", component = NotFound.class)
})
public class AppRoutes
{
}
