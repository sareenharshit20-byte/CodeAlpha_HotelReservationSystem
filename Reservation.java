package hotel;

import java.time.LocalDate;

public class Reservation {
    private final int reservationId;
    private final String guestName;
    private final Room room;
    private final LocalDate checkIn;
    private final LocalDate checkOut;
    private final String paymentStatus;

    public Reservation(int reservationId, String guestName, Room room, LocalDate checkIn, LocalDate checkOut, String paymentStatus) {
        this.reservationId = reservationId;
        this.guestName = guestName;
        this.room = room;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.paymentStatus = paymentStatus;
    }

    public int getReservationId() {
        return reservationId;
    }

    public String getGuestName() {
        return guestName;
    }

    public Room getRoom() {
        return room;
    }

    public LocalDate getCheckIn() {
        return checkIn;
    }

    public LocalDate getCheckOut() {
        return checkOut;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    @Override
    public String toString() {
        return "Reservation #" + reservationId + " | Guest: " + guestName + " | " + room + " | " + checkIn + " to " + checkOut + " | Payment: " + paymentStatus;
    }
}
