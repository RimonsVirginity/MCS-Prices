package rimon.MCSPrices.commands;

import rimon.MCSPrices.MCSPrices;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Sell implements CommandExecutor {

    private final MCSPrices plugin;
    public static final String GUI_TITLE = ChatColor.DARK_GREEN + "Sell Your Items";
    public static final int SELL_BUTTON_SLOT = 49;

    public Sell(MCSPrices plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("This command can only be used by players.");
            return true;
        }

        Player player = (Player) sender;
        openSellGUI(player);
        return true;
    }

    private void openSellGUI(Player player) {
        Inventory gui = Bukkit.createInventory(null, 54, GUI_TITLE);

        ItemStack filler = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta fillerMeta = filler.getItemMeta();
        if (fillerMeta != null) {
            fillerMeta.setDisplayName(" ");
            filler.setItemMeta(fillerMeta);
        }

        for (int i = 45; i < 54; i++) {
            if (i != SELL_BUTTON_SLOT) {
                gui.setItem(i, filler);
            }
        }

        updateSellButton(gui);
        player.openInventory(gui);
    }

    public static void updateSellButton(Inventory inventory) {
        double totalValue = 0;
        Map<Material, Double> prices = MCSPrices.getInstance().getPrices();

        for (int i = 0; i < 45; i++) {
            ItemStack item = inventory.getItem(i);
            if (item != null && prices.containsKey(item.getType())) {
                totalValue += prices.get(item.getType()) * item.getAmount();
            }
        }

        ItemStack sellButton = new ItemStack(totalValue > 0 ? Material.LIME_DYE : Material.GRAY_DYE);
        ItemMeta meta = sellButton.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.GREEN + "" + ChatColor.BOLD + "SELL ITEMS");
            List<String> lore = new ArrayList<>();
            lore.add(ChatColor.GRAY + "Click to sell all sellable");
            lore.add(ChatColor.GRAY + "items in this window.");
            lore.add(" ");
            lore.add(ChatColor.YELLOW + "Total Value: " + ChatColor.WHITE + "$" + String.format("%,.2f", totalValue));
            meta.setLore(lore);
            sellButton.setItemMeta(meta);
        }

        inventory.setItem(SELL_BUTTON_SLOT, sellButton);
    }
}
