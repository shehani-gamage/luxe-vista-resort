package com.example.bookings;


import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class DataRepository {

    private static final String PREFS_NAME = "UserPrefs"; // Name of the SharedPreferences file
    private static final String KEY_USERS_MAP = "usersMap"; // Key to store the user map

    private static volatile DataRepository instance; // volatile for thread safety
    private SharedPreferences sharedPreferences;
    private Gson gson = new Gson(); // For JSON serialization/deserialization

    private Map<String, User> users = new ConcurrentHashMap<>(); // email -> User (In-memory cache)
    private List<Room> rooms = new ArrayList<>();
    private List<Service> services = new ArrayList<>();
    private List<Booking> bookings = new ArrayList<>();
    private List<Attraction> attractions = new ArrayList<>();

    private static final String URL_DELUXE = "https://images.unsplash.com/photo-1687180497323-0750d6fe0124?fm=jpg&q=60&w=3000&ixlib=rb-4.0.3&ixid=M3wxMjA3fDB8MHxwaG90by1wYWdlfHx8fGVufDB8fHx8fA%3D%3D";
    private static final String URL_SUITE = "https://cf.bstatic.com/xdata/images/hotel/max1280x900/561419518.jpg?k=5ff6c813b1057ad4a7fce92c2e9a4c7043156ce40a2d393fb6d08fc5b1de1f56&o=&hp=1";
    private static final String URL_STANDARD = "https://cf.bstatic.com/xdata/images/hotel/max1280x900/677177383.jpg?k=8d70d6c5ee60e72749b8d2baa3a09d75246004678a328d7740122c86a8c581ca&o=&hp=1";
    private static final String URL_SPA = "https://d2e5ushqwiltxm.cloudfront.net/wp-content/uploads/sites/166/2023/08/15095922/Massage-Relaxing.jpeg";
    private static final String URL_DINING = "https://dynamic-media-cdn.tripadvisor.com/media/photo-o/10/9f/18/dc/our-italian-restaurant.jpg?w=600&h=-1&s=1";
    private static final String URL_CABANA = "https://www.jetwinghotels.com/jetwingsurf/wp-content/uploads/sites/21/2019/09/JWS_Room2_1079-thumbnail.jpg";
    private static final String URL_TOUR = "https://aws-tiqets-cdn.imgix.net/images/content/e66b797dab4b4e9da26027f54acfe286.jpeg?auto=format%2Ccompress&fit=crop&h=800&ixlib=python-3.2.1&q=70&w=800&s=2e9f85289411d0768535dccc131dc465";
    private static final String URL_MARKET = "https://overatours.com/wp-content/uploads/2024/11/Sri-Lanka-Shopping-Guide-for-Tourists.jpg";
    private static final String URL_WATERSPORTS = "https://tourscanner.com/blog/wp-content/uploads/2017/10/Featured-image.jpg";
    private static final String URL_COCKTAILS = "https://www.mashed.com/img/gallery/30-tropical-cocktails-that-make-you-feel-like-youre-at-the-beach/intro-1678828228.jpg";


    // Private constructor to prevent instantiation
    private DataRepository(Context context) {
        // Use application context to avoid memory leaks associated with Activity context
        sharedPreferences = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        loadUsersFromPrefs(); // Load saved users first
        seedNonUserData();    // Seed other data (rooms, services etc.)
        // Optionally seed initial users only if storage is empty
        if (users.isEmpty()) {
            seedInitialUsers();
        }
    }

    public static DataRepository getInstance(Context context) {
        if (instance == null) {
            synchronized (DataRepository.class) { // Double-checked locking for thread safety
                if (instance == null) {
                    instance = new DataRepository(context);
                }
            }
        }
        return instance;
    }

    private void loadUsersFromPrefs() {
        String usersJson = sharedPreferences.getString(KEY_USERS_MAP, null);
        if (usersJson != null) {
            Type type = new TypeToken<ConcurrentHashMap<String, User>>() {}.getType();
            try {
                users = gson.fromJson(usersJson, type);
                if (users == null) { // Handle case where JSON parsing might yield null
                    users = new ConcurrentHashMap<>();
                }
                Log.d("DataRepository", "Loaded " + users.size() + " users from SharedPreferences.");
            } catch (Exception e) {
                Log.e("DataRepository", "Error loading users from SharedPreferences", e);
                users = new ConcurrentHashMap<>(); // Initialize empty if error
            }
        } else {
            Log.d("DataRepository", "No users found in SharedPreferences.");
            users = new ConcurrentHashMap<>();
        }
    }

    private void saveUsersToPrefs() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        String usersJson = gson.toJson(users);
        editor.putString(KEY_USERS_MAP, usersJson);
        editor.apply(); // Use apply() for asynchronous saving
        Log.d("DataRepository", "Saved " + users.size() + " users to SharedPreferences.");
    }

    private void seedInitialUsers() {
        Log.d("DataRepository", "Seeding initial users into SharedPreferences.");
        // Add initial users and save
        User user1 = new User("user1", "guest@example.com", "Alice Guest", "password123"); // HASH THIS PASSWORD!
        User user2 = new User("user2", "vip@example.com", "Bob VIP", "securepass");     // HASH THIS PASSWORD!
        users.put(user1.getEmail(), user1);
        users.put(user2.getEmail(), user2);
        saveUsersToPrefs(); // Save the initial users
    }

    private void seedNonUserData() {
        // Dummy Rooms
        rooms.clear(); // Clear existing before seeding
        rooms.add(new Room("room101", "Deluxe Double Room", "Providing free toiletries and bathrobes, this double room includes a private bathroom with a bath or a shower, a bidet and a hairdryer. The spacious air-conditioned double room provides a flat-screen TV with satellite channels, soundproof walls, a minibar, a tea and coffee maker as well as sea views. The unit offers 1 bed.", 32000.00, URL_DELUXE, "Deluxe", true));
        rooms.add(new Room("room201", "Deluxe Room With Sea View", "The spacious double room offers air conditioning, soundproof walls, a balcony with sea views as well as a private bathroom featuring a bath. The unit offers 1 bed..", 38000.00, URL_SUITE, "Suite", true));
        rooms.add(new Room("room105", "Standard Room", "Basic amenities, cozy stay.", 20000.00, URL_STANDARD, "Standard", false));

        // Dummy Services
        services.clear();
        services.add(new Service("spa01", "Calming Massage", "1hour full body massage.", 30000.0, URL_SPA));
        services.add(new Service("dine01", "Luxury dining reservation", "Secure your spot at 'Azure' and enjoy luxury dining.", 40000.0, URL_DINING));
        services.add(new Service("cabana01", "Cabana Luxe ", "Luxury cabana available for full-day rental", 70000.0, URL_CABANA));
        services.add(new Service("tour01", "Guided Beach Tour", "Discover the beauty of the local coastline.", 50000.0, URL_TOUR));

        // Dummy Attractions
        attractions.clear();
        attractions.add(new Attraction("Ceylon Treasures", "Unveil the beauty of vibrant local artistry.", URL_MARKET));
        attractions.add(new Attraction("OceanX Sports", "Wakeboarding,Flyboarding,Speed boating and more.", URL_WATERSPORTS));
        attractions.add(new Attraction("Chasing the Sun Cocktails", "Relax with a refreshing cocktail as the sun sets.", URL_COCKTAILS));

        // Dummy Bookings (These are still in-memory only for this example)
        bookings.clear();
        // Example: Add bookings if needed, perhaps linked to users loaded from prefs
        // if(users.containsKey("guest@example.com")) {
        //     bookings.add(new Booking("book1", users.get("guest@example.com").getUserId(), ...));
        // }
    }

    private void seedData() {
        // Dummy Users
        users.put("guest@example.com", new User("user1", "guest@example.com", "Alice Guest", "password123"));
        users.put("vip@example.com", new User("user2", "vip@example.com", "Bob VIP", "securepass"));

        // Dummy Rooms (with Image URLs)
        rooms.add(new Room("room101", "Deluxe Room", "Comfortable room with garden view.", 250.0, URL_DELUXE, "Deluxe", true));
        rooms.add(new Room("room201", "Ocean View Suite", "Spacious suite with stunning ocean views and balcony.", 550.0, URL_SUITE, "Suite", true));
        rooms.add(new Room("room105", "Standard Room", "Basic amenities, cozy stay.", 180.0, URL_STANDARD, "Standard", false));

        // Dummy Services (with Image URLs)
        services.add(new Service("spa01", "Relaxing Massage", "60-minute full body massage.", 120.0, URL_SPA));
        services.add(new Service("dine01", "Fine Dining Reservation", "Reserve a table at our 'Azure' restaurant.", 0.0, URL_DINING));
        services.add(new Service("cabana01", "Poolside Cabana", "Private cabana rental for the day.", 150.0, URL_CABANA));
        services.add(new Service("tour01", "Guided Beach Tour", "Explore the local coastline.", 50.0, URL_TOUR));

        // Dummy Bookings
        bookings.add(new Booking("book1", "user1", "room101", "Deluxe Room", "Room", new Date(), new Date(System.currentTimeMillis() + 86400000*2), "Confirmed"));
        bookings.add(new Booking("book2", "user2", "spa01", "Relaxing Massage", "Service", new Date(System.currentTimeMillis() + 86400000), null, "Confirmed"));

        // Dummy Attractions (with Image URLs)
        attractions.add(new Attraction("Local Market", "Explore vibrant local crafts and food.", URL_MARKET));
        attractions.add(new Attraction("Water Sports Center", "Jet ski, parasailing, and more.", URL_WATERSPORTS));
        attractions.add(new Attraction("Hotel Exclusive: Sunset Cocktails", "Enjoy cocktails at our rooftop bar during sunset.", URL_COCKTAILS));
    }

    // --- User Methods ---
    public User registerUser(String name, String email, String password) {
        // **SECURITY:** HASH the password here before storing!
        // String hashedPassword = hashPassword(password); // Implement this function

        if (users.containsKey(email)) {
            Log.w("DataRepository", "Registration failed: Email already exists - " + email);
            return null; // Email already exists
        }

        String userId = "user" + UUID.randomUUID().toString().substring(0, 6); // More unique ID
        // Store the plain password here for DEMO ONLY. Store HASHED password in real app.
        User newUser = new User(userId, email, name, password);
        users.put(email, newUser); // Add to in-memory cache
        saveUsersToPrefs();        // Persist the updated user map
        Log.i("DataRepository", "User registered successfully: " + email);
        return newUser;
    }

    public User loginUser(String email, String password) {
        User user = users.get(email); // Check in-memory cache first

        if (user != null) {
            // **SECURITY:** Retrieve stored hash and compare with hash of entered password
            // if (verifyPassword(password, user.getStoredPasswordHash())) { ... }

            // DEMO ONLY: Comparing plain text passwords (INSECURE)
            if (user.getPassword().equals(password)) {
                Log.i("DataRepository", "Login successful for: " + email);
                return user;
            } else {
                Log.w("DataRepository", "Login failed: Incorrect password for " + email);
                return null; // Incorrect password
            }
        } else {
            Log.w("DataRepository", "Login failed: User not found - " + email);
            return null; // User not found
        }
    }


    public User getUserById(String userId) {
        for (User user : users.values()) { // Iterate through the values of the map
            if (user.getUserId().equals(userId)) {
                return user;
            }
        }
        return null;
    }


    // --- Room Methods ---
    public List<Room> getAllRooms() {
        return new ArrayList<>(rooms); // Return a copy
    }

    public Room getRoomById(String roomId) {
        for (Room room : rooms) {
            if (room.getRoomId().equals(roomId)) {
                return room;
            }
        }
        return null;
    }

    // --- Service Methods ---
    public List<Service> getAllServices() {
        return new ArrayList<>(services); // Return a copy
    }

    public Service getServiceById(String serviceId) {
        for (Service service : services) {
            if (service.getServiceId().equals(serviceId)) {
                return service;
            }
        }
        return null;
    }

    // --- Booking Methods ---
    public List<Booking> getBookingsByUserId(String userId) {
        List<Booking> userBookings = new ArrayList<>();
        for (Booking booking : bookings) {
            // Only return active bookings for the specified user
            if (booking.getUserId().equals(userId) && !"Cancelled".equals(booking.getStatus())) {
                userBookings.add(booking);
            }
        }
        return userBookings;
    }

    public Booking createBooking(String userId, String itemId, String itemName, String itemType, Date startDate, Date endDate) {
        // Basic check if item exists (room or service) - more robust checks needed in real app
        boolean itemExists = false;
        if ("Room".equals(itemType)) {
            itemExists = getRoomById(itemId) != null;
        } else if ("Service".equals(itemType)) {
            itemExists = getServiceById(itemId) != null;
        }

        if (!itemExists || getUserById(userId) == null) {
            return null; // Invalid user or item
        }

        String bookingId = "book" + UUID.randomUUID().toString().substring(0, 8); // Generate unique ID
        Booking newBooking = new Booking(bookingId, userId, itemId, itemName, itemType, startDate, endDate, "Confirmed");
        bookings.add(newBooking);
        return newBooking;
    }

    public boolean cancelBooking(String bookingId, String userId) {
        for (int i = 0; i < bookings.size(); i++) {
            Booking booking = bookings.get(i);
            // Ensure the user owns this booking before cancelling
            if (booking.getBookingId().equals(bookingId) && booking.getUserId().equals(userId)) {
                // Option 1: Remove the booking entirely
                bookings.remove(i);
                return true;
                // Option 2: Mark as cancelled (better for history)
                // booking.setStatus("Cancelled");
                // return true;
            }
        }
        return false; // Booking not found or user mismatch
    }

    // --- Attraction Methods ---
    public List<Attraction> getAllAttractions() {
        return new ArrayList<>(attractions);
    }
}