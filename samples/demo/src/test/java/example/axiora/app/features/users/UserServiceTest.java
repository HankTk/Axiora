/*
 * Axiora | UserServiceTest.java
 * Tests shared user data and independent form state.
 */

package example.axiora.app.features.users;

import example.axiora.app.App;
import example.axiora.app.features.users.list.UserList;
import io.axiora.core.Injector;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UserServiceTest
{
    @Test
    void sharesUserChangesButKeepsDraftsLocal()
    {
        var injector = Injector.forRoot(App.class);
        assertSame(injector.get(UserService.class), injector.get(UserDirectory.class));
        var first = injector.createComponent(UserList.class);
        var second = injector.createComponent(UserList.class);
        second.newUser.set("Draft");
        first.newUser.set("  Morgan  ");
        first.addUser();
        assertEquals("", first.newUser.get());
        assertEquals("Draft", second.newUser.get());
        assertEquals(4, second.userCount.get());
        User added = second.users.get().getLast();
        assertEquals("Morgan", added.name());
        second.removeUser(added);
        assertEquals(3, first.userCount.get());
        first.clearUsers();
        assertTrue(second.users.get().isEmpty());
        assertEquals(3, Injector.forRoot(App.class).get(UserDirectory.class).userCount().get());
    }

    @Test
    void validatesAndResetsTheUserForm()
    {
        var component = new UserList(new UserService());
        component.name.input("  ");
        component.addUser();
        assertTrue(component.form.touched.get());
        assertEquals("required", component.name.error.get());
        assertEquals(3, component.userCount.get());
        component.name.input("Morgan");
        assertTrue(component.canAdd.get());
        component.addUser();
        assertEquals(4, component.userCount.get());
        assertFalse(component.form.dirty.get());
        assertFalse(component.form.touched.get());
        assertFalse(component.canAdd.get());
    }

    @Test
    void rejectsBlankNamesAndPreservesUniqueIdsAfterClear()
    {
        var service = new UserService();
        assertFalse(service.addUser("  "));
        assertEquals(3, service.userCount.get());
        User original = service.users.get().getLast();
        service.clearUsers();
        assertTrue(service.addUser(original.name()));
        assertTrue(service.users.get().getFirst().id() > original.id());
        assertThrows(UnsupportedOperationException.class, () -> service.users.get().clear());
    }
}
