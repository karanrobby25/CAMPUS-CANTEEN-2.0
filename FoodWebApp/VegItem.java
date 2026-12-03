/** Child class (Inheritance). Overrides getType() (Polymorphism). */
public class VegItem extends MenuItem {
    public VegItem(String name, double price, String emoji) { super(name, price, emoji); }
    public VegItem(String name, double price) { this(name, price, "&#129367;"); }

    @Override
    public String getType() { return "Veg"; }
}
