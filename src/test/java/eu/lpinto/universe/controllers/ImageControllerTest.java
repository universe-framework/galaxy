package eu.lpinto.universe.controllers;

import eu.lpinto.universe.controllers.exceptions.PreConditionException;
import eu.lpinto.universe.persistence.entities.Image;
import eu.lpinto.universe.persistence.facades.ImageFacade;
import java.util.HashMap;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@RunWith(MockitoJUnitRunner.class)
public class ImageControllerTest {

    @Mock
    private ImageFacade facade;

    @InjectMocks
    private ImageController controller;

    @Test
    public void deleteRemovesTheImage() throws Exception {
        Image image = new Image("http://localhost/images/User/1/missing.png");

        controller.doDelete(1L, new HashMap<>(), image);

        verify(facade).remove(image);
    }

    @Test
    public void deleteRefusesAnInvalidUrl() {
        assertThrows(PreConditionException.class,
                     () -> controller.doDelete(1L, new HashMap<>(), new Image("http://localhost/images/../1/missing.png")));
        assertThrows(PreConditionException.class,
                     () -> controller.doDelete(1L, new HashMap<>(), new Image("http://localhost/images/User/../missing.png")));

        verifyNoInteractions(facade);
    }
}
