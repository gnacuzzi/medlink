package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.FileDao;
import ar.edu.itba.paw.interfaces.PrescriptionDao;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Prescription;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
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
    public Prescription findById(UUID id) {
        if(id == null) {
            return null;
        }

        Prescription prescription = em.find(Prescription.class, id);
        if(prescription != null) {
            prescription.setPrescriptionFiles(fileDao.findByFolderId(prescription.getPrescriptionFolderId()));
        }

        return prescription;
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
        final int ps = Math.max(1, pageSize);
        final int currPage = Math.max(1, page);

        final StringBuilder where = new StringBuilder(" WHERE 1=1");
        final Map<String, Object> params = new HashMap<>();

        if (appointmentId != null) {
            where.append(" AND p.appointment.id = :appointmentId");
            params.put("appointmentId", appointmentId);
        }
        if (patientId != null) {
            where.append(" AND p.patient.id = :patientId");
            params.put("patientId", patientId);
        }
        if (isBought != null) {
            where.append(" AND p.isBought = :isBought");
            params.put("isBought", isBought);
        }
        if (medicId != null) {
            where.append(" AND p.medic.id = :medicId");
            params.put("medicId", medicId);
        }

        final TypedQuery<Long> countQ = em.createQuery(
                "SELECT COUNT(p) FROM Prescription p LEFT JOIN p.appointment a" + where, Long.class);
        params.forEach(countQ::setParameter);
        final int totalItems = countQ.getSingleResult().intValue();

        final int totalPages = (int) Math.ceil((double) totalItems / ps);
        if (totalItems == 0) {
            return new PaginatedResult<>(List.of(), 0, ps, currPage, 0);
        }
        if (currPage > totalPages) {
            return new PaginatedResult<>(List.of(), totalItems, ps, currPage, totalPages);
        }

        final int offset = (currPage - 1) * ps;

        final TypedQuery<Object[]> idQ = em.createQuery(
            "SELECT DISTINCT p.id, p.createdAt " +
                "FROM Prescription p LEFT JOIN p.appointment a" + where +
                " ORDER BY p.createdAt DESC, p.id DESC",
            Object[].class);
        params.forEach(idQ::setParameter);
        idQ.setFirstResult(offset);
        idQ.setMaxResults(ps);

        final List<Object[]> idRows = idQ.getResultList();
        final List<UUID> ids = new ArrayList<>(idRows.size());
        for (Object[] row : idRows) {
            ids.add((UUID) row[0]);
        }
        if (ids.isEmpty()) {
            return new PaginatedResult<>(List.of(), totalItems, ps, currPage, totalPages);
        }

        final TypedQuery<Prescription> dataQ = em.createQuery(
                "SELECT p " +
                        "FROM Prescription p " +
                        "LEFT JOIN FETCH p.appointment a " +
                        "LEFT JOIN FETCH p.patient pt " +
                        "LEFT JOIN FETCH p.medic md " +
                        "WHERE p.id IN :ids",
                Prescription.class);
        dataQ.setParameter("ids", ids);
        final List<Prescription> fetched = dataQ.getResultList();

        final Map<UUID, Prescription> byId = fetched.stream()
                .collect(java.util.stream.Collectors.toMap(Prescription::getId, x -> x));
        final List<Prescription> pageItems = new ArrayList<>(ids.size());
        for (UUID id : ids) {
            final Prescription pr = byId.get(id);
            if (pr != null) pageItems.add(pr);
        }

        return new PaginatedResult<>(pageItems, totalItems, ps, currPage, totalPages);
    }

    @Override
    public Prescription create(Prescription prescription, UUID prescriptionFolderId) {
        if(prescription == null) {
            throw new IllegalArgumentException("Prescription cannot be null");
        }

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
    public Prescription update(UUID id, Prescription prescription) {
        if(id == null || prescription == null) {
            throw new IllegalArgumentException("ID and Prescription cannot be null");
        }

        Prescription existingPrescription = em.find(Prescription.class, id);
        if(existingPrescription == null) {
            return null;
        }

        existingPrescription.setFrequency(prescription.getFrequency());
        existingPrescription.setDescription(prescription.getDescription());
        existingPrescription.setBought(prescription.isBought());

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
