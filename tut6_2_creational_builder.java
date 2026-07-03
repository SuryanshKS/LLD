public class tut6_2_creational_builder {
    /*
     * BUILDER PATTERN - creational design patter
     * 
     * To deal with the problem of Telescoping Constructors, in cases where we have
     * entities with 10+ attributes, some are required but most are optional, if we
     * use the standard constructors, we end up with a Telescoping constructor
     * anti-pattern like:
     * // Which one is the height, weight, and age?!
     * User u = new User("Suryansh", "s@test.com", null, 25, 180, 75, true, false);
     * 
     * The Builder pattern separates the construction of a complex object from its
     * representation, allows creation of an object step-by-step using a fluent and
     * highly readable interface(method chaining).
     * 
     * Syntax & rules :
     * 1. Make the outer class constructor private, so users must use the Builder.
     * 2. Create a public static class Builder inside the main clas.
     * 3. The Builder has methods for each attribute that set the value and then
     * 'return this;', 'this' allows chaining.
     * 4. The Builder has a final build() method that actually creates and returns
     * the outer class.
     * 
     * This pattern is constantly used when:
     * 1. Designing HttpRequest objects(setting headers, URLs and payloads)
     * 2. Order creations in Ecom(adding items, shipping addresses, promo codes)
     * 3. Configuration objects (like a  KafkaProducerConfig)
     */

    public class User {
        // 1. all fields are private, and often final for immutability
        private final String name;// required
        private final String email;// required
        private final int age;// optional
        private final String phone;// optional

        // 2. private constructor that takes the Builder
        private User(UserBuilder builder) {
            this.name = builder.name;
            this.email = builder.email;
            this.age = builder.age;
            this.phone = builder.phone;
        }

        // 3. the Static Builder class
        public static class UserBuilder {
            private String name;
            private String email;
            private int age = 0;// default value for optional
            private String phone = "";// default value for optional

            // required fields usually go in the Builder's constructor
            public UserBuilder(String name, String email) {
                this.name = name;
                this.email = email;
            }

            // setter methods that return 'this' for chaining
            public UserBuilder age(int age) {
                this.age = age;
                return this;
            }

            public UserBuilder phone(String phone) {
                this.phone = phone;
                return this;
            }

            // the final build step
            public User build() {
                tut6_2_creational_builder outer = new tut6_2_creational_builder();
                return outer.new User(this);
            }
        }
    }

    //CLIENT CODE
    public class App{
        public static void main(String[]args){
            //highly readable and self documenting code
            User admin = new User.UserBuilder("Admin", "admin@sys.com")
                            .age(30)
                            .phone("555-123")
                            .build();
        }
    }



    //Backend for Domino's Pizza

    public class Pizza{
        //1. private and final fields
        private final String size;//reqd
        private final String crust;//reqd
        private final boolean extraCheese;//optional
        private final boolean pepperoni;//optional

        //2. private constructor
        private Pizza(PizzaBuilder builder){
            this.size = builder.size;
            this.crust = builder.crust;
            this.extraCheese = builder.extraCheese;
            this.pepperoni = builder.pepperoni;
        }


        //3. public static Builder
        public static class PizzaBuilder{
            private String size;
            private String crust;
            private boolean extraCheese = false; 
            private boolean pepperoni = false; 

            public PizzaBuilder(String size, String crust){
                this.size = size;
                this.crust = crust;
            }

            public PizzaBuilder extraCheese(boolean extraCheese){
                this.extraCheese = extraCheese;
                return this;
            }

            public PizzaBuilder pepperoni(boolean pepperoni){
                this.pepperoni = pepperoni;
                return this;
            }

            //final build
            public Pizza build(){
                tut6_2_creational_builder outer = new tut6_2_creational_builder();
                return outer.new Pizza(this);
            }
        }
    }

    public class PizzaOrder{
        public static void main(String[]args){
            Pizza pizza = new Pizza.PizzaBuilder("Large", "Stuffed")
                          .pepperoni(true)
                          .build();
        }
    }

}
