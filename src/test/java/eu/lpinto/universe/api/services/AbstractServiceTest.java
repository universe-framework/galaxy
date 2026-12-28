package eu.lpinto.universe.api.services;

import java.net.URI;
import java.util.Arrays;
import java.util.Map;
import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.core.UriInfo;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class AbstractServiceTest {

    private static final URI REQUEST_URI = URI.create("http://localhost/api/things");

    private final AbstractService service = new AbstractService() {
    };
    private final MultivaluedMap<String, String> query = new MultivaluedHashMap<>();
    private final UriInfo uriInfo = mock(UriInfo.class);

    @Before
    public void setUp() {
        when(uriInfo.getQueryParameters()).thenReturn(query);
        when(uriInfo.getRequestUri()).thenReturn(REQUEST_URI);
    }

    @Test
    public void buildOptionsIgnoresIdentityQueryParameters() {
        query.putSingle("user", "99");
        query.putSingle("userID", "99");
        query.putSingle("GOD", "true");

        Map<String, Object> options = service.buildOptions(uriInfo, 7L);

        assertEquals(7L, options.get("user"));
        assertFalse(options.containsKey("userID"));
        assertFalse(options.containsKey("GOD"));
    }

    @Test
    public void buildOptionsHasNoUserWhenTheCallIsAnonymous() {
        query.putSingle("user", "99");

        assertNull(service.buildOptions(uriInfo, null).get("user"));
    }

    @Test
    public void buildOptionsConvertsQueryParameters() {
        query.putSingle("company", " 12 ");
        query.putSingle("enable", "TRUE");
        query.putSingle("deleted", "false");
        query.putSingle("ids", "[1, 2,3]");
        query.putSingle("name", "Ana");

        Map<String, Object> options = service.buildOptions(uriInfo, 7L);

        assertEquals(12L, options.get("company"));
        assertEquals(true, options.get("enable"));
        assertEquals(false, options.get("deleted"));
        assertEquals(Arrays.asList(1L, 2L, 3L), options.get("ids"));
        assertEquals("Ana", options.get("name"));
    }

    @Test
    public void buildOptionsDescribesTheRequest() {
        Map<String, Object> options = service.buildOptions(uriInfo, 7L);

        assertEquals(REQUEST_URI, options.get("url"));
        assertNotNull(options.get("request"));
        assertTrue(options.get("startMillis") instanceof Long);
    }
}
