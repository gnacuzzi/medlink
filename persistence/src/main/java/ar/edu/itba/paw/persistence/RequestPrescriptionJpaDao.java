package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.PaginationConstants;
import ar.edu.itba.paw.interfaces.RequestPrescriptionDao;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.RequestPrescription;
import ar.edu.itba.paw.model.RequestPrescriptionStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.persistence.TypedQuery;
import java.util.*;

@Repository
public class RequestPrescriptionJpaDao implements RequestPrescriptionDao {

    @PersistenceContext
    private EntityManager em;

    @Autowired
    public RequestPrescriptionJpaDao() {
    }

    @Override
    public Optional<RequestPrescription> findById(UUID id) {
        if (id == null) {
            return Optional.empty();
        }
        RequestPrescription requestPrescription = em.find(RequestPrescription.class, id);
        return Optional.ofNullable(requestPrescription);
    }

    @Override
    public PaginatedResult<RequestPrescription> findAll(
            UUID patientId,
            UUID medicId,
            UUID oldPrescriptionId,
            RequestPrescriptionStatus status,
            int page,
            int pageSize
    ) {
        final int ps = PaginationConstants.safePageSize(pageSize);
        final int p  = PaginationConstants.safePage(page);
        final int offset = PaginationConstants.calculateOffset(p, ps);

        StringBuilder where = new StringBuilder(" WHERE 1=1");
        Map<String, Object> params = new HashMap<>();

        if (patientId != null) {
            where.append(" AND rp.patient_id = :patientId");
            params.put("patientId", patientId);
        }
        if (medicId != null) {
            where.append(" AND rp.medic_id = :medicId");
            params.put("medicId", medicId);
        }
        if (oldPrescriptionId != null) {
            where.append(" AND rp.old_prescription_id = :oldPrescriptionId");
            params.put("oldPrescriptionId", oldPrescriptionId);
        }
        if (status != null) {
            where.append(" AND rp.status = :status");
            params.put("status", status.name());
        }

        String countSql = "SELECT COUNT(*) FROM request_prescriptions rp" + where;
        Query countQ = em.createNativeQuery(countSql);
        params.forEach(countQ::setParameter);
        int totalItems = ((Number) countQ.getSingleResult()).intValue();
        if (totalItems == 0) {
            return new PaginatedResult<>(List.of(), 0, ps, p, 0);
        }

        int totalPages = (int) Math.ceil((double) totalItems / ps);
        if (p > totalPages) {
            return new PaginatedResult<>(List.of(), totalItems, ps, p, totalPages);
        }

        String idSql =
                "SELECT CAST(rp.id AS VARCHAR(36)) AS id " +
                        "FROM request_prescriptions rp" +
                        where +
                        " ORDER BY rp.created_at DESC, rp.id DESC";

        Query idQ = em.createNativeQuery(idSql);
        params.forEach(idQ::setParameter);
        idQ.setFirstResult(offset);
        idQ.setMaxResults(ps);

        @SuppressWarnings("unchecked")
        List<String> rawIds = (List<String>) idQ.getResultList();
        List<UUID> ids = rawIds.stream().map(UUID::fromString).toList();
        if (ids.isEmpty()) {
            return new PaginatedResult<>(List.of(), totalItems, ps, p, totalPages);
        }

        TypedQuery<RequestPrescription> dataQ = em.createQuery(
                "SELECT rp FROM RequestPrescription rp WHERE rp.id IN :ids",
                RequestPrescription.class
        );
        dataQ.setParameter("ids", ids);
        List<RequestPrescription> fetched = dataQ.getResultList();

        Map<UUID, RequestPrescription> byId = fetched.stream()
                .collect(java.util.stream.Collectors.toMap(RequestPrescription::getId, x -> x));
        List<RequestPrescription> pageItems = new ArrayList<>(ids.size());
        for (UUID id : ids) {
            RequestPrescription rp = byId.get(id);
            if (rp != null) {
                pageItems.add(rp);
            }
        }

        return new PaginatedResult<>(pageItems, totalItems, ps, p, totalPages);
    }

    @Override
    public PaginatedResult<RequestPrescription> findApprovedAndRejectedPaginated(UUID patientId, UUID medicId, int page, int pageSize) {
        final int ps = Math.max(1, pageSize);
        final int p  = Math.max(1, page);
        final int offset = (p - 1) * ps;

        StringBuilder where = new StringBuilder(" WHERE 1=1");
        Map<String, Object> params = new HashMap<>();

        if (patientId != null) {
            where.append(" AND rp.patient_id = :patientId");
            params.put("patientId", patientId);
        }
        if (medicId != null) {
            where.append(" AND rp.medic_id = :medicId");
            params.put("medicId", medicId);
        }

        where.append(" AND rp.status IN ('APPROVED','REJECTED')");

        String countSql = "SELECT COUNT(*) FROM request_prescriptions rp" + where;
        Query countQ = em.createNativeQuery(countSql);
        params.forEach(countQ::setParameter);
        int totalItems = ((Number) countQ.getSingleResult()).intValue();
        if (totalItems == 0) {
            return new PaginatedResult<>(List.of(), 0, ps, p, 0);
        }

        int totalPages = (int) Math.ceil((double) totalItems / ps);
        if (p > totalPages) {
            return new PaginatedResult<>(List.of(), totalItems, ps, p, totalPages);
        }

        String idSql =
                "SELECT CAST(rp.id AS VARCHAR(36)) AS id " +
                        "FROM request_prescriptions rp" +
                        where +
                        " ORDER BY rp.created_at DESC, rp.id DESC";

        Query idQ = em.createNativeQuery(idSql);
        params.forEach(idQ::setParameter);
        idQ.setFirstResult(offset);
        idQ.setMaxResults(ps);

        @SuppressWarnings("unchecked")
        List<String> rawIds = (List<String>) idQ.getResultList();
        List<UUID> ids = rawIds.stream().map(UUID::fromString).toList();
        if (ids.isEmpty()) {
            return new PaginatedResult<>(List.of(), totalItems, ps, p, totalPages);
        }

        TypedQuery<RequestPrescription> dataQ = em.createQuery(
                "SELECT rp FROM RequestPrescription rp WHERE rp.id IN :ids",
                RequestPrescription.class
        );
        dataQ.setParameter("ids", ids);
        List<RequestPrescription> fetched = dataQ.getResultList();

        Map<UUID, RequestPrescription> byId = fetched.stream()
                .collect(java.util.stream.Collectors.toMap(RequestPrescription::getId, x -> x));
        List<RequestPrescription> pageItems = new ArrayList<>(ids.size());
        for (UUID id : ids) {
            RequestPrescription rp = byId.get(id);
            if (rp != null) {
                pageItems.add(rp);
            }
        }

        return new PaginatedResult<>(pageItems, totalItems, ps, p, totalPages);
    }

