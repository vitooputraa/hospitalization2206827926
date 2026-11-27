package apap.ti.hospitalization2206827926.repository;

import apap.ti.hospitalization2206827926.model.Nurse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface NurseDb extends JpaRepository<Nurse, UUID> {
    List<Nurse> findAllByIsDeletedFalse();
}