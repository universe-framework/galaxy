package eu.lpinto.universe.controllers;

import eu.lpinto.universe.api.util.Digest;
import eu.lpinto.universe.persistence.entities.User;
import eu.lpinto.universe.persistence.facades.UserFacade;
import java.util.HashSet;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class UserControllerRecoverPasswordTest {

    private static final String EMAIL = "ana@example.com";

    @Mock
    private UserFacade facade;

    @Mock
    private EmailController emailController;

    @InjectMocks
    private UserController controller;

    @Test
    public void everyRecoverySendsANewPassword() throws Exception {
        User user = new User(EMAIL, "old");
        when(facade.findByEmail(EMAIL)).thenReturn(user);

        for (int i = 0; i < 1000; i++) {
            controller.recoverPassword("en", EMAIL);
        }

        ArgumentCaptor<String> password = ArgumentCaptor.forClass(String.class);
        verify(emailController, times(1000)).recoverPassword(eq("en"), eq(EMAIL), password.capture());
        assertEquals(1000, new HashSet<>(password.getAllValues()).size());
        assertEquals(Digest.getSHA(password.getValue()), user.getPassword());
    }
}
