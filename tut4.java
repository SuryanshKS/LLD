import java.util.Comparator;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;
import java.util.Optional;

public class tut4 {
    // MODERN JAVA

    // Lambdas - An anonymous fxn without any name that perfectly implements that
    // single abstract method, its a way to pass behaviour like data

    // Functional interface - an interface that contains exactly one abstract method

    // Used commonly in The Strategy Pattern - in LLD we often need to swap out
    // algorithms at runtime, like in an Ecom checkout system where different
    // discount rules apply like sale,vip customer, employee discount etc, so
    // instead of creating 10 different classes that implement a Discount interface
    // we can just pass lambda expressions.

    public class LambdaDemo {
        public void demonstrate() {
            // THE OLD WAY (Java 7 and below) - Very verbose
            Comparator<String> sortLengthOld = new Comparator<String>() {
                @Override
                public int compare(String s1, String s2) {
                    return Integer.compare(s1.length(), s2.length());
                }
            };

            // THE MODERN WAY (Java 8+) - Clean and declarative
            // Java infers that s1 and s2 are Strings based on the Comparator<String> type
            Comparator<String> sortLengthNew = (s1, s2) -> Integer.compare(s1.length(), s2.length());
        }
    }

    // 1. define the contract (functional interface)
    @FunctionalInterface
    public interface PricingStrategy {
        double calculateFinalPrice(double basePrice);
    }

    // 2. the client
    public class CheckoutSystem {
        // we pass the behaviour(lambda) directly into the method
        public void printPrice(double price, PricingStrategy strategy) {
            double finalPrice = strategy.calculateFinalPrice(price);
            System.out.println("Final price: $" + finalPrice);
        }

        public static void main(String[] args) {
            tut4 outer = new tut4();
            CheckoutSystem system = outer.new CheckoutSystem();

            // 3. define strategies on the fly using lambdas
            PricingStrategy noDisc = (price) -> price;
            PricingStrategy halfOff = (price) -> 0.5 * price;
            PricingStrategy tenUsd = (price) -> price - 10;

            system.printPrice(100.0, halfOff); // Output: 50.0
            system.printPrice(100.0, tenUsd); // Output: 90.0
        }
    }

    // Notification router
    @FunctionalInterface
    public interface MessageFilter {
        boolean keepMessage(String message);
    }

    public class NotificationRouter {
        public static void main(String[] args) {
            tut4 outer = new tut4();
            NotificationRouter router = outer.new NotificationRouter();

            MessageFilter isNotSpam = (message) -> !message.toLowerCase().contains("urgent");
        }
    }

    /*
     * These functional interfaces and lambdas allow for the most powerful feature
     * of modern JAVA.
     * 
     * THE STREAM API(THE DATA PIPELINE) - used for filter,transform and aggregation
     * of data without the messy code of using loops and lists. A 'stream' is not a
     * data structure, it does not store data, it is like a pipeline that takes data
     * from a collection and processes it using the lambdas and outputs a final
     * result.
     * 
     * Streams have 2 types of ops -
     * 1. Intermediate Operations: They transform the stream and pass it down the
     * belt. They are lazy (they don't do any work until the end).
     * 
     * filter(condition): Keeps only items that return true.
     * 
     * map(transformation): Converts an item from one type to another (e.g., User ->
     * String username).
     * 
     * 2. Terminal Operations: The end of the conveyor belt. This actually triggers
     * the processing.
     * 
     * collect(Collectors.toList()): Gathers the results into a new List.
     * 
     * count(): Returns the number of items.
     * 
     * reduce() / sum(): Combines them into a single value.
     * 
     * 
     * LLD Application: Data Aggregation ->
     * If you are designing an Analytics Engine for Amazon, you might have a list of
     * millions of Transaction objects. Using Streams, you can filter for
     * transactions in the last 24 hours, map them to their dollar amounts, and sum
     * them up in just 3 lines of highly readable, thread-safe code.
     */

    public class User {
        String name;
        int age;

        public User(String name, int age) {
            this.name = name;
            this.age = age;
        }

        public String getName() {
            return name;
        }

        public int getAge() {
            return age;
        }
    }

    public class StreamDemo {
        public void demo(List<User> users) {
            // --- THE OLD WAY (Java 7) ---
            List<String> adultNamesOld = new ArrayList<>();
            for (User u : users) {
                if (u.getAge() > 18) {
                    adultNamesOld.add(u.getName());
                }
            }

            // --- THE MODERN WAY (Java 8+) ---
            List<String> adultNamesNew = users.stream() // 1. Put on conveyor belt
                    .filter(u -> u.getAge() > 18) // 2. Discard kids
                    .map(u -> u.getName()) // 3. Transform User to String (Name)
                    .collect(Collectors.toList()); // 4. Box them up into a List
        }
    }

