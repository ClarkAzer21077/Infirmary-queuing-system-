package com.infirmary.view.gateway;

import com.infirmary.model.Appointment;
import com.infirmary.model.Doctor;
import com.infirmary.model.Patient;
import com.infirmary.model.PriorityLevel;
import com.infirmary.repository.AppointmentRepository;
import com.infirmary.repository.DoctorRepository;
import com.infirmary.repository.PatientRepository;
import com.infirmary.service.AuthenticationService;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class JdbcClinicGateway implements ClinicGateway {
    private static final String DEFAULT_SPECIALIZATION = "Unspecified";

    private final AuthenticationService authenticationService = new AuthenticationService();
    private final PatientRepository patientRepository = new PatientRepository();
    private final DoctorRepository doctorRepository = new DoctorRepository();
    private final AppointmentRepository appointmentRepository = new AppointmentRepository();

    @Override
    public String login(String username, String password) throws ClinicException {
        try {
            if (authenticationService.authenticate(username, password).isPresent()) {
                return "Admin";
            }
            throw new ClinicException("Incorrect username or password.");
        } catch (SQLException e) {
            throw databaseError("authenticate against the database", e);
        }
    }

    @Override
    public List<PersonRecord> getPatients() throws ClinicException {
        try {
            List<PersonRecord> records = new ArrayList<>();
            for (Patient patient : patientRepository.findAll()) {
                records.add(toPersonRecord(patient, "P"));
            }
            return records;
        } catch (SQLException e) {
            throw databaseError("load patients", e);
        }
    }

    @Override
    public void savePatient(PersonRecord record) throws ClinicException {
        Patient patient = toPatient(record, record.isNew() ? 0 : parseId(record.getId(), "P"));
        try {
            if (record.isNew()) {
                patientRepository.save(patient);
            } else {
                Patient existing = patientRepository.findById(patient.getPatientId())
                        .orElseThrow(() -> new ClinicException(
                                "That patient no longer exists."));
                if (existing.getAge() == null
                        && record.getAge() == ageFromBirthDate(existing.getBirthDate())) {
                    patient.setAge(null);
                }
                patient.setBirthDate(existing.getBirthDate());
                patient.setContactNumber(existing.getContactNumber());
                if (!patientRepository.update(patient)) {
                    throw new ClinicException("That patient no longer exists.");
                }
            }
        } catch (SQLException e) {
            throw databaseError("save patient", e);
        }
    }

    @Override
    public void deletePatient(String id) throws ClinicException {
        try {
            patientRepository.delete(parseId(id, "P"));
        } catch (SQLException e) {
            if ("23503".equals(e.getSQLState())) {
                throw new ClinicException(
                        "This patient still has appointments. Delete those first.", e);
            }
            throw databaseError("delete patient", e);
        }
    }

    @Override
    public List<PersonRecord> getDoctors() throws ClinicException {
        try {
            List<PersonRecord> records = new ArrayList<>();
            for (Doctor doctor : doctorRepository.findAll()) {
                records.add(toPersonRecord(doctor, "D"));
            }
            return records;
        } catch (SQLException e) {
            throw databaseError("load doctors", e);
        }
    }

    @Override
    public void saveDoctor(PersonRecord record) throws ClinicException {
        Doctor doctor = toDoctor(record, record.isNew() ? 0 : parseId(record.getId(), "D"));
        try {
            if (record.isNew()) {
                doctorRepository.save(doctor);
            } else {
                Doctor existing = doctorRepository.findById(doctor.getDoctorId())
                        .orElseThrow(() -> new ClinicException(
                                "That doctor no longer exists."));
                if (existing.getAge() == null
                        && record.getAge() == ageFromBirthDate(existing.getBirthDate())) {
                    doctor.setAge(null);
                }
                doctor.setBirthDate(existing.getBirthDate());
                doctor.setContactNumber(existing.getContactNumber());
                doctor.setSpecialization(existing.getSpecialization());
                if (!doctorRepository.update(doctor)) {
                    throw new ClinicException("That doctor no longer exists.");
                }
            }
        } catch (SQLException e) {
            throw databaseError("save doctor", e);
        }
    }

    @Override
    public void deleteDoctor(String id) throws ClinicException {
        try {
            doctorRepository.delete(parseId(id, "D"));
        } catch (SQLException e) {
            if ("23503".equals(e.getSQLState())) {
                throw new ClinicException(
                        "This doctor still has appointments. Delete those first.", e);
            }
            throw databaseError("delete doctor", e);
        }
    }

    @Override
    public List<AppointmentRecord> getAppointments() throws ClinicException {
        try {
            List<AppointmentRecord> records = new ArrayList<>();
            for (Appointment appointment : appointmentRepository.findAll()) {
                AppointmentStatus status = toUiStatus(appointment);
                if (status != null) {
                    records.add(new AppointmentRecord(
                            formatId("A", appointment.getAppointmentId()),
                            LocalDateTime.of(
                                    appointment.getAppointmentDate(),
                                    appointment.getAppointmentTime()),
                            toPersonRecord(appointment.getPatient(), "P"),
                            toPersonRecord(appointment.getDoctor(), "D"),
                            status
                    ));
                }
            }
            return records;
        } catch (SQLException e) {
            throw databaseError("load appointments", e);
        }
    }

    @Override
    public void saveAppointment(AppointmentRecord record) throws ClinicException {
        try {
            Patient patient = patientRepository.findById(
                    parseId(record.getPatient().getId(), "P"))
                    .orElseThrow(() -> new ClinicException(
                            "The selected patient no longer exists."));
            Doctor doctor = doctorRepository.findById(
                    parseId(record.getDoctor().getId(), "D"))
                    .orElseThrow(() -> new ClinicException(
                            "The selected doctor no longer exists."));

            com.infirmary.model.Appointment appointment = new com.infirmary.model.Appointment(
                    record.isNew() ? 0 : parseId(record.getId(), "A"),
                    patient,
                    doctor,
                    record.getDateTime().toLocalDate(),
                    record.getDateTime().toLocalTime(),
                    toDatabaseStatus(record.getStatus()),
                    PriorityLevel.NORMAL
            );

            if (record.isNew()) {
                appointmentRepository.save(appointment);
            } else if (!appointmentRepository.update(appointment)) {
                throw new ClinicException("That appointment no longer exists.");
            }
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new ClinicException(
                        "This doctor already has an appointment at that time.", e);
            }
            throw databaseError("save appointment", e);
        }
    }

    @Override
    public void deleteAppointment(String id) throws ClinicException {
        try {
            appointmentRepository.delete(parseId(id, "A"));
        } catch (SQLException e) {
            throw databaseError("delete appointment", e);
        }
    }

    private static Patient toPatient(PersonRecord record, int id) {
        NameParts name = splitName(record.getName());
        return new Patient(
                id,
                name.firstName(),
                name.lastName(),
                LocalDate.now().minusYears(record.getAge()),
                "",
                record.getName(),
                record.getAge(),
                record.getGender(),
                record.getAddress()
        );
    }

    private static Doctor toDoctor(PersonRecord record, int id) {
        NameParts name = splitName(record.getName());
        return new Doctor(
                id,
                name.firstName(),
                name.lastName(),
                LocalDate.now().minusYears(record.getAge()),
                "",
                DEFAULT_SPECIALIZATION,
                record.getName(),
                record.getAge(),
                record.getGender(),
                record.getAddress()
        );
    }

    private static PersonRecord toPersonRecord(com.infirmary.model.Person person, String prefix) {
        String displayName = person.getDisplayName();
        if (displayName == null || displayName.isBlank()) {
            displayName = (person.getFirstName() + " " + person.getLastName()).trim();
        }

        Integer age = person.getAge();
        if (age == null) {
            age = ageFromBirthDate(person.getBirthDate());
        }

        String gender = person.getGender();
        if (gender == null || gender.isBlank()) {
            gender = "Other";
        }

        String address = person.getAddress();
        if (address == null) {
            address = "";
        }

        int id = person instanceof Patient patient
                ? patient.getPatientId()
                : ((Doctor) person).getDoctorId();
        return new PersonRecord(formatId(prefix, id), displayName, age, gender, address);
    }

    private static int ageFromBirthDate(LocalDate birthDate) {
        return Math.max(0, Period.between(birthDate, LocalDate.now()).getYears());
    }

    private static com.infirmary.model.AppointmentStatus toDatabaseStatus(
            AppointmentStatus status) {
        return switch (status) {
            case PENDING -> com.infirmary.model.AppointmentStatus.PENDING;
            case ONGOING -> com.infirmary.model.AppointmentStatus.CONFIRMED;
            case DONE -> com.infirmary.model.AppointmentStatus.COMPLETED;
        };
    }

    private static AppointmentStatus toUiStatus(Appointment appointment) {
        return switch (appointment.getStatus()) {
            case PENDING -> AppointmentStatus.PENDING;
            case CONFIRMED -> AppointmentStatus.ONGOING;
            case COMPLETED -> AppointmentStatus.DONE;
            case CANCELLED -> null;
        };
    }

    private static int parseId(String id, String expectedPrefix) throws ClinicException {
        String prefix = expectedPrefix + "-";
        if (id == null || !id.startsWith(prefix)) {
            throw new ClinicException("Invalid " + expectedPrefix.toLowerCase(Locale.ROOT)
                    + " ID.");
        }

        try {
            return Integer.parseInt(id.substring(prefix.length()));
        } catch (NumberFormatException e) {
            throw new ClinicException("Invalid " + expectedPrefix.toLowerCase(Locale.ROOT)
                    + " ID.", e);
        }
    }

    private static String formatId(String prefix, int id) {
        return String.format(Locale.ROOT, "%s-%03d", prefix, id);
    }

    private static NameParts splitName(String fullName) {
        String trimmed = fullName.trim();
        int separator = trimmed.indexOf(' ');
        if (separator < 0) {
            return new NameParts(trimmed, "");
        }
        return new NameParts(trimmed.substring(0, separator),
                trimmed.substring(separator + 1).trim());
    }

    private static ClinicException databaseError(String operation, SQLException cause) {
        String detail = cause.getMessage();
        return new ClinicException(
                "Unable to " + operation + (detail == null ? "." : ": " + detail), cause);
    }

    private record NameParts(String firstName, String lastName) {
    }
}
