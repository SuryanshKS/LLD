import java.util.ArrayList;
import java.util.List;

public class tut6_7_behavioral_observer {
    /*
     * OBSERVER PATTERN - a behavioral design pattern
     * 
     * Deals with the problem of (Polling vs Pushing) - Imagine you are building an
     * E-Commerce system. An item is out of stock. If you use a "Polling"
     * architecture, the user's browser has to ask the server every 5 seconds:
     * "Is it in stock? Is it in stock? Is it in stock?" If 10,000 users do this,
     * your database will crash instantly.
     * 
     * The Observer Pattern uses a "Don't call us, we'll call you" approach
     * (Pub/Sub).
     * Instead of the user asking the server, the user subscribes to the item. The
     * item (the Subject) keeps a list of everyone who cares about it. When the item
     * is finally back in stock, it loops through its list and pushes a notification
     * to the Observers.
     * 
     * Syntax & rules :
     * 1. Observer interface : defines an update() method
     * 2. Subject interface : defines methods to attach(), detatch() and notify()
     * observers
     * 3. Concrete subject : holds the actual state and a List<Observer>, when its
     * state changes, it calls notify()
     * 4. Concrete observers : implements what should happen when they receive the
     * update
     * 
     * 
     * Commonly used in Event-driven architectures:
     * 1. UI Buttons : Every time you click a button in Java Swing or Android, it uses an Observer pattern (onClickListener).
     * 2. Message Brokers : The underlying philosophy of Kafka, RabbitMQ, and AWS SNS/SQS.
     * 3. MVC Frameworks: The Model is the Subject. The View is the Observer. When the Model updates, the View redraws itself.
     */

    // 1. the observer (subscriber) interface
    public interface Subscriber {
        void update(String videoTitle);
    }

    // 2. the subject(publisher) interface
    public interface Channel {
        void subscribe(Subscriber s);

        void unsubscribe(Subscriber s);

        void notifySubscribers();
    }

    // 3. concrete subject
    public class TechChannel implements Channel {
        private List<Subscriber> subs = new ArrayList<>();
        private String latestVideo;

        @Override
        public void subscribe(Subscriber s) {
            subs.add(s);
        }

        @Override
        public void unsubscribe(Subscriber s) {
            subs.remove(s);
        }

        @Override
        public void notifySubscribers() {
            for (Subscriber s : subs) {
                s.update(latestVideo);// push the data to every subscriber from the publisher
            }
        }

        // the state change
        public void uploadVideo(String title) {
            this.latestVideo = title;
            System.out.println("\n--- Channel uploaded: " + title + " ---");
            notifySubscribers(); // Trigger the push!
        }
    }

    // 4. concrete observer
    public class User implements Subscriber {
        private String name;

        public User(String name) {
            this.name = name;
        }

        @Override
        public void update(String videoTitle) {
            System.out.println("Hey " + name + ", new video out: " + videoTitle);
        }
    }

    // CLIENT CODE
    public class YT {
        public static void main(String[] args) {
            tut6_7_behavioral_observer outer = new tut6_7_behavioral_observer();
            TechChannel channel = outer.new TechChannel();

            Subscriber alice = outer.new User("Alice");
            Subscriber bob = outer.new User("Bob");

            channel.subscribe(alice);
            channel.subscribe(bob);

            // This single action automatically alerts Alice and Bob
            channel.uploadVideo("Java Design Patterns in 10 Minutes");
        }
    }

    //STOCK MARKET TICKER

    //1. observer interface
    public interface Observer{
        void updatePrice(String symbol,double price);
    }

    //2. subject interface
    public interface Subject{
        void addObserver(Observer o);
        void removeObserver(Observer o);
        void notifyObservers();
    }

    //3. concrete subject
    public class StockTicker implements Subject{
        private String symbol = "AAPL";
        private double currPrice;
        List<Observer> observers = new ArrayList<>();
        //In a real production system, if you use a standard ArrayList for your observers and an investor tries to "unsubscribe" at the exact same millisecond that the StockTicker is looping through the list to notifyObservers(), Java will throw a ConcurrentModificationException and crash the app.

        //Fix : Simply initialize your list as a new CopyOnWriteArrayList<>() (from java.util.concurrent). It is entirely thread-safe for exactly this Pub/Sub scenario


        @Override
        public void addObserver(Observer o){
            observers.add(o);
        }
        @Override
        public void removeObserver(Observer o){
            observers.remove(o);
        }
        @Override
        public void notifyObservers(){
            for(Observer o:observers){
                o.updatePrice(symbol, currPrice);
            }
        }

        public void setPrice(double newPrice){
            this.currPrice = newPrice;
            notifyObservers();
        }
    }

    //4. concrete observer
    public class Investor implements Observer{
        private String name;

        public Investor(String name){
            this.name = name;
        }

        @Override
        public void updatePrice(String symbol,double price){
            System.out.println(name + " notified: " + symbol + " is now $" + price);
        }
    }


    public class RobinHood{
        public static void main(String[] args){
            tut6_7_behavioral_observer outer = new tut6_7_behavioral_observer();
            StockTicker ticker = outer.new StockTicker();

            Observer alice = outer.new Investor("Alice");
            Observer bob = outer.new Investor("Bob");

            ticker.addObserver(alice);
            ticker.addObserver(bob);
            
            ticker.setPrice(100.00);
        }
    }
        
}
