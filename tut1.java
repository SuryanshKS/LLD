import java.util.Objects;
import java.util.ArrayList;
import java.util.List;

public class tut1 {

    public class Product {
        private String id;
        private String name;
        private double price;

        // constructor
        public Product(String id, String name, double price) {
            this.id = id;
            this.name = name;
            this.price = price;
        }

        public void applyDiscount(double percentage) {
            price = price - (price * percentage / 100);
        }

        // getter and setter are used to implement encapsulation-protecting the state of
        // an object by controlling access to its fields. They allow you to read and
        // modify the values of private fields while maintaining control over how those
        // fields are accessed and modified.

        // getter
        public double getPrice() {
            return this.price;
        }

        // setter + validation
        public void setPrice(double newPrice) {
            if (newPrice < 0) {
                throw new IllegalArgumentException("Price cannot be negative");
            }
            this.price = newPrice;
        }
    }

    /*
     * INHERITANCE vs COMPOSITION
     * 
     * 1. Inheritance is a "is-a" relationship, a child class extends its parent
     * class and inherits its properties and behaviors, java uses keyword 'extends',
     * java strictly forbids multiple inheritance (a class cannot extend more than
     * one class)
     * 
     * 2. Composition is a "has-a" relationship, a class contains references to
     * other classes as its members to use its functionality, java allows multiple
     * composition (a class can have multiple member variables that are instances of
     * other classes)
     * 
     * --> GOLDEN RULE: Favor composition over inheritance. This means that instead
     * of creating a new class that extends an existing class, you should create a
     * new class that contains an instance of the existing class and delegates
     * functionality to it. This promotes better code reuse and flexibility, as it
     * allows you to change the behavior of the composed class without affecting the
     * original class.
     */

    // lets see the above problem with an example of design vehicle system

    // the wrong way
    // We start with a base class
    public class Vehicle {
        public void startEngine() {
            /* ... */ }
    }

    public class ElectricCar extends Vehicle {
        // Problem: Electric cars don't have traditional engines to start!
        // We are forcing behavior where it doesn't belong.
    }

    // the right way
    // 1. Define an interface for the behavior
    public interface Engine {
        void start();
    }

    // 2. Concrete implementations
    public class GasEngine implements Engine {
        public void start() {
            System.out.println("Vroom!");
        }
    }

    public class ElectricMotor implements Engine {
        public void start() {
            System.out.println("Silent hum...");
        }
    }

    // 3. The Car HAS an Engine (Composition)
    public class Car {
        private Engine engine; // We inject the behavior

        public Car(Engine engine) {
            this.engine = engine;
        }

        public void turnOn() {
            engine.start();
        }
    }

    // implementing a book, a book has-a author, so we will use composition
    public class Author {
        private String name;

        public Author(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }
    }

    public class Book {
        private String title;

        // composition, book has an author
        private Author author;

        public Book(String title, Author author) {
            this.title = title;
            this.author = author;
        }
    }

    /*
     * POLYMORPHISM
     * 
     * 1. Method Overloading: This is a compile-time polymorphism where multiple
     * methods have the same name but different parameters (different type, number,
     * or both). The correct method to call is determined at compile time based on
     * the method signature. Same as in C++.
     * 
     * 2. Method Overriding: This is a runtime polymorphism where a subclass
     * provides a specific implementation of a method that is already defined in its
     * superclass. The method in the subclass must have the same name, return type,
     * and parameters as the method in the superclass. The correct method to call is
     * determined at runtime based on the actual object type. In C++ the methods are
     * non-virtual by default, so you have to explicitly declare them as virtual to
     * achieve this behavior. In JAVA, all non static methods are virtual by
     * default, so you don't need to do anything special to achieve method
     * overriding. Any method can be overridden in JAVA unless parent explicitly
     * declares it as final.
     */
    public class PaymentGateway {
        // overloading
        public void processs(int amount) {
            System.out.println("Processing whole dollars: " + amount);
        }

        public void processs(double amount) {
            System.out.println("Processing with cents: " + amount);
        }
    }

    // OVERRIDING: Changing a parent's behavior
    public class SecurePaymentGateway extends PaymentGateway {

        @Override // <--- Always use this! It tells the compiler to check for typos.
        public void processs(int amount) {
            System.out.println("Encrypting data...");
            super.processs(amount); // Calls the parent class's version
        }
    }

    // the STATIC keyword - used heavily for singletons, constants and utility
    // classes, same concept as in C++
    public class IDGenerator {
        // Belongs to the class. Shared by all instances.
        private static int counter = 0;

        // Static method. Can be called without creating an object.
        public static int getNextId() {
            counter++;
            return counter;
        }
    }

    // Client Code:
    // Notice we don't use 'new IDGenerator()'. We call it directly on the Class.
    int firstId = IDGenerator.getNextId();

    public class Calculator {
        public static int add(int a, int b) {
            return a + b;
        }

        public static int add(int a, int b, int c) {
            return a + b + c;
        }
    }

