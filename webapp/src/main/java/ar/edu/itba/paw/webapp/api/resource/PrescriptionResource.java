package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.interfaces.FileService;
import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.interfaces.PrescriptionService;
import ar.edu.itba.paw.model.Appointment;
import ar.edu.itba.paw.model.File;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.Prescription;
import ar.edu.itba.paw.model.PrescriptionFilter;
import ar.edu.itba.paw.model.exceptions.ConflictException;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.webapp.api.dto.CreatePrescriptionDto;
import ar.edu.itba.paw.webapp.api.dto.PrescriptionDto;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import javax.validation.Valid;
import javax.ws.rs.Consumes;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.GenericEntity;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriBuilder;
import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Path("prescriptions")
@Controller
@Produces(MediaType.APPLICATION_JSON)
public class PrescriptionResource {

    private final PrescriptionService prescriptionService;
    private final FileService fileService;
    private final MedicService medicService;
    private final PatientService patientService;
    private final AppointmentService appointmentService;

    @Context
    private UriInfo uriInfo;

    public PrescriptionResource(final PrescriptionService prescriptionService,
                                final FileService fileService,
                                final MedicService medicService,
                                final PatientService patientService,
                                final AppointmentService appointmentService) {
        this.prescriptionService = prescriptionService;
        this.fileService = fileService;
        this.medicService = medicService;
        this.patientService = patientService;
        this.appointmentService = appointmentService;
    }

    @GET
    public Response getPrescriptions(@QueryParam("appointmentId") final String appointmentId,
                                     @QueryParam("patientId") final String patientId,
                                     @QueryParam("medicId") final String medicId,
                                     @QueryParam("isBought") final Boolean isBought,
                                     @QueryParam("page") @DefaultValue("1") final int page,
                                     @QueryParam("pageSize") @DefaultValue("10") final int pageSize) {
        final PrescriptionFilter filter = buildFilter(appointmentId, patientId, medicId, isBought, page, pageSize);
        if (filter == null) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }

        final PaginatedResult<Prescription> result = prescriptionService.findAll(filter);

        final List<PrescriptionDto> body = result.getItems().stream()
                .map(prescription -> PrescriptionDto.fromPrescription(prescription, uriInfo))
                .collect(Collectors.toList());
        final GenericEntity<List<PrescriptionDto>> entity = new GenericEntity<List<PrescriptionDto>>(body) { };

        final Response.ResponseBuilder responseBuilder = Response.ok(entity)
                .header("X-Total-Count", result.getTotalItems());

        final String linkHeader = buildLinkHeader(result, appointmentId, patientId, medicId, isBought, filter.getPageSize());
        if (!linkHeader.isBlank()) {
            responseBuilder.header("Link", linkHeader);
        }

