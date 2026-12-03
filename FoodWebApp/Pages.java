import java.util.ArrayList;

/** FRONTEND: builds the HTML pages (with CSS) that the browser shows. */
public class Pages {

    static final String CSS = """
        :root{--ink:#1F2933;--mute:#6B7280;--line:#E7E5DF;--bg:#FAFAF7;--pri:#1F2A44}
        *{box-sizing:border-box}
        body{margin:0;font:15px/1.6 'Segoe UI',system-ui,Arial,sans-serif;background:var(--bg);color:var(--ink)}
        header{background:#fff;border-bottom:1px solid var(--line);display:flex;justify-content:space-between;align-items:center;padding:14px 32px;flex-wrap:wrap;gap:10px}
        .brand{font:700 1.35rem Georgia,'Times New Roman',serif;color:var(--pri)}
        .brand small{display:block;font:500 .7rem 'Segoe UI',sans-serif;color:var(--mute);letter-spacing:1.5px;text-transform:uppercase}
        nav a{color:var(--mute);text-decoration:none;padding:6px 2px;margin-left:24px;border-bottom:2px solid transparent}
        nav a.on,nav a:hover{color:var(--pri);border-color:var(--pri)}
        main{max-width:1040px;margin:0 auto;padding:36px 24px 56px}
        h1{font:600 2rem Georgia,'Times New Roman',serif;color:var(--pri);margin:0 0 4px}
        .sub{color:var(--mute);margin:0 0 26px}
        .msg{background:#fff;border:1px solid var(--line);border-left:3px solid var(--pri);border-radius:6px;padding:10px 16px;margin:0 0 22px}
        .tabs{border-bottom:1px solid var(--line);margin-bottom:26px}
        .tabs a{display:inline-block;color:var(--mute);text-decoration:none;margin-right:26px;padding-bottom:8px;border-bottom:2px solid transparent;margin-bottom:-1px}
        .tabs a.on{color:var(--pri);border-color:var(--pri);font-weight:600}
        .grid{display:grid;gap:22px;grid-template-columns:repeat(auto-fill,minmax(220px,1fr))}
        .card{background:#fff;border:1px solid var(--line);border-radius:10px;overflow:hidden}
        .pic{position:relative;height:150px;background:#F3F1EC;display:grid;place-items:center;font-size:58px}
        .pic img{position:absolute;inset:0;width:100%;height:100%;object-fit:cover}
        .info{padding:14px 16px}
        .info h3{margin:0;font-size:1rem;font-weight:600}
        .tag{font-size:.78rem;color:var(--mute)}
        .tag::before{content:'';display:inline-block;width:8px;height:8px;border-radius:50%;margin-right:6px;background:var(--c)}
        .Veg{--c:#15803D}.Non-Veg{--c:#B91C1C}
        .row{display:flex;justify-content:space-between;align-items:center;margin-top:12px}
        .price{font-weight:600}
        button{font:inherit;cursor:pointer}
        .btn{background:var(--pri);color:#fff;border:1px solid var(--pri);border-radius:8px;padding:7px 18px}
        .btn:hover{background:#2F3E63}
        .btn.line{background:#fff;color:var(--pri)}
        .btn.line:hover{background:var(--pri);color:#fff}
        .btn.q{padding:1px 12px}
        .btn.big{width:100%;padding:12px;margin-top:18px}
        form{display:inline;margin:0}
        table{width:100%;border-collapse:separate;border-spacing:0;background:#fff;border:1px solid var(--line);border-radius:10px;overflow:hidden}
        th{text-align:left;font-size:.75rem;font-weight:600;color:var(--mute);text-transform:uppercase;letter-spacing:1px;background:#F7F6F2}
        td,th{padding:12px 16px;border-bottom:1px solid var(--line)}
        .sum{max-width:430px;margin:24px 0 0 auto;background:#fff;border:1px solid var(--line);border-radius:10px;padding:20px 22px}
        .sum p{display:flex;justify-content:space-between;margin:4px 0}
        .sum .t{font-weight:700;font-size:1.1rem;border-top:1px solid var(--line);padding-top:10px;margin-top:8px}
        .pay h3{font:600 .75rem 'Segoe UI',sans-serif;text-transform:uppercase;letter-spacing:1px;color:var(--mute);margin:18px 0 8px}
        .pay input[type=radio]{position:absolute;opacity:0}
        .pay label{display:inline-block;border:1px solid var(--line);border-radius:8px;padding:8px 24px;margin-right:8px;cursor:pointer}
        .pay input:checked+label{border-color:var(--pri);background:var(--pri);color:#fff}
        .pay input:focus-visible+label{outline:2px solid #2E86DE;outline-offset:2px}
        .cashbox,.upibox{display:none;margin-top:12px}
        #p1:checked~.cashbox,#p2:checked~.upibox{display:block}
        .upibox input{width:100%;padding:10px 12px;border:1px solid var(--line);border-radius:8px;font:inherit}
        .note{color:var(--mute);font-size:.88rem;margin:0}
        .order{background:#fff;border:1px solid var(--line);border-radius:10px;padding:16px 20px;margin-bottom:14px;white-space:pre-line}
        .add{background:#fff;border:1px solid var(--line);border-radius:10px;padding:16px;margin-bottom:22px}
        .add input,.add select{padding:9px 12px;border:1px solid var(--line);border-radius:8px;font:inherit;margin:0 8px 8px 0;background:#fff}
        .empty{color:var(--mute)}
        footer{text-align:center;color:var(--mute);font-size:.82rem;padding:24px;border-top:1px solid var(--line)}
        """;

