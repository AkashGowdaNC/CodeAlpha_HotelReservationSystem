<<<<<<< HEAD
# CodeAlpha_HotelReservationSystem
=======
# Hotel Reservation System

**CodeAlpha Java Programming Internship — Task 4**

A console-based hotel booking system in plain Java. Search rooms by category and
date, book with a simulated payment gateway, view or cancel reservations, and
generate an occupancy and revenue report.

---

## Features

| # | Feature | Description |
|---|---------|-------------|
| 1 | Room categories | Standard / Deluxe / Suite with price, occupancy and amenities |
| 2 | Search availability | Real date-range availability across 12 rooms |
| 3 | Book a room | Validation → price confirmation → payment → booking ID |
| 4 | Cancel booking | Frees the room and triggers a simulated refund |
| 5 | View a booking | Look up by Booking ID **or** by guest name |
| 6 | All active bookings | Table of every confirmed reservation |
| 7 | Occupancy & revenue | Rooms, bookings and revenue broken down by category |
| 8 | Save / auto-load | Bookings persist in `data/reservations.txt` |

---

## Room Inventory

| Category | Rooms | Numbers | Price / night | Max guests |
|----------|-------|---------|---------------|------------|
| Standard | 6 | 101–106 (floor 1) | ₹2,500 | 2 |
| Deluxe   | 4 | 201–204 (floor 2) | ₹4,200 | 3 |
| Suite    | 2 | 301–302 (floor 3) | ₹7,800 | 4 |

---

## The Core Logic: Date-Overlap Detection

This is the most important method in the project. A room is unavailable only if an
**active** booking for that room overlaps the requested dates:

```java
public boolean overlapsWith(LocalDate otherCheckIn, LocalDate otherCheckOut) {
    return checkIn.isBefore(otherCheckOut) && checkOut.isAfter(otherCheckIn);
}
```

Two ranges clash if one starts before the other ends **and** ends after the other
starts. The strict `isBefore` / `isAfter` (rather than "or equal to") is deliberate:
a guest checking out on the 4th and a new guest checking in on the 4th do **not**
clash — the room is turned over the same day. This is exactly how real hotels work,
and it is the kind of edge case worth pointing out in a demo.

---

## Booking Validation

A booking is rejected — before any money moves — if:

- the check-out date is not after the check-in date
- the check-in date is in the past
- the guest count exceeds the room's maximum occupancy
- the room is already booked for overlapping dates

Only after all checks pass is the payment attempted, and **the reservation is only
stored if the payment succeeds**. A declined payment leaves no orphan booking.

---

## Payment Simulation

`Payment.process()` validates that the card number is 16 digits, generates a
transaction ID, and approves valid cards roughly 90% of the time. The occasional
decline is intentional — a booking system that assumes payments always succeed is
not a realistic one. Cancelling a confirmed booking flips its payment status to
`REFUNDED`.

---

## Project Structure

```
CodeAlpha_HotelReservationSystem/
├── src/com/codealpha/hotel/
│   ├── RoomType.java          # enum: Standard / Deluxe / Suite + price & occupancy
│   ├── Room.java              # A physical room: number, type, floor
│   ├── Reservation.java       # One booking + the date-overlap rule
│   ├── Payment.java           # Simulated payment gateway
│   ├── Hotel.java             # All rooms & bookings, availability & booking rules
│   ├── BookingException.java  # Custom exception for rejected bookings
│   ├── FileStorage.java       # Saves/loads data/reservations.txt
│   ├── ConsoleView.java       # All formatted console output
│   ├── InputHelper.java       # Validated input incl. date parsing
│   └── Main.java              # Menu loop / entry point
├── run.sh / run.bat
└── README.md
```

---

## How to Run

**Requirement:** JDK 8 or newer.

```bash
# Mac / Linux
bash run.sh

# Windows
run.bat

# Or manually
javac -d out $(find src -name "*.java")
java -cp out com.codealpha.hotel.Main
```

Dates use the format `yyyy-MM-dd` (for example `2026-09-01`). You can also type
`today` as a shortcut. **Test card number:** `4111111111111111`

---

## Sample Output

```
================================================================================
  BOOKING CONFIRMED
================================================================================
  Booking ID     : BK0001
  Guest          : Noor Fatima  (9876543210)
  Room           : 201  -  Deluxe (floor 2)
  Check-in       : 2026-09-01
  Check-out      : 2026-09-04
  Nights         : 3
--------------------------------------------------------------------------------
  Rate per night : 4200.00
  TOTAL PAID     : 12600.00
  Payment        : SUCCESS via Credit Card
  Transaction ID : TXN972296
================================================================================
```

---

## Concepts Demonstrated

- `enum` with fields and a constructor (`RoomType` carries its own price and occupancy)
- OOP modelling: `Hotel`, `Room`, `Reservation`, `Payment`
- Java 8 Date/Time API — `LocalDate`, `ChronoUnit.DAYS.between()`, `DateTimeFormatter`
- Interval-overlap algorithm for availability
- Custom exceptions (`BookingException`) for clean validation
- File I/O with `BufferedReader` / `BufferedWriter` and defensive parsing
- Auto-incrementing IDs that survive a restart

---

*Submitted for the CodeAlpha Java Programming Internship.*
>>>>>>> 07bb74f (Initial commit: Hotel Reservation System)
