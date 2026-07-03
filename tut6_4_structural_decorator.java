public class tut6_4_structural_decorator {
    /*
     * DECORATOR PATTERN - structural design patterns, deal with how objects are
     * composed to form larger and flexible structures
     * 
     * To deal with the problem of Class Explosion, imagine we are building a Coffee
     * Shop system, we start with a Coffee class, then someone wants Milk, so we
     * create a new class CoffeeWithMilk extends Coffee, then if sugar is needed,
     * make CoffeeWithSugar, then both CoffeeWithMilkAndSugar, as more ingredients
     * are involved, we have a lot more classes, an inheritance nightmare.
     * 
     * The decorator pattern allows to attach new behaviours to objects dynamically
     * at runtime by placing them inside special wrapper objects, it uses
     * Composition instead of Inheritance
     * 
     * Syntax & rules :
     * 1. Component Interface : The base interface for both the core object and the
     * decorators
     * 
     * 2. Concrete component : the basic, unadorned object
     * 
     * 3. Abstract decorator : implements the interface and holds a reference to a
     * wrapped component
     * 
     * 4. Conctrete decorator : extend the abstract decorator to add their specific
     * feature
     * 
     * Used commonly for middlewares and filters :
     * 1. adding formatting to a text (HTML tags)
     * 2. adding compression, encryption or logging to a Data Stream (JAVA's
     * InputStream and BufferedReader are built entirely on decorator pattern)
     * 3. stacking HTTP request filters (eg- adding an Auth header, then adding a
     * Rate Limit tracker then firing the request)
     */

    // 1. Component interface
    public interface Coffee {
        String getDescription();

        double getCost();
    }

    // 2. Concrete component
    public class SimpleCoffee implements Coffee {
        public String getDescription() {
            return "Simple Coffee";
        }

        public double getCost() {
            return 2.0;
        }
    }

    // 3. Abstract decorator
    public abstract class CoffeeDecorator implements Coffee {
        protected Coffee decoratedCoffee;// the object we are wrapping

        public CoffeeDecorator(Coffee coffee) {
            this.decoratedCoffee = coffee;
        }

        public String getDescription() {
            return decoratedCoffee.getDescription();
        }

        public double getCost() {
            return decoratedCoffee.getCost();
        }
    }

    // 4. Concrete decorator

    public class MilkDecorator extends CoffeeDecorator {
        public MilkDecorator(Coffee coffee) {
            super(coffee);
        }

        @Override
        public String getDescription() {
            return super.getDescription() + ", Milk";
        }

        @Override
        public double getCost() {
            return super.getCost() + 0.50;
        }
    }

    // CLIENT CODE
    public class CoffeeShop {
        public static void main(String[] args) {
            // start with a simple coffee
            tut6_4_structural_decorator outer = new tut6_4_structural_decorator();
            Coffee myOrder = outer.new SimpleCoffee();

            // wrap it in milk dynamically
            myOrder = outer.new MilkDecorator(myOrder);

            // wrap that in another layer of Milk(double milk)
            myOrder = outer.new MilkDecorator(myOrder);

            System.out.println(myOrder.getDescription() + " $" + myOrder.getCost());
            // Output: Simple Coffee, Milk, Milk $3.0
        }
    }

    // Text Formatter

    // 1. component interface
    public interface Text {
        String getContent();
    }

    // 2. concrete component
    public class PlainText implements Text {
        String content;

        public PlainText(String content) {
            this.content = content;
        }

        public String getContent() {
            return content;
        }
    }

    // 3. abstract decorator
    public abstract class TextDecorator implements Text {
        protected Text decoratedText;

        public TextDecorator(Text text) {
            this.decoratedText = text;
        }

        public String getContent() {
            return decoratedText.getContent();
        }
    }

    // 4. concrete decorator
    public class BoldDecorator extends TextDecorator {
        public BoldDecorator(Text text) {
            super(text);
        }

        @Override
        public String getContent() {
            return "<b>" + super.getContent() + "</b>";
        }
    }

    public class ItalicDecorator extends TextDecorator {
        public ItalicDecorator(Text text) {
            super(text);
        }

        @Override
        public String getContent() {
            return "<i>" + super.getContent() + "</i>";
        }
    }

    // CLIENT
    public class TextEditor {
        public static void main(String[] args) {
            tut6_4_structural_decorator outer = new tut6_4_structural_decorator();
            Text newText = outer.new PlainText("Hello");

            newText = outer.new BoldDecorator(newText);
            newText = outer.new ItalicDecorator(newText);

            System.out.println(newText.getContent());
        }
    }

    /*
     * Decorator pattern seems very similar to what Builder pattern does. There are
     * 3 main design limitations if we were to use Builder pattern, with boolean
     * flags for bold,italics etc.
     * 
     * 1. Open/closed principle violation - Imagine you built the Text class with
     * isBold and isItalic booleans.
     * Six months later, your Product Manager says,
     * "We need to support Underline, Strikethrough, Highlight, Superscript, and Subscript."
     * If you used a Builder, you now have to open the core Text class and modify it
     * to add 5 new boolean fields, modify the constructor, and rewrite the
     * getContent() logic to check 7 different if statements. This violates OCP and
     * risks breaking existing code.
     * With a Decorator, the Text class is closed. You simply write 5 new standalone
     * classes (e.g., UnderlineDecorator). The core code is never touched.
     * 
     * 
     * 2. Order and multiplicity(The stacking problem) - Booleans are binary; they
     * are either on or off. But what if the order of operations matters?
     * 
     * Decorator allows: <b><i>Hello</i></b> OR <i><b>Hello</b></i>.
     * 
     * Decorator allows you to apply the same wrapper twice: new BorderDecorator(new
     * BorderDecorator(image)). (A double-thick border).
     * A boolean hasBorder = true or isBold = true cannot represent order or
     * multiplicity.
     * 
     * 3. Dynamic Runtime Wrapping (The biggest factor) - A Builder creates an
     * object once from scratch.
     * A Decorator allows you to take an already existing object handed to you by
     * another part of the system and modify its behavior on the fly.
     * 
     * Real-World Java Example (java.io):
     * Java's File I/O system is built entirely on the Decorator pattern.
     * Imagine you receive a raw network InputStream. You don't create it; the
     * server hands it to you.
     * At runtime, if the user turns on "Fast Mode", you wrap it in a
     * BufferedInputStream. If the file is zipped, you wrap it again in a
     * ZipInputStream. You cannot use a Builder here, because the core object is
     * already built and handed to you!
     */
}
