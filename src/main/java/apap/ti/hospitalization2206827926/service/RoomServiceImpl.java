package apap.ti.hospitalization2206827926.service;

import apap.ti.hospitalization2206827926.dto.request.CreateRoomRequestDTO;
import apap.ti.hospitalization2206827926.dto.request.UpdateRoomRequestDTO;
import apap.ti.hospitalization2206827926.model.Patient;
import apap.ti.hospitalization2206827926.model.Reservation;
import apap.ti.hospitalization2206827926.model.Room;
import apap.ti.hospitalization2206827926.repository.ReservationDb;
import apap.ti.hospitalization2206827926.repository.RoomDb;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoomServiceImpl implements RoomService {

    private final RoomDb roomDb;
    private final ReservationDb reservationDb;

    @Override
    public List<Room> getAllRooms() {
        return roomDb.findAllByIsDeletedFalseOrderByIdAsc();
    }

    @Override
    public Room getRoomById(String id) {
        return roomDb.findByIdAndIsDeletedFalse(id).orElse(null);
    }

    @Override
    public Room createRoom(CreateRoomRequestDTO roomDTO) {
        long totalRooms = roomDb.count();
        String generatedId = String.format("RM%04d", totalRooms + 1);

        Room room = Room.builder()
                .id(generatedId)
                .name(roomDTO.getName())
                .description(roomDTO.getDescription())
                .maxCapacity(roomDTO.getMaxCapacity())
                .pricePerDay(roomDTO.getPricePerDay())
                .isDeleted(false)
                .build();

        return roomDb.save(room);
    }

    @Override
    public Room updateRoom(UpdateRoomRequestDTO roomDTO) {
        Room room = getRoomById(roomDTO.getId());
        if (room == null) {
            return null;
        }
        room.setName(roomDTO.getName());
        room.setDescription(roomDTO.getDescription());
        room.setMaxCapacity(roomDTO.getMaxCapacity());
        room.setPricePerDay(roomDTO.getPricePerDay());
        return roomDb.save(room);
    }

    @Override
    public void softDeleteRoom(String id) {
        Room room = getRoomById(id);
        if (room != null) {
            room.setDeleted(true);
            roomDb.save(room);
        }
    }

    @Override
    public long countActiveRooms() {
        return roomDb.countByIsDeletedFalse();
    }

    @Override
    public List<Reservation> getOverlappingReservations(String roomId, LocalDate dateIn, LocalDate dateOut) {
        List<Reservation> roomReservations = reservationDb.findAllByRoomIdAndIsDeletedFalse(roomId);
        return roomReservations.stream()
                .filter(res -> !res.getDateOut().isBefore(dateIn) && !res.getDateIn().isAfter(dateOut))
                .collect(Collectors.toList());
    }

    @Override
    public List<Patient> getFilteredPatientsByDate(String roomId, LocalDate dateIn, LocalDate dateOut) {
        return getOverlappingReservations(roomId, dateIn, dateOut).stream()
                .map(Reservation::getPatient)
                .collect(Collectors.toList());
    }

    @Override
    public int getAvailableQuota(Room room, LocalDate dateIn, LocalDate dateOut) {
        int bookedCount = getOverlappingReservations(room.getId(), dateIn, dateOut).size();
        return Math.max(0, room.getMaxCapacity() - bookedCount);
    }

    @Override
    public List<Room> getAvailableRoomsByDateRange(LocalDate dateIn, LocalDate dateOut) {
        return getAllRooms().stream()
                .filter(room -> getAvailableQuota(room, dateIn, dateOut) > 0)
                .collect(Collectors.toList());
    }
}