package com.mycompany.prescriptionmanager;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** The main window. Tab 1: write a new prescription. Tab 2: view, search and delete saved ones. */
public class MainFrame extends JFrame {

    private static final DateTimeFormatter SHOW_DATE = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private final PrescriptionStore store = new PrescriptionStore("prescriptions.txt");

    // Tab 1: patient details
    private final JTextField txtName = new JTextField();
    private final JTextField txtAge = new JTextField();
    private final JComboBox<String> cmbGender = new JComboBox<>(new String[]{"Male", "Female", "Other"});
    private final JTextField txtPhone = new JTextField();

    // Tab 1: medicine details
    private final JTextField txtMedicine = new JTextField();
    private final JTextField txtDosage = new JTextField();
    private final JTextField txtDays = new JTextField();
    private final DefaultTableModel draftModel = new DefaultTableModel(
            new String[]{"Medicine", "Dosage", "Duration (days)"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable draftTable = new JTable(draftModel);

    // Tab 2: saved prescriptions
    private final JTextField txtSearch = new JTextField(20);
    private final DefaultTableModel savedModel = new DefaultTableModel(
            new String[]{"Rx No", "Date", "Patient", "Age", "Gender", "Phone",
                    "Medicine", "Dosage", "Days", "Ends on"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable savedTable = new JTable(savedModel);
    private List<PrescriptionRecord> shown = new ArrayList<>();   // records currently in the saved table

    public MainFrame() {
        super("Medical Prescription Management");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("New Prescription", buildNewPrescriptionTab());
        tabs.addTab("Saved Prescriptions", buildSavedTab());
        tabs.addChangeListener(e -> refreshSaved());
        add(tabs);

        refreshSaved();
        setSize(900, 620);
        setLocationRelativeTo(null);
    }

    // ---------------------------------------------------------------- Tab 1

    private JPanel buildNewPrescriptionTab() {
        JPanel patient = new JPanel(new GridLayout(2, 4, 8, 8));
        patient.setBorder(BorderFactory.createTitledBorder("Patient details"));
        patient.add(new JLabel("Name"));   patient.add(txtName);
        patient.add(new JLabel("Age"));    patient.add(txtAge);
        patient.add(new JLabel("Gender")); patient.add(cmbGender);
        patient.add(new JLabel("Phone (10 digits)")); patient.add(txtPhone);

        JButton btnAdd = new JButton("Add medicine");
        btnAdd.addActionListener(e -> addMedicine());
        JPanel medicine = new JPanel(new GridLayout(2, 4, 8, 8));
        medicine.setBorder(BorderFactory.createTitledBorder("Medicine details"));
        medicine.add(new JLabel("Medicine name")); medicine.add(txtMedicine);
        medicine.add(new JLabel("Dosage (e.g. 1 tablet, twice a day)")); medicine.add(txtDosage);
        medicine.add(new JLabel("Duration (days)")); medicine.add(txtDays);
        medicine.add(new JLabel(""));              medicine.add(btnAdd);

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.add(patient);
        top.add(Box.createRigidArea(new Dimension(0, 6)));
        top.add(medicine);

        JScrollPane draftScroll = new JScrollPane(draftTable);
        draftScroll.setBorder(BorderFactory.createTitledBorder("Medicines in this prescription"));

        JButton btnRemove = new JButton("Remove selected medicine");
        btnRemove.addActionListener(e -> removeSelectedDraft());
        JButton btnSave = new JButton("Save prescription");
        btnSave.addActionListener(e -> savePrescription());
        JButton btnClear = new JButton("Clear form");
        btnClear.addActionListener(e -> clearForm());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(btnRemove);
        buttons.add(btnClear);
        buttons.add(btnSave);

        JPanel tab = new JPanel(new BorderLayout(6, 6));
        tab.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        tab.add(top, BorderLayout.NORTH);
        tab.add(draftScroll, BorderLayout.CENTER);
        tab.add(buttons, BorderLayout.SOUTH);
        return tab;
    }

    /** Adds the medicine typed in the form to the list for this prescription. */
    private void addMedicine() {
        String medicine = clean(txtMedicine.getText());
        String dosage = clean(txtDosage.getText());
        if (medicine.isEmpty()) { error("Enter the medicine name."); return; }
        if (dosage.isEmpty()) { error("Enter the dosage."); return; }
        int days;
        try {
            days = Integer.parseInt(txtDays.getText().trim());
        } catch (NumberFormatException e) {
            error("Duration must be a whole number of days."); return;
        }
        if (days < 1 || days > 365) { error("Duration must be between 1 and 365 days."); return; }

        draftModel.addRow(new Object[]{medicine, dosage, days});
        txtMedicine.setText("");
        txtDosage.setText("");
        txtDays.setText("");
        txtMedicine.requestFocus();
    }

    private void removeSelectedDraft() {
        int row = draftTable.getSelectedRow();
        if (row < 0) { error("Select a medicine in the list first."); return; }
        draftModel.removeRow(row);
    }

    /** Checks the patient details, then saves every medicine in the list as one prescription. */
    private void savePrescription() {
        String name = clean(txtName.getText());
        if (name.isEmpty()) { error("Enter the patient name."); return; }

        int age;
        try {
            age = Integer.parseInt(txtAge.getText().trim());
        } catch (NumberFormatException e) {
            error("Age must be a number."); return;
        }
        if (age < 0 || age > 120) { error("Age must be between 0 and 120."); return; }

        String phone = txtPhone.getText().trim();
        if (!phone.matches("\\d{10}")) { error("Phone number must be exactly 10 digits."); return; }

        if (draftModel.getRowCount() == 0) { error("Add at least one medicine."); return; }

        int rxId = store.nextRxId();
        LocalDate today = LocalDate.now();
        String gender = (String) cmbGender.getSelectedItem();
        List<PrescriptionRecord> records = new ArrayList<>();
        for (int i = 0; i < draftModel.getRowCount(); i++) {
            records.add(new PrescriptionRecord(rxId, today, name, age, gender, phone,
                    (String) draftModel.getValueAt(i, 0),
                    (String) draftModel.getValueAt(i, 1),
                    (Integer) draftModel.getValueAt(i, 2)));
        }

        try {
            store.addAll(records);
        } catch (RuntimeException e) {
            error("Could not save the prescription: " + e.getMessage());
            return;
        }
        JOptionPane.showMessageDialog(this, "Prescription Rx" + rxId + " saved for " + name + ".");
        clearForm();
        refreshSaved();
    }

    private void clearForm() {
        txtName.setText("");
        txtAge.setText("");
        txtPhone.setText("");
        cmbGender.setSelectedIndex(0);
        txtMedicine.setText("");
        txtDosage.setText("");
        txtDays.setText("");
        draftModel.setRowCount(0);
    }

    // ---------------------------------------------------------------- Tab 2

    private JPanel buildSavedTab() {
        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT));
        search.add(new JLabel("Search by patient name:"));
        search.add(txtSearch);
        JButton btnShowAll = new JButton("Show all");
        btnShowAll.addActionListener(e -> txtSearch.setText(""));
        search.add(btnShowAll);
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {   // search as you type
            @Override public void insertUpdate(DocumentEvent e) { refreshSaved(); }
            @Override public void removeUpdate(DocumentEvent e) { refreshSaved(); }
            @Override public void changedUpdate(DocumentEvent e) { refreshSaved(); }
        });

        int[] widths = {50, 85, 130, 40, 60, 100, 170, 210, 45, 85};   // wider Medicine and Dosage columns
        for (int i = 0; i < widths.length; i++) {
            savedTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        savedTable.setRowHeight(22);
        draftTable.setRowHeight(22);

        JButton btnDelete = new JButton("Delete selected");
        btnDelete.addActionListener(e -> deleteSelectedSaved());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(btnDelete);

        JPanel tab = new JPanel(new BorderLayout(6, 6));
        tab.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        tab.add(search, BorderLayout.NORTH);
        tab.add(new JScrollPane(savedTable), BorderLayout.CENTER);
        tab.add(bottom, BorderLayout.SOUTH);
        return tab;
    }

    /** Reloads the saved table from the store, applying the search text. */
    private void refreshSaved() {
        shown = store.searchByPatient(txtSearch.getText());
        savedModel.setRowCount(0);
        for (PrescriptionRecord r : shown) {
            savedModel.addRow(new Object[]{
                    "Rx" + r.getRxId(), r.getDate().format(SHOW_DATE), r.getPatientName(), r.getAge(),
                    r.getGender(), r.getPhone(), r.getMedicine(), r.getDosage(), r.getDurationDays(),
                    r.getEndDate().format(SHOW_DATE)});
        }
    }

    private void deleteSelectedSaved() {
        int row = savedTable.getSelectedRow();
        if (row < 0) { error("Select a row to delete."); return; }
        PrescriptionRecord record = shown.get(row);
        int answer = JOptionPane.showConfirmDialog(this,
                "Delete " + record.getMedicine() + " from Rx" + record.getRxId()
                        + " (" + record.getPatientName() + ")?",
                "Confirm delete", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            store.delete(record);
            refreshSaved();
        }
    }

    // ---------------------------------------------------------------- helpers

    /** Trims the text and removes the | character, which is used as the separator in the data file. */
    private static String clean(String text) {
        return text.replace("|", "/").trim();
    }

    private void error(String message) {
        JOptionPane.showMessageDialog(this, message, "Please check", JOptionPane.WARNING_MESSAGE);
    }
}
