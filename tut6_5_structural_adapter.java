public class tut6_5_structural_adapter {
    /*
     * ADAPTER PATTERN - a structural design pattern
     * 
     * It deals with the problem of Incompatible Interfaces - You are building an
     * application that expects objects to follow a specific interface. Suddenly,
     * your company acquires a third-party library or an old legacy system. The new
     * library does exactly what you need, but its method names and data types are
     * completely different from what your system expects. You cannot change the
     * third-party code. Just like a physical travel adapter lets you plug a US
     * laptop into a UK wall outlet, the Adapter Pattern acts as a middleman. It
     * implements your interface, but secretly translates the calls and forwards
     * them to the legacy object.
     * 
     * Syntax & rules :
     * 1. Target interface : the interface client code understands
     * 2. Adaptee : The incompatible legacy/third-party class
     * 3. Adapter : A class that implements target interface, holds an instance of
     * Adaptee and translate the method calls
     * 
     * Used in system integration:
     * 1. You built your e-commerce app to use a StripePayment interface. The CEO
     * says, "We are switching to Square." You write a SquareAdapter implements
     * StripePayment so you don't have to rewrite your entire checkout logic.
     * 
     * 2. You are writing a game and want to swap out the 3D rendering engine (e.g.,
     * from Unity to Unreal). Adapters hide the engine-specific code from your core
     * game logic.
     */

    // 1. the target interface, what our modern system expects
    public interface ModernJSONAnalytics {
        void analyzeData(String jsonString);
    }

    // 2. The adaptee ( a legacy/third-party lib that we cant modify)
    public class LegacyXMLAnalytics {
        public void processXML(String xmlData) {
            System.out.println("Processing XML data: " + xmlData);
        }
    }

    // 3. The adapter(bridge)
    public class AnalyticsAdapter implements ModernJSONAnalytics {
        private LegacyXMLAnalytics legacySystem;

        public AnalyticsAdapter(LegacyXMLAnalytics legacySystem) {
            this.legacySystem = legacySystem;
        }

        @Override
        public void analyzeData(String jsonString) {
            System.out.println("Adapter converting JSON to XML...");
            String convertedXML = "<data>" + jsonString + "</data>"; // Fake conversion logic

            // Forward the translated data to the legacy system!
            legacySystem.processXML(convertedXML);
        }
    }

    // THE CLIENT CODE
    public class App {
        public static void main(String[] args) {
            // our app only speaks JSON
            String myData = "{\"sales\":100}";

            // we use the adapter to bridge the gap
            tut6_5_structural_adapter outer = new tut6_5_structural_adapter();
            LegacyXMLAnalytics oldSystem = outer.new LegacyXMLAnalytics();
            ModernJSONAnalytics adapter = outer.new AnalyticsAdapter(oldSystem);

            adapter.analyzeData(myData);
        }
    }

    // The Audio Player adapter

    // 1. target interface
    public interface AudioPlayer {
        void playAudio(String fileName); // Only plays .mp3 files
    }

    // 2. adaptee
    public class AdvancedVideoPlayer {
        public void playMp4(String fileName) {
            System.out.println("Playing video file: " + fileName);
        }
    }

    // 3. adapter
    public class AudioToVideoAdapter implements AudioPlayer {
        private AdvancedVideoPlayer legacySystem;

        public AudioToVideoAdapter(AdvancedVideoPlayer legacySystem) {
            this.legacySystem = legacySystem;
        }

        @Override
        public void playAudio(String filename) {
            if (filename.endsWith(".mp3")) {
                // Reassign the variable to point to the newly created String!
                filename = filename.replace(".mp3", ".mp4");
                legacySystem.playMp4(filename);
            }
        }
    }

    // CLIENT CODE
    public class App2 {
        public static void main(String[] args) {
            String file = "java.mp3";

            tut6_5_structural_adapter outer = new tut6_5_structural_adapter();
            AdvancedVideoPlayer oldSystem = outer.new AdvancedVideoPlayer();
            AudioPlayer adapter = outer.new AudioToVideoAdapter(oldSystem);

            adapter.playAudio(file);
        }
    }
}