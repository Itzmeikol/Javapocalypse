CLINIC Q - clinic palette, no-registration booking, doctor calendar
===================================================================

HOW TO RUN
  1. Put all the .java files in one folder (keep your clinicq_data.txt there too).
  2. Compile:   javac *.java
  3. Run:       java ClinicQApp
  (In NetBeans / IntelliJ / Eclipse: copy the files into your project's source folder and run ClinicQApp.)

WHAT CHANGED IN THIS VERSION
  Colors      Medical blue + white with a fresh green accent (was teal). Same layout/look as before.
              All colors live in Theme.java (DEEP, PRIMARY, GREEN, SKY ...).
  Logo        New Clinic Q mark in Icons.logo(): a blue tile with a white "Q" ring, a green medical
              cross inside, and the Q's tail. Wordmark + "APPOINTMENT SYSTEM" tagline in TopBar.java.
  Patients    NO REGISTRATION. The Register tabs are gone.
              Book Appointment is now two steps:
                1) type your details, pick a specialization and a doctor  ->  Next
                2) pick a date on the calendar and a time slot            ->  Confirm Appointment
              The patient record is created automatically when the booking is confirmed
              (the same name + contact number booking again reuses the same record).
              (There is no "My Appointments" page for patients any more. Appointments are managed by clinic
              staff under Clinic Staff > Appointments.)
  Calendar    CalendarPicker.java / SchedulePicker.java: a month calendar where ONLY the days the
              doctor works are highlighted (green dot). Off days, past days and fully booked days are
              greyed out. Picking a day shows that day's time slots; booked slots are greyed "Booked".
              Staff "Reschedule" uses the same calendar.
  Doctors     Specialization is a drop-down: Family Medicine, Internal Medicine, Pediatrics,
              Obstetrics & Gynecology (OB/GYN), Dermatology, Cardiology, Endocrinology, Orthopedics,
              ENT (Otolaryngology) & Ophthalmology, Dentist  (list is Doctor.SPECIALIZATIONS).
              Staff pick the days the doctor is available (Mon..Sun buttons) and the time slots.
  Staff       The "Register Patient" tab is now "Patients": a list with a trash-can remove button on each
              row, like the Doctors list. A patient with Pending appointments cannot be removed
              (cancel/complete them first); removing a patient also removes their old appointments.

BOOKING CONFIRMATION (ConfirmationDialog.java)
  After "Confirm Appointment" a floating card pops up over the window with a green check, the date and time,
  the queue number, patient, doctor, specialization, appointment ID and status. Press Done (or Esc) to close it.

20 PATIENTS PER DOCTOR PER WORKING DAY (ClinicManager.MAX_PATIENTS_PER_DAY)
  - A doctor takes at most 20 patients on one working day (cancelled appointments do not count).
  - A time slot can hold several patients: the 20 are spread over the doctor's slots, rounded up
    (8 slots -> 3 per slot, 5 slots -> 4 per slot, 2 slots -> 10 per slot).
  - The calendar greys out a day once it is full; the slot buttons show "3 spots left" or "Full",
    and the page shows how many of the 20 spots are left that day.
  - The same patient cannot book the same doctor twice on the same date.
  - Staff rescheduling follows the same rules.

PASSWORDS
  CLINIC STAFF (Access.java): one password for the Clinic Staff screen. Default:  clinicqstaff   (case-sensitive)
    Change it at the top of Access.java (STAFF_PASSWORD). The floating password card (AccessDialog.java) gives 3 tries.
  DOCTORS (Doctor.java, DoctorPanel.java): every doctor has THEIR OWN password and can only open their own queue.
    - Doctor screen > pick your name > Open My Queue > type your password (3 tries, same floating card).
    - Staff set the password when adding a doctor (Clinic Staff > Doctors > "Doctor password" + confirm), and can
      change it later: select the doctor in the list > "Change Doctor Password".
    - Doctors that have no password yet (older data files, sample doctors) get the default:  clinicq + their ID in
      lowercase, e.g. Dr. D001 = clinicqd001, D002 = clinicqd002 ...  Staff should change these.
    - Passwords are saved as a SHA-256 hash in clinicq_data.txt (the password itself is never written to the file).
    - "Lock / Switch doctor" (or Back to Home) closes the queue again.
  Booking an appointment (Patient > Book Appointment) needs no password.

DOCTOR SCREEN (DoctorPanel.java, CalendarPicker.java)
  After signing in the doctor sees a calendar instead of typing a date.
    GREEN day = the doctor has patients that day      GREY day = no patients
    Any day can be clicked (also past days, up to 6 months back); the queue for that day shows on the right
    with the patient count, and "Mark Selected as Completed" works as before.

HOME SCREEN (HomePanel.java)
  - One row of three icon tiles, each with its role name in small letters on top:
      PATIENT > Book an Appointment      CLINIC STAFF > Manage Clinic      DOCTOR > Doctor's Queue
    (The "Choose Your Role" heading and the separate role cards are gone.)
  - Below the tiles there is an "About Clinic Q" section (short description, clinic hours, location, booking info and the
    list of specializations). The details are SAMPLES: edit CLINIC_ABOUT, CLINIC_HOURS and CLINIC_ADDRESS in HomePanel.java.
    The specialization list follows Doctor.SPECIALIZATIONS automatically.
  - Below that there is a "Contact the Clinic" section: email, phone / hotline, Facebook page, Instagram,
    Messenger. The details are SAMPLES: edit the constants (CLINIC_EMAIL, CLINIC_PHONE, FACEBOOK_URL ...) in HomePanel.java.

FILES
  NEW      AccessDialog.java, ConfirmationDialog.java, Access.java, Chip.java, CalendarPicker.java, SchedulePicker.java, PatientListPanel.java, RemoveColumn.java
  REMOVED  PatientFormPanel.java (registration form)
  CHANGED  ConfirmationDialog (new), ClinicManager (20/day), SchedulePicker, Chip, MainFrame (password gates), PatientPanel (booking page only), AppointmentPanel (staff only), Theme, Icons, TopBar, HomePanel, HeroPanel, FlatButtonUI (new "outline" button style),
           Doctor (available days, specialization list), ClinicManager, FileHandler, BookingPanel,
           DoctorFormPanel, AppointmentPanel, PatientPanel, StaffPanel, Screens, MainFrame, ClinicQApp
  UNCHANGED Person, Patient, Appointment, SlotTakenException, Refreshable, DoctorPanel, FormUtil, Flat*UI

SAVE FILE
  Doctor lines end with the available days and the password hash (...|09:00 AM;10:00 AM|MONDAY;WEDNESDAY|<sha-256>).
  Old clinicq_data.txt files still load: doctors without days are treated as available Mon-Fri, and doctors without a
  password get the default one (see PASSWORDS).
  Doctors saved with an old title (e.g. "General Medicine") still appear and can be booked.

OPTIONAL: USE YOUR OWN PHOTO IN THE BANNER
  Save a picture named hero.jpg (or hero.png) in the folder you run the program from.
