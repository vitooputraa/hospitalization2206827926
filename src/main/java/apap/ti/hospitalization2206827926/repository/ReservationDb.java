package apap.ti.hospitalization2206827926.repository;

import apap.ti.hospitalization2206827926.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReservationDb extends JpaRepository<Reservation, String> {
    List<Reservation> findAllByIsDeletedFalseOrderByCreatedDateDesc();

    Optional<Reservation> findByIdAndIsDeletedFalse(String id);

    List<Reservation> findAllByRoomIdAndIsDeletedFalse(String roomId);

    long countByIsDeletedFalse();
}