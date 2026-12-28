package eu.lpinto.universe.controllers;

import eu.lpinto.universe.persistence.entities.User;
import eu.lpinto.universe.persistence.facades.UserFacade;
import eu.lpinto.universe.util.UniverseFundamentals;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class UserControllerUpdateTest {

    @Mock
    private UserFacade facade;

    @InjectMocks
    private UserController controller;

    @Test
    public void updateKeepsTheValuesOfTheEditedUser() throws Exception {
        lenient().when(facade.retrieve(1L)).thenReturn(user(1L, true, "one"));
        lenient().when(facade.retrieve(2L)).thenReturn(user(2L, false, "two"));
        Map<String, Object> options = new HashMap<>();
        options.put(UniverseFundamentals.AUTH_GOD, true);
        User edited = new User(2L);

        controller.update(1L, options, edited);

        verify(facade).edit(edited);
        assertEquals(false, edited.getGod());
        assertEquals("two", edited.getPassword());
    }

    private static User user(final Long id, final Boolean god, final String password) {
        User user = new User(id, god);
        user.setPassword(password);
        return user;
    }
}
