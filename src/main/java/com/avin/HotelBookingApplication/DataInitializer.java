package com.avin.HotelBookingApplication;

import com.avin.HotelBookingApplication.model.Role;
import com.avin.HotelBookingApplication.model.Room;
import com.avin.HotelBookingApplication.model.RoomStatus;
import com.avin.HotelBookingApplication.model.BookingStatus;
import com.avin.HotelBookingApplication.model.User;
import com.avin.HotelBookingApplication.repository.BookingRepository;
import com.avin.HotelBookingApplication.repository.RoleRepository;
import com.avin.HotelBookingApplication.repository.RoomRepository;
import com.avin.HotelBookingApplication.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        seedRoles();
        seedAdminUser();
        seedRooms();
        migrateStatus();
    }

    /** Fix any existing rooms or bookings that have null status */
    private void migrateStatus() {
        roomRepository.findAll().forEach(room -> {
            if (room.getStatus() == null) {
                room.setStatus(RoomStatus.AVAILABLE);
                roomRepository.save(room);
            }
        });

        bookingRepository.findAll().forEach(booking -> {
            if (booking.getStatus() == null) {
                booking.setStatus(BookingStatus.REQUESTED);
                bookingRepository.save(booking);
            }
        });
        System.out.println("Status migration complete.");
    }

    private void seedRoles() {
        List<String> roles = List.of("ROLE_USER", "ROLE_ADMIN");
        for (String roleName : roles) {
            if (!roleRepository.existsByName(roleName)) {
                roleRepository.save(new Role(roleName));
                System.out.println("Seeded role: " + roleName);
            }
        }
    }

    private void seedAdminUser() {
        String adminEmail = "admin@hotel.com";
        if (userRepository.existsByEmail(adminEmail)) {
            return;
        }
        // Save admin WITHOUT roles first to avoid CascadeType.PERSIST on existing Role
        User admin = new User();
        admin.setFirstName("Admin");
        admin.setLastName("Hotel");
        admin.setEmail(adminEmail);
        admin.setPassword(passwordEncoder.encode("Admin@123"));
        userRepository.saveAndFlush(admin);

        // Re-fetch and assign role to avoid detached entity issue
        User savedAdmin = userRepository.findByEmail(adminEmail).get();
        Role adminRole = roleRepository.findByName("ROLE_ADMIN").get();
        savedAdmin.getRoles().add(adminRole);
        userRepository.saveAndFlush(savedAdmin);

        System.out.println("Default admin created: " + adminEmail + " / Admin@123");
    }

    private void seedRooms() {
        if (roomRepository.count() >= 20) {
            System.out.println("Rooms already seeded (" + roomRepository.count() + "), skipping.");
            return;
        }

        roomRepository.deleteAll();

        // roomNumber, roomType, pricePerNight, capacity
        List<Object[]> roomData = List.of(
                new Object[] { "R101", "Single Room", new BigDecimal("1500.00"), 1 },
                new Object[] { "R102", "Double Room", new BigDecimal("2500.00"), 2 },
                new Object[] { "R103", "Deluxe Room", new BigDecimal("3500.00"), 2 },
                new Object[] { "R104", "Suite", new BigDecimal("5000.00"), 3 },
                new Object[] { "R105", "Family Room", new BigDecimal("4000.00"), 4 },
                new Object[] { "R201", "Junior Suite", new BigDecimal("4500.00"), 2 },
                new Object[] { "R202", "Presidential Suite", new BigDecimal("12000.00"), 4 },
                new Object[] { "R203", "Executive Room", new BigDecimal("6000.00"), 2 },
                new Object[] { "R204", "Honeymoon Suite", new BigDecimal("8000.00"), 2 },
                new Object[] { "R205", "Studio Room", new BigDecimal("2000.00"), 1 },
                new Object[] { "R301", "Penthouse Suite", new BigDecimal("15000.00"), 6 },
                new Object[] { "R302", "Budget Room", new BigDecimal("900.00"), 1 },
                new Object[] { "R303", "Ocean View Room", new BigDecimal("5500.00"), 2 },
                new Object[] { "R304", "Mountain View Room", new BigDecimal("4800.00"), 2 },
                new Object[] { "R305", "Pool View Room", new BigDecimal("4200.00"), 2 },
                new Object[] { "R401", "Garden View Room", new BigDecimal("3200.00"), 2 },
                new Object[] { "R402", "Connecting Room", new BigDecimal("3000.00"), 4 },
                new Object[] { "R403", "Accessible Room", new BigDecimal("2200.00"), 2 },
                new Object[] { "R404", "King Suite", new BigDecimal("7000.00"), 2 },
                new Object[] { "R405", "Twin Room", new BigDecimal("2800.00"), 2 });

        for (Object[] data : roomData) {
            Room room = new Room();
            room.setRoomNumber((String) data[0]);
            room.setRoomType((String) data[1]);
            room.setRoomPrice((BigDecimal) data[2]);
            room.setCapacity((int) data[3]);
            room.setStatus(RoomStatus.AVAILABLE);
            roomRepository.save(room);
        }
        System.out.println("Seeded " + roomData.size() + " rooms successfully.");
    }
}
