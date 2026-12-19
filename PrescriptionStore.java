package com.mycompany.prescriptionmanager;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Keeps all prescriptions in memory (an ArrayList) and saves them to a text file,
 * so the data is still there when the program is opened again.
 */
public class PrescriptionStore {

    private final Path file;
    private final List<PrescriptionRecord> records = new ArrayList<>();

    public PrescriptionStore(String fileName) {
        this.file = Paths.get(fileName);
        load();
    }

    /** Returns a copy of all records. */
    public List<PrescriptionRecord> getAll() {
        return new ArrayList<>(records);
    }

    /** Next free prescription number. */
    public int nextRxId() {
        int max = 0;
        for (PrescriptionRecord r : records) {
            max = Math.max(max, r.getRxId());
        }
        return max + 1;
    }

    /** Adds the medicines of one prescription and saves to the file. */
    public void addAll(List<PrescriptionRecord> newRecords) {
        records.addAll(newRecords);
        save();
    }

    /** Deletes one record and saves to the file. */
    public void delete(PrescriptionRecord record) {
        records.remove(record);
        save();
    }

    /** Records whose patient name contains the text (ignores upper/lower case). Empty text returns all. */
    public List<PrescriptionRecord> searchByPatient(String text) {
        String q = text.trim().toLowerCase();
        List<PrescriptionRecord> result = new ArrayList<>();
        for (PrescriptionRecord r : records) {
            if (q.isEmpty() || r.getPatientName().toLowerCase().contains(q)) {
                result.add(r);
            }
        }
        return result;
    }

    private void load() {
        if (!Files.exists(file)) {
            return;                                   // first run: nothing saved yet
        }
        try {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                if (line.trim().isEmpty()) continue;
                try {
                    records.add(PrescriptionRecord.fromLine(line));
                } catch (RuntimeException badLine) {
                    // skip a damaged line instead of crashing
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void save() {
        List<String> lines = new ArrayList<>();
        for (PrescriptionRecord r : records) {
            lines.add(r.toLine());
        }
        try {
            Files.write(file, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
