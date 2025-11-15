package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.FileDao;
import ar.edu.itba.paw.interfaces.PaginationConstants;
import ar.edu.itba.paw.interfaces.PrescriptionDao;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Prescription;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.persistence.TypedQuery;
import java.util.*;

@Repository
public class PrescriptionJpaDao implements PrescriptionDao {

    @PersistenceContext
    private EntityManager em;

    private final FileDao fileDao;

    @Autowired
    public PrescriptionJpaDao(FileDao fileDao) {
        this.fileDao = fileDao;
    }

    @Override
    public Optional<Prescription> findById(UUID id) {
        if(id == null) {
            return Optional.empty();
        }

        Prescription prescription = em.find(Prescription.class, id);
        if(prescription != null) {
            prescription.setPrescriptionFiles(fileDao.findByFolderId(prescription.getPrescriptionFolderId()));
        }

        return Optional.ofNullable(prescription);
    }

    @Override
    public List<Prescription> findAll(UUID appointmentId, UUID patientId, Boolean isBought) {
        final StringBuilder queryBuilder = new StringBuilder("FROM Prescription p WHERE 1=1 ");
        final Map<String, Object> parameters = new HashMap<>();

        if (appointmentId != null) {
            queryBuilder.append("AND p.appointment.id = :appointmentId ");
            parameters.put("appointmentId", appointmentId);
        }
        if (patientId != null) {
            queryBuilder.append("AND p.patient.id = :patientId ");
            parameters.put("patientId", patientId);
        }
        if (isBought != null) {
            queryBuilder.append("AND p.isBought = :isBought ");
            parameters.put("isBought", isBought);
        }

        queryBuilder.append("ORDER BY p.createdAt DESC");

        final TypedQuery<Prescription> query = em.createQuery(queryBuilder.toString(), Prescription.class);
        parameters.forEach(query::setParameter);
        return query.getResultList();
    }

    @Override
    public PaginatedResult<Prescription> findAllPaginated(
            UUID appointmentId,
            UUID patientId,
            Boolean isBought,
            int page,
            int pageSize,
            UUID medicId
    ) {
        final int ps = PaginationConstants.safePageSize(pageSize);
        final int p  = PaginationConstants.safePage(page);
        final int offset = PaginationConstants.calculateOffset(p, ps);

        StringBuilder where = new StringBuilder(" WHERE 1=1");
        Map<String, Object> params = new HashMap<>();

        if (appointmentId != null) {
            where.append(" AND p.appointment_id = :appointmentId");
            params.put("appointmentId", appointmentId);
        }
        if (patientId != null) {
            where.append(" AND p.patient_id = :patientId");
            params.put("patientId", patientId);
        }
        if (medicId != null) {
            where.append(" AND p.medic_id = :medicId");
            params.put("medicId", medicId);
        }
        if (isBought != null) {
            where.append(" AND p.is_bought = :isBought");
            params.put("isBought", isBought);
        }

        String countSql = "SELECT COUNT(*) FROM prescriptions p" + where;
        Query countQ = em.createNativeQuery(countSql);
        params.forEach(countQ::setParameter);
        int totalItems = ((Number) countQ.getSingleResult()).intValue();
        if (totalItems == 0) return new PaginatedResult<>(List.of(), 0, ps, p, 0);

        int totalPages = (int) Math.ceil((double) totalItems / ps);
        if (p > totalPages) return new PaginatedResult<>(List.of(), totalItems, ps, p, totalPages);

        String idSql =
                "SELECT CAST(p.id AS VARCHAR(36)) AS id " +
                        "FROM prescriptions p" +
                        where +
                        " ORDER BY p.created_at DESC, p.id DESC";

        Query idQ = em.createNativeQuery(idSql);
        params.forEach(idQ::setParameter);
        idQ.setFirstResult(offset);
        idQ.setMaxResults(ps);

        @SuppressWarnings("unchecked")
        List<String> rawIds = (List<String>) idQ.getResultList();
        List<UUID> ids = rawIds.stream().map(UUID::fromString).toList();
        if (ids.isEmpty()) return new PaginatedResult<>(List.of(), totalItems, ps, p, totalPages);

        TypedQuery<Prescription> dataQ = em.createQuery(
                "SELECT p " +
                        "FROM Prescription p " +
                        "WHERE p.id IN :ids",
                Prescription.class
        );
        dataQ.setParameter("ids", ids);
        List<Prescription> fetched = dataQ.getResultList();

        Map<UUID, Prescription> byId = fetched.stream()
                .collect(java.util.stream.Collectors.toMap(Prescription::getId, x -> x));
        List<Prescription> pageItems = new ArrayList<>(ids.size());
        for (UUID id : ids) {
            Prescription pr = byId.get(id);
            if (pr != null) pageItems.add(pr);
        }

        return new PaginatedResult<>(pageItems, totalItems, ps, p, totalPages);
    }