    // Ecom order filter
    public class Order {
        private String orderId;
        private String status; // e.g., "PREPARING", "DELIVERED", "CANCELLED"
        private double price;

        // Assume constructors and getters exist: getOrderId(), getStatus(), getPrice()
        public String getOrderId() {
            return orderId;
        }

        public String getStatus() {
            return status;
        }
        // requirement: given a List<Order>allOrders, write a stream, using single chain
        // of methods that - first filter list to keep ONLY the orders where status is
        // "DELIVERED", then extract(map) only the orderId (String) from those orders
        // and store in a new List<String>deliveredIds

        public List<String> getDeliveredOrderIds(List<Order> allOrders) {
            List<String> deliveredIds = allOrders.stream()
                    .filter(o -> "DELIVERED".equals(o.getStatus()))
                    .map(o -> o.getOrderId())
                    .collect(Collectors.toList());

            return deliveredIds;

            // used "DELIVERED".equals(o.getStatus()) as o.getStatus may return null which
            // would simply evaluate to false in this case, but if it was the other way
            // round then it would have given NullPointerException, this is known as Yoda
            // condition

            // also can replace o -> o.getOrderId() with Order::getOrderId as .map is not
            // doing any extra math or logic, java lets us use a METHOD REFERENCE
        }
    }

    // In older java code, systems are filled with if(object!=null) checks are
    // scattered throughout, if one missed, system crashes, java 8 introduced
    // 'Optional' to force devs to handle missing data explicitly. Optional<T> is a
    // box. It either contains a value of type T, or it is empty. By returning an
    // Optional from your methods instead of returning null, you are telling the
    // caller: "Hey, this item might not exist. You are forced to deal with that
    // possibility before you can compile."

    // LLD Application - If you design an LRU Cache, the get(key) method should
    // return Optional<Value>. If the value is missing from the cache, the caller
    // uses .orElseGet(() -> fetchFromDatabase()) to seamlessly load it from the DB.

    public class DatabaseRepository {
        // 1. returning an optional
        public Optional<String> findEmailById(String id) {
            if (id.equals("123")) {
                return Optional.of("test@example.com");// box with a value
            } else {
                return Optional.empty();// empty box(not null)
            }
        }
    }

    public class UserService {
        public void demo() {
            DatabaseRepository repo = new DatabaseRepository();
            Optional<String> emailBox = repo.findEmailById("999");

            // --- BAD WAY (Defeats the purpose) ---
            // System.out.println(emailBox.get()); // Crashes if empty!

            // --- GOOD WAY (Modern Java) ---

            // option A - provide a fallback
            String safeEmail = emailBox.orElse("default@system.com");

            // option B - throw a custom exception
            String realEmail = emailBox.orElseThrow(() -> new IllegalArgumentException("User not found!"));

            // option C - do something only if it exists (using lambda)
            emailBox.ifPresent(email -> System.out.println("Sending welcome email to: " + email));
        }
    }

    // The safe user lookup, designing an auth system, given a
    // Map<String,String>userDB where key is username and value is passwordHash, we
    // need to create a AuthSystem class, write a method -
    // public Optional<String> getPasswordHash(String username) which looks up the
    // username in the map, if found return it wrapped in an Optional, if not then
    // return an empty Optional, need another method -
    // public void login(String username), call getPasswordHash, if hash present
    // print "Logging in", else throw a SecurityException("Unknown user")

    class AuthSystem {
        private Map<String, String> userDatabase = new HashMap<>();

        public Optional<String> getPasswordHash(String username) {
            return Optional.ofNullable(userDatabase.get(username));
        }

        public void login(String username) {
            Optional<String> passwordHash = getPasswordHash(username);

            // passwordHash.ifPresent((pass)->System.out.println("Logging in ..."));
            // passwordHash.orElseThrow(()-> new SecurityException("Unknown user"));

            passwordHash.ifPresentOrElse(
                    (pass) -> System.out.println("Logging in ..."),

                    // ()-> new SecurityException("Unknown user")

                    // the above code creates a new SecurityException object in memory but never
                    // throws it, to throw we use the below code

                    () -> {
                        throw new SecurityException("Unknown user");
                    }

            );
        }

        // the industry standard for above type of logic is given below, although the
        // above works

        public void login2(String username) {
            // 1. Unpack the value, or instantly throw the exception if empty
            String validHash = getPasswordHash(username)
                    .orElseThrow(() -> new SecurityException("Unknown user"));

            // 2. If we reach this line, we guarantee we have a valid hash.
            System.out.println("Logging in with hash: " + validHash);
        }

    }

}