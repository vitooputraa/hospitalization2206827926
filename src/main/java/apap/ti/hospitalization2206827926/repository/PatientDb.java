package apap.ti.hospitalization2206827926.repository;

import apap.ti.hospitalization2206827926.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PatientDb extends JpaRepository<Patient, UUID> {
    Optional<Patient> findByNikAndIsDeletedFalse(String nik);

    List<Patient> findAllByIsDeletedFalse();

    long countByIsDeletedFalse();
}