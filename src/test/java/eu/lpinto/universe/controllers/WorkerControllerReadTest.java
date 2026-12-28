package eu.lpinto.universe.controllers;

import eu.lpinto.universe.controllers.exceptions.PermissionDeniedException;
import eu.lpinto.universe.persistence.entities.Organization;
import eu.lpinto.universe.persistence.entities.Worker;
import eu.lpinto.universe.persistence.facades.UserFacade;
import eu.lpinto.universe.persistence.facades.WorkerFacade;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.Silent.class)
public class WorkerControllerReadTest {

    private static final Long USER = 1L;
    private static final Long ORGANIZATION = 10L;

    @Mock
    private UserFacade userFacade;

    @Mock
    private WorkerFacade facade;

    @InjectMocks
    private WorkerController controller;

    private final Worker saved = new Worker(100L);
    private final Map<String, Object> options = new HashMap<>();

    @Before
    public void setUp() throws Exception {
        saved.setOrganization(new Organization(ORGANIZATION));
        options.put("organization", ORGANIZATION);
        when(facade.retrieve(100L)).thenReturn(saved);
        when(facade.find(any())).thenReturn(Collections.singletonList(saved));
    }

    @Test
    public void workersSeeTheirOrganization() throws Exception {
        when(facade.findByOrganizationAndUser(ORGANIZATION, USER)).thenReturn(Collections.singletonList(new Worker(101L)));

        assertSees();
    }

    @Test
    public void godUsersSeeEveryOrganization() throws Exception {
        when(userFacade.isGod(USER)).thenReturn(true);

        assertSees();
    }

    @Test
    public void othersDoNotSeeTheWorkers() {
        assertThrows(PermissionDeniedException.class, () -> controller.find(USER, options));
        assertThrows(PermissionDeniedException.class, () -> controller.retrieve(USER, new HashMap<>(), 100L));
    }

    @Test
    public void usersCanAlwaysAskForTheirOwnWorker() throws Exception {
        options.put("me", true);

        assertEquals(1, controller.find(USER, options).size());
    }

    private void assertSees() throws Exception {
        assertEquals(1, controller.find(USER, options).size());
        assertSame(saved, controller.retrieve(USER, new HashMap<>(), 100L));
    }
}
