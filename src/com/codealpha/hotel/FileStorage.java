package com.codealpha.hotel;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;

/**
 * Persists every reservation to a pipe-separated text file so bookings survive
 * a restart.
 *
 * Line format:
 * bookingId|guestName|phone|roomNo|checkIn|checkOut|guests|status|txnId|amount|method|payStatus
 */
public class FileStorage {

    private static final String DATA_DIR  = "data";
    private static final String DATA_FILE = DATA_DIR + File.separator + "reservations.txt";

    public void save(Hotel hotel) throws IOException {
        File dir = new File(DATA_DIR);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("Could not create the data folder.");
        }

        BufferedWriter writer = null;
        try {
            writer = new BufferedWriter(new FileWriter(DATA_FILE));
            for (Reservation r : hotel.getAllReservations()) {
                Payment p = r.getPayment();
                StringBuilder sb = new StringBuilder();
                sb.append(r.getBookingId()).append('|')
                  .append(r.getGuestName()).append('|')
                  .append(r.getGuestPhone()).append('|')
                  .append(r.getRoom().getRoomNumber()).append('|')
                  .append(r.getCheckIn()).append('|')
                  .append(r.getCheckOut()).append('|')
                  .append(r.getGuests()).append('|')
                  .append(r.getStatus()).append('|')
                  .append(p == null ? "-" : p.getTransactionId()).append('|')
                  .append(p == null ? 0.0 : p.getAmount()).append('|')
                  .append(p == null ? "-" : p.getMethod()).append('|')
                  .append(p == null ? "-" : p.getStatus());
                writer.write(sb.toString());
                writer.newLine();
            }
        } finally {
            if (writer != null) {
                writer.close();
            }
        }
    }

    /** @return how many reservations were restored. */
    public int load(Hotel hotel) throws IOException {
        File file = new File(DATA_FILE);
        if (!file.exists()) {
            return 0;
        }

        int loaded = 0;
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new FileReader(file));
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                try {
                    String[] p = line.split("\\|", -1);
                    if (p.length < 8) {
                        continue;
                    }
                    Room room = hotel.getRoom(p[3]);
                    if (room == null) {
                        continue;
                    }

                    Reservation reservation = new Reservation(p[0], p[1], p[2], room,
                            LocalDate.parse(p[4]), LocalDate.parse(p[5]), Integer.parseInt(p[6]));
                    reservation.restoreStatus(Reservation.Status.valueOf(p[7]));

                    if (p.length >= 12 && !p[8].equals("-")) {
                        reservation.setPayment(Payment.restore(p[8], Double.parseDouble(p[9]),
                                p[10], Payment.Status.valueOf(p[11])));
                    }

                    hotel.restoreReservation(reservation);
                    loaded++;
                } catch (RuntimeException ignored) {
                    // Skip damaged lines instead of failing the whole load.
                }
            }
        } finally {
            if (reader != null) {
                reader.close();
            }
        }
        return loaded;
    }

    public String getDataFilePath() {
        return new File(DATA_FILE).getAbsolutePath();
    }
}
