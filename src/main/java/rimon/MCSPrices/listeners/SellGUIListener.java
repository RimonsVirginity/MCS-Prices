package rimon.MCSPrices.listeners;

import rimon.MCSPrices.MCSPrices;
import rimon.MCSPrices.commands.Sell;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Map;

public class SellGUIListener implements Listener {

    private final MCSPrices plugin;

    public SellGUIListener(MCSPrices plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!event.getView().getTitle().equals(Sell.GUI_TITLE)) {
            return;
        }

        if (event.getAction() != InventoryAction.NOTHING) {
            new BukkitRunnable() {
                @Override
                public void run() {
                    if (event.getWhoClicked().getOpenInventory().getTitle().equals(Sell.GUI_TITLE)) {
                        Sell.updateSellButton(event.getView().getTopInventory());
                    }
                }
            }.runTaskLater(plugin, 1L);
        }

        if (event.getClickedInventory() == event.getView().getTopInventory() && event.getSlot() >= 45) {
            event.setCancelled(true);
            if (event.getSlot() == Sell.SELL_BUTTON_SLOT) {
                handleSell((Player) event.getWhoClicked(), event.getView().getTopInventory());
            }
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (!event.getView().getTitle().equals(Sell.GUI_TITLE)) {
            return;
        }

        new BukkitRunnable() {
            @Override
            public void run() {
                Sell.updateSellButton(event.getView().getTopInventory());
            }
        }.runTaskLater(plugin, 1L);
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!event.getView().getTitle().equals(Sell.GUI_TITLE)) {
            return;
        }

        Player player = (Player) event.getPlayer();
        Inventory gui = event.getInventory();
        for (int i = 0; i < 45; i++) {
            ItemStack item = gui.getItem(i);
            if (item != null) {
                Map<Integer, ItemStack> leftover = player.getInventory().addItem(item);
                leftover.values().forEach(it -> player.getWorld().dropItemNaturally(player.getLocation(), it));
            }
        }
    }

    private void handleSell(Player player, Inventory gui) {
        Economy economy = plugin.getEconomy();
        Map<Material, Double> prices = plugin.getPrices();
        double totalValue = 0;
        int itemsSoldCount = 0;
        boolean hadUnsellable = false;

        for (int i = 0; i < 45; i++) {
            ItemStack item = gui.getItem(i);
            if (item == null || item.getType() == Material.AIR) continue;

            if (prices.containsKey(item.getType())) {
                totalValue += prices.get(item.getType()) * item.getAmount();
                itemsSoldCount += item.getAmount();
                gui.clear(i);
            } else {
                hadUnsellable = true;
            }
        }

        if (totalValue > 0) {
            economy.depositPlayer(player, totalValue);
            player.sendMessage(ChatColor.GREEN + "You sold " + itemsSoldCount + " items for " + ChatColor.GOLD + "$" + String.format("%,.2f", totalValue) + ChatColor.GREEN + "!");
        }

        player.closeInventory();

        if (hadUnsellable) {
            player.sendMessage(ChatColor.RED + "Some items were not sellable and have been returned to you.");
        } else if (totalValue == 0) {
            player.sendMessage(ChatColor.YELLOW + "You didn't place any sellable items in the window.");
        }
    }
}
