import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * BACKEND: a web server written in plain Java (no libraries needed).
 * It keeps the menu, the carts and the order history, and sends the pages from Pages.java.
 * Run this class, then open http://localhost:8080 in a browser.
 */
public class Main {
    static ArrayList<MenuItem> menu = new ArrayList<>();           // the menu
    static ArrayList<String> history = new ArrayList<>();          // placed orders
    static HashMap<String, Order> carts = new HashMap<>();         // one cart per browser
    static int orderNo = 1;

    public static void main(String[] args) throws IOException {
        menu.add(new VegItem("Veg Burger", 60, "&#127828;"));
        menu.add(new VegItem("Paneer Roll", 80, "&#127791;"));
        menu.add(new VegItem("Masala Dosa", 70, "&#129374;"));
        menu.add(new VegItem("Veg Fried Rice", 90, "&#127834;"));
        menu.add(new VegItem("Veg Pizza", 120, "&#127829;"));
        menu.add(new VegItem("French Fries", 50, "&#127839;"));
        menu.add(new VegItem("Cold Coffee", 50, "&#9749;"));
        menu.add(new NonVegItem("Chicken Burger", 100, "&#127828;"));
        menu.add(new NonVegItem("Egg Roll", 60, "&#129370;"));
        menu.add(new NonVegItem("Fried Chicken", 150, "&#127831;"));
        menu.add(new NonVegItem("Chicken Noodles", 110, "&#127836;"));
        menu.add(new NonVegItem("Chicken Biryani", 140, "&#127835;"));

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/", Main::handle);
        server.start();
        System.out.println("Food Ordering System is running. Open http://localhost:8080 in your browser.");
    }

    // Every request comes here. The method and path decide what to do.
    static synchronized void handle(HttpExchange ex) throws IOException {
        try {
            String path = ex.getRequestURI().getPath();
            if (path.startsWith("/img/")) { sendImage(ex, path.substring(5)); return; }   // food photos

            Map<String, String> p = params(ex);
            Order cart = cart(ex);
            String msg = p.getOrDefault("msg", "");
            String f = p.getOrDefault("f", "all");

            switch (ex.getRequestMethod() + " " + ex.getRequestURI().getPath()) {
                case "GET /" -> send(ex, Pages.menuPage(menu, f, msg, cart.count()));
                case "GET /cart" -> send(ex, Pages.cartPage(cart, msg));
                case "GET /orders" -> send(ex, Pages.ordersPage(history, msg, cart.count()));
                case "GET /admin" -> send(ex, Pages.adminPage(menu, msg, cart.count()));

                case "POST /add" -> {
                    int id = num(p.get("id"), -1);
                    if (id >= 0 && id < menu.size()) {
                        cart.addItem(menu.get(id), 1);
                        redirect(ex, "/?f=" + URLEncoder.encode(f, StandardCharsets.UTF_8), menu.get(id).getName() + " added to your cart.");
                    } else redirect(ex, "/", "That item is not on the menu.");
                }
                case "POST /change" -> {
                    cart.change(num(p.get("i"), -1), num(p.get("d"), 0));
                    redirect(ex, "/cart", "");
                }
                case "POST /place" -> {
                    String pay = p.getOrDefault("pay", ""), upi = p.getOrDefault("upi", "").trim();
                    if (cart.isEmpty()) {
                        redirect(ex, "/cart", "Your cart is empty. Add at least one item before placing the order.");
                    } else if (!pay.equals("cash") && !pay.equals("upi")) {
                        redirect(ex, "/cart", "Please choose a payment method.");
                    } else if (pay.equals("upi") && !upi.matches("[A-Za-z0-9._-]{2,}@[A-Za-z]{2,}")) {
                        redirect(ex, "/cart", "Please enter a valid UPI ID, for example name@bank.");
                    } else {
                        cart.setPayment(pay.equals("cash") ? "Cash (pay at the counter)" : "UPI (" + upi + ")");
                        int no = orderNo++;
                        history.add(cart.toText(no));
                        String result = "Order #" + no + " placed and saved to orders.txt.";
                        try {
                            cart.saveToFile(no);                       // file handling
                        } catch (IOException e) {
                            result = "Order #" + no + " placed, but it could not be saved to the file.";
                        }
                        cart.clear();
                        redirect(ex, "/orders", result);
                    }
                }
                case "POST /admin/add" -> {
                    try {                                              // exception handling
                        String name = p.getOrDefault("name", "").trim();
                        if (name.isEmpty()) throw new IllegalArgumentException("Item name cannot be empty.");
                        double price = Double.parseDouble(p.getOrDefault("price", "").trim());
                        if (price <= 0) throw new IllegalArgumentException("Price must be greater than 0.");
                        menu.add("veg".equals(p.get("type")) ? new VegItem(name, price) : new NonVegItem(name, price));
                        redirect(ex, "/admin", name + " added to the menu.");
                    } catch (NumberFormatException e) {
                        redirect(ex, "/admin", "Price must be a number.");
                    } catch (IllegalArgumentException e) {
                        redirect(ex, "/admin", e.getMessage());
                    }
                }
                case "POST /admin/remove" -> {
                    int id = num(p.get("id"), -1);
                    if (id >= 0 && id < menu.size()) redirect(ex, "/admin", menu.remove(id).getName() + " removed from the menu.");
                    else redirect(ex, "/admin", "Item not found.");
                }
                default -> { ex.sendResponseHeaders(404, -1); ex.close(); }
            }
        } catch (Exception e) {
            e.printStackTrace();
            ex.sendResponseHeaders(500, -1);
            ex.close();
        }
    }

