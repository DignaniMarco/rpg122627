package it.unicam.cs.mpgc.rpg122627.model.item;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test di {@link Inventory}: capienza, aggiunta/rimozione, vista non modificabile.
 */
class InventoryTest {

    private Inventory inventory;

    @BeforeEach
    void setUp() {
        inventory = new Inventory(2);
    }

    @Test
    @DisplayName("Un inventario nuovo è vuoto")
    void newInventory_isEmpty() {
        assertTrue(inventory.isEmpty());
        assertFalse(inventory.isFull());
        assertEquals(0, inventory.size());
        assertEquals(2, inventory.getCapacity());
    }

    @Test
    @DisplayName("add rifiuta l'oggetto quando l'inventario è pieno")
    void add_whenFull_returnsFalse() {
        assertTrue(inventory.add(new HealingPotion("P1", 5)));
        assertTrue(inventory.add(new HealingPotion("P2", 5)));
        assertTrue(inventory.isFull());
        assertFalse(inventory.add(new HealingPotion("P3", 5)));
        assertEquals(2, inventory.size());
    }

    @Test
    @DisplayName("remove toglie l'oggetto e libera spazio")
    void remove_freesASlot() {
        Item p = new HealingPotion("P1", 5);
        inventory.add(p);
        assertTrue(inventory.remove(p));
        assertFalse(inventory.remove(p));
        assertTrue(inventory.isEmpty());
    }

    @Test
    @DisplayName("getItems restituisce una vista non modificabile")
    void getItems_isUnmodifiable() {
        inventory.add(new HealingPotion("P1", 5));
        assertThrows(UnsupportedOperationException.class,
                () -> inventory.getItems().clear());
    }

    @Test
    @DisplayName("Capienza non positiva e oggetto nullo vengono rifiutati")
    void invalidArguments_throw() {
        assertThrows(IllegalArgumentException.class, () -> new Inventory(0));
        assertThrows(NullPointerException.class, () -> inventory.add(null));
    }
}
