package com.example.movie_web.service;

import com.example.movie_web.model.CartItem;
import com.example.movie_web.model.CheckoutRequest;
import com.example.movie_web.model.CreditCard;
import com.example.movie_web.model.Customer;
import com.example.movie_web.model.Movie;
import com.example.movie_web.model.Sale;
import com.example.movie_web.repository.CreditCardRepository;
import com.example.movie_web.repository.CustomerRepository;
import com.example.movie_web.repository.MovieRepository;
import com.example.movie_web.repository.SaleRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

/**
 * Handles shopping cart and checkout business logic.
 *
 * Main responsibilities:
 * - Store cart items inside the server-side HTTP session.
 * - Add movies to the cart.
 * - Update movie quantities.
 * - Remove movies from the cart.
 * - Clear the cart.
 * - Validate checkout information.
 * - Create sale records after successful checkout.
 *
 * Authentication model:
 * - The project uses server-side sessions.
 * - The authenticated customer's email is stored in the session using AUTH_USER.
 * - Cart data is stored in the session using SHOPPING_CART.
 *
 * Credit card security:
 * - Credit card numbers are stored encrypted in the database.
 * - During checkout, the service loads the logged-in customer's saved encrypted card.
 * - The card is decrypted only temporarily for validation.
 * - The raw card number is never stored or returned in the API response.
 *
 * Important design decision:
 * - Checkout validates only the card linked to the logged-in customer.
 * - It does not search all credit cards by name/date first.
 * - This avoids problems with AES-GCM encryption, because encrypting the same card
 *   multiple times creates different encrypted values due to random IVs.
 */
@Service
public class CartService {

    /**
     * Session key used to store the user's cart.
     *
     * Cart format:
     * [
     *   { "movieId": "tt1234567", "quantity": 2 },
     *   { "movieId": "tt7654321", "quantity": 1 }
     * ]
     */
    private static final String CART_SESSION_KEY = "SHOPPING_CART";

    /**
     * Session key used to store the authenticated user's email.
     * This must match the key used by AuthController/AuthService/session filter.
     */
    private static final String AUTH_USER = "AUTH_USER";

    private final MovieRepository movieRepository;
    private final CustomerRepository customerRepository;
    private final SaleRepository saleRepository;
    private final CreditCardRepository creditCardRepository;
    private final EncryptionService encryptionService;

    /**
     * Creates CartService with all required repositories and encryption support.
     *
     * @param movieRepository repository for movie lookup and validation
     * @param customerRepository repository for authenticated customer lookup
     * @param saleRepository repository used to create sale records
     * @param creditCardRepository repository for stored encrypted credit cards
     * @param encryptionService service used to decrypt stored card numbers for validation
     */
    public CartService(
            MovieRepository movieRepository,
            CustomerRepository customerRepository,
            SaleRepository saleRepository,
            CreditCardRepository creditCardRepository,
            EncryptionService encryptionService
    ) {
        this.movieRepository = movieRepository;
        this.customerRepository = customerRepository;
        this.saleRepository = saleRepository;
        this.creditCardRepository = creditCardRepository;
        this.encryptionService = encryptionService;
    }