    public class testCalc {
        // The entry point for execution in Java
        public static void main(String[] args) {
            int out = Calculator.add(5, 6, 7);
            int out2 = Calculator.add(5, 6);
            System.out.println("Out 1: " + out);
        }
    }

    /*
     * In C++, we can overload the == operator to compare two objects but JAVA
     * forbids operator overloading, the == ONLY compares memory addresses and not
     * internal data. Instead, we can override the equals() method from the Object
     * class to achieve similar functionality. This is a design choice in JAVA to
     * keep the language simpler and avoid potential confusion that can arise from
     * operator overloading. The equals() method is used to compare the contents of
     * two objects for equality but by default acts like the == operator, so we have
     * to override it to compare the internal data of the objects.
     * 
     * -> Using Objects in hashmap
     * Ex- in a chess game if a Map<Coordinate,Piece> is used to represent the
     * board, and we need to find the piece at particular coordinate, so we
     * construct a new Coordinate object with the same x and y values, and use it to
     * look up the piece in the map. But java will say it doesnt exists because the
     * memory address of the new Coordinate object is different from the one used as
     * a key in the map. We must override the equals() method to compare the x and y
     * values of the Coordinate objects, and also override the hashCode() method to
     * ensure that equal objects have the same hash code, which is crucial for the
     * correct functioning of hash-based collections like HashMap. The equals() and
     * hashCode() methods are from the java.lang.Object class, which is the root of
     * the class hierarchy in Java. Every class in Java implicitly extends Object,
     * so they inherit these methods. By overriding equals() and hashCode(), we can
     * define what it means for two objects to be considered equal based on their
     * internal data rather than their memory addresses.
     */
    public class Coordinate {
        private int x;
        private int y;

        public Coordinate(int x, int y) {
            this.x = x;
            this.y = y;
        }

        // 1. overriding equals()
        @Override
        public boolean equals(Object obj) {
            // step 1 - check if they are the same object in memory
            if (this == obj)
                return true;

            // step 2 - check if the other object is null or of different class
            if (obj == null || this.getClass() != obj.getClass())
                return false;

            // step 3 - cast the object to Coordinate and compare internal data
            Coordinate other = (Coordinate) obj;
            return this.x == other.x && this.y == other.y;
        }

        // 2. hashcode contract
        // GOLDEN RULE : if equals() is true, hashCode() must return the same value for
        // both objects
        @Override
        public int hashCode() {
            // java provides a utility method to generate hash code based on multiple fields
            return Objects.hash(x, y);
        }
    }

    public class User {
        private String email;
        private String name;

        public User(String email, String name) {
            this.email = email;
            this.name = name;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj)
                return true;

            if (obj == null || this.getClass() != obj.getClass())
                return false;

            User otherUser = (User) obj;
            return otherUser.email.equals(this.email); // we consider two users equal if they have the same email, cant
                                                       // use == as String is an object in java and == will compare
                                                       // memory addresses, not content
        }

        // always override hashCode() when you override equals()
        @Override
        public int hashCode() {
            return Objects.hash(email); // Hash based ONLY on the email
        }
    }

    /*
     * Immutability - the secret to thread safety, makes an object safe for
     * multithreading. An immutable object is an object whose state cannot be
     * modified after it is created. In Java, we can create immutable classes by
     * following these rules:
     * 
     * 1. Mark the class 'final', this prevents other classes from inheriting from it and overriding its behavior.
     * 2. Make all fields 'private' and 'final', this ensures that the fields cannot be modified after they are initialized.
     * 3. No setters
     * 4. Deep copies for Mutable Objects - If your class has fields that are mutable objects (like lists, maps, or other custom objects), you should make defensive copies of these objects in the constructor and in any getter methods. This prevents external code from modifying the internal state of your immutable object through references to mutable fields.
     * 
     * Lets see this using a banking system.
     */

    //1. class is final
    public final class Transaction{
        //2. all field are private and final
        private final String id;
        private final double amount;
        private final List<String>tags;// mutable object

        public Transaction(String id, double amount, List<String>tags){
            this.id = id;
            this.amount = amount;
            //4. deep copy
            this.tags = new ArrayList<>(tags); // creates a new list with the same elements, so changes to the original list won't affect this.tags
        }

        //3. no setters
        public String getId(){
            return id;
        }
        public double getAmount(){
            return amount;
        }

        public List<String>getTags(){
            //4. deep copy in getter as well, to prevent external code from modifying the internal list through the reference returned by the getter
            return new ArrayList<>(this.tags);
        }
    }

    //1. class is finl
    public final class DatabaseConfig{
        //2. all members are private and final
        private final String url;
        private final int port;

        public DatabaseConfig(String url, int port){
            this.url = url;
            this.port = port;
        }

        //3. no setters
        public String getUrl(){
            return this.url;
        }
        public int getPort(){
            return this.port;
        }

        //4. as per my knowledge, int primitive data type is immutable so no need for deep copying, correct me
    }
}