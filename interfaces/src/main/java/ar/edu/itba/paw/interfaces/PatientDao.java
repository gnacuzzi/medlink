package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.PatientComplete;

import java.util.List;
import java.util.UUID;

public interface PatientDao {
    PatientComplete findById(UUID id);

    // TODO: Esto deberia ser un solo findAll con filtros opcionales

    List<PatientComplete> findAll(UUID userId, String affiliateNumber, String idNumber, String coverageName, String medicEmail);

    // hasta aca

    /*
     * Crea un paciente a partir de un usuario ya existente 
     * Recibe un Patient con los campos user, coverageName, coveragePlan y affiliateNumber seteados
     * Devuelve un PatientComplete con todos los campos seteados (user +)
     */
    PatientComplete create(Patient patient);
    // ASK: El id no lo uso ya que lo estoy creando en el dao, está bien dejarlo ahí? Debería estar en services? Necesito otro modelo?

    // ASK: Tengo que hacer un modelo aparte para esto? O paso un Patient e ignoro el id?
    // Voy a hacer lo segundo y después veo si lo cambio 
    /*
     * Actualiza un paciente existente
     * Recibe un Patient con los campos id, user, coverageName, coveragePlan y affiliateNumber seteados
     * Devuelve un PatientComplete con todos los campos seteados (user +)
     */
    PatientComplete update(Patient patient);

    // ASK: Debería siquiera existir?
    void delete(UUID id);
}
