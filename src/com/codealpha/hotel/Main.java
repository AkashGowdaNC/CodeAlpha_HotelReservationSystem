package com.codealpha.hotel;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

/**
 * TASK 4 - HOTEL RESERVATION SYSTEM
 * CodeAlpha Java Programming Internship
 *
 * Search rooms by category and date, book them with a simulated payment,
 * view or cancel a booking, and see an occupancy and revenue report.
 */
public class Main {

    private final Hotel hotel = new Hotel("The Grand Meridian");
    private final ConsoleView view = new ConsoleView();
    private final FileStorage storage = new FileStorage();
    private final InputHelper input;

    public Main(Scanner scanner) {
        this.input = new InputHelper(scanner);
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        new Main(scanner).run();
        scanner.close();
    }

    public void run() {
        view.printBanner(hotel.getHotelName());
        loadExistingData();

        boolean running = true;
        while (running) {
            view.printMenu();
            String choice = input.readLine("");

            switch (choice) {
                case "1": viewRoomTypes();      break;
                case "2": searchRooms();        break;
                case "3": bookRoom();           break;
                case "4": cancelBooking();      break;
                case "5": viewBooking();        break;
                case "6": viewActiveBookings(); break;
                case "7": viewReport();         break;
                case "8": save(true);           break;
                case "0":
                    save(false);
                    view.printInfo("Thank you for using " + hotel.getHotelName() + ".");
                    running = false;
                    break;
                default:
                    view.printError("Invalid option. Please choose from the menu.");
            }
        }
    }

    private void loadExistingData() {
        try {
            int loaded = storage.load(hotel);
            if (loaded > 0) {
                view.printSuccess("Loaded " + loaded + " existing booking(s).");
            } else {
                view.printInfo("No previous bookings found. Starting fresh.");
            }
        } catch (IOException ex) {
            view.printError("Could not read the booking file: " + ex.getMessage());
        }
    }

    private void viewRoomTypes() {
        view.printRoomTypes();
        input.pause();
    }

    private void searchRooms() {
        view.printRoomTypes();

        RoomType type = askRoomType();
        LocalDate checkIn = input.readDate("  Check-in date (yyyy-MM-dd): ");
        LocalDate checkOut = input.readDate("  Check-out date (yyyy-MM-dd): ");

        if (!checkOut.isAfter(checkIn)) {
            view.printError("Check-out must be after check-in.");
            return;
        }

        long nights = java.time.temporal.ChronoUnit.DAYS.between(checkIn, checkOut);
        view.printAvailableRooms(hotel.searchAvailableRooms(type, checkIn, checkOut), nights);
        input.pause();
    }

    /** @return null when the guest wants to see every category. */
    private RoomType askRoomType() {
        while (true) {
            String raw = input.readLine("  Category (1=Standard, 2=Deluxe, 3=Suite, ENTER=any): ");
            if (raw.isEmpty()) {
                return null;
            }
            RoomType type = RoomType.fromInput(raw);
            if (type != null) {
                return type;
            }
            view.printError("Unknown category. Type 1, 2, 3 or press ENTER for all.");
        }
    }

    private void bookRoom() {
        view.printRoomTypes();

        RoomType type = askRoomType();
        LocalDate checkIn = input.readDate("  Check-in date (yyyy-MM-dd): ");
        LocalDate checkOut = input.readDate("  Check-out date (yyyy-MM-dd): ");

        if (!checkOut.isAfter(checkIn)) {
            view.printError("Check-out must be after check-in.");
            return;
        }

        List<Room> available = hotel.searchAvailableRooms(type, checkIn, checkOut);
        long nights = java.time.temporal.ChronoUnit.DAYS.between(checkIn, checkOut);
        view.printAvailableRooms(available, nights);
        if (available.isEmpty()) {
            return;
        }

        String roomNumber = input.readNonEmpty("  Enter the room number you want: ");
        Room room = hotel.getRoom(roomNumber);
        if (room == null || !available.contains(room)) {
            view.printError("Room '" + roomNumber + "' is not in the available list above.");
            return;
        }

        String guestName = input.readNonEmpty("  Guest full name: ");
        String phone = input.readNonEmpty("  Contact number: ");
        int guests = input.readInt("  Number of guests (max "
                + room.getType().getMaxOccupancy() + "): ", 1, room.getType().getMaxOccupancy());

        double total = nights * room.getPricePerNight();
        System.out.printf("%n  Amount payable: %.2f  (%d night(s) x %.2f)%n",
                total, nights, room.getPricePerNight());
        if (!input.readYesNo("  Proceed to payment?")) {
            view.printInfo("Booking cancelled before payment. Nothing was charged.");
            return;
        }

        String method = askPaymentMethod();
        String card = input.readNonEmpty("  Enter 16-digit card number: ");

        try {
            Reservation reservation = hotel.bookRoom(guestName, phone, room,
                    checkIn, checkOut, guests, method, card);
            view.printBookingConfirmation(reservation);
        } catch (BookingException ex) {
            view.printError(ex.getMessage());
        }
        input.pause();
    }

    private String askPaymentMethod() {
        while (true) {
            String raw = input.readLine("  Payment method (1=Credit Card, 2=Debit Card, 3=UPI): ");
            if (raw.equals("1")) return "Credit Card";
            if (raw.equals("2")) return "Debit Card";
            if (raw.equals("3")) return "UPI";
            view.printError("Choose 1, 2 or 3.");
        }
    }

    private void cancelBooking() {
        String bookingId = input.readNonEmpty("  Enter Booking ID to cancel: ");
        Reservation reservation = hotel.findReservation(bookingId);
        if (reservation == null) {
            view.printError("No booking found with ID '" + bookingId + "'.");
            return;
        }

        view.printReservationDetail(reservation);
        if (!input.readYesNo("  Confirm cancellation of " + reservation.getBookingId() + "?")) {
            view.printInfo("Cancellation aborted. The booking is still active.");
            return;
        }

        try {
            hotel.cancelReservation(bookingId);
            view.printSuccess("Booking " + bookingId + " cancelled. The room is free again.");
            if (reservation.getPayment() != null) {
                view.printInfo(String.format("Refund of %.2f initiated to %s [%s].",
                        reservation.getTotalAmount(),
                        reservation.getPayment().getMethod(),
                        reservation.getPayment().getTransactionId()));
            }
        } catch (BookingException ex) {
            view.printError(ex.getMessage());
        }
    }

    private void viewBooking() {
        String query = input.readNonEmpty("  Enter Booking ID or guest name: ");

        Reservation byId = hotel.findReservation(query);
        if (byId != null) {
            view.printReservationDetail(byId);
            input.pause();
            return;
        }

        List<Reservation> byName = hotel.findReservationsByGuest(query);
        if (byName.isEmpty()) {
            view.printError("Nothing matched '" + query + "'.");
        } else {
            view.printReservationTable(byName, "BOOKINGS FOR '" + query + "'");
        }
        input.pause();
    }

    private void viewActiveBookings() {
        view.printReservationTable(hotel.getActiveReservations(), "ALL ACTIVE BOOKINGS");
        input.pause();
    }

    private void viewReport() {
        view.printReport(hotel);
        input.pause();
    }

    private void save(boolean announcePath) {
        try {
            storage.save(hotel);
            view.printSuccess("Saved " + hotel.getAllReservations().size() + " booking(s).");
            if (announcePath) {
                view.printInfo("File location: " + storage.getDataFilePath());
            }
        } catch (IOException ex) {
            view.printError("Save failed: " + ex.getMessage());
        }
    }
}
