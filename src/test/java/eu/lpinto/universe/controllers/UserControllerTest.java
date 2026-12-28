package eu.lpinto.universe.controllers;

import eu.lpinto.universe.controllers.exceptions.PreConditionException;
import eu.lpinto.universe.persistence.entities.EmailValidation;
import eu.lpinto.universe.persistence.entities.User;
import eu.lpinto.universe.persistence.facades.EmailValidationFacade;
import eu.lpinto.universe.persistence.facades.TokenFacade;
import eu.lpinto.universe.persistence.facades.UserFacade;
import java.util.HashMap;
import javax.ejb.SessionContext;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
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

    @Mock
    private SessionContext sessionContext;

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
        verifyNoInteractions(emailController, emailValidationFacade, imageController, sessionContext);
    }

    @Test
    public void createIsRolledBackWhenTheEmailValidationFails() throws Exception {
        RuntimeException failure = new RuntimeException("database is down");
        doThrow(failure).when(emailValidationFacade).create(any(EmailValidation.class));

        assertSame(failure, assertThrows(RuntimeException.class, () -> controller.doCreate(null, new HashMap<>(), userToValidate())));

        verify(sessionContext).setRollbackOnly();
        verifyNoInteractions(emailController);
    }

    @Test
    public void createIsRolledBackWhenTheEmailValidationIsRefused() throws Exception {
        PreConditionException failure = new PreConditionException("smtp address", "cannot be missing");
        doThrow(failure).when(emailValidationFacade).create(any(EmailValidation.class));

        assertSame(failure, assertThrows(PreConditionException.class, () -> controller.doCreate(null, new HashMap<>(), userToValidate())));

        verify(sessionContext).setRollbackOnly();
    }

    @Test
    public void createKeepsTheOriginalErrorWithoutATransaction() throws Exception {
        RuntimeException failure = new RuntimeException("database is down");
        doThrow(failure).when(emailValidationFacade).create(any(EmailValidation.class));
        doThrow(new IllegalStateException("no transaction")).when(sessionContext).setRollbackOnly();

        assertSame(failure, assertThrows(RuntimeException.class, () -> controller.doCreate(null, new HashMap<>(), userToValidate())));
    }

    private static User userToValidate() {
        User user = new User(EMAIL, "secret", "Ana");
        user.setBaseUrl("http://localhost");
        return user;
    }
}
