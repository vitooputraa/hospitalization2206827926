package apap.ti.hospitalization2206827926.repository;

import apap.ti.hospitalization2206827926.model.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoomDb extends JpaRepository<Room, String> {
    List<Room> findAllByIsDeletedFalseOrderByIdAsc();

    Optional<Room> findByIdAndIsDeletedFalse(String id);

    long countByIsDeletedFalse();
}