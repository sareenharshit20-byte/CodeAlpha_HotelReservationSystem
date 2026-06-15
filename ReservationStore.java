package hotel;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReservationStore {
    private static final Path FILE = Paths.get("reservations.txt");

    public void saveReservations(List<Reservation> reservations) {
        try (BufferedWriter writer = Files.newBufferedWriter(FILE)) {
            for (Reservation reservation : reservations) {
                writer.write(reservation.getReservationId() + ","
                        + reservation.getGuestName() + ","
                        + reservation.getRoom().getRoomNumber() + ","
                        + reservation.getRoom().getCategory() + ","
                        + reservation.getRoom().getPricePerNight() + ","
                        + reservation.getCheckIn() + ","
                        + reservation.getCheckOut() + ","
                        + reservation.getPaymentStatus());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Unable to save reservations: " + e.getMessage());
        }
    }

    public List<Reservation> loadReservations(List<Room> rooms) {
        if (!Files.exists(FILE)) {
            return new ArrayList<>();
        }

        List<Reservation> reservations = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(FILE)) {
            String line;
            int nextId = 1;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length < 8) {
                    continue;
                }

                int roomNumber = Integer.parseInt(parts[2]);
                Room room = rooms.stream()
                        .filter(r -> r.getRoomNumber() == roomNumber)
                        .findFirst()
                        .orElse(null);

                if (room != null) {
                    Reservation reservation = new Reservation(
                            Integer.parseInt(parts[0]),
                            parts[1],
                            room,
                            LocalDate.parse(parts[5]),
                            LocalDate.parse(parts[6]),
                            parts[7]
                    );
                    reservations.add(reservation);
                    nextId = Math.max(nextId, reservation.getReservationId() + 1);
                    room.setAvailable(false);
                }
            }
            ReservationSystem.setNextReservationId(nextId);
        } catch (IOException e) {
            System.out.println("Unable to load reservations: " + e.getMessage());
        }
        return reservations;
    }
}