        return responseBuilder.build();
    }

    @GET
    @Path("{id}")
    public Response getPrescription(@PathParam("id") final String id) {
        final Optional<Prescription> prescriptionOpt = findPrescription(id);
        if (!prescriptionOpt.isPresent()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(PrescriptionDto.fromPrescription(prescriptionOpt.get(), uriInfo)).build();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response createPrescription(@Valid final CreatePrescriptionDto requestDto) {
        final Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        final PawUserDetails principal = requirePrincipal(authentication);
        if (!principal.isMedic()) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }

        final Medic currentMedic = medicService.findByEmail(principal.getUsername())
                .orElseThrow(() -> new InvalidParameterException("Medic not found"));
        final UUID appointmentId = parseUuidOrNull(requestDto.getAppointmentId());
        final UUID patientId = parseUuidOrNull(requestDto.getPatientId());
        final UUID medicId = parseUuidOrNull(requestDto.getMedicId());

        if (requestDto.getAppointmentId() != null && appointmentId == null) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        if (requestDto.getPatientId() != null && patientId == null) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        if (requestDto.getMedicId() != null && medicId == null) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }

        if (medicId != null && !currentMedic.getId().equals(medicId)) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }

        final UUID effectiveMedicId = currentMedic.getId();
        final UUID effectivePatientId;

        if (appointmentId != null) {
            final Appointment appointment = appointmentService.findById(appointmentId)
                    .orElseThrow(() -> new InvalidParameterException("Appointment not found"));

            if (!appointmentService.isOwnedByMedicUsername(appointmentId, principal.getUsername())) {
                return Response.status(Response.Status.FORBIDDEN).build();
            }

            if (patientId != null && !appointment.getPatient().getId().equals(patientId)) {
                throw new ConflictException("Patient does not match appointment");
            }

            if (!appointment.getMedic().getId().equals(effectiveMedicId)) {
                throw new ConflictException("Medic does not match appointment");
            }

            effectivePatientId = appointment.getPatient().getId();
        } else {
            if (patientId == null) {
                return Response.status(Response.Status.BAD_REQUEST).build();
            }

            final Patient patient = patientService.findById(patientId)
                    .orElseThrow(() -> new InvalidParameterException("Patient not found"));
            effectivePatientId = patient.getId();
        }

        final List<File> prescriptionFiles = resolveFiles(requestDto.getFileIds());
        final Prescription created = prescriptionService.create(
                effectivePatientId,
                effectiveMedicId,
                requestDto.getDescription().trim(),
                requestDto.getFrequency().trim(),
                prescriptionFiles,
                appointmentId
        );

        final Prescription persisted = prescriptionService.findById(created.getId())
                .orElseThrow(() -> new InvalidParameterException("Prescription not found"));

        return Response.created(uriInfo.getBaseUriBuilder()
                        .path("prescriptions")
                        .path(persisted.getId().toString())
                        .build())
                .entity(PrescriptionDto.fromPrescription(persisted, uriInfo))
                .build();
    }

    private Optional<Prescription> findPrescription(final String id) {
        final UUID prescriptionId = parseUuidOrNull(id);
        return prescriptionId == null ? Optional.empty() : prescriptionService.findById(prescriptionId);
    }

    private PawUserDetails requirePrincipal(final Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof PawUserDetails)) {
            throw new InvalidParameterException("Authenticated user not available");
        }
        return (PawUserDetails) authentication.getPrincipal();
    }

    private List<File> resolveFiles(final List<String> fileIds) {
        final List<File> files = new ArrayList<>();
        if (fileIds == null) {
            return files;
        }

        for (final String fileIdValue : fileIds) {
            final UUID fileId = parseUuidOrNull(fileIdValue);
            if (fileId == null) {
                throw new InvalidParameterException("Invalid file id");
            }

            final File file = fileService.findById(fileId)
                    .orElseThrow(() -> new InvalidParameterException("File not found"));
            files.add(new File(file.getFilename(), file.getFile()));
        }

        return files;
    }

    private PrescriptionFilter buildFilter(final String appointmentId,
                                           final String patientId,
                                           final String medicId,
                                           final Boolean isBought,
                                           final int page,
                                           final int pageSize) {
        final UUID appointmentUuid = parseUuidOrNull(appointmentId);
        final UUID patientUuid = parseUuidOrNull(patientId);
        final UUID medicUuid = parseUuidOrNull(medicId);

        if ((appointmentId != null && appointmentUuid == null)
                || (patientId != null && patientUuid == null)
                || (medicId != null && medicUuid == null)) {
            return null;
        }

        return new PrescriptionFilter(appointmentUuid, patientUuid, medicUuid, isBought, page, pageSize);
    }

    private UUID parseUuidOrNull(final String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private String buildLinkHeader(final PaginatedResult<Prescription> result,
                                   final String appointmentId,
                                   final String patientId,
                                   final String medicId,
                                   final Boolean isBought,
                                   final int pageSize) {
        if (result.getTotalPages() == 0) {
            return formatLink(buildCollectionUri(1, pageSize, appointmentId, patientId, medicId, isBought), "self");
        }

        final StringBuilder linkHeader = new StringBuilder();
        appendLink(linkHeader, buildCollectionUri(result.getCurrentPage(), pageSize, appointmentId, patientId, medicId, isBought), "self");
        appendLink(linkHeader, buildCollectionUri(1, pageSize, appointmentId, patientId, medicId, isBought), "first");
        if (result.hasPrevious()) {
            appendLink(linkHeader, buildCollectionUri(result.getPreviousPage(), pageSize, appointmentId, patientId, medicId, isBought), "prev");
        }
        if (result.hasNext()) {
            appendLink(linkHeader, buildCollectionUri(result.getNextPage(), pageSize, appointmentId, patientId, medicId, isBought), "next");
        }
        appendLink(linkHeader, buildCollectionUri(result.getTotalPages(), pageSize, appointmentId, patientId, medicId, isBought), "last");
        return linkHeader.toString();
    }

    private URI buildCollectionUri(final int page,
                                   final int pageSize,
                                   final String appointmentId,
                                   final String patientId,
                                   final String medicId,
                                   final Boolean isBought) {
        final UriBuilder builder = uriInfo.getBaseUriBuilder()
                .path("prescriptions")
                .queryParam("page", page)
                .queryParam("pageSize", pageSize);
        if (appointmentId != null && !appointmentId.trim().isEmpty()) {
            builder.queryParam("appointmentId", appointmentId);
        }
        if (patientId != null && !patientId.trim().isEmpty()) {
            builder.queryParam("patientId", patientId);
        }
        if (medicId != null && !medicId.trim().isEmpty()) {
            builder.queryParam("medicId", medicId);
        }
        if (isBought != null) {
            builder.queryParam("isBought", isBought);
        }
        return builder.build();
    }

    private void appendLink(final StringBuilder builder, final URI uri, final String rel) {
        if (builder.length() > 0) {
            builder.append(", ");
        }
        builder.append(formatLink(uri, rel));
    }

    private String formatLink(final URI uri, final String rel) {
        return "<" + uri + ">; rel=\"" + rel + "\"";
    }
}
