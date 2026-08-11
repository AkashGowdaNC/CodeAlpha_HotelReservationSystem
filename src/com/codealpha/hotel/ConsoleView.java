package com.codealpha.hotel;

import java.time.format.DateTimeFormatter;
import java.util.List;

/** All console output for the hotel system. */
public class ConsoleView {

    public static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static final String LINE = "=".repeat(80);
    private static final String THIN = "-".repeat(80);

    public void printBanner(String hotelName) {
        System.out.println(LINE);
        System.out.println("     " + hotelName.toUpperCase()
                + "  |  Reservation System  |  CodeAlpha Java Internship");
        System.out.println(LINE);
    }

    public void printMenu() {
        System.out.println();
        System.out.println(THIN);
        System.out.println("  1. View room categories       5. View a booking");
        System.out.println("  2. Search available rooms     6. All active bookings");
        System.out.println("  3. Book a room                7. Occupancy & revenue report");
        System.out.println("  4. Cancel a booking           8. Save data");
        System.out.println("                                0. Save and exit");
        System.out.println(THIN);
        System.out.print("  Choose an option: ");
    }

    public void printRoomTypes() {
        System.out.println();
        System.out.println(LINE);
        System.out.println("  ROOM CATEGORIES");
        System.out.println(LINE);
        System.out.printf("  %-4s %-12s %-14s %-10s %s%n",
                "NO", "CATEGORY", "PRICE/NIGHT", "MAX GUESTS", "INCLUDES");
        System.out.println(THIN);

        int index = 1;
        for (RoomType type : RoomType.values()) {
            System.out.printf("  %-4d %-12s %-14.2f %-10d %s%n",
                    index++, type.getLabel(), type.getPricePerNight(),
                    type.getMaxOccupancy(), type.getDescription());
        }
        System.out.println(LINE);
    }

    public void printAvailableRooms(List<Room> rooms, long nights) {
        System.out.println();
        System.out.println(LINE);
        System.out.println("  AVAILABLE ROOMS");
        System.out.println(LINE);

        if (rooms.isEmpty()) {
            System.out.println("  Sorry, no rooms are free for those dates. Try different dates");
            System.out.println("  or another category.");
            System.out.println(LINE);
            return;
        }

        System.out.printf("  %-10s %-12s %-8s %-14s %s%n",
                "ROOM NO", "CATEGORY", "FLOOR", "PRICE/NIGHT", "TOTAL FOR " + nights + " NIGHT(S)");
        System.out.println(THIN);
        for (Room room : rooms) {
            System.out.printf("  %-10s %-12s %-8d %-14.2f %.2f%n",
                    room.getRoomNumber(), room.getType().getLabel(), room.getFloor(),
                    room.getPricePerNight(), room.getPricePerNight() * nights);
        }
        System.out.println(LINE);
        System.out.println("  " + rooms.size() + " room(s) available.");
    }

    /** The confirmation slip printed after a successful booking. */
    public void printBookingConfirmation(Reservation r) {
        Payment p = r.getPayment();
        System.out.println();
        System.out.println(LINE);
        System.out.println("  BOOKING CONFIRMED");
        System.out.println(LINE);
        System.out.println("  Booking ID     : " + r.getBookingId());
        System.out.println("  Guest          : " + r.getGuestName() + "  (" + r.getGuestPhone() + ")");
        System.out.println("  Room           : " + r.getRoom().getRoomNumber()
                + "  -  " + r.getRoom().getType().getLabel()
                + " (floor " + r.getRoom().getFloor() + ")");
        System.out.println("  Check-in       : " + r.getCheckIn().format(DATE_FORMAT));
        System.out.println("  Check-out      : " + r.getCheckOut().format(DATE_FORMAT));
        System.out.println("  Nights         : " + r.getNights());
        System.out.println("  Guests         : " + r.getGuests());
        System.out.println(THIN);
        System.out.printf("  Rate per night : %.2f%n", r.getRoom().getPricePerNight());
        System.out.printf("  TOTAL PAID     : %.2f%n", r.getTotalAmount());
        if (p != null) {
            System.out.println("  Payment        : " + p.getStatus() + " via " + p.getMethod());
            System.out.println("  Transaction ID : " + p.getTransactionId());
        }
        System.out.println(LINE);
        System.out.println("  Please keep the Booking ID safe - it is needed to view or cancel.");
    }

