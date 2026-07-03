
/* JAVA COLLECTIONS */
import java.util.List;
import java.util.ArrayList;
import java.util.Set;
import java.util.HashSet;
import java.util.Map;
import java.util.HashMap;
import java.util.Queue;
import java.util.LinkedList;
import java.util.PriorityQueue;
import java.util.Comparator;

public class tut2 {
    public class CollectionDemo {
        public void demonstrate() {
            // We should always use the Interface type for variable declarations, and the
            // Concrete Class for instantiation. This allows us to easily switch out the
            // implementation if needed, without changing the rest of our code.
            // GOOD: Variable is the Interface, Object is the Concrete Class
            List<String> logs = new ArrayList<>();
            Set<String> uniqueEmails = new HashSet<>();// hashset contains in random orders, provides O(1) for add,
                                                       // remove, contains operations

            // TreeSet is a sorted set, it provides O(log n) for add, remove, contains
            // operations, but it maintains the order of elements implemented using a red
            // black tree

            // BAD: Tightly coupled to ArrayList
            // ArrayList<String> badLogs = new ArrayList<>();

            uniqueEmails.add("test@test.com");
            uniqueEmails.add("test@test.com"); // Will be silently ignored
        }
    }

    // LobbyTracker class for real-time tracking of player counts in game lobbies
    public class LobbyTracker {
        private Set<String> idsInLobby;

        public LobbyTracker() {
            idsInLobby = new HashSet<>();
        }

        public boolean joinLobby(String userId) {
            if (idsInLobby.contains(userId)) {
                return false; // User already in lobby
            }
            idsInLobby.add(userId);
            return true; // Successfully joined
        }

        /*
         * public boolean joinLobby(String userId) {
         * return idsInLobby.add(userId);
         * }
         * .add() automatically returns false if the element was already present, so we
         * can simplify
         */

        public int getPlayerCount() {
            return idsInLobby.size();
        }
    }

    /*
     * MAPS
     * 
     * 1. HashMap: Fast and unordered, provides O(1) for get and put operations. Use
     * when you don't care about order and need fast access. If collisions occur,
     * java creates a linked list at that bucket, and if the linked list exceeds a
     * certain threshold (usually 8+ elements in java 8 and above), it converts the
     * linked list to a balanced tree (like a red-black tree) to maintain O(log n)
     * performance instead of O(n).
     * 
     * 2. LinkedHashMap: Maintains insertion order, provides O(1) for get and put
     * operations. Use when you need to maintain the order of entries.
     *** If configured correctly, it can also maintain access order, which is useful
     * for implementing LRU caches. When access order is enabled, the most recently
     * accessed entry is moved to the end of the list, allowing you to easily
     * identify and remove the least recently used entries.
     * 
     * 3. TreeMap: keep the keys sorted, provides O(log n) for get and put
     * operations. Use when you need sorted keys or range queries. Implemented as a
     * Red-Black Tree, which is a self-balancing binary search tree that maintains
     * sorted order and provides efficient operations.
     */

    public class InventoryMap {
        public static void main(String[] args) {
            Map<String, Integer> productStock = new HashMap<>();

            // add items
            productStock.put("Laptop", 50);
            productStock.put("Phone", 100);

            // update stock
            productStock.put("Laptop", 45); // update stock for laptop

            // Safe retrieval - returns null if key doesn't exist
            Integer stock = productStock.get("Keyboard");

            // int is a primitive data type with default value of 0, while Integer is a
            // wrapper class that can be null. But java performs autoboxing and unboxing
            // automatically, autoboxing automatically converts int to Integer reference and
            // unboxing converts Integer reference back to int when needed

            // provide default value if key doesn't exist
            int safeStock = productStock.getOrDefault("Keyboard", 0);
        }
    }

    // making a VotingCounter class
    public class VotingCounter {
        private Map<String, Integer> votes;

        public VotingCounter() {
            votes = new HashMap<>();
        }

        public void castVote(String candidate) {
            votes.put(candidate, votes.getOrDefault(candidate, 0) + 1);
        }

        public int getVotes(String candidate) {
            return votes.getOrDefault(candidate, 0);
        }
    }