    static String esc(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;");
    }

    static String rs(double v) { return "&#8377;" + String.format("%.2f", v); }

    static String link(String href, String text, String active) {
        return "<a href='" + href + "'" + (href.equals(active) ? " class='on'" : "") + ">" + text + "</a>";
    }

    // Common frame: header, navigation, message, footer
    static String layout(String active, String msg, int count, String body) {
        return "<!DOCTYPE html><html lang='en'><head><meta charset='utf-8'>"
            + "<meta name='viewport' content='width=device-width,initial-scale=1'>"
            + "<title>Campus Canteen</title><style>" + CSS + "</style></head><body>"
            + "<header><div class='brand'>Campus Canteen<small>Food Ordering System</small></div><nav>"
            + link("/", "Menu", active) + link("/cart", "Cart (" + count + ")", active)
            + link("/orders", "Orders", active) + link("/admin", "Admin", active)
            + "</nav></header><main>"
            + (msg.isEmpty() ? "" : "<p class='msg'>" + esc(msg) + "</p>")
            + body + "</main><footer>HNN College of Engineering, Jayanagar, Bengaluru</footer></body></html>";
    }

    static String tab(String key, String label, String f) {
        return "<a href='/?f=" + key + "'" + (key.equals(f) ? " class='on'" : "") + ">" + label + "</a>";
    }

    // ---------- Menu page ----------
    static String menuPage(ArrayList<MenuItem> menu, String f, String msg, int count) {
        if (!f.equals("veg") && !f.equals("non")) f = "all";
        StringBuilder b = new StringBuilder("<h1>Menu</h1><p class='sub'>Freshly prepared food for students and staff.</p>"
            + "<div class='tabs'>" + tab("all", "All", f) + tab("veg", "Veg", f) + tab("non", "Non-Veg", f) + "</div><div class='grid'>");
        boolean any = false;
        for (int i = 0; i < menu.size(); i++) {
            MenuItem m = menu.get(i);
            boolean veg = m.getType().equals("Veg");
            if ((f.equals("veg") && !veg) || (f.equals("non") && veg)) continue;
            any = true;
            // The photo (images/slug.jpg) covers the emoji. If there is no photo, the emoji stays visible.
            b.append("<div class='card'><div class='pic'>" + m.getEmoji() + "<img src='/img/" + m.getSlug()
                + "' alt='" + esc(m.getName()) + "' onerror='this.remove()'></div><div class='info'><h3>" + esc(m.getName())
                + "</h3><span class='tag " + m.getType() + "'>" + m.getType() + "</span><div class='row'><span class='price'>"
                + rs(m.getPrice()) + "</span><form method='post' action='/add'><input type='hidden' name='id' value='" + i
                + "'><input type='hidden' name='f' value='" + f + "'><button class='btn line'>Add</button></form></div></div></div>");
        }
        b.append("</div>");
        if (!any) b.append("<p class='empty'>No items here yet.</p>");
        return layout("/", msg, count, b.toString());
    }

