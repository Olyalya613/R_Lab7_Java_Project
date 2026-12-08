import java.util.*;
import java.text.*;

/** Containing items and calculating price. */
public class ShoppingCart{

    public static enum ItemType { NEW, REGULAR, SECOND_FREE, SALE };
    /**
     * Container for added items
     */
    private List<Item> items = new ArrayList<Item>();

    /**
      * Tests all class methods.
      */
    public static void main(String[] args) {
         // TODO: add tests here
         ShoppingCart cart = new ShoppingCart();
         cart.addItem("Apple", 0.99, 5, ItemType.NEW);
         cart.addItem("Banana", 20.00, 4, ItemType.SECOND_FREE);
         cart.addItem("A long piece of toilet paper", 17.20, 1, ItemType.SALE);
         cart.addItem("Nails", 2.00, 500, ItemType.REGULAR);
         System.out.println(cart.formatTicket());
    }

    /** Adds new item.
     * @param title item title 1 to 32 symbols
     * @param price item ptice in USD, > 0
     * @param quantity item quantity, from 1
     * @param type item type
     *
     * @throws IllegalArgumentException if some value is wrong
    */
    public void addItem(String title, double price, int quantity, ItemType type) {
        addItem(new AddItemRequest(title, price, quantity, type));
    }

    public void addItem(AddItemRequest request) {
        String title = request.title();
        double price = request.price();
        int quantity = request.quantity();
        ItemType type = request.type();

        if (title == null || title.length() == 0 || title.length() > 32)
            throw new IllegalArgumentException("Illegal title");
        if (price < 0.01)
            throw new IllegalArgumentException("Illegal price");
        if (quantity <= 0)
            throw new IllegalArgumentException("Illegal quantity");





       Item item = new Item(title, price, quantity, type);
       items.add(item);
   
    }

   /**
    * Formats shopping price.
    * @return string as lines, separated with \n,
    *    first line: # Item    Price Quan. Discount Total
    *    second line: ---------------------------------------
    *    next lines: NN Title     $PP.PP Q     DD% $TT.TT
    *            1 Some title     $.30    2    -    $.60
    *            2 Some very long $100.00 1    50% $50.00
    *            ...
    *            31 Item 42       $999.00 1000 -    $999000.00
    *    end line: -------------------------------------------
    *    last line: 31                              $999050.60
    * if no items in cart returns "No items." string.
    */
   public String formatTicket() {
        if (items.size() == 0) return "No items.";
        double total = calculateItemsParameters();
        List<String[]> lines = convertItemsToTableLines();
        String[] footer = {String.valueOf(items.size()), "", "", "", "", MONEY.format(total)};
        return TicketFormatter.format(lines, footer);
    }

    private double calculateItemsParameters() {
        double total = 0.00;
        for (Item item : items) {
            item.calculateParameters();
            total += item.getTotal();
        }
        return total;
    }

    private List<String[]> convertItemsToTableLines() {
        List<String[]> lines = new ArrayList<>();
        int index = 0;
        for (Item item : items) {
            lines.add(new String[]{String.valueOf(++index), item.getTitle(),
                MONEY.format(item.getPrice()), String.valueOf(item.getQuantity()),
                item.getDiscount() == 0 ? "-" : item.getDiscount() + "%",
                MONEY.format(item.getTotal())});
        }
        return lines;
    }

    

   // --- private section -----------------------------------------------------
   private static final NumberFormat MONEY;
   static {
       DecimalFormatSymbols symbols = new DecimalFormatSymbols();
       symbols.setDecimalSeparator('.');
       MONEY = new DecimalFormat("$#.00", symbols);

   }

   /** Appends to sb formatted value.
     * Trims string if its length > width.
     * @param align -1 for align left, 0 for center and +1 for align right.
     */
   

   /**
    * Calculates item's discount.
    * For NEW item discount is 0%;
    * For SECOND_FREE item discount is 50% if quantity > 1
    * For SALE item discount is 70%
    * For each full 10 not NEW items item gets additional 1% discount,
    * but not more than 80% total
    */
   public static int calculateDiscount(ItemType type, int quantity){
       int discount = 0;
       switch (type) {
           case NEW:
               return 0;
           case REGULAR:
               discount = 0;
               break;
           case SECOND_FREE:
               if (quantity > 1)
                   discount = 50;




                break;
            case SALE:
                discount = 70;
                break;
        }
        if (discount < 80) {
            discount += quantity / 10;
            if (discount > 80)
                discount = 80;
        }
        return discount;
    }

    /** item info */
    private static class Item {
        private String title;
        private double price;
        private int quantity;
        private ItemType type;
        private int discount;
        private double total;

        Item(String title, double price, int quantity, ItemType type) {
            this.title = title;
            this.price = price;
            this.quantity = quantity;
            this.type = type;
        }

        String getTitle() { return title; }
        double getPrice() { return price; }
        int getQuantity() { return quantity; }
        ItemType getType() { return type; }
        int getDiscount() { return discount; }
        double getTotal() { return total; }

        void calculateParameters() {
            discount = calculateDiscount(getType(), getQuantity());
            total = getPrice() * getQuantity() * (100.00 - getDiscount()) / 100.00;
        }
    }

    

    

    

    public static void appendFormatted(StringBuilder sb, String value, int align, int width) {
        TicketFormatter.appendFormatted(sb, value, align, width);
    }
}
