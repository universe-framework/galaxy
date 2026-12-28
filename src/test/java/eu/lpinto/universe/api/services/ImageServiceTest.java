package eu.lpinto.universe.api.services;

import javax.ws.rs.container.AsyncResponse;
import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.core.Response;
import org.jboss.resteasy.plugins.providers.multipart.MultipartFormDataInput;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

public class ImageServiceTest {

    @Test
    public void fileNameHasNoFolders() {
        assertEquals("cat.png", fileName("cat.png"));
        assertEquals("cat.png", fileName("photos/cat.png"));
        assertEquals("cat.png", fileName("C:\\photos\\cat.png"));
        assertEquals("cat.png", fileName("../cat.png"));
    }

    @Test
    public void entityNameIsASimpleName() throws Exception {
        AsyncResponse asyncResponse = mock(AsyncResponse.class);
        MultipartFormDataInput input = mock(MultipartFormDataInput.class);

        new ImageService().uploadFile(asyncResponse, null, null, 1L, "a/b", 1L, input);

        ArgumentCaptor<Object> response = ArgumentCaptor.forClass(Object.class);
        verify(asyncResponse).resume(response.capture());
        assertEquals(422, ((Response) response.getValue()).getStatus());
        verifyNoInteractions(input);
    }

    private static String fileName(final String name) {
        MultivaluedMap<String, String> header = new MultivaluedHashMap<>();
        header.putSingle("Content-Disposition", "form-data; name=\"attachment\"; filename=\"" + name + "\"");
        return ImageService.getFileName(header);
    }
}
