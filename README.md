# 📦 Courier Parcel Register

A console-based Java application designed for a small courier counter. This project demonstrates core Object-Oriented Programming (OOP) principles, data structures, and robust file handling.

## ✨ Features

- **Two Roles:** Built-in Clerk (admin) and Sender (user) menus.
- **Sender Registration:** Validates names and ensures unique 10-digit phone numbers.
- **Parcel Booking:** Calculates delivery charges based on fixed weight bands.
- **Delivery Status Tracking:** Enforces strict transitions (BOOKED ➔ DISPATCHED ➔ DELIVERED).
- **Parcel Reports:** Generates a summary report of all statuses and total revenue.
- **Data Persistence:** Automatically saves and loads records using text files (`data/senders.txt`, `data/parcels.txt`).

## 🛠️ Core Java Skills Demonstrated

- **OOP:** Abstract classes (`User`), inheritance (`Clerk`, `Sender`), encapsulation (private fields with rollback on save failure), and polymorphism (`showProfile()`).
- **Arrays:** Parallel `int[]` arrays used for weight limits and corresponding charges.
- **Collections:** `ArrayList` for dynamic record storage and `HashSet` for enforcing unique sender phone numbers.
- **File I/O:** Reading/writing UTF-8 text files using Java NIO (`Files.newBufferedReader`), with atomic file saves (`Files.move`).
- **Validation:** Robust checking for invalid inputs, duplicate records, and invalid status transitions.

## 🚀 How to Run

### Prerequisites
- **Java Development Kit (JDK):** JDK 21 or higher.
- **IDE:** IntelliJ IDEA, Eclipse, or VS Code.

### Steps
1. Clone the repository:
   ```bash
   git clone https://github.com/your-username/CourierParcelRegister.git