    @Override
    public Prescription create(UUID patientId, UUID medicId, UUID appointmentId,
                              String description, String frequency, UUID prescriptionFolderId) {
        if(patientId == null || medicId == null || description == null) {
            throw new IllegalArgumentException("PatientId, MedicId and Description cannot be null");
        }

        Prescription prescription = new Prescription();
        
        prescription.setPatient(em.getReference(ar.edu.itba.paw.model.Patient.class, patientId));
        prescription.setMedic(em.getReference(ar.edu.itba.paw.model.Medic.class, medicId));
        
        if (appointmentId != null) {
            prescription.setAppointment(em.getReference(ar.edu.itba.paw.model.Appointment.class, appointmentId));
        }
        
        prescription.setDescription(description);
        prescription.setFrequency(frequency);
        prescription.setPrescriptionFolderId(prescriptionFolderId);

        em.persist(prescription);
        return prescription;
    }

    @Override
    public UUID getPrescriptionFolderId(UUID prescriptionId) {
        if (prescriptionId == null) {
            return null;
        }
        final TypedQuery<UUID> query = em.createQuery(
                "SELECT p.prescriptionFolderId FROM Prescription p WHERE p.id = :prescriptionId", UUID.class);
        query.setParameter("prescriptionId", prescriptionId);

        List<UUID> result = query.getResultList();
        return result.isEmpty() ? null : result.get(0);
    }

    @Override
    public boolean isFileOwnedByPatientUsername(UUID prescriptionId, String username) {
        if (prescriptionId == null || username == null || username.trim().isEmpty()) {
            return false;
        }

        final TypedQuery<Long> query = em.createQuery(
                "SELECT COUNT(p) FROM Prescription p JOIN p.patient pa JOIN pa.user u JOIN File f ON f.folderId = p.prescriptionFolderId"
                        +
                    " WHERE f.id = :fileId AND u.email = :username", Long.class);
        query.setParameter("fileId", prescriptionId);
        query.setParameter("username", username);

        return query.getSingleResult() > 0;
    }

    @Override
    public boolean isFileOwnedByMedicUsername(UUID prescriptionId, String username) {
        if (prescriptionId == null || username == null || username.trim().isEmpty()) {
            return false;
        }

        final TypedQuery<Long> query = em.createQuery(
                "SELECT COUNT(p) FROM Prescription p JOIN p.medic m JOIN m.user u JOIN File f ON f.folderId = p.prescriptionFolderId"
                        +
                        " WHERE f.id = :fileId AND u.email = :username", Long.class);
        query.setParameter("fileId", prescriptionId);
        query.setParameter("username", username);

        return query.getSingleResult() > 0;
    }

    @Override
    public boolean hasPrescriptionBetweenMedicAndPatient(UUID patientId, String medicEmail) {
        if(patientId == null || medicEmail == null || medicEmail.trim().isEmpty()) {
            return false;
        }

        final TypedQuery<Long> query = em.createQuery(
                "SELECT COUNT(p) FROM Prescription p JOIN p.patient pa JOIN p.medic m JOIN m.user u WHERE pa.id = :patientId AND u.email = :medicEmail", Long.class);
        query.setParameter("patientId", patientId);
        query.setParameter("medicEmail", medicEmail);

        return query.getSingleResult() > 0;
    }

    @Override
    public Prescription update(UUID id, String description, String frequency) {
        if(id == null) {
            throw new IllegalArgumentException("ID cannot be null");
        }

        Prescription existingPrescription = em.find(Prescription.class, id);
        if(existingPrescription == null) {
            return null;
        }

        if (description != null) {
            existingPrescription.setDescription(description);
        }
        if (frequency != null) {
            existingPrescription.setFrequency(frequency);
        }

        return em.merge(existingPrescription);
    }

    @Override
    public void delete(UUID id) {
        if(id == null) {
            return;
        }
        Prescription prescription = em.find(Prescription.class, id);
        if(prescription != null) {
            em.remove(prescription);
        }
    }
}
