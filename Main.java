import java.sql.*;
import java.util.Scanner;

public class Main {

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        while (true) {
            System.out.println("\n===== 🚙 ParkNova Parking System =====");
            System.out.println("1. Vehicle Entry");
            System.out.println("2. Vehicle Exit");
            System.out.println("3. View Parking Slots");
            System.out.println("4. View Parked Vehicles");
            System.out.println("5. Exit");
            System.out.print("Choose option: ");

            int choice = sc.nextInt();

            switch (choice) {
                case 1:
                    vehicleEntry();
                    break;
                case 2:
                    vehicleExit();
                    break;
                case 3:
                    viewSlots();
                    break;
                case 4:
                    viewVehicles();
                    break;
                case 5:
                    System.out.println("Thank you for using ParkNova!");
                    System.exit(0);
                default:
                    System.out.println("Invalid Choice!");
            }
        }
    }

    // ================= VEHICLE ENTRY =================
    public static void vehicleEntry() {
        try (Connection con = DBConnection.getConnection()) {

            sc.nextLine(); // clear buffer

            System.out.print("Enter Vehicle Number: ");
            String vno = sc.nextLine();

            System.out.print("Enter Owner Name: ");
            String owner = sc.nextLine();

            System.out.print("Enter Vehicle Type: ");
            String type = sc.nextLine();

            PreparedStatement ps1 = con.prepareStatement(
                    "SELECT slot_id FROM parking_slots WHERE status='Available' LIMIT 1");
            ResultSet rs = ps1.executeQuery();

            if (rs.next()) {
                int slot = rs.getInt("slot_id");

                PreparedStatement ps2 = con.prepareStatement(
                        "INSERT INTO vehicles(vehicle_number, owner_name, vehicle_type, slot_id) VALUES(?,?,?,?)");
                ps2.setString(1, vno);
                ps2.setString(2, owner);
                ps2.setString(3, type);
                ps2.setInt(4, slot);
                ps2.executeUpdate();

                PreparedStatement ps3 = con.prepareStatement(
                        "UPDATE parking_slots SET status='Occupied' WHERE slot_id=?");
                ps3.setInt(1, slot);
                ps3.executeUpdate();

                System.out.println("Vehicle Parked at Slot " + slot);

            } else {
                System.out.println("Parking Full!");
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // ================= VEHICLE EXIT =================
    public static void vehicleExit() {
        try (Connection con = DBConnection.getConnection()) {

            sc.nextLine();
            System.out.print("Enter Vehicle Number: ");
            String vno = sc.nextLine();

            PreparedStatement ps = con.prepareStatement(
                    "SELECT slot_id FROM vehicles WHERE vehicle_number=?");
            ps.setString(1, vno);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int slot = rs.getInt("slot_id");

                PreparedStatement ps2 = con.prepareStatement(
                        "DELETE FROM vehicles WHERE vehicle_number=?");
                ps2.setString(1, vno);
                ps2.executeUpdate();

                PreparedStatement ps3 = con.prepareStatement(
                        "UPDATE parking_slots SET status='Available' WHERE slot_id=?");
                ps3.setInt(1, slot);
                ps3.executeUpdate();

                System.out.println("Vehicle Exited. Slot " + slot + " is now Available.");

            } else {
                System.out.println("Vehicle Not Found!");
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // ================= VIEW SLOTS =================
    public static void viewSlots() {
        try (Connection con = DBConnection.getConnection()) {

            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM parking_slots");

            while (rs.next()) {
                System.out.println("Slot " + rs.getInt("slot_id") +
                        " - " + rs.getString("status"));
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // ================= VIEW VEHICLES =================
    public static void viewVehicles() {
        try (Connection con = DBConnection.getConnection()) {

            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM vehicles");

            while (rs.next()) {
                System.out.println("Vehicle: " + rs.getString("vehicle_number") +
                        " | Owner: " + rs.getString("owner_name") +
                        " | Type: " + rs.getString("vehicle_type") +
                        " | Slot: " + rs.getInt("slot_id"));
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}