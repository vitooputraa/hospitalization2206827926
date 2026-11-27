package apap.ti.hospitalization2206827926;

import apap.ti.hospitalization2206827926.model.Facility;
import apap.ti.hospitalization2206827926.model.Nurse;
import apap.ti.hospitalization2206827926.model.Room;
import apap.ti.hospitalization2206827926.repository.FacilityDb;
import apap.ti.hospitalization2206827926.repository.NurseDb;
import apap.ti.hospitalization2206827926.repository.RoomDb;
import net.datafaker.Faker;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Locale;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner initDatabase(FacilityDb facilityDb, NurseDb nurseDb, RoomDb roomDb) {
        return args -> {
            Faker faker = new Faker(Locale.forLanguageTag("id-ID"));

            // Seed Facilities menggunakan Faker jika tabel masih kosong
            if (facilityDb.count() == 0) {
                List<String> facilityNames = List.of(
                        "WiFi High Speed",
                        "Breakfast",
                        "Extra Bed",
                        "Smart TV & Netflix",
                        "Private Refrigerator",
                        "24-Hour Personal Care Kit");
                for (String name : facilityNames) {
                    Facility facility = Facility.builder()
                            .name(name)
                            .fee(faker.number().numberBetween(2, 15) * 10000.0)
                            .isDeleted(false)
                            .build();
                    facilityDb.save(facility);
                }
            }

            // Seed Nurses menggunakan Faker jika tabel masih kosong
            if (nurseDb.count() == 0) {
                for (int i = 0; i < 5; i++) {
                    Nurse nurse = Nurse.builder()
                            .name("Ns. " + faker.name().fullName())
                            .email(faker.internet().emailAddress())
                            .gender(faker.bool().bool())
                            .isDeleted(false)
                            .build();
                    nurseDb.save(nurse);
                }
            }

            // Seed beberapa Room awal jika tabel masih kosong
            if (roomDb.count() == 0) {
                roomDb.save(Room.builder()
                        .id("RM0001")
                        .name("Mawar Premium")
                        .description("Kamar rawat inap VIP dengan pemandangan taman dan fasilitas lengkap.")
                        .maxCapacity(2)
                        .pricePerDay(500000.0)
                        .isDeleted(false)
                        .build());

                roomDb.save(Room.builder()
                        .id("RM0002")
                        .name("Mawar Regular")
                        .description("Kamar rawat inap standar nyaman untuk pemulihan pasien.")
                        .maxCapacity(6)
                        .pricePerDay(200000.0)
                        .isDeleted(false)
                        .build());

                roomDb.save(Room.builder()
                        .id("RM0003")
                        .name("Melati Kelas 1")
                        .description("Kamar perawatan intensif kelas 1 dengan privasi tinggi.")
                        .maxCapacity(1)
                        .pricePerDay(750000.0)
                        .isDeleted(false)
                        .build());
            }
        };
    }
}