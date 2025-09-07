package rimon.MCSPrices.commands;

import rimon.MCSPrices.MCSPrices;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.Map;

public class SellAll implements CommandExecutor {

    private final MCSPrices plugin;

    public SellAll(MCSPrices plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("This command can only be used by players.");
            return true;
        }

        Player player = (Player) sender;
        Economy economy = plugin.getEconomy();
        Map<Material, Double> prices = plugin.getPrices();
        PlayerInventory inventory = player.getInventory();
        double totalValue = 0;
        int itemsSoldCount = 0;

        ItemStack[] contents = inventory.getContents();

        for (int i = 0; i < contents.length; i++) {
            ItemStack item = contents[i];

            if (item == null || item.getType() == Material.AIR || i >= 36) {
                continue;
            }

            if (prices.containsKey(item.getType())) {
                double price = prices.get(item.getType());
                totalValue += price * item.getAmount();
                itemsSoldCount += item.getAmount();
                inventory.clear(i);
            }
        }

        if (totalValue > 0) {
            economy.depositPlayer(player, totalValue);
            player.sendMessage(ChatColor.GREEN + "You sold " + itemsSoldCount + " items for a total of " + ChatColor.GOLD + "$" + String.format("%,.2f", totalValue) + ChatColor.GREEN + "!");
        } else {
            player.sendMessage(ChatColor.YELLOW + "You don't have any sellable items in your inventory.");
        }

        return true;
    }
}
