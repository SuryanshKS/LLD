public class tut6_3_creational_factory {
    /*
     * FACTORY PATTERN - creational design pattern
     * 
     * To deal with the problem of Tight Coupling - When you use the new keyword,
     * you are tightly coupling your code to a specific, concrete class. If you have
     * a system that creates many different types of related objects based on user
     * input, your client code will be littered with messy if/else blocks.
     * 
     * The factory pattern hides the complex instantiation logic behind a single
     * method, we ask the "factory" for an object and it gives the correct one, the
     * client code only interacts with the interface, never the concrete classes.
     * 
     * Syntax & rules :
     * 1. Create a common Interface.
     * 2. Create Concrete Classes that implements the Interface
     * 3. Create a Factory Class with a (usually static) method that takes an
     * argument(like an enum or a String) and returns the Interface type.
     * 
     * 
     * Applications :
     * 1. Database connections : You might have a DatabaseFactory.getConnection("MYSQL") vs DatabaseFactory.getConnection("POSTGRES").
     * 
     * 2. Filer parsers : If a user uploads a file, the system calls ParserFactory.getParser("JSON") or "XML" or "CSV".
     */

    // 1. The interface
    public interface Transport {
        void deliver();
    }

    // 2. Concrete Classes
    public class Truck implements Transport {
        @Override
        public void deliver() {
            System.out.println("Delivering by land in a box.");
        }
    }

    public class Ship implements Transport {
        @Override
        public void deliver() {
            System.out.println("Delivering by sea in a container.");
        }
    }

    // 3. The factory
    public class LogisticsFactory {
        // returns the Interface, hiding concrete implementation
        public static Transport createTransport(String type) {
            if (type == null)
                return null;

            tut6_3_creational_factory outer = new tut6_3_creational_factory();

            if (type.equalsIgnoreCase("TRUCK")) {
                return outer.new Truck();
            } else if (type.equalsIgnoreCase("SHIP")) {
                return outer.new Ship();
            }
            throw new IllegalArgumentException("Unknown transport type");
        }
    }

    // CLIENT CODE
    public class App {
        public static void main(String[] args) {
            // The client has NO IDEA how a Truck or Ship is created.
            // It just asks the factory and uses the interface method!
            Transport t1 = LogisticsFactory.createTransport("TRUCK");
            t1.deliver();
        }
    }


    //Payment Gateway Factory - 3 supported payment methods (CreditCard, PayPal and Crypto)
    //1. interface
    public interface PaymentMethod{
        void processPayment(double amount);
    }

    //2. concrete classes
    public class CreditCard implements PaymentMethod{
        @Override
        public void processPayment(double amount){
            System.out.println("Processing credit card payment of $"+amount);
        }
    }

    public class PayPal implements PaymentMethod{
        @Override
        public void processPayment(double amount){
            System.out.println("Processing PayPal payment of $"+amount);
        }
    }

    public class Crypto implements PaymentMethod{
        @Override
        public void processPayment(double amount){
            System.out.println("Processing crypto payment of $"+amount);
        }
    }


    //3. factory
    public class PaymentFactory{
        public static PaymentMethod createPayment(String type){
            tut6_3_creational_factory outer = new tut6_3_creational_factory();

            if(type.equalsIgnoreCase("Credit card")){
                return outer.new CreditCard();
            }else if(type.equalsIgnoreCase("PayPal")){
                return outer.new PayPal();
            }else if(type.equalsIgnoreCase("Crypto")){
                return outer.new Crypto();
            }

            throw new IllegalArgumentException("Unknown payment type");
        }
    }


    //CLIENT CODE
    public class InitialisePayment{
        public static void main(String[] args){
            PaymentMethod payment = PaymentFactory.createPayment("Paypal");
            payment.processPayment(100.00);
        }
    }
}
