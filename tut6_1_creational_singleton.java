public class tut6_1_creational_singleton {
    /*
     * SINGLETON PATTERN - creational design pattern, one of the most common
     * 
     * Goal : ensure a class has only one instance in the entire JVM memory and
     * provide a global point of access to it
     * 
     * Rules :
     * 1. Make the constructor private, so nobody can use new Singleton()
     * 2. Create a private static variable to hold the single instance
     * 3. Create a public static method to return that instance to rest of the app
     * 
     * We use this for objects that are expensive to create or where having multiple
     * copies would cause chaos, like :
     * -> Database connection pools
     * -> In memory caches
     * -> Configuration managers
     * -> Loggers
     */
    public class DatabaseConnPool {
        // 1.volatile guarantees that multiple threads handle the instance variable
        // correctly
        private static volatile DatabaseConnPool instance;

        // 2. private constructor prevents initialisation from other classes
        private DatabaseConnPool() {
            System.out.println("Initializing the heavy database connection pool...");
        }

        // 3. global access point
        public static DatabaseConnPool getInstance() {
            // first check, if it already exists just return it quickly
            if (instance == null) {
                // doesnt exist, we need to create it
                // Synchronize the block so only one thread can enter in this method at a time,
                // preventing multiple threads from seeing no instance and both creating a new
                // instance

                synchronized (DatabaseConnPool.class) {
                    // second check, thread B might have been waiting in line while another thread A
                    // created it, we must check null AGAIN
                    tut6_1_creational_singleton outer = new tut6_1_creational_singleton();

                    if (instance == null) {
                        instance = outer.new DatabaseConnPool();
                    }
                }
            }

            return instance;
        }

        // Core functionality
        public void executeQuery(String query) {
            System.out.println("Executing: " + query);
        }
    }


    //Logger class for a bank system
    public class Logger{
        private static volatile Logger loggerInstance;

        private Logger(){
            System.out.println("Logger constructor...");
        }

        public static Logger getInstance(){
            //1. check 1 (lock free)
            if(loggerInstance==null){

                synchronized(Logger.class){
                    if(loggerInstance==null){
                        tut6_1_creational_singleton outer = new tut6_1_creational_singleton();
                        loggerInstance = outer.new Logger();
                    }
                }
            }
            return loggerInstance;
        }

        public void log(String msg){
            System.out.println(msg);
        }
    }
}
