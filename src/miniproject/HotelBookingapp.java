package miniproject;


	
	

	import java.io.*;
	import java.util.*;
	import java.time.*;
	import java.time.format.DateTimeFormatter;
	import java.time.temporal.ChronoUnit;

	class Room {
	    int roomId;
	    String type;
	    double price;
	    boolean isBooked;

	    public Room(int roomId, String type, double price, boolean isBooked) {
	        this.roomId = roomId;
	        this.type = type;
	        this.price = price;
	        this.isBooked = isBooked;
	    }

	    public String toString() {
	        return roomId + "," + type + "," + price + "," + isBooked;
	    }
	}

	public class HotelBookingapp {
	    static Scanner sc = new Scanner(System.in);

	    public static void main(String[] args) {
	        while (true) {
	            System.out.println("\n===== HOTEL BOOKING SYSTEM =====");
	            System.out.println("1. Add Room");
	            System.out.println("2. Check Availability");
	            System.out.println("3. Book Room");
	            System.out.println("4. View All Bookings");
	            System.out.println("5. Checkout & Generate Bill");
	            System.out.println("6. Exit");
	            System.out.print("Enter your choice: ");
	            int choice = sc.nextInt();

	            switch (choice) {
	                case 1 -> addRoom();
	                case 2 -> checkAvailability();
	                case 3 -> bookRoom();
	                case 4 -> viewBookings();
	                case 5 -> checkoutAndBill();
	                case 6 -> {
	                    System.out.println("👋 Exiting... Thank you!");
	                    return;
	                }
	                default -> System.out.println("⚠ Invalid choice!");
	            }
	        }
	    }

	    // Add new room
	    private static void addRoom() {
	        try (BufferedWriter bw = new BufferedWriter(new FileWriter("rooms.txt", true))) {
	            System.out.print("Enter Room ID: ");
	            int id = sc.nextInt();
	            sc.nextLine();
	            System.out.print("Enter Room Type: ");
	            String type = sc.nextLine();
	            System.out.print("Enter Price per Night: ");
	            double price = sc.nextDouble();
	            bw.write(id + "," + type + "," + price + ",false");
	            bw.newLine();
	            System.out.println("✅ Room added successfully!");
	        } catch (IOException e) {
	            System.out.println("❌ Error saving room.");
	        }
	    }

	    // Show available rooms
	    private static void checkAvailability() {
	        try (BufferedReader br = new BufferedReader(new FileReader("rooms.txt"))) {
	            String line;
	            System.out.println("\n✅ Available Rooms:");
	            boolean found = false;
	            while ((line = br.readLine()) != null) {
	                String[] data = line.split(",");
	                if (data.length < 4) continue;
	                boolean booked = Boolean.parseBoolean(data[3]);
	                if (!booked) {
	                    System.out.println("Room ID: " + data[0] + " | Type: " + data[1] + " | Price: ₹" + data[2]);
	                    found = true;
	                }
	            }
	            if (!found) System.out.println("❌ No rooms available!");
	        } catch (IOException e) {
	            System.out.println("❌ No room data found!");
	        }
	    }

	    // Book a room
	    private static void bookRoom() {
	        System.out.print("Enter Room ID to book: ");
	        int roomId = sc.nextInt();
	        sc.nextLine();
	        System.out.print("Enter Customer Name: ");
	        String name = sc.nextLine();
	        System.out.print("Enter Check-in Date (YYYY-MM-DD): ");
	        String checkin = sc.next();
	        System.out.print("Enter Check-out Date (YYYY-MM-DD): ");
	        String checkout = sc.next();

	        boolean booked = false;
	        File inputFile = new File("rooms.txt");
	        File tempFile = new File("temp.txt");

	        try (BufferedReader reader = new BufferedReader(new FileReader(inputFile));
	             BufferedWriter writer = new BufferedWriter(new FileWriter(tempFile))) {

	            String line;
	            while ((line = reader.readLine()) != null) {
	                String[] data = line.split(",");
	                if (data.length < 4) continue;
	                int id = Integer.parseInt(data[0]);
	                if (id == roomId && data[3].equals("false")) {
	                    writer.write(id + "," + data[1] + "," + data[2] + ",true");
	                    booked = true;
	                    // Save booking details
	                    try (BufferedWriter bw = new BufferedWriter(new FileWriter("bookings.txt", true))) {
	                        bw.write(roomId + "," + name + "," + checkin + "," + checkout);
	                        bw.newLine();
	                    }
	                    System.out.println("✅ Room booked successfully!");
	                } else {
	                    writer.write(line);
	                }
	                writer.newLine();
	            }
	        } catch (IOException e) {
	            System.out.println("⚠ Error during booking: " + e.getMessage());
	        }

	        if (booked) {
	            inputFile.delete();
	            tempFile.renameTo(inputFile);
	        } else {
	            tempFile.delete();
	            System.out.println("❌ Room not found or already booked!");
	        }
	    }

	    // View all bookings
	    private static void viewBookings() {
	        try (BufferedReader br = new BufferedReader(new FileReader("bookings.txt"))) {
	            String line;
	            System.out.println("\n🧾 All Bookings:");
	            System.out.println("------------------------------------------------");
	            System.out.printf("%-10s %-15s %-15s %-15s%n", "RoomID", "Name", "Check-In", "Check-Out");
	            System.out.println("------------------------------------------------");
	            boolean found = false;
	            while ((line = br.readLine()) != null) {
	                String[] data = line.split(",");
	                if (data.length < 4) continue;
	                System.out.printf("%-10s %-15s %-15s %-15s%n", data[0], data[1], data[2], data[3]);
	                found = true;
	            }
	            if (!found) System.out.println("No bookings yet.");
	            System.out.println("------------------------------------------------");
	        } catch (IOException e) {
	            System.out.println("❌ No bookings found!");
	        }
	    }

	    // Checkout + Bill Generation
	    private static void checkoutAndBill() {
	        System.out.print("Enter Room ID to checkout: ");
	        int roomId = sc.nextInt();

	        String customerName = "", checkin = "", checkout = "";
	        String roomType = "";
	        double price = 0;
	        boolean found = false;

	        // Read booking details
	        File bookingFile = new File("bookings.txt");
	        File tempBooking = new File("temp_booking.txt");

	        try (BufferedReader br = new BufferedReader(new FileReader(bookingFile));
	             BufferedWriter bw = new BufferedWriter(new FileWriter(tempBooking))) {

	            String line;
	            while ((line = br.readLine()) != null) {
	                String[] data = line.split(",");
	                int id = Integer.parseInt(data[0]);
	                if (id == roomId) {
	                    customerName = data[1];
	                    checkin = data[2];
	                    checkout = data[3];
	                    found = true;
	                } else {
	                    bw.write(line);
	                    bw.newLine();
	                }
	            }
	        } catch (IOException e) {
	            System.out.println("❌ Error reading bookings!");
	        }

	        if (!found) {
	            tempBooking.delete();
	            System.out.println("⚠ No booking found for Room ID " + roomId);
	            return;
	        }

	        // Update room as available again
	        File inputFile = new File("rooms.txt");
	        File tempFile = new File("temp.txt");

	        try (BufferedReader reader = new BufferedReader(new FileReader(inputFile));
	             BufferedWriter writer = new BufferedWriter(new FileWriter(tempFile))) {

	            String line;
	            while ((line = reader.readLine()) != null) {
	                String[] data = line.split(",");
	                if (Integer.parseInt(data[0]) == roomId) {
	                    roomType = data[1];
	                    price = Double.parseDouble(data[2]);
	                    writer.write(roomId + "," + data[1] + "," + data[2] + ",false");
	                } else {
	                    writer.write(line);
	                }
	                writer.newLine();
	            }
	        } catch (IOException e) {
	            System.out.println("❌ Error updating room!");
	        }

	        inputFile.delete();
	        tempFile.renameTo(inputFile);
	        bookingFile.delete();
	        tempBooking.renameTo(bookingFile);

	        // Calculate days and bill
	        LocalDate inDate = LocalDate.parse(checkin);
	        LocalDate outDate = LocalDate.parse(checkout);
	        long days = ChronoUnit.DAYS.between(inDate, outDate);
	        if (days <= 0) days = 1;
	        double total = days * price;

	        // Print and save bill
	        System.out.println("\n========= HOTEL BILL =========");
	        System.out.println("Customer Name : " + customerName);
	        System.out.println("Room ID       : " + roomId);
	        System.out.println("Room Type     : " + roomType);
	        System.out.println("Check-in Date : " + checkin);
	        System.out.println("Check-out Date: " + checkout);
	        System.out.println("Total Days    : " + days);
	        System.out.println("Price/Day     : ₹" + price);
	        System.out.println("------------------------------");
	        System.out.println("Total Amount  : ₹" + total);
	        System.out.println("==============================");

	        try (BufferedWriter billWriter = new BufferedWriter(new FileWriter("bills.txt", true))) {
	            billWriter.write(roomId + "," + customerName + "," + roomType + "," + checkin + "," + checkout + "," + total);
	            billWriter.newLine();
	        } catch (IOException e) {
	            System.out.println("⚠ Error saving bill!");
	        }
	    }
	
}
