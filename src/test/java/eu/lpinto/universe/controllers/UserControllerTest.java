package eu.lpinto.universe.controllers;

import eu.lpinto.universe.controllers.exceptions.PreConditionException;
import eu.lpinto.universe.persistence.entities.User;
import eu.lpinto.universe.persistence.facades.EmailValidationFacade;
import eu.lpinto.universe.persistence.facades.TokenFacade;
import eu.lpinto.universe.persistence.facades.UserFacade;
import java.util.HashMap;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class UserControllerTest {

    private static final String EMAIL = "ana@example.com";

    @Mock
    private UserFacade facade;

    @Mock
    private TokenFacade tokenFacade;

    @Mock
    private EmailController emailController;

    @Mock
    private ImageController imageController;

    @Mock
    private EmailValidationFacade emailValidationFacade;

    @InjectMocks
    private UserController controller;

    @Test
    public void createRefusesAnEmailAlreadyUsed() throws Exception {
        when(facade.findByEmail(EMAIL)).thenReturn(new User(1L));
        User newUser = new User(EMAIL, "secret", "Ana");
        newUser.setBaseUrl("http://localhost");

        PreConditionException ex = assertThrows(PreConditionException.class,
                                                () -> controller.doCreate(null, new HashMap<>(), newUser));

        assertArrayEquals(new String[]{"used"}, ex.getErrors().get("email"));
        verify(facade, never()).create(any(User.class));
        verifyNoInteractions(emailController, emailValidationFacade, imageController);
    }

    @Test
    public void createSavesAUserWithANewEmail() throws Exception {
        User newUser = new User(EMAIL, "secret", "Ana");

        controller.doCreate(null, new HashMap<>(), newUser);

        verify(facade).create(newUser);
        verifyNoInteractions(emailController, emailValidationFacade, imageController);
    }
}
