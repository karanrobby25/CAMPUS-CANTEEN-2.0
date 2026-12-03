/** Parent class. Encapsulation: data is private and read through getters. */
public class MenuItem {
    private String name;
    private double price;
    private String emoji;      // picture shown when no photo is available

    public MenuItem(String name, double price, String emoji) {
        this.name = name;
        this.price = price;
        this.emoji = emoji;
    }

    public String getName()  { return name; }
    public double getPrice() { return price; }
    public String getEmoji() { return emoji; }

    // Photo file name: "Veg Burger" becomes "veg-burger"
    public String getSlug() {
        return name.toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
    }

    // Overridden in the child classes
    public String getType()  { return "Item"; }
}
