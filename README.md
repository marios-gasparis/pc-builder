# PC Builder — Custom PC Assembly & Purchase App

> An Android application for building and purchasing custom PCs. Users can assemble systems from a full catalog of components (CPU, GPU, Motherboard, RAM, Storage, PSU, Cooler, etc.) with **real-time compatibility checking** through a port-matching system. Built with **Java**, **MVP architecture**, and **Firebase**.

> [!NOTE]
> This project was developed as part of a Software Engineering university course. The application is functional but still a work in progress — not all features are fully implemented yet.

## Tech Stack

| Layer | Technology |
|---|---|
| **Platform** | Android (minSdk 24, targetSdk 36) |
| **Language** | Java 8 |
| **Architecture** | MVP (Model-View-Presenter) |
| **Backend / Database** | Firebase Realtime Database |
| **Authentication** | Firebase Auth |
| **Image Loading** | Glide |
| **UI** | Material Design Components, RecyclerView, ConstraintLayout |
| **Testing** | JUnit 4, Espresso |
| **Build System** | Gradle (Kotlin DSL) |

## Project Structure

```
app/src/main/java/gr/softeng/team16/
├── domain/       # Domain model classes (Build, CPU, GPU, Cart, Order, Port, etc.)
├── data/         # Repository pattern (DataRepository interface + FirebaseRepository)
├── view/         # MVP view layer — 11 feature packages
│   ├── Login/
│   ├── registration/
│   ├── home/ & adminHome/
│   ├── build/
│   ├── componentList/ & componentEditor/
│   ├── cart/
│   ├── orders/
│   ├── SavedBuilds/ & offeredBuilds/
│   └── ...
└── MainActivity.java
```

## Getting Started

### Prerequisites
- **Android Studio** (Arctic Fox or later recommended)
- **JDK 8** or higher
- A **Firebase project** with Realtime Database and Authentication enabled

### Setup
1. Clone the repository:
   ```bash
   git clone https://github.com/marios-gasparis/pc-builder.git
   ```
