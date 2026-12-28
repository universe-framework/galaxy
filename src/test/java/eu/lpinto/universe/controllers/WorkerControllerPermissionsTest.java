package eu.lpinto.universe.controllers;

import eu.lpinto.universe.controllers.exceptions.PermissionDeniedException;
import eu.lpinto.universe.persistence.entities.Employee;
import eu.lpinto.universe.persistence.entities.Organization;
import eu.lpinto.universe.persistence.entities.Worker;
import eu.lpinto.universe.persistence.entities.WorkerProfile;
import eu.lpinto.universe.persistence.facades.EmployeeFacade;
import eu.lpinto.universe.persistence.facades.OrganizationFacade;
import eu.lpinto.universe.persistence.facades.UserFacade;
import eu.lpinto.universe.persistence.facades.WorkerFacade;
import java.util.Collections;
import java.util.HashMap;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.Silent.class)
public class WorkerControllerPermissionsTest {

    private static final Long USER = 1L;
    private static final Long ORGANIZATION = 10L;
    private static final Long WORKER = 100L;

    @Mock
    private UserFacade userFacade;

    @Mock
    private WorkerFacade facade;

    @Mock
    private EmployeeFacade employeeFacade;

    @Mock
    private OrganizationFacade organizationFacade;

    @InjectMocks
    private WorkerController controller;

    @Test
    public void anAdministratorManagesTheWorkers() throws Exception {
        userIs(WorkerProfile.ADMIN);

        manageWorkers();
    }

    @Test
    public void aGodUserManagesTheWorkers() throws Exception {
        when(userFacade.isGod(USER)).thenReturn(true);

        manageWorkers();
    }

    @Test
    public void otherWorkersDoNotManageWorkers() throws Exception {
        userIs(WorkerProfile.DOCTOR);

        assertRefused();
    }

    @Test
    public void workersOfOtherOrganizationsDoNotManageWorkers() throws Exception {
        when(facade.findByOrganizationAndUser(20L, USER))
                .thenReturn(Collections.singletonList(worker(new Organization(20L), WorkerProfile.ADMIN)));

        assertRefused();
    }

    private void manageWorkers() throws Exception {
        when(facade.retrieve(WORKER)).thenReturn(savedWorker());

        controller.create(USER, new HashMap<>(), worker(new Organization(ORGANIZATION), WorkerProfile.NURSE));
        controller.update(USER, new HashMap<>(), new Worker(WORKER));
        controller.delete(USER, new HashMap<>(), WORKER);

        verify(facade).create(any(Worker.class));
        verify(facade, times(2)).edit(any(Worker.class));
    }

    private void assertRefused() throws Exception {
        when(facade.retrieve(WORKER)).thenReturn(savedWorker());

        assertThrows(PermissionDeniedException.class,
                     () -> controller.create(USER, new HashMap<>(), worker(new Organization(ORGANIZATION), WorkerProfile.ADMIN)));
        assertThrows(PermissionDeniedException.class, () -> controller.update(USER, new HashMap<>(), new Worker(WORKER)));
        assertThrows(PermissionDeniedException.class, () -> controller.delete(USER, new HashMap<>(), WORKER));

        verify(facade, never()).create(any(Worker.class));
        verify(facade, never()).edit(any(Worker.class));
    }

    private void userIs(final WorkerProfile role) {
        when(facade.findByOrganizationAndUser(ORGANIZATION, USER))
                .thenReturn(Collections.singletonList(worker(new Organization(ORGANIZATION), role)));
    }

    private static Worker savedWorker() {
        Worker worker = worker(new Organization(ORGANIZATION), WorkerProfile.NURSE);
        worker.setId(WORKER);
        return worker;
    }

    private static Worker worker(final Organization organization, final WorkerProfile role) {
        return new Worker(organization, new Employee(5L), true, "ana@example.com", role, "Ana");
    }
}
