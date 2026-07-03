import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.CountDownLatch;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class tut3 {
    /*
     * MULTITHREADING AND CONCURRENCY
     * 
     * Thread - a lightweight sub-process, multiple threads run concurrently sharing
     * the same heap memory(objects) but having their own stack(local variables)
     * 
     * - Runnable(Interface) : represents a task that can be executed by a thread,
     * it has a single method run(), it cant return a result or throw checked
     * exceptions.
     * 
     * - Callable(Interface) : modern for Runnable, it has call() method that can
     * return values and throw exceptions.
     * 
     * - volatile(keyword) : The visibility guarantee. Threads often cache variables
     * in local CPU registers for speed. If Thread A changes a boolean flag, Thread
     * B might not see the change because it's looking at its own cached copy.
     * Marking a variable as volatile forces all threads to read/write it directly
     * from Main Memory.
     *** 
     * 
     * Used in LLD specially when Background processing needs to be done, for ex -
     * in a video upload system, when a user uploads a video the HTTP req thread
     * shouldnt freeze and wait 10 mins for the video to compress, the main thread
     * instantly returns "Upload started" while a separate Runnable background
     * thread handles the actual video compression
     */

    // 1. define task implementing runnable
    public class EmailTask implements Runnable {
        private String emailAddress;

        public EmailTask(String emailAddress) {
            this.emailAddress = emailAddress;
        }

        @Override
        public void run() {
            System.out.println("Sending email to " + emailAddress + " on thread: " + Thread.currentThread().getName());
        }
    }

    public class ThreadDemo {
        public static void main(String[] args) {
            // 2. instantiate the task
            tut3 outer = new tut3();
            Runnable myTask = outer.new EmailTask("user@example.com");
            // Runnable myTask = new EmailTask("user@example.com");
            // Non static inner classes carry a reference to outer instance (tut3 in our
            // case), in ThreadDemo.main(...) we are inside a static context, and a static
            // method has no outer tut3 instance available, so creating a new EmailTask
            // needs an enclosing tut3 object as EmailTask is not static, so either make it
            // static or provide a tut3 instance

            // 3. hand the task to Thread and start it (creates a new thread)
            Thread workerThread = new Thread(myTask);
            workerThread.start();

            System.out.println("Main thread continues working...");
        }
    }

    /*
     * Creating a server shutdown flag for a web server -
     * ServerLoop class, having a boolean flag isRunning initialised with true,
     * run() method, stopServer() method sets it to false, Thread A running the
     * run() loop, Thread B(admin thread) calls stopServer()
     */

    public class ServerLoop implements Runnable {
        private volatile boolean isRunning;
        // volatile so that the threads read the actual latest value of flag instead of
        // local caches and stop the server at correct time

        public ServerLoop() {
            isRunning = true;
        }

        @Override
        public void run() {
            while (isRunning) {
                System.out.println("Server processing requests...");
            }
        }

        public void stopServer() {
            isRunning = false;
        }
    }

    /*
     * volatile has one issue, it does not guarantee atomicity, ex if volatile int
     * cnt = 0, then if 2 threads do cnt++, both may initially read 0 and make it 1,
     * leading to data loss. This is called RACE CONDITION.
     * 
     * This is solved using mutex (mutual exclusion), when multiple threads need to
     * modify shared data based on its current state, only one thread can be in the
     * critical section(the cnt variable) at a time.
     * 
     * In JAVA, every object has a hidden built-in lock called a 'Monitor', when a
     * thread enters a 'synchronized' area it grabs that object's lock, any other
     * thread that tries to enter any synchronized area on the same object, is
     * forced to pause(block) until the first thread releases the lock.
     * 
     * There are 2 ways to implement this -
     */

    // 1. Synchronized methods - locks the entire method, if method is long,
    // performance degrades as threads are waitining unnecessarily
    public class Counter1 {
        private int cnt = 0;

        // the whole object is locked using 'this' object's monitor
        public synchronized void increment() {
            cnt++;
        }
    }

    // 2. Synchronized blocks (preferred) - locks only the specific lines of code
    // that matter, keeping the app fast
    public class Counter2 {
        private int cnt = 0;

        public void increment() {
            System.out.println("Doing some slow math that doesn't need locks...");

            // only lock the critical section
            synchronized (this) {
                cnt++;
            }
        }
    }
    // in a bookmyshow type app, this is necessary, to prevent multiple bookings at
    // same time

    // Bank account overdraft transaction engine
    public class BankAccount {
        private double balance = 100.00;

        public boolean withdraw(double amount) {
            synchronized (this) {
                if (balance >= amount) {
                    balance -= amount;
                    return true;
                }
            }
            return false;
        }
    }

    /*
     * Modern way is to use java.util.concurrent package for multithreading,as
     * manually managing threads and synchronized blocks can lead to resource
     * exhaustion and deadlocks in massive systems.
     * 
     * 1. ExecutorService(Thread pools) - Creating a new Thread() asks the Operating
     * System to allocate memory. It is extremely slow and expensive. If you get
     * 10,000 HTTP requests and create 10,000 threads, your server will crash (Out
     * of Memory). Instead, we use a Thread Pool: a pre-created batch of worker
     * threads that grab tasks from a queue, execute them, and then go back to the
     * pool to wait for the next task. Used in web applications, background job
     * processors, message queue consumers.
     * 
     * 2. ReentrantLock(The advanced lock) - A modern replacement of 'synchronized',
     * provides the same locking behaviour but adds critical features:
     * fairness(longest waiting thread gets the lock next) and tryLock().
     * 'synchronized' blocks a thread forever if it cant get the lock, tryLock(time)
     * allows a thread to say - 'I will wait 5 seconds for the lock, if I dont get
     * it I will show an error instead of freezing the app'.
     * 
     * 3. CountDownLatch(The synchronizer) - you want the main thread to wait until
     * N background tasks have succesfully completed before moving forward. Like in
     * a server startup, a web server shouldnt accept user traffic until the DB
     * cache and config modules have all finished booting up.
     */
    public class ThreadPoolDemo {
        public static void main(String[] args) {
            // create a pool of 3 reusable worker threads
            ExecutorService pool = Executors.newFixedThreadPool(3);

            // submit 10 tasks to the pool
            for (int i = 1; i <= 10; i++) {
                final int taskId = i;
                pool.submit(() -> {
                    System.out.println("Executing Task " + taskId + " on " + Thread.currentThread().getName());
                });
            }

            // Always shut down the pool when done, otherwise the application runs forever!
            pool.shutdown();
        }
    }

    public class AdvancedBank {
        private double balance = 100.00;

        // 1. create the lock object
        private final Lock lock = new ReentrantLock();

        public boolean withdraw(double amount) {
            lock.lock();// 2. acquire the lock
            try {
                // CRITICAL SECTION
                if (balance >= amount) {
                    balance -= amount;
                    return true;
                }
                return false;
            } finally {
                // 3. ALWAYS unlock in a finally block!
                // If the code crashes inside the try block, the lock is still released.
                lock.unlock();
            }
        }
    }

    public class StartupManager {
        public static void main(String[] args) {
            // we need 3 services to start up
            CountDownLatch latch = new CountDownLatch(3);

            // simulating background workers
            new Thread(() -> {
                System.out.println("DB Up");
                latch.countDown();
            }).start();
            new Thread(() -> {
                System.out.println("Cache Up");
                latch.countDown();
            }).start();
            new Thread(() -> {
                System.out.println("Config Up");
                latch.countDown();
            }).start();

            System.out.println("Main thread waiting...");

            // This freezes the main thread until the countdown reaches 0
            try {
                latch.await();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt(); // restore interrupt status
                // handle or exit
            }

            System.out.println("All services are up! Server is ready.");
        }
    }

    // Image processor - when a user uploads a post, need to apply 5 different image
    // filters simultaneously to create previews
    public class ApplyFilter {
        public static void main(String[] args) {
            ExecutorService pool = Executors.newFixedThreadPool(2);

            List<String> filter = List.of("Grayscale", "Blur", "Sharpen", "Sepia", "Contrast");

            // PRO-TIP: Use an enhanced for-loop.
            // In Java, variables used inside a lambda () -> {} must be "effectively final".
            // A standard 'for(int i)' loop variable changes, which causes compiler errors
            // in lambdas!
            for (String f : filter) {
                // SUBMIT the task to the pool!
                pool.submit(() -> {
                    System.out.println("Applying " + f + " on " + Thread.currentThread().getName());
                });
            }

            pool.shutdown();
        }
    }

    /*
     * CONCURRENT COLLECTIONS & ATOMICS - If multiple threads are working on a
     * normal HashMap or ArrayList, system will crash with a
     * ConcurrentModificationException or even may corrupt the data, JAVA provides
     * thread-safe alternatives.
     * 
     * 1. ConcurrentHashMap(The fast safe map) - used when storing active user
     * sessions or caching DB query results
     * The Problem: You could wrap a
     * normal HashMap in a synchronized block, but then only 1 thread can read/write
     * at a time. If you have 10,000 users, your app crawls to a halt.
     * 
     * The Concept: ConcurrentHashMap uses Lock Striping. Instead of locking the
     * whole map, it only locks the specific bucket (node) being written to. Thread
     * A can write to bucket 5 while Thread B writes to bucket 10 simultaneously!
     * 
     * 2. BlockingQueue(The producer-consumer pattern) - used in Uber system where
     * User threads produce ride requests into a BlockingQueue, and Driver threads
     * consume (take) them.
     * 
     * The Concept: A thread-safe queue. If a "Consumer" thread tries to pull an
     * item from an empty queue, it automatically pauses (blocks) until a "Producer"
     * thread puts something in it.
     * 
     * The Syntax: Use .put() and .take() instead of .offer() and .poll().
     * 
     * 
     * 3. Atomic classes(Lock-free math) - used when generating unique IDs or
     * counting video views on YT
     * The Concept: Remember our Bank Account synchronized block? Locks are safe but
     * relatively slow. For simple counters, Java provides classes like
     * AtomicInteger and AtomicLong. They use CPU-level instructions
     * (Compare-And-Swap) to increment numbers safely without using locks!
     */
    public class ViewCounter {
        // thread safe, lock free counter
        private AtomicInteger totalViews = new AtomicInteger(0);

        public void incrementView() {
            // Safely adds 1, even if 1000 threads hit it at once
            totalViews.incrementAndGet();
        }
    }

    // Rate limiter design
    public class UserRequestTracker {
        /*
         * 
         * public void recordRequest(String userId) {
         * private ConcurrentMap<String, AtomicInteger> user_req = new
         * ConcurrentHashMap<>();
         * AtomicInteger curr_req = user_req.getOrDefault(userId, new AtomicInteger(0));
         * 
         * user_req.put(userId, new AtomicInteger(curr_req.incrementAndGet()));
         * }
         * 
         * The above operation is not atomic, if 2 threads receive a request for a new
         * userId at exact same time, both call getOrDefault and both get that user is
         * not in the map yet, as they received at exact same time both of them dont see
         * this user in the map, now both threads add userId:1 entry to map, one entry
         * is removed due to duplicacy, and map only has userId:1 instead of expected
         * userId:2, so we want to make the above operation atomic. The check(user is
         * map) and the act(put them in if they are not) must happen atomically, for
         * this ConcurrentHashmap provided a method called computeIfAbsent(), it first
         * checks if the key exists, if it doesnt, it automatically creates a new
         * AtomicInteger and puts in the map, it returns the AtomicInteger, either the
         * existing one in the map or the newly added 0, and then safely increments it.
         */
        private final ConcurrentMap<String, AtomicInteger> user_req = new ConcurrentHashMap<>();

        public void recordRequest(String userId) {
            user_req.computeIfAbsent(userId, k -> new AtomicInteger(0)).incrementAndGet();
        }
    }

}