2. Open the project in **Android Studio**.
3. Create a Firebase project at [console.firebase.google.com](https://console.firebase.google.com) and enable:
   - **Authentication** (Email/Password)
   - **Realtime Database**
4. Download your `google-services.json` from Firebase and place it in the `app/` directory.
5. Sync Gradle and run the app on an emulator or physical device.

---

# Εφαρμογή Σύνθεσης και Αγοράς Η/Υ

Σκοπός του λογισμικού είναι η εξυπηρέτηση πελατών για αγορά Η/Υ παρέχοντας την δυνατότητα σύνθεσης ενός συστήματος μέσω μιας πλήρους γκάμας εξαρτημάτων (CPU, Motherboard, GPU).

## Περιγραφή απαιτήσεων λογισμικού

Χρήστες της εφαρμογής θα είναι η ομάδα διαχείρησης και οι πελάτες που ενδιαφέρονται για την δημιουργία συστημάτων Η/Υ και αγορά.

Κάθε σύνθεση Η/Υ θα προκύπτει από συνδυασμό εξαρτημάτων διαφόρων τύπων. Ορισμένοι τύποι εξαρτημάτων θα πρέπει να ενσωματώνονται υποχρεωτικά σε μια νέα σύνθεση (π.χ. μνήμη RAM, επεξεργαστής), ενώ άλλοι είναι προαιρετικοί.

Κάθε εξάρτημα που διατίθεται από το κατάστημα θα συνοδεύεται από πληροφορία όπως ονομασία, κόστος, περιγραφή καθώς και στοιχεία για τις θύρες διασύνδεσής του. Συγκεκριμένα κάθε εξάρτημα θα συνοδεύεται από (α) τύπους προσφερόμενων θυρών διασύνδεσης και πλήθος για κάθε τύπο (π.χ. 1 θύρα τύπου VGA και 2 HDMI για μια κάρτα γραφικών) και (β) τύπους απαιτούμενων θυρών διασύνδεσης για τη λειτουργία του και πλήθος για κάθε τύπο (π.χ. μια κάρτα γραφικών απαιτεί θύρα PCI Express για τη διασύνδεσή της).

- ### Κατά την λειτουργία της εφαρμογής, το σύστημα:

  - Ταυτοποιεί τον χρήστη όταν επιχειρείται σύνδεση, διαχειρηστή και πελάτη.
  - Παρουσιάζει στο περιβάλλον της εφαρμογής τα εξαρτήματα με την περιγραφή τους και προσφέρει δυνατότηες σύγκρισης.
  - Ελέγχει την συμβατότητα μεταξύ των διάφορων κομματιών του Η/Υ κατά την σύνθεση και την επιλογή των υποχρεωτικών τύπων.

- ### Ο πελάτης:

  - Κάνει εγγραφή και δημιουργεί το προσωπικό του προφίλ με τα στοιχεία του. Η εγγραφή αποτελεί προϋπόθεση για την χρήση της εφαρμογής.
  - Επιχειρεί σύνδεση στην εφαρμογή με τα στοιχεία του.
  - Συναρμολογεί υπολογιστές από την αρχή και χρησιμοποιεί εργαλεία σύγκρισης και φίλτρα αναζήτησης εξαρτημάτων.
  - Προσθέτει στο καλάθι και μπορεί να προβεί στην αγορά του Η/Υ που τον ενδιαφέρει από το κατάστημα.
  - Αποθηκεύει συνθέσεις Η/Υ για μεταγενέστερο χρόνο, με την επιπλέον δυνατότητα δημοσίευσης έτσι ώστε να μπορούν εύκολα άλλοι χρήστες να προβούν στην ίδια αγορά.
  - Μπορεί να αξιολογεί τις δημοσιευμένες συνθέσεις άλλων χρηστών(like). Τα στοιχεία αξιολογήσεων θα εμφανίζονται στα αποτελέσματα αναζήτησης συνθέσεων και εξαρτημάτων.

- ### Η ομάδα διαχείρησης της εφαρμογής:
  - Ενημερώνουν κατάλληλα τον κατάλογο των εξαρτημάτων και των στοιχείων συμβατότητας.
  - Μπορούν και αυτοί να αξιολογούν τις δημοσιευμένες συνθέσεις των χρηστών.
  - Οι διαχειρηστές επίσης εκτελούν σύνδεση στο σύστημα με τα στοιχεία τους.
  - Αποδέχονται τις έγκυρες παραγγελίες Η/Υ όταν είναι έτοιμες για αποστολή.

## Περιπτώσεις Χρήσης Λογισμικού

Ο χρήστης (πελάτης και διαχειρηστής):

- [Συνδέεται στην εφαρμογή](/docs/Software_requirements/uc_login.md)
- [Αξιολογεί συνθέσεις άλλων χρηστών](/docs/Software_requirements/uc_vote.md)

Ο πελάτης εκτελέι:

- [Εγγραφή στην εφαρμογή](/docs/Software_requirements/uc_signup.md)
- [Σύνθεση υπολογιστή](/docs/Software_requirements/uc_customer_build.md)
- [Αποθήκευση](/docs/Software_requirements/uc_save_build.md) και [δημοσίευση](/docs/Software_requirements/uc_publish_build.md) σύνθεσης που έχει δημιουργήσει
- [Αγορά υπολογιστή](/docs/Software_requirements/uc_order.md)

Ο διαχειριστής μπορέι και:

- [Ενημερώνει τους καταλόγους των εξαρτημάτων Η/Υ](/docs/Software_requirements/uc_parts_update.md)
- [Επεξεργάζεται την λίστα των έτοιμων προτεινόμενων συνθέσεων](/docs/Software_requirements/uc_ready_build_update.md) και να
- [Δημιουργεί συνθέσεις](/docs/Software_requirements/uc_admin_build.md)

Η ΠΧ [Σύνθεση Η/Υ](/docs/Software_requirements/uc_build.md) αποτελέι γενίκευση των εξατομικευμένων περιπτώσεν "Σύνθεση Η/Υ πελάτη" και "Σύνθεση Η/Υ διαχειριστή"

## Διάγραμμα Περιπτώσεων Χρήσης

![Διάγραμμα περιπτώσεων χρήσης](docs/img/use_case_diagram.png)

## Μη Λειτουργικές Απαιτήσεις

Οι μη λειουργικές απαιτήσεις του λογισμικού είναι [εδώ](/docs/Software_requirements/non_functional_requirements.md)

## Μοντέλο Πεδίου

![Domain Model](/docs/img/domain_model.png)


## Σχεδίαση Λογικής του Πεδίου
_Περιγραφή πάνω στην σχεδίαση της λογικής του πεδίου θα βρείτε [εδώ](docs/design/design.md)_

## Σχεδίαση του Συστήματος
_Περιγραφή πάνω στην σχεδίαση του συστήματος θα βρείτε [εδώ](docs/System/system.md)_