    // ---------- helper methods ----------

    // Sends a food photo from the "images" folder (jpg, jpeg, png or webp). 404 if there is none.
    static void sendImage(HttpExchange ex, String name) throws IOException {
        if (name.matches("[a-z0-9-]+")) {
            for (String ext : new String[]{"jpg", "jpeg", "png", "webp"}) {
                File f = new File("images", name + "." + ext);
                if (f.isFile()) {
                    byte[] data = Files.readAllBytes(f.toPath());
                    ex.getResponseHeaders().set("Content-Type", ext.equals("png") ? "image/png" : ext.equals("webp") ? "image/webp" : "image/jpeg");
                    ex.sendResponseHeaders(200, data.length);
                    try (OutputStream out = ex.getResponseBody()) { out.write(data); }
                    return;
                }
            }
        }
        ex.sendResponseHeaders(404, -1);
        ex.close();
    }

    // Whole number from text, or a default value if the text is not a number
    static int num(String s, int def) {
        try { return Integer.parseInt(s.trim()); }
        catch (Exception e) { return def; }
    }

    // Read the form values (POST body) or the query values (GET)
    static Map<String, String> params(HttpExchange ex) throws IOException {
        String raw = ex.getRequestURI().getRawQuery();
        if (ex.getRequestMethod().equals("POST"))
            raw = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, String> m = new HashMap<>();
        if (raw == null || raw.isEmpty()) return m;
        for (String pair : raw.split("&")) {
            String[] kv = pair.split("=", 2);
            m.put(URLDecoder.decode(kv[0], StandardCharsets.UTF_8),
                  kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "");
        }
        return m;
    }

    // Each browser gets its own cart, remembered with a cookie
    static Order cart(HttpExchange ex) {
        String sid = null;
        String cookie = ex.getRequestHeaders().getFirst("Cookie");
        if (cookie != null) {
            for (String part : cookie.split(";")) {
                part = part.trim();
                if (part.startsWith("SID=")) sid = part.substring(4);
            }
        }
        if (sid == null) {
            sid = UUID.randomUUID().toString();
            ex.getResponseHeaders().add("Set-Cookie", "SID=" + sid + "; Path=/");
        }
        return carts.computeIfAbsent(sid, k -> new Order());
    }

    static void send(HttpExchange ex, String html) throws IOException {
        byte[] data = html.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
        ex.sendResponseHeaders(200, data.length);
        try (OutputStream out = ex.getResponseBody()) { out.write(data); }
    }

    static void redirect(HttpExchange ex, String path, String msg) throws IOException {
        String sep = path.contains("?") ? "&" : "?";
        ex.getResponseHeaders().set("Location", path + sep + "msg=" + URLEncoder.encode(msg, StandardCharsets.UTF_8));
        ex.sendResponseHeaders(303, -1);
        ex.close();
    }
}
