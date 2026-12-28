package eu.lpinto.universe.api.filters;

import java.net.URI;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.Request;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class AccessTokenValidationTest {

    @Test
    public void creatingAWorkerNeedsAToken() {
        ContainerRequestContext request = post("workers");

        new AccessTokenValidation().filter(request);

        ArgumentCaptor<Response> response = ArgumentCaptor.forClass(Response.class);
        verify(request).abortWith(response.capture());
        assertEquals(401, response.getValue().getStatus());
    }

    @Test
    public void loginNeedsNoToken() {
        ContainerRequestContext request = post("tokens");

        new AccessTokenValidation().filter(request);

        verify(request, never()).abortWith(any(Response.class));
    }

    private static ContainerRequestContext post(final String path) {
        UriInfo uriInfo = mock(UriInfo.class);
        when(uriInfo.getAbsolutePath()).thenReturn(URI.create("http://localhost/api/" + path));
        when(uriInfo.getQueryParameters()).thenReturn(new MultivaluedHashMap<>());

        Request method = mock(Request.class);
        when(method.getMethod()).thenReturn("POST");

        ContainerRequestContext request = mock(ContainerRequestContext.class);
        when(request.getHeaders()).thenReturn(new MultivaluedHashMap<>());
        when(request.getUriInfo()).thenReturn(uriInfo);
        when(request.getRequest()).thenReturn(method);
        return request;
    }
}
