import java.util.*;

// ---- Room Class ----
class Room {
    private int roomNumber;
    private String category;  // Standard, Deluxe, Suite
    private boolean isBooked;

    public Room(int roomNumber, String category) {
        this.roomNumber = roomNumber;
        this.category = category;
        this.isBooked = false;
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public String getCategory() {
        return category;
    }

    public boolean isBooked() {
        return isBooked;
    }

    public void book() {
        isBooked = true;
    }

    public void cancel() {
        isBooked = false;
    }

    @Override
    public String toString() {
        return "Room " + roomNumber + " (" + category + ") - " + (isBooked ? "Booked" : "Available");
    }
}

// ---- Reservation Class ----
class Reservation {
    private static int counter = 1000;
    private int reservationId;
    private String guestName;
    private Room room;
    private boolean paymentDone;

    public Reservation(String guestName, Room room) {
        this.reservationId = ++counter;
        this.guestName = guestName;
        this.room = room;
        this.paymentDone = false;
    }

    public int getReservationId() {
        return reservationId;
    }

    public Room getRoom() {
        return room;
    }

    public String getGuestName() {
        return guestName;
    }

    public void makePayment(double amount) {
        System.out.println("Processing payment of $" + amount + " ... ✅ Payment successful!");
        paymentDone = true;
    }

    public boolean isPaymentDone() {
        return paymentDone;
    }

    @Override
    public String toString() {
        return "Reservation ID: " + reservationId + 
               " | Guest: " + guestName +
               " | Room: " + room.getRoomNumber() + " (" + room.getCategory() + ")" +
               " | Payment: " + (paymentDone ? "Done" : "Pending");
    }
}

// ---- Hotel Class ----
class Hotel {
    private List<Room> rooms;
    private Map<Integer, Reservation> reservations;

    public Hotel() {
        rooms = new ArrayList<>();
        reservations = new HashMap<>();

        // Sample rooms
        rooms.add(new Room(101, "Standard"));
        rooms.add(new Room(102, "Standard"));
        rooms.add(new Room(201, "Deluxe"));
        rooms.add(new Room(202, "Deluxe"));
        rooms.add(new Room(301, "Suite"));
    }

    public void showAvailableRooms(String category) {
        System.out.println("\nAvailable " + category + " Rooms:");
        for (Room room : rooms) {
            if (!room.isBooked() && room.getCategory().equalsIgnoreCase(category)) {
                System.out.println(room);
            }
        }
    }

    public Reservation bookRoom(String guestName, String category) {
        for (Room room : rooms) {
            if (!room.isBooked() && room.getCategory().equalsIgnoreCase(category)) {
                room.book();
                Reservation res = new Reservation(guestName, room);
                reservations.put(res.getReservationId(), res);
                System.out.println("✅ Room " + room.getRoomNumber() + " booked successfully!");
                return res;
            }
        }
        System.out.println("❌ No available rooms in category: " + category);
        return null;
    }

    public void cancelReservation(int reservationId) {
        if (reservations.containsKey(reservationId)) {
            Reservation res = reservations.get(reservationId);
            res.getRoom().cancel();
            reservations.remove(reservationId);
            System.out.println("✅ Reservation " + reservationId + " cancelled successfully!");
        } else {
            System.out.println("❌ Reservation not found!");
        }
    }

    public void viewReservation(int reservationId) {
        if (reservations.containsKey(reservationId)) {
            System.out.println(reservations.get(reservationId));
        } else {
            System.out.println("❌ Reservation not found!");
        }
    }
}

// ---- Main System ----
public class HotelReservationSystem {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Hotel hotel = new Hotel();

        while (true) {
            System.out.println("\n===== Hotel Reservation System =====");
            System.out.println("1. Search Available Rooms");
            System.out.println("2. Book Room");
            System.out.println("3. Make Payment");
            System.out.println("4. Cancel Reservation");
            System.out.println("5. View Reservation Details");
            System.out.println("6. Exit");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            sc.nextLine(); // consume newline

            switch (choice) {
                case 1:
                    System.out.print("Enter room category (Standard/Deluxe/Suite): ");
                    String cat = sc.nextLine();
                    hotel.showAvailableRooms(cat);
                    break;

                case 2:
                    System.out.print("Enter your name: ");
                    String guest = sc.nextLine();
                    System.out.print("Enter room category: ");
                    String category = sc.nextLine();
                    hotel.bookRoom(guest, category);
                    break;

                case 3:
                    System.out.print("Enter reservation ID: ");
                    int payId = sc.nextInt();
                    System.out.print("Enter amount: ");
                    double amt = sc.nextDouble();
                    sc.nextLine();
                    hotel.viewReservation(payId); 
                    // Payment simulation
                    Reservation res = null;
                    try {
                        java.lang.reflect.Field field = Hotel.class.getDeclaredField("reservations");
                        field.setAccessible(true);
                        Map<Integer, Reservation> resMap = (Map<Integer, Reservation>) field.get(hotel);
                        res = resMap.get(payId);
                    } catch (Exception e) {}
                    if (res != null) res.makePayment(amt);
                    else System.out.println("❌ Reservation not found!");
                    break;

                case 4:
                    System.out.print("Enter reservation ID: ");
                    int cancelId = sc.nextInt();
                    sc.nextLine();
                    hotel.cancelReservation(cancelId);
                    break;

                case 5:
                    System.out.print("Enter reservation ID: ");
                    int viewId = sc.nextInt();
                    sc.nextLine();
                    hotel.viewReservation(viewId);
                    break;

                case 6:
                    System.out.println("Exiting... Goodbye!");
                    sc.close();
                    return;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }
}
