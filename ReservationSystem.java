package hotel;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ReservationSystem {
    private static int nextReservationId = 1;

    private final List<Room> rooms;
    private final List<Reservation> reservations;
    private final ReservationStore reservationStore;
    private final PaymentSimulator paymentSimulator;
    private final Scanner scanner;

    public ReservationSystem() {
        this.rooms = new ArrayList<>();
        this.reservations = new ArrayList<>();
        this.reservationStore = new ReservationStore();
        this.paymentSimulator = new PaymentSimulator();
        this.scanner = new Scanner(System.in);
        initializeRooms();
        this.reservations.addAll(reservationStore.loadReservations(rooms));
    }

    private void initializeRooms() {
        rooms.add(new Room(101, "Standard", 80.0));
        rooms.add(new Room(102, "Standard", 80.0));
        rooms.add(new Room(201, "Deluxe", 130.0));
        rooms.add(new Room(202, "Deluxe", 130.0));
        rooms.add(new Room(301, "Suite", 210.0));
        rooms.add(new Room(302, "Suite", 210.0));
    }

    public static void setNextReservationId(int id) {
        nextReservationId = id;
    }

    public void start() {
        boolean running = true;
        while (running) {
            System.out.println("\n=== Hotel Reservation System ===");
            System.out.println("1. View rooms");
            System.out.println("2. Book room");
            System.out.println("3. Cancel booking");
            System.out.println("4. View bookings");
            System.out.println("5. Payment simulation");
            System.out.println("6. Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> viewRooms();
                case "2" -> bookRoom();
                case "3" -> cancelBooking();
                case "4" -> viewBookings();
                case "5" -> simulatePayment();
                case "6" -> {
                    reservationStore.saveReservations(reservations);
                    running = false;
                    System.out.println("Thank you for using the hotel reservation system.");
                }
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
        scanner.close();
    }

    private void viewRooms() {
        System.out.println("\nAvailable rooms:");
        for (Room room : rooms) {
            System.out.println(room);
        }
    }

    private void bookRoom() {
        viewRooms();
        System.out.print("Enter room number: ");
        int roomNumber = readInt();

        Room room = findRoom(roomNumber);
        if (room == null) {
            System.out.println("Room not found.");
            return;
        }
        if (!room.isAvailable()) {
            System.out.println("Room is already booked.");
            return;
        }

        System.out.print("Enter guest name: ");
        String guestName = scanner.nextLine().trim();

        LocalDate checkIn = readDate("Enter check-in date (yyyy-MM-dd): ");
        LocalDate checkOut = readDate("Enter check-out date (yyyy-MM-dd): ");

        if (!checkOut.isAfter(checkIn)) {
            System.out.println("Check-out date must be after check-in date.");
            return;
        }

        double amount = room.getPricePerNight() * (checkOut.toEpochDay() - checkIn.toEpochDay());
        String paymentStatus = paymentSimulator.processPayment(guestName, amount);

        if (!"Paid".equalsIgnoreCase(paymentStatus)) {
            System.out.println("Booking cancelled because payment failed.");
            return;
        }

        Reservation reservation = new Reservation(nextReservationId++, guestName, room, checkIn, checkOut, paymentStatus);
        reservations.add(reservation);
        room.setAvailable(false);
        reservationStore.saveReservations(reservations);
        System.out.println("Booking successful! " + reservation);
    }

    private void cancelBooking() {
        if (reservations.isEmpty()) {
            System.out.println("No bookings to cancel.");
            return;
        }

        viewBookings();
        System.out.print("Enter reservation ID to cancel: ");
        int reservationId = readInt();

        Reservation reservationToCancel = null;
        for (Reservation reservation : reservations) {
            if (reservation.getReservationId() == reservationId) {
                reservationToCancel = reservation;
                break;
            }
        }

        if (reservationToCancel == null) {
            System.out.println("Reservation not found.");
            return;
        }

        reservationToCancel.getRoom().setAvailable(true);
        reservations.remove(reservationToCancel);
        reservationStore.saveReservations(reservations);
        System.out.println("Reservation " + reservationId + " cancelled successfully.");
    }

    private void viewBookings() {
        if (reservations.isEmpty()) {
            System.out.println("No bookings found.");
            return;
        }

        System.out.println("\nCurrent bookings:");
        for (Reservation reservation : reservations) {
            System.out.println(reservation);
        }
    }

    private void simulatePayment() {
        System.out.print("Enter guest name: ");
        String guestName = scanner.nextLine().trim();
        System.out.print("Enter payment amount: ");
        double amount = readDouble();
        paymentSimulator.processPayment(guestName, amount);
    }

    private Room findRoom(int roomNumber) {
        for (Room room : rooms) {
            if (room.getRoomNumber() == roomNumber) {
                return room;
            }
        }
        return null;
    }

    private int readInt() {
        String value = scanner.nextLine().trim();
        while (!value.matches("\\d+")) {
            System.out.print("Please enter a valid number: ");
            value = scanner.nextLine().trim();
        }
        return Integer.parseInt(value);
    }

    private double readDouble() {
        String value = scanner.nextLine().trim();
        while (!value.matches("\\d+(\\.\\d+)?")) {
            System.out.print("Please enter a valid amount: ");
            value = scanner.nextLine().trim();
        }
        return Double.parseDouble(value);
    }

    private LocalDate readDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return LocalDate.parse(input);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format. Use yyyy-MM-dd.");
            }
        }
    }

    public static void main(String[] args) {
        new ReservationSystem().start();
    }
}
