package eu.lpinto.universe.controllers;

import java.io.InputStream;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class EmailTemplateTest {

    @Test
    public void portugueseRecoveryEmailHasTheNewPassword() throws Exception {
        try (InputStream template = EmailController.class.getClassLoader().getResourceAsStream("default_password_recovery-pt.html")) {
            String body = EmailController.streamToString(template);

            assertTrue(body.contains("email: ${email}<"));
            assertTrue(body.contains("password: ${password}<"));
            assertFalse(body.contains("${newPassword}"));
        }
    }
}
