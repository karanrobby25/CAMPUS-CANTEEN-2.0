/** Child class (Inheritance). Overrides getType() (Polymorphism). */
public class NonVegItem extends MenuItem {
    public NonVegItem(String name, double price, String emoji) { super(name, price, emoji); }
    public NonVegItem(String name, double price) { this(name, price, "&#127830;"); }

    @Override
    public String getType() { return "Non-Veg"; }
}
