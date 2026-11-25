package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.interfaces.AuthenticatedActor;
import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.MedicStats;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.webapp.api.dto.MedicDto;
import ar.edu.itba.paw.webapp.api.dto.MedicSummaryDto;
import ar.edu.itba.paw.webapp.api.dto.MedicStatsDto;
import ar.edu.itba.paw.webapp.api.dto.UpdateMedicDto;
import ar.edu.itba.paw.webapp.api.provider.ApiCacheSupport;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import javax.ws.rs.core.Request;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.EntityTag;
import javax.ws.rs.core.UriBuilder;
import javax.ws.rs.core.UriInfo;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static ar.edu.itba.paw.webapp.api.resource.ResourceResponses.actorIs;
import static ar.edu.itba.paw.webapp.api.resource.ResourceResponses.readJson;
import static ar.edu.itba.paw.webapp.api.resource.ResourceResponses.json;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;

@RunWith(MockitoJUnitRunner.class)
public class MedicResourceTest {

    private static final UUID MEDIC_ID = UUID.fromString("2c71bb6e-e700-4d51-8c5d-66641341744c");

    @Mock
    private MedicService medicService;
    @Mock
    private AppointmentService appointmentService;
    @Mock
    private Request request;
    @Mock
    private UriInfo uriInfo;

    private MedicResource resource;

    @Before
    public void setUp() throws Exception {
        resource = new MedicResource(medicService, appointmentService);

        final Field uriInfoField = MedicResource.class.getDeclaredField("uriInfo");
        uriInfoField.setAccessible(true);
        uriInfoField.set(resource, uriInfo);
        when(uriInfo.getBaseUriBuilder()).thenAnswer(invocation -> UriBuilder.fromUri("http://localhost/api/"));
        lenient().when(uriInfo.getRequestUriBuilder()).thenAnswer(invocation ->
                UriBuilder.fromUri("http://localhost/api/medics"));
    }

    @Test
    public void getMedicReturnsIndividualResourceForMedicId() {
        final Medic medic = new Medic(MEDIC_ID);
        medic.setUpdatedAt(LocalDateTime.of(2026, 1, 1, 12, 0));
        medic.setAppointmentPrice(new BigDecimal("18500.50"));
        medic.replaceAcceptedCoverageNames(Set.of("OSDE", "Swiss Medical"));
        when(medicService.findById(MEDIC_ID)).thenReturn(Optional.of(medic));
        when(request.evaluatePreconditions(org.mockito.ArgumentMatchers.any(EntityTag.class))).thenReturn(null);

        final Response response = resource.getMedic(MEDIC_ID.toString(), request);

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        assertTrue(response.getEntity() instanceof MedicDto);
        assertTrue(json(response.getEntity()).contains("\"id\":\"" + MEDIC_ID + "\""));
        assertTrue(json(response.getEntity()).contains("\"appointmentPrice\":18500.50"));
        assertTrue(json(response.getEntity()).contains("\"acceptedCoverageNames\":[\"OSDE\",\"Swiss Medical\"]"));
    }

    @Test
    public void patchMapsOptionalConsultationFieldsAndReturnsUpdatedProfile() throws Exception {
        UpdateMedicDto dto = readJson("""
                {"appointmentPrice":18500.50,"acceptedCoverageNames":["OSDE"]}
                """, UpdateMedicDto.class);
        Medic updated = new Medic(MEDIC_ID);
        final LocalDateTime previous = LocalDateTime.of(2026, 11, 25, 10, 0);
        updated.setUpdatedAt(previous.plusMinutes(1));
        updated.setAppointmentPrice(new BigDecimal("18500.50"));
        updated.replaceAcceptedCoverageNames(Set.of("OSDE"));
        when(medicService.update(argThat(command -> command != null && MEDIC_ID.equals(command.getMedicId())
                        && new BigDecimal("18500.50").equals(command.getAppointmentPrice())
                        && List.of("OSDE").equals(command.getAcceptedCoverageNames())),
                actorIs(MEDIC_ID, AuthenticatedActor.Role.MEDIC),
                argThat(versionMatches -> versionMatches != null && versionMatches.test(previous)))).thenReturn(updated);

        PawUserDetails principal = new PawUserDetails(MEDIC_ID, "medic@example.com", "",
                List.of(new SimpleGrantedAuthority("ROLE_MEDIC")));
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
        try {
            Response response = resource.updateMedic(MEDIC_ID.toString(), dto,
                    ApiCacheSupport.eTagOf(MEDIC_ID, previous).toString());
            assertEquals(200, response.getStatus());
            assertEquals(ApiCacheSupport.eTagOf(MEDIC_ID, updated.getUpdatedAt()), response.getEntityTag());
            assertTrue(json(response.getEntity()).contains("\"acceptedCoverageNames\":[\"OSDE\"]"));
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    @Test
    public void patchDistinguishesMissingCoveragesFromEmptyArray() throws Exception {
        assertNull(readJson("{}", UpdateMedicDto.class).getAcceptedCoverageNames());
        assertEquals(List.of(), readJson("{\"acceptedCoverageNames\":[]}", UpdateMedicDto.class).getAcceptedCoverageNames());
    }

    @Test
    public void getMedicReturnsNotFoundForUnknownId() {
        when(medicService.findById(MEDIC_ID)).thenReturn(Optional.empty());

        final Response response = resource.getMedic(MEDIC_ID.toString(), request);

        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), response.getStatus());
    }

    @Test
    public void matchingIfNoneMatchReturnsNotModifiedWithTheCurrentEtag() {
        final Medic medic = new Medic(MEDIC_ID);
        medic.setUpdatedAt(LocalDateTime.of(2026, 1, 1, 12, 0));
        when(medicService.findById(MEDIC_ID)).thenReturn(Optional.of(medic));
        when(request.evaluatePreconditions(any(EntityTag.class))).thenReturn(Response.notModified());

        final Response response = resource.getMedic(MEDIC_ID.toString(), request);

        assertEquals(Response.Status.NOT_MODIFIED.getStatusCode(), response.getStatus());
        assertTrue(response.getEntityTag() != null);
        assertTrue(response.getHeaderString("Cache-Control").contains("private"));
        assertTrue(response.getHeaderString("Cache-Control").contains("must-revalidate"));
    }

    @Test
    public void getMedicStatsReturnsCountsAndSelfLink() {
        when(medicService.getStats(MEDIC_ID)).thenReturn(new MedicStats(4, 3, 2, 1));

        final Response response = resource.getMedicStats(MEDIC_ID.toString());

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        assertTrue(response.getEntity() instanceof MedicStatsDto);
        final String body = json(response.getEntity());
        assertTrue(body.contains("\"uniquePatientsCount\":4"));
        assertTrue(body.contains("\"upcomingAppointmentsCount\":3"));
        assertTrue(body.contains("http://localhost/api/medics/" + MEDIC_ID + "/stats"));
    }

    @Test
    public void getMedicsUsesTheReducedCollectionRepresentation() {
        final Medic medic = org.mockito.Mockito.mock(Medic.class);
        when(medic.getId()).thenReturn(MEDIC_ID);
        when(medic.getFirstName()).thenReturn("Med");
        when(medic.getLastName()).thenReturn("Ic");
        when(medicService.findAll(any())).thenReturn(new PaginatedResult<>(List.of(medic), 1, 10, 1, 1));

        final Response response = resource.getMedics(null, null, null, 1, 10);

        final List<?> medics = (List<?>) response.getEntity();
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        assertTrue(medics.get(0) instanceof MedicSummaryDto);
    }
}