    /**
     * Returns the current cart from the HTTP session.
     *
     * If the cart does not exist yet, an empty cart is created and stored in the session.
     * Returned cart items are enriched with movie details before being sent to the frontend.
     *
     * @param session current HTTP session
     * @return response containing the enriched cart
     */
    public ResponseEntity<?> getCart(HttpSession session) {
        List<Map<String, Object>> cart = getOrCreateCart(session);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "data", Map.of("cart", enrichCart(cart))
        ));
    }

    /**
     * Adds a movie to the session cart.
     *
     * Behavior:
     * - Rejects missing movieId or invalid quantity.
     * - Verifies the movie exists before adding it.
     * - If the movie already exists in the cart, increases its quantity.
     * - Otherwise, adds it as a new cart item.
     *
     * @param req cart item request containing movieId and quantity
     * @param session current HTTP session
     * @return response containing the updated cart
     */
    public ResponseEntity<?> addToCart(CartItem req, HttpSession session) {
        if (req == null || isBlank(req.getMovieId()) || req.getQuantity() == null || req.getQuantity() < 1) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "movieId is required and quantity must be >= 1"
            ));
        }

        String movieId = req.getMovieId().trim();
        int quantity = req.getQuantity();

        if (!movieRepository.existsById(movieId)) {
            return ResponseEntity.status(404).body(Map.of(
                    "success", false,
                    "message", "Movie not found"
            ));
        }

        List<Map<String, Object>> cart = getOrCreateCart(session);
        boolean found = false;

        for (Map<String, Object> item : cart) {
            String existingMovieId = toStr(item.get("movieId"));

            if (existingMovieId != null && existingMovieId.equalsIgnoreCase(movieId)) {
                int oldQuantity = toInt(item.get("quantity"));
                item.put("quantity", oldQuantity + quantity);
                found = true;
                break;
            }
        }

        if (!found) {
            Map<String, Object> item = new HashMap<>();
            item.put("movieId", movieId);
            item.put("quantity", quantity);
            cart.add(item);
        }

        session.setAttribute(CART_SESSION_KEY, cart);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Added to cart",
                "data", Map.of("cart", enrichCart(cart))
        ));
    }

    /**
     * Updates the quantity of an existing cart item.
     *
     * Behavior:
     * - Rejects blank movieId.
     * - Rejects quantity values below 1.
     * - Returns 404 if the movie is not already in the cart.
     *
     * @param movieId ID of the movie already in the cart
     * @param quantity new quantity
     * @param session current HTTP session
     * @return response containing the updated cart
     */
    public ResponseEntity<?> updateQuantity(String movieId, int quantity, HttpSession session) {
        if (isBlank(movieId)) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "movieId is required"
            ));
        }

        if (quantity < 1) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "quantity must be >= 1"
            ));
        }

        List<Map<String, Object>> cart = getOrCreateCart(session);
        boolean updated = false;

        for (Map<String, Object> item : cart) {
            String existingMovieId = toStr(item.get("movieId"));

            if (existingMovieId != null && existingMovieId.equalsIgnoreCase(movieId.trim())) {
                item.put("quantity", quantity);
                updated = true;
                break;
            }
        }

        if (!updated) {
            return ResponseEntity.status(404).body(Map.of(
                    "success", false,
                    "message", "Movie not found in cart"
            ));
        }

        session.setAttribute(CART_SESSION_KEY, cart);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Quantity updated",
                "data", Map.of("cart", enrichCart(cart))
        ));
    }

    /**
     * Removes a movie from the session cart.
     *
     * @param movieId ID of the movie to remove
     * @param session current HTTP session
     * @return response containing the updated cart
     */
    public ResponseEntity<?> removeFromCart(String movieId, HttpSession session) {
        if (isBlank(movieId)) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "movieId is required"
            ));
        }

        List<Map<String, Object>> cart = getOrCreateCart(session);

        boolean removed = cart.removeIf(item -> {
            String existingMovieId = toStr(item.get("movieId"));
            return existingMovieId != null && existingMovieId.equalsIgnoreCase(movieId.trim());
        });

        if (!removed) {
            return ResponseEntity.status(404).body(Map.of(
                    "success", false,
                    "message", "Movie not found in cart"
            ));
        }

        session.setAttribute(CART_SESSION_KEY, cart);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Removed from cart",
                "data", Map.of("cart", enrichCart(cart))
        ));
    }

    /**
     * Clears the cart by removing the cart session attribute.
     *
     * @param session current HTTP session
     * @return success response
     */
    public ResponseEntity<?> clearCart(HttpSession session) {
        session.removeAttribute(CART_SESSION_KEY);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Cart cleared"
        ));
    }

    /**
     * Processes checkout for the authenticated customer.
     *
     * Checkout flow:
     * 1. Validate that the cart exists and is not empty.
     * 2. Validate required checkout fields.
     * 3. Read the authenticated user's email from the session.
     * 4. Load the customer from the database.
     * 5. Load the credit card linked to customer.ccId.
     * 6. Decrypt the saved credit card number only for comparison.
     * 7. Compare submitted card details with the saved card.
     * 8. Validate every cart item and movie ID.
     * 9. Create one sale row per quantity.
     * 10. Clear the cart from the session.
     *
     * Security:
     * - The submitted card number is raw input from the checkout form.
     * - The saved card number is encrypted in the database.
     * - The decrypted value is never saved or returned.
     *
     * @param req checkout request from frontend
     * @param session current HTTP session
     * @return success response with sale IDs, or error response when validation fails
     */
    @Transactional
    public ResponseEntity<?> processCheckout(CheckoutRequest req, HttpSession session) {
        Object cartObj = session.getAttribute(CART_SESSION_KEY);

        if (!(cartObj instanceof List<?> rawCart) || rawCart.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Cart is empty"
            ));
        }

        if (req == null ||
                isBlank(req.getFirstName()) ||
                isBlank(req.getLastName()) ||
                isBlank(req.getCardNumber()) ||
                req.getExpirationDate() == null) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Missing required checkout fields"
            ));
        }

        Object emailObj = session.getAttribute(AUTH_USER);

        if (emailObj == null || isBlank(emailObj.toString())) {
            return ResponseEntity.status(401).body(Map.of(
                    "success", false,
                    "message", "Not authenticated"
            ));
        }

        Customer customer = customerRepository
                .findByEmailIgnoreCase(emailObj.toString())
                .orElse(null);

        if (customer == null) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Customer information is invalid"
            ));
        }

        if (isBlank(customer.getCcId())) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Customer does not have a saved credit card"
            ));
        }

        /*
         * Use only the card linked to this customer.
         * This prevents the system from accidentally matching another customer's
         * card with the same name and expiration date.
         */
        CreditCard savedCard = creditCardRepository
                .findById(customer.getCcId())
                .orElse(null);

        if (savedCard == null) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Customer credit card was not found"
            ));
        }

        String decryptedCardNumber = encryptionService.tryDecrypt(savedCard.getId());

        if (decryptedCardNumber == null) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Saved credit card is invalid"
            ));
        }

        boolean cardMatches =
                decryptedCardNumber.equals(req.getCardNumber().trim()) &&
                savedCard.getFirstName().equalsIgnoreCase(req.getFirstName().trim()) &&
                savedCard.getLastName().equalsIgnoreCase(req.getLastName().trim()) &&
                savedCard.getExpiration().equals(req.getExpirationDate());

        if (!cardMatches) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Credit card information is incorrect"
            ));
        }

        LocalDate saleDate = LocalDate.now();
        List<Integer> saleIds = new ArrayList<>();

        for (Object obj : rawCart) {
            if (!(obj instanceof Map<?, ?> item)) {
                return ResponseEntity.badRequest().body(Map.of(
                        "success", false,
                        "message", "Invalid cart format"
                ));
            }

            String movieId = toStr(item.get("movieId"));
            int quantity = toInt(item.get("quantity"));

            if (isBlank(movieId) || quantity < 1) {
                return ResponseEntity.badRequest().body(Map.of(
                        "success", false,
                        "message", "Invalid cart item"
                ));
            }

            if (!movieRepository.existsById(movieId)) {
                return ResponseEntity.status(404).body(Map.of(
                        "success", false,
                        "message", "Movie not found: " + movieId
                ));
            }

            for (int i = 0; i < quantity; i++) {
                Sale sale = new Sale();
                sale.setCustomerId(customer.getId());
                sale.setMovieId(movieId);
                sale.setSaleDate(saleDate);

                Sale saved = saleRepository.save(sale);
                saleIds.add(saved.getId());
            }
        }

        session.removeAttribute(CART_SESSION_KEY);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Checkout successful",
                "data", Map.of(
                        "saleDate", saleDate,
                        "customerId", customer.getId(),
                        "saleIds", saleIds
                )
        ));
    }

    /**
     * Returns the cart from the session or creates a new empty cart.
     *
     * @param session current HTTP session
     * @return mutable cart list
     */
    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> getOrCreateCart(HttpSession session) {
        Object obj = session.getAttribute(CART_SESSION_KEY);

        if (obj instanceof List<?>) {
            return (List<Map<String, Object>>) obj;
        }

        List<Map<String, Object>> cart = new ArrayList<>();
        session.setAttribute(CART_SESSION_KEY, cart);
        return cart;
    }

    /**
     * Converts raw cart session items into frontend-friendly cart rows.
     *
     * Raw cart item:
     * - movieId
     * - quantity
     *
     * Enriched cart item:
     * - movieId
     * - title
     * - year
     * - director
     * - quantity
     * - rating
     *
     * @param cart raw session cart
     * @return enriched cart rows
     */
    private List<Map<String, Object>> enrichCart(List<Map<String, Object>> cart) {
        List<Map<String, Object>> result = new ArrayList<>();

        for (Map<String, Object> item : cart) {
            String movieId = toStr(item.get("movieId"));
            int quantity = toInt(item.get("quantity"));

            Movie movie = movieRepository.findById(movieId).orElse(null);

            if (movie == null) {
                continue;
            }

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("movieId", movie.getId());
            row.put("title", movie.getTitle());
            row.put("year", movie.getYear());
            row.put("director", movie.getDirector());
            row.put("quantity", quantity);
            row.put("rating", movie.getRating() != null ? movie.getRating().getRating() : null);

            result.add(row);
        }

        return result;
    }

    /**
     * Checks whether a string is null or empty after trimming.
     *
     * @param value string value
     * @return true if blank, otherwise false
     */
    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    /**
     * Safely converts an object to a trimmed string.
     *
     * @param value input object
     * @return trimmed string or null
     */
    private static String toStr(Object value) {
        return value == null ? null : String.valueOf(value).trim();
    }

    /**
     * Safely converts supported object values into an int.
     *
     * Supported inputs:
     * - Integer
     * - Long
     * - numeric String
     *
     * Invalid or missing values return 0.
     *
     * @param value input value
     * @return parsed int or 0
     */
    private static int toInt(Object value) {
        if (value == null) return 0;
        if (value instanceof Integer i) return i;
        if (value instanceof Long l) return Math.toIntExact(l);
        if (value instanceof String s) {
            try {
                return Integer.parseInt(s.trim());
            } catch (Exception ignored) {
                return 0;
            }
        }
        return 0;
    }
}