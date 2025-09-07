package rimon.MCSPrices.listeners;

import rimon.MCSPrices.commands.Prices;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;

public class PricesGUIListener implements Listener {

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getView().getTitle().equals(Prices.GUI_TITLE)) {
            event.setCancelled(true);
        }
    }
}