    @Override
    public RequestPrescription create(UUID oldPrescriptionId, UUID patientId, UUID medicId, String patientReason) {
        if (oldPrescriptionId == null || patientId == null || medicId == null) {
            throw new IllegalArgumentException("OldPrescriptionId, PatientId and MedicId cannot be null");
        }
        
        RequestPrescription requestPrescription = new RequestPrescription();
        
        requestPrescription.setOldPrescription(em.getReference(ar.edu.itba.paw.model.Prescription.class, oldPrescriptionId));
        requestPrescription.setPatient(em.getReference(ar.edu.itba.paw.model.Patient.class, patientId));
        requestPrescription.setMedic(em.getReference(ar.edu.itba.paw.model.Medic.class, medicId));
        requestPrescription.setPatientReason(patientReason);
        requestPrescription.setStatus(RequestPrescriptionStatus.PENDING);
        
        em.persist(requestPrescription);
        return requestPrescription;
    }

    @Override
    public int count(UUID patientId, UUID medicId, RequestPrescriptionStatus status) {
        StringBuilder where = new StringBuilder(" WHERE 1=1");
        Map<String, Object> params = new HashMap<>();

        if (patientId != null) {
            where.append(" AND rp.patient_id = :patientId");
            params.put("patientId", patientId);
        }
        if (medicId != null) {
            where.append(" AND rp.medic_id = :medicId");
            params.put("medicId", medicId);
        }
        if (status != null) {
            where.append(" AND rp.status = :status");
            params.put("status", status.name());
        }

        String sql = "SELECT COUNT(*) FROM request_prescriptions rp" + where;

        Query q = em.createNativeQuery(sql);
        params.forEach(q::setParameter);

        return ((Number) q.getSingleResult()).intValue();
    }


    @Override
    public void updateStatus(UUID id, RequestPrescriptionStatus status) {
        if (id == null || status == null) {
            throw new IllegalArgumentException("ID and status cannot be null");
        }

        RequestPrescription existingRequestPrescription = em.find(RequestPrescription.class, id);
        if (existingRequestPrescription != null) {
            existingRequestPrescription.setStatus(status);
            em.merge(existingRequestPrescription);
        }
    }

    @Override
    public void approveRequest(UUID id, UUID newPrescriptionId, String doctorNotes) {
        String sql = "UPDATE request_prescriptions " +
                "SET status = :status, " +
                "    new_prescription_id = :newPrescriptionId, " +
                "    doctor_notes = :doctorNotes, " +
                "    updated_at = now() " +
                "WHERE id = :id";

        Query q = em.createNativeQuery(sql);
        q.setParameter("status", RequestPrescriptionStatus.APPROVED.name());
        q.setParameter("newPrescriptionId", newPrescriptionId);
        q.setParameter("doctorNotes", doctorNotes);
        q.setParameter("id", id);
        q.executeUpdate();
        em.flush();
        em.clear();
    }

    @Override
    public void rejectRequest(UUID id, String doctorNotes) {
        String sql = "UPDATE request_prescriptions " +
                "SET status = :status, " +
                "    doctor_notes = :doctorNotes, " +
                "    updated_at = now() " +
                "WHERE id = :id";

        Query q = em.createNativeQuery(sql);
        q.setParameter("status", RequestPrescriptionStatus.REJECTED.name());
        q.setParameter("doctorNotes", doctorNotes);
        q.setParameter("id", id);
        q.executeUpdate();
        em.flush();
        em.clear();
    }


    @Override
    public boolean existsPendingForPrescription(UUID oldPrescriptionId, UUID patientId) {
        String sql =
                "SELECT COUNT(*) " +
                        "FROM request_prescriptions rp " +
                        "WHERE rp.old_prescription_id = :oldPrescriptionId " +
                        "  AND rp.patient_id = :patientId " +
                        "  AND rp.status = :status";

        Query q = em.createNativeQuery(sql);
        q.setParameter("oldPrescriptionId", oldPrescriptionId);
        q.setParameter("patientId", patientId);
        q.setParameter("status", RequestPrescriptionStatus.PENDING.name());

        int count = ((Number) q.getSingleResult()).intValue();
        return count > 0;
    }
}
