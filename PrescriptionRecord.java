package com.mycompany.prescriptionmanager;

import java.time.LocalDate;

/**
 * One line of a prescription: one medicine prescribed to one patient.
 * A prescription with 3 medicines is stored as 3 records that share the same rxId.
 */
public class PrescriptionRecord {

    private final int rxId;            // prescription number (same for all medicines in one prescription)
    private final LocalDate date;      // date the prescription was written
    private final String patientName;
    private final int age;
    private final String gender;
    private final String phone;
    private final String medicine;
    private final String dosage;       // e.g. "1 tablet, twice a day"
    private final int durationDays;    // how many days to take it

    public PrescriptionRecord(int rxId, LocalDate date, String patientName, int age, String gender,
                              String phone, String medicine, String dosage, int durationDays) {
        this.rxId = rxId;
        this.date = date;
        this.patientName = patientName;
        this.age = age;
        this.gender = gender;
        this.phone = phone;
        this.medicine = medicine;
        this.dosage = dosage;
        this.durationDays = durationDays;
    }

    public int getRxId() { return rxId; }
    public LocalDate getDate() { return date; }
    public String getPatientName() { return patientName; }
    public int getAge() { return age; }
    public String getGender() { return gender; }
    public String getPhone() { return phone; }
    public String getMedicine() { return medicine; }
    public String getDosage() { return dosage; }
    public int getDurationDays() { return durationDays; }

    /** Last day of the course = start date + duration. */
    public LocalDate getEndDate() {
        return date.plusDays(durationDays);
    }

    /** Converts the record to one line of text for the data file (fields separated by |). */
    public String toLine() {
        return String.join("|",
                String.valueOf(rxId), date.toString(), patientName, String.valueOf(age), gender,
                phone, medicine, dosage, String.valueOf(durationDays));
    }

    /** Rebuilds a record from a line written by toLine(). */
    public static PrescriptionRecord fromLine(String line) {
        String[] p = line.split("\\|", -1);
        return new PrescriptionRecord(
                Integer.parseInt(p[0]), LocalDate.parse(p[1]), p[2], Integer.parseInt(p[3]), p[4],
                p[5], p[6], p[7], Integer.parseInt(p[8]));
    }
}