    public void printReservationDetail(Reservation r) {
        printBookingConfirmationHeader(r);
    }

    private void printBookingConfirmationHeader(Reservation r) {
        Payment p = r.getPayment();
        System.out.println();
        System.out.println(LINE);
        System.out.println("  BOOKING DETAILS  -  " + r.getStatus());
        System.out.println(LINE);
        System.out.println("  Booking ID     : " + r.getBookingId());
        System.out.println("  Guest          : " + r.getGuestName() + "  (" + r.getGuestPhone() + ")");
        System.out.println("  Room           : " + r.getRoom().getRoomNumber()
                + "  -  " + r.getRoom().getType().getLabel());
        System.out.println("  Stay           : " + r.getCheckIn().format(DATE_FORMAT)
                + "  to  " + r.getCheckOut().format(DATE_FORMAT)
                + "  (" + r.getNights() + " night(s))");
        System.out.println("  Guests         : " + r.getGuests());
        System.out.printf("  Total amount   : %.2f%n", r.getTotalAmount());
        if (p != null) {
            System.out.println("  Payment        : " + p.getStatus()
                    + " via " + p.getMethod() + "  [" + p.getTransactionId() + "]");
        }
        System.out.println(LINE);
    }

    public void printReservationTable(List<Reservation> reservations, String heading) {
        System.out.println();
        System.out.println(LINE);
        System.out.println("  " + heading);
        System.out.println(LINE);

        if (reservations.isEmpty()) {
            System.out.println("  Nothing to display.");
            System.out.println(LINE);
            return;
        }

        System.out.printf("  %-9s %-18s %-7s %-12s %-12s %-7s %-11s %s%n",
                "BOOKING", "GUEST", "ROOM", "CHECK-IN", "CHECK-OUT", "NIGHTS", "AMOUNT", "STATUS");
        System.out.println(THIN);
        for (Reservation r : reservations) {
            System.out.printf("  %-9s %-18s %-7s %-12s %-12s %-7d %-11.2f %s%n",
                    r.getBookingId(), truncate(r.getGuestName(), 18), r.getRoom().getRoomNumber(),
                    r.getCheckIn().format(DATE_FORMAT), r.getCheckOut().format(DATE_FORMAT),
                    r.getNights(), r.getTotalAmount(), r.getStatus());
        }
        System.out.println(LINE);
        System.out.println("  " + reservations.size() + " booking(s).");
    }

    public void printReport(Hotel hotel) {
        System.out.println();
        System.out.println(LINE);
        System.out.println("  OCCUPANCY & REVENUE REPORT");
        System.out.println(LINE);

        List<Reservation> all = hotel.getAllReservations();
        List<Reservation> active = hotel.getActiveReservations();
        int cancelled = all.size() - active.size();

        System.out.println("  Total rooms          : " + hotel.getAllRooms().size());
        System.out.println("  Total bookings made  : " + all.size());
        System.out.println("  Active bookings      : " + active.size());
        System.out.println("  Cancelled bookings   : " + cancelled);
        System.out.println(THIN);

        System.out.printf("  %-14s %-10s %-14s %s%n", "CATEGORY", "ROOMS", "ACTIVE BOOKINGS", "REVENUE");
        for (RoomType type : RoomType.values()) {
            int roomCount = 0;
            for (Room room : hotel.getAllRooms()) {
                if (room.getType() == type) {
                    roomCount++;
                }
            }
            int bookings = 0;
            double revenue = 0.0;
            for (Reservation r : active) {
                if (r.getRoom().getType() == type) {
                    bookings++;
                    revenue += r.getTotalAmount();
                }
            }
            System.out.printf("  %-14s %-10d %-14d %.2f%n", type.getLabel(), roomCount, bookings, revenue);
        }

        System.out.println(THIN);
        System.out.printf("  TOTAL REVENUE        : %.2f%n", hotel.getTotalRevenue());
        System.out.println(LINE);
    }

    public void printInfo(String message)    { System.out.println("  [i] " + message); }
    public void printSuccess(String message) { System.out.println("  [OK] " + message); }
    public void printError(String message)   { System.out.println("  [!] " + message); }

    private String truncate(String text, int max) {
        return text.length() <= max ? text : text.substring(0, max - 1) + ".";
    }
}
