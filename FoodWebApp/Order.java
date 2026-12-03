import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

/** One customer's cart. Calculates the bill and saves the order to orders.txt. */
public class Order {
    private static final double GST_RATE = 0.05;   // 5% GST

    // ArrayLists store the ordered items and their quantities
    private ArrayList<MenuItem> items = new ArrayList<>();
    private ArrayList<Integer> qty = new ArrayList<>();
    private String payment = "";      // Cash or UPI

    public void addItem(MenuItem m, int q) {
        int i = items.indexOf(m);
        if (i >= 0) qty.set(i, qty.get(i) + q);
        else { items.add(m); qty.add(q); }
    }

    // Change the quantity of line i by d (+1 or -1). Quantity 0 removes the line.
    public void change(int i, int d) {
        if (i < 0 || i >= items.size()) return;
        int n = qty.get(i) + d;
        if (n <= 0) { items.remove(i); qty.remove(i); }
        else qty.set(i, n);
    }

    public void clear()            { items.clear(); qty.clear(); payment = ""; }
    public void setPayment(String p) { payment = p; }
    public boolean isEmpty()       { return items.isEmpty(); }
    public int size()              { return items.size(); }
    public MenuItem getItem(int i) { return items.get(i); }
    public int getQty(int i)       { return qty.get(i); }

    public int count() {
        int c = 0;
        for (int q : qty) c += q;
        return c;
    }

    public double getSubtotal() {
        double s = 0;
        for (int i = 0; i < items.size(); i++) s += items.get(i).getPrice() * qty.get(i);
        return s;
    }
    public double getGst()   { return getSubtotal() * GST_RATE; }
    public double getTotal() { return getSubtotal() + getGst(); }

    // Order details as text (used for the file and for the My Orders page)
    public String toText(int no) {
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"));
        StringBuilder sb = new StringBuilder("Order No: " + no + "   Date: " + time + "\n");
        for (int i = 0; i < items.size(); i++) {
            sb.append("  " + items.get(i).getName() + " x" + qty.get(i) + " = Rs."
                    + String.format("%.2f", items.get(i).getPrice() * qty.get(i)) + "\n");
        }
        sb.append("  Subtotal: Rs." + String.format("%.2f", getSubtotal()) + "\n");
        sb.append("  GST (5%): Rs." + String.format("%.2f", getGst()) + "\n");
        sb.append("  Total: Rs." + String.format("%.2f", getTotal()) + "\n  Payment: " + payment);
        return sb.toString();
    }

    // File handling: FileWriter with "true" adds each order at the end of orders.txt
    public void saveToFile(int no) throws IOException {
        try (FileWriter w = new FileWriter("orders.txt", true)) {
            w.write(toText(no) + "\n--------------------------------\n");
        }
    }
}