    // ---------- Cart page (with payment options) ----------
    static String cartPage(Order o, String msg) {
        StringBuilder b = new StringBuilder("<h1>Your cart</h1><p class='sub'>Review your items and choose how you would like to pay.</p>");
        if (o.isEmpty()) {
            b.append("<p class='empty'>Your cart is empty. <a href='/'>Go to the menu</a> to add items.</p>");
        } else {
            b.append("<table><tr><th>Item</th><th>Price</th><th>Quantity</th><th>Total</th></tr>");
            for (int i = 0; i < o.size(); i++) {
                MenuItem m = o.getItem(i);
                b.append("<tr><td>" + esc(m.getName()) + "</td><td>" + rs(m.getPrice()) + "</td><td>"
                    + qtyForm(i, -1, "-") + " &nbsp;" + o.getQty(i) + "&nbsp; " + qtyForm(i, 1, "+")
                    + "</td><td>" + rs(m.getPrice() * o.getQty(i)) + "</td></tr>");
            }
            b.append("</table><div class='sum'><p><span>Subtotal</span><span>" + rs(o.getSubtotal()) + "</span></p>"
                + "<p><span>GST (5%)</span><span>" + rs(o.getGst()) + "</span></p>"
                + "<p class='t'><span>Total</span><span>" + rs(o.getTotal()) + "</span></p>"
                + "<form method='post' action='/place' class='pay'><h3>Payment method</h3>"
                + "<input type='radio' name='pay' id='p1' value='cash' checked><label for='p1'>Cash</label>"
                + "<input type='radio' name='pay' id='p2' value='upi'><label for='p2'>UPI</label>"
                + "<div class='cashbox'><p class='note'>Pay in cash at the counter when you collect your order.</p></div>"
                + "<div class='upibox'><input name='upi' placeholder='Enter your UPI ID, for example name@bank'></div>"
                + "<button class='btn big'>Place order</button></form></div>");
        }
        return layout("/cart", msg, o.count(), b.toString());
    }

    static String qtyForm(int i, int d, String label) {
        return "<form method='post' action='/change'><input type='hidden' name='i' value='" + i
            + "'><input type='hidden' name='d' value='" + d + "'><button class='btn line q'>" + label + "</button></form>";
    }

    // ---------- Orders page ----------
    static String ordersPage(ArrayList<String> history, String msg, int count) {
        StringBuilder b = new StringBuilder("<h1>Orders</h1><p class='sub'>Your placed orders.</p>");
        if (history.isEmpty()) b.append("<p class='empty'>No orders placed yet.</p>");
        for (int i = history.size() - 1; i >= 0; i--) b.append("<div class='order'>" + esc(history.get(i)) + "</div>");
        return layout("/orders", msg, count, b.toString());
    }

    // ---------- Admin page ----------
    static String adminPage(ArrayList<MenuItem> menu, String msg, int count) {
        StringBuilder b = new StringBuilder("<h1>Admin</h1><p class='sub'>Add or remove items on the menu.</p><div class='add'>"
            + "<form method='post' action='/admin/add'><input name='name' maxlength='28' placeholder='Item name'>"
            + "<input name='price' placeholder='Price'><select name='type'><option value='veg'>Veg</option>"
            + "<option value='non'>Non-Veg</option></select><button class='btn'>Add item</button></form></div>");
        if (menu.isEmpty()) b.append("<p class='empty'>The menu is empty. Add an item above.</p>");
        else {
            b.append("<table><tr><th>No.</th><th>Item</th><th>Type</th><th>Price</th><th></th></tr>");
            for (int i = 0; i < menu.size(); i++) {
                MenuItem m = menu.get(i);
                b.append("<tr><td>" + (i + 1) + "</td><td>" + esc(m.getName()) + "</td><td><span class='tag " + m.getType() + "'>"
                    + m.getType() + "</span></td><td>" + rs(m.getPrice()) + "</td><td><form method='post' action='/admin/remove'>"
                    + "<input type='hidden' name='id' value='" + i + "'><button class='btn line q'>Remove</button></form></td></tr>");
            }
            b.append("</table>");
        }
        return layout("/admin", msg, count, b.toString());
    }
}
