
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class ShoppingCartTest {
    @Test void emptyCart() { assertEquals("No items.", new ShoppingCart().formatTicket()); }

    @ParameterizedTest
    @CsvSource({"NEW,1,0","NEW,10,0","NEW,20,0","SALE,1,70","SALE,9,70","SALE,10,71",
        "SALE,30,73","SALE,500,80","SECOND_FREE,1,0","SECOND_FREE,2,50",
        "SECOND_FREE,9,50","SECOND_FREE,10,51","SECOND_FREE,30,53","SECOND_FREE,500,80",
        "REGULAR,9,0","REGULAR,10,1","REGULAR,500,50","REGULAR,800,80","REGULAR,900,80"})
    void discountRules(String type,int count,int expected) {
        assertEquals(expected,ShoppingCart.calculateDiscount(ShoppingCart.ItemType.valueOf(type),count));
    }

    @Test void alignedValuesAndTrailingSpace() {
        assertAll(
            () -> assertEquals("SomeLine       ",formatted("SomeLine",-1,14)),
            () -> assertEquals("   SomeLine    ",formatted("SomeLine",0,14)),
            () -> assertEquals("      SomeLine ",formatted("SomeLine",1,14)),
            () -> assertEquals("Some ",formatted("SomeLine",0,4)),
            () -> assertEquals(" ",formatted("",0,0)),
            () -> assertEquals(" x   ",formatted("x",0,4)));
    }
    private String formatted(String value,int align,int width) {
        StringBuilder b=new StringBuilder();
        ShoppingCart.appendFormatted(b,value,align,width);
        return b.toString();
    }

    @Test void invalidTitles() {
        for(String title:new String[]{null,"","X".repeat(33)}) {
            assertEquals("Illegal title",assertThrows(IllegalArgumentException.class,
                ()->new ShoppingCart().addItem(title,1,1,ShoppingCart.ItemType.NEW)).getMessage());
        }
    }
    @ParameterizedTest @ValueSource(doubles={-1,0,0.009})
    void invalidPrices(double price) {
        assertEquals("Illegal price",assertThrows(IllegalArgumentException.class,
            ()->new ShoppingCart().addItem("X",price,1,ShoppingCart.ItemType.NEW)).getMessage());
    }
    @ParameterizedTest @ValueSource(ints={-1,0})
    void invalidQuantities(int quantity) {
        assertEquals("Illegal quantity",assertThrows(IllegalArgumentException.class,
            ()->new ShoppingCart().addItem("X",1,quantity,ShoppingCart.ItemType.NEW)).getMessage());
    }
    @Test void validBoundaries() {
        ShoppingCart c=new ShoppingCart();c.addItem("X".repeat(32),0.01,1,ShoppingCart.ItemType.NEW);
        assertTrue(c.formatTicket().contains("$.01"));
    }

    @ParameterizedTest @ValueSource(strings={"sample","rounding","long-title","non-finite"})
    void completeTicketMatchesBaseline(String name) throws Exception {
        ShoppingCart c=fixtures(name);
        String expected=Files.readString(Path.of("src/test/resources/tickets/"+name+".txt"));
        assertEquals(expected,c.formatTicket());
        assertEquals(expected,c.formatTicket());
    }

    @Test void nullTypeKeepsLegacyFailureTiming() {
        ShoppingCart c=new ShoppingCart();
        c.addItem("X",1,1,null);
        assertThrows(NullPointerException.class,c::formatTicket);
    }

    static ShoppingCart fixtures(String name) {
        ShoppingCart c=new ShoppingCart();
        switch(name) {
            case "sample":
                c.addItem("Apple",.99,5,ShoppingCart.ItemType.NEW);
                c.addItem("Banana",20,4,ShoppingCart.ItemType.SECOND_FREE);
                c.addItem("A long piece of toilet paper",17.2,1,ShoppingCart.ItemType.SALE);
                c.addItem("Nails",2,500,ShoppingCart.ItemType.REGULAR);
                break;
            case "rounding":
                c.addItem("Half",1.005,1,ShoppingCart.ItemType.NEW);
                c.addItem("Small",.01,2,ShoppingCart.ItemType.SALE);
                break;
            case "long-title":
                c.addItem("X".repeat(32),.01,1,ShoppingCart.ItemType.NEW);
                break;
            case "non-finite":
                c.addItem("NaN",Double.NaN,1,ShoppingCart.ItemType.NEW);
                c.addItem("Infinity",Double.POSITIVE_INFINITY,1,ShoppingCart.ItemType.NEW);
                break;
        }
        return c;
    }

    @Test void requestOverloadMatchesLegacyAdapter() {
        ShoppingCart oldCart = new ShoppingCart();
        ShoppingCart newCart = new ShoppingCart();
        oldCart.addItem("Apple", .99, 5, ShoppingCart.ItemType.NEW);
        newCart.addItem(new AddItemRequest("Apple", .99, 5, ShoppingCart.ItemType.NEW));
        assertEquals(oldCart.formatTicket(), newCart.formatTicket());
        assertEquals("Illegal title", assertThrows(IllegalArgumentException.class,
            () -> newCart.addItem(new AddItemRequest("", 1, 1, ShoppingCart.ItemType.NEW))).getMessage());
    }
}
