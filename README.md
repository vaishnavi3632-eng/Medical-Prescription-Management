[README.md](https://github.com/user-attachments/files/36591267/README.md)
# Medical-Prescription-Management
A desktop application written in Java (Swing) that lets a clinic enter patient details, medicine names, dosage and prescription duration, and keeps every prescription saved for later.  Made by: Vaishnavi, B.Tech CSE, Section F. reg no. 25ETCS002338
# Medical Prescription Management

A desktop application written in Java (Swing) that lets a clinic enter patient details, medicine names, dosage and prescription duration, and keeps every prescription saved for later.

Made by: [your name], [class and section]

## Features

- Enter patient details: name, age, gender, phone number
- Add one or more medicines to a prescription, each with a dosage and a duration in days
- Input checks: name required, age 0 to 120, phone must be 10 digits, duration 1 to 365 days
- Every prescription gets a number (Rx1, Rx2, ...) and the date it was written
- The end date of each medicine is calculated automatically (date + duration)
- View all saved prescriptions in a table
- Search by patient name while typing
- Delete a medicine line, with a confirmation
- Data is saved to `prescriptions.txt`, so it is still there after closing the program

## How it is built

| File | What it does |
| --- | --- |
| `PrescriptionRecord.java` | Model class. One record is one medicine prescribed to one patient. |
| `PrescriptionStore.java` | Keeps all records in an `ArrayList` and reads/writes the text file. |
| `MainFrame.java` | The window (Swing): two tabs, forms, tables, buttons and input checks. |
| `PrescriptionManager.java` | Starts the program. |

Concepts used: classes and objects, encapsulation (private fields with getters), `ArrayList`, file handling, exception handling, GUI event handling, `LocalDate`.

## How to run

1. Install JDK 17 or newer and NetBeans.
2. Open this folder as a project in NetBeans (File, Open Project).
3. Run the project. The main class is `com.mycompany.prescriptionmanager.PrescriptionManager`.
