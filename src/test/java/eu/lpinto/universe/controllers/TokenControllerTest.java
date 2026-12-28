package eu.lpinto.universe.controllers;

import eu.lpinto.universe.api.util.Digest;
import eu.lpinto.universe.persistence.entities.User;
import eu.lpinto.universe.persistence.facades.TokenFacade;
import eu.lpinto.universe.persistence.facades.UserFacade;
import java.util.HashSet;
import java.util.Set;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class TokenControllerTest {

    private static final String EMAIL = "ana@example.com";

    @Mock
    private TokenFacade facade;

    @Mock
    private UserFacade userFacade;

    @InjectMocks
    private TokenController controller;

    @Test
    public void everyLoginGetsItsOwnToken() throws Exception {
        when(userFacade.findByEmailAndEnable(EMAIL)).thenReturn(new User(EMAIL, Digest.getSHA("secret")));
        Set<String> tokens = new HashSet<>();

        for (int i = 0; i < 1000; i++) {
            String token = controller.login(new User(EMAIL, "secret")).getToken();

            assertTrue(token.matches("[0-9a-f]{128}"));
            assertTrue(tokens.add(token));
        }
    }
}