    /*
     * Queue and Priority queue
     * 
     * 1. Queue (FIFO) - implemented as LinkedList in Java, provides O(1) for add
     * and remove operations, elements are processed in order of arrival.
     * 
     * 2. PriorityQueue - elements are ordered based on their natural ordering or a
     * provided Comparator, provides O(log n) for add and remove operations, use
     * when you need to process elements based on priority rather than arrival
     * order. Implemented as a binary heap array , O(1) to peek at top element, by
     * default a minheap as compared to a maxheap in C++.
     *** 
     * ALWAYS use safe methods that return null or false instead of throwing
     * exceptions when dealing with collections, to avoid crashes and handle edge
     * cases gracefully. For example, use getOrDefault() for maps, in queue there
     * are 3 primary fxns -
     * -> offer(item) - adds an element to the queue, returns true if successful,
     * false if the queue is full (for bounded queues).
     * -> poll() - retrieves and removes the head of the queue, returns null if the
     * queue is empty.
     * -> peek() - retrieves but does not remove the head of the queue, returns null
     * if the queue is empty.
     */
    public class QueueDemo {
        public void demo() {
            // standard FIFO queue
            Queue<String> messageQueue = new LinkedList<>();
            messageQueue.offer("m1");
            messageQueue.offer("m2");
            System.out.println(messageQueue.poll());// prints m1

            // priority queue
            Queue<Integer> tasksRank = new PriorityQueue<>();
            tasksRank.offer(3);
            tasksRank.offer(5);
            tasksRank.offer(1);

            // It will poll the SMALLEST number first
            System.out.println(tasksRank.poll()); // Prints 1
        }
    }

    // VIP call centre, each customer has a priority 1 highest, 3 lowest, we have to
    // hold the incoming calls
    public class CallCentre {
        private Queue<Integer> callQueue;

        public CallCentre() {
            callQueue = new PriorityQueue<>();
        }

        public void receiveCall(int vipTier) {
            callQueue.offer(vipTier);
        }

        public int answerNextCall() {
            return callQueue.isEmpty() ? 0 : callQueue.poll(); // returns the VIP tier of the next call to answer, null
                                                               // if no calls
        }
    }

    // Instead of just integers we might have a complex call structure, so how do we
    // define priority of each call, we have 2 ways

    // 1. Comparable - we modify the class itself to define the default way of
    // getting sorted, implementing the
    // Comparable<T>interface and overriding the compareTo() method to define the
    // natural ordering of the objects. This is useful when there is a single,
    // natural way to order the objects. Returns a negative integer, zero, or a
    // positive integer as this object is less than, equal to, or greater than the
    // specified object.

    public class Call implements Comparable<Call> {
        private int vipTier;

        public Call(int vipTier) {
            this.vipTier = vipTier;
        }

        public int getWaitTime() {
            return 0; // placeholder
        }

        @Override
        public int compareTo(Call other) {
            // if this.vipTier is less than other.vipTier, return a negative number, meaning
            // this call has higher priority than other
            return this.vipTier - other.vipTier;
        }
    }

    // 2. Comparator - we create a separate class that implements the Comparator<T>
    // interface and overrides the compare() method to define a custom ordering.
    // This is useful when there are multiple ways to order the objects or when you
    // don't want to modify the class itself. Returns a negative integer, zero, or a
    // positive integer as the first argument is less than, equal to, or greater
    // than the second. Implements Comparator<T> interface and overrides the
    // compare() method to define a custom ordering. This is useful when there are
    // multiple ways to order the objects or when you don't want to modify the class
    // itself.

    // we want to sort calls by longest wait times (maxheap based on time)
    public class WaitTimeComparator implements Comparator<Call> {
        @Override
        public int compare(Call c1, Call c2) {
            return c2.getWaitTime() - c1.getWaitTime(); // sort in descending order of wait time, so that the call with
                                                        // the longest wait time is at the head of the queue
        }
    }

    PriorityQueue<Call> queue = new PriorityQueue<>(new WaitTimeComparator());

    // Building a Leaderboard class, already given a Player class
    public class Player {
        public String name;
        public int score;

        public Player(String name, int score) {
            this.name = name;
            this.score = score;
        }
    }

    public class PlayerComp implements Comparator<Player>{
        @Override
        public int compare(Player p1,Player p2){
            // return p2.score - p1.score;//sort in descending order, but this is not safe as it can cause integer overflow if scores are large, so we use Integer.compare
            return Integer.compare(p2.score,p1.score);
        }
    }

}