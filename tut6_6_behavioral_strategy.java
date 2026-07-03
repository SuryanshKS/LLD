import java.util.List;

public class tut6_6_behavioral_strategy {
    /*
     * STRATEGY PATTERN - a behavioral design pattern deal with how objects talk to
     * each other and distribute responsibilities
     * 
     * To deal with the problem of Giant Switch Statement - Imagine you are building
     * Google Maps. You need to calculate the time to a destination. You start with
     * driving. Then you add walking, then biking, then public transit. If you put
     * all of this inside one RouteCalculator class, you get a massive, unreadable
     * switch statement. If you want to change the biking algorithm, you risk
     * breaking the driving algorithm.
     * 
     * The strategy pattern defines a family of algorithms, puts each one in a
     * separate class and makes their objects interchangeable, the "Context"(main
     * class) delegates the work to a Strategy object instead of doing the math
     * itself.
     * 
     * Diff from factory - A factory's job is to create objects , a strategy's job
     * is to execute behaviour.
     * 
     * Syntax & rules :
     * 1. Strategy Interface : defines the method all algos must implement
     * 2. Concrete strategies : the individual algos
     * 3. Context : the class that holds a reference to a Strategy and executes it,
     * crucially - it allows you to swap the strategy at runtime
     * 
     * Commonly used for Pluggable Algorithms:
     * 1. Sorting : Swapping b/w QuickSort or MergeSort depending on size of the dataset
     * 2. Compression : Swapping b/w ZIP and RAR algo
     * 3. Auth : Swapping b/w OAuth, Basic Auth or Biometrics
     */

    // 1. The strategy interface
    public interface RouteStrategy {
        void buildRoute(String start, String end);
    }

    // 2. Concrete strategies
    public class DrivingStrategy implements RouteStrategy {
        @Override
        public void buildRoute(String start, String end) {
            System.out.println("Calculating roads for car from " + start + " to " + end);
        }
    }

    public class WalkingStrategy implements RouteStrategy {
        @Override
        public void buildRoute(String start, String end) {
            System.out.println("Calculating sidewalks for pedestrian from " + start + " to " + end);
        }
    }

    //3. the context
    public class Navigator{
        private RouteStrategy strategy;

        //set a default strategy
        public Navigator(RouteStrategy strategy){
            this.strategy = strategy;
        }

        //THIS IS THE MAGIC : behaviour change at runtime
        public void setStrategy(RouteStrategy strategy){
            this.strategy = strategy;
        }

        public void navigate(String start,String end){
            //delegate the work to the current strategy
            strategy.buildRoute(start, end);
        }
    }

    //CLIENT CODE
    public class App{
        public static void main(String[] args){
            tut6_6_behavioral_strategy outer = new tut6_6_behavioral_strategy();
            Navigator gps = outer.new Navigator(outer.new DrivingStrategy());
            gps.navigate("Home", "Work");

            //traffic is bad, switch to walking dynamically
            gps.setStrategy(outer.new WalkingStrategy());
            gps.navigate("Home", "Work");//uses walking
        }
    }



    //THE FILE ARCHIVER

    //1. strategy interface
    public interface CompressionStrategy{
        void compressFile(List<String>files);
    }

    //2. concrete strategies
    public class ZipCompression implements CompressionStrategy{
        @Override
        public void compressFile(List<String>files){
            System.out.println("Compressing using ZIP...");
        }
    }

    public class RarCompression implements CompressionStrategy{
        @Override
        public void compressFile(List<String>files){
            System.out.println("Compressing using RAR...");
        }
    }

    //3. context
    public class Compressor{
        private CompressionStrategy strategy;

        public Compressor(CompressionStrategy strategy){
            this.strategy = strategy;
        }

        //Change strategy at runtime
        public void setStrategy(CompressionStrategy strategy){
            this.strategy = strategy;
        }

        public void createArchive(List<String>files){
            strategy.compressFile(files);
        }
    }


    //CLIENT CODE

    public class App2{
        public static void main(String[]args){
            tut6_6_behavioral_strategy outer = new tut6_6_behavioral_strategy();
            Compressor compressor = outer.new Compressor(outer.new ZipCompression());
            compressor.createArchive(List.of("ABC","DEF","GHI"));

            //changing strategy
            compressor.setStrategy(outer.new RarCompression());
            compressor.createArchive(List.of("ABC","DEF","GHI"));
        }
    }
}

