package apap.ti.hospitalization2206827926.service;

import apap.ti.hospitalization2206827926.dto.request.CreatePatientRequestDTO;
import apap.ti.hospitalization2206827926.model.Patient;
import apap.ti.hospitalization2206827926.repository.PatientDb;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class PatientServiceImpl implements PatientService {

    private final PatientDb patientDb;

    public PatientServiceImpl(PatientDb patientDb) {
        this.patientDb = patientDb;
    }

    @Override
    public Patient getPatientByNik(String nik) {
        if (nik == null || nik.isBlank()) {
            return null;
        }
        return patientDb.findByNikAndIsDeletedFalse(nik.trim()).orElse(null);
    }

    @Override
    public Patient getPatientById(UUID id) {
        return patientDb.findById(id)
                .filter(p -> !p.isDeleted())
                .orElse(null);
    }

    @Override
    public Patient createPatient(CreatePatientRequestDTO patientDTO) {
        Patient existing = getPatientByNik(patientDTO.getNik());
        if (existing != null) {
            return existing;
        }

        Patient patient = Patient.builder()
                .name(patientDTO.getName())
                .nik(patientDTO.getNik().trim())
                .email(patientDTO.getEmail())
                .gender(patientDTO.isGender())
                .birthDate(patientDTO.getBirthDate())
                .isDeleted(false)
                .build();

        return patientDb.save(patient);
    }
}