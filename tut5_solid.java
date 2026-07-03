public class tut5_solid {
    // SOLID PRINCIPLES

    /*
     * 1. S - single responsibility principle (SRP) -
     * The rule : a class should have one and only one, reason to change.
     * 
     * The concept : dont build 'GOD' classes, if a User class holds user data,
     * validate passwords and saves itself to DB, it is doing too much.
     * 
     * Fix : Split into User(data), UserValidator(logic), UserRepository(DB).
     */

    // bad (the god class)
    public class Invoice {
        private double amount;

        public Invoice(double amount) {
            this.amount = amount;
        }

        // Responsibility 1: Business Logic
        public double calculateTax() {
            return amount * 0.2;
        }

        // Responsibility 2: Presentation
        public void printInvoice() {
            System.out.println("Invoice amount: " + amount);
        }

        // Responsibility 3: Database
        public void saveToDB() {
            /* JDBC connection code */ }
    }

    // good (split responsibilities)
    public class Invoice2 {
        private double amount;

        // Only holds data and core logic
        public double calculateTax() {
            return amount * 0.2;
        }
    }

    public class InvoicePrinter {
        // Only handles presentation
        public void print(Invoice invoice) {
            /* printing logic */ }
    }

    public class InvoiceRepository {
        // Only handles database operations
        public void save(Invoice invoice) {
            /* DB logic */ }
    }

    /*
     * 2. O - open/closed principle (OCP) -
     * The rule : software entities should be open for extension, but closed for
     * modification.
     * 
     * The concept : you should be able to add new features without changing
     * existing tested code.
     * 
     * Fix : The PricingStrategy class in a previous tut, we can add a new
     * HolidayDiscount without ever touching the core CheckoutSystem class.
     */

    // bad (needs modifications to add new features) - if we want to add a Triangle
    // later, we need to open this class and modify the if/else block, risking
    // breaking existing code
    public class Circle {
        private int radius;
    }

    public class Rectangle {
        private int length;
        private int width;
    }

    public class AreaCalculator {
        public double calculateArea(Object shape) {
            if (shape instanceof Circle) {
                Circle c = (Circle) shape;
                return Math.PI * c.radius * c.radius;
            } else if (shape instanceof Rectangle) {
                Rectangle r = (Rectangle) shape;
                return r.length * r.width;
            }
            return 0;
        }
    }

    // good (use polymorphism) - now if we add a Triangle we just create a new
    // class, we never touch the AreaCalculator
    public interface Shape {
        double calculateArea();
    }

    public class Circle2 implements Shape {
        private int radius;

        public double calculateArea() {
            return Math.PI * radius * radius;
        }
    }

    public class AreaCalculator2 {
        public double calculateArea(Shape shape) {
            // Closed for modification, works for ANY shape!
            return shape.calculateArea();
        }
    }

    /*
     * 3. L - liskov substitution principle (LSP) -
     * The rule : objects of a superclass must be replaceable with objects of its
     * subclasses without breaking the application.
     * 
     * The concept : if it looks like a duck and quacks like a duck, but needs
     * batteries you probably have a wrong abstraction.
     * 
     * Fix : This is why we chose Composition over Inheritance, if Penguin extends a
     * Bird, but Bird has a fly() method, LSP is broken as Penguin cant fly.
     */

    // bad (the classic square/rectangle problem) - in math, a square is a
    // rectangle, but in programming, inheritance causes a bug
    public class Rectangle2 {
        protected int width, height;

        public void setWidth(int w) {
            this.width = w;
        }

        public void setHeight(int h) {
            this.height = h;
        }

        public int getArea() {
            return width * height;
        }
    }

    public class Square extends Rectangle2 {
        @Override
        public void setWidth(int w) {
            this.width = w;
            this.height = w; // A square forces both to be the same!
        }
    }

    // THE BUG:
    public void testArea(Rectangle2 r) {
        r.setWidth(5);
        r.setHeight(4);
        // If we pass a normal Rectangle, area is 20.
        // If we pass a Square into this function, area becomes 16! We broke the app.
    }

    // good (fix the abstraction) - do not force relationships, make a generic
    // interface
    public interface Shape2 {
        int getArea();
    }

    public class Rectangle3 implements Shape2 {
        /* independent logic */
        public int getArea() {
            return 0;
        }
    }

    public class Square3 implements Shape2 {
        /* independent logic */
        public int getArea() {
            return 0;
        }
    }

    /*
     * 4. I - interface segregation principle (ISP) -
     * The rule : do not force a class to implement an interface it doesnt use.
     * 
     * The concept : big, fat interfaces are bad.
     * 
     * Fix : Instead of a massive Machine interface with print(), scan(), and fax()
     * (which would force a basic Printer to implement empty scan and fax methods),
     * break it into Printer, Scanner, and Fax interfaces. A multi-tool can just
     * implements Printer, Scanner.
     */

    // bad (the fat interface)
    public interface Worker {
        void work();

        void eat();
    }

    public class Robot implements Worker {
        public void work() {
            System.out.println("Robot working");
        }

        public void eat() {
            // Robots don't eat! We are forced to leave this blank or throw an error.
            throw new UnsupportedOperationException();
        }
    }

    // god(segregated interfaces)
    public interface Workable {
        void work();
    }

    public interface Eatable {
        void eat();
    }

    // Now a Robot just implements Workable, while a Human implements both!
    public class Robot2 implements Workable {
        public void work() {
            System.out.println("Robot working");
        }
    }

    /*
     * 5. D - dependency inversion principle (DIP) -
     * The rule : high level modules should not depend on low level modules, both
     * should depend on abstractions(interfaces).
     * 
     * The concept : do not hardcode concrete classes inside other classes.
     * 
     * Fix : This is why we write List<String> list = new ArrayList<>();. The left
     * side is the abstraction (the interface), the right side is the concrete
     * implementation.
     */

    // bad (tight coupling) - the Store is tightly coupled to the concrete StripeAPI
    // class, if we want to switch to PayPal we have to rewrite the Store class
    public class StripeAPI {
        public void chargeCustomer() {
            /* Stripe logic */ }
    }

    public class Store {
        // Hardcoded dependency!
        private StripeAPI paymentGateway = new StripeAPI();

        public void checkout() {
            paymentGateway.chargeCustomer();
        }
    }

    // good (dependency injection) - the Store only knows an interface, we inject
    // the concrete class via the constructor
    public interface PaymentProcessor {
        void chargeCustomer();
    }

    public class Store2 {
        private PaymentProcessor processor; // Depending on an abstraction

        // The dependency is injected!
        public Store2(PaymentProcessor processor) {
            this.processor = processor;
        }

        public void checkout() {
            processor.chargeCustomer();
        }
    }
}
