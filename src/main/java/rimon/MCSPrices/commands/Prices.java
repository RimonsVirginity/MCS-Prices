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

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Prices implements CommandExecutor {

    private final MCSPrices plugin;
    public static final String GUI_TITLE = ChatColor.DARK_AQUA + "Sell Prices";

    public Prices(MCSPrices plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("This command can only be used by players.");
            return true;
        }

        Player player = (Player) sender;
        openPricesGUI(player);
        return true;
    }

    private void openPricesGUI(Player player) {
        Inventory gui = Bukkit.createInventory(null, 54, GUI_TITLE);
        DecimalFormat formatter = new DecimalFormat("#,###.00");

        Map<Material, Double> sortedPrices = plugin.getPrices().entrySet()
                .stream()
                .sorted(Map.Entry.comparingByKey(Comparator.comparing(Enum::name)))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (e1, e2) -> e1, LinkedHashMap::new));

        for (Map.Entry<Material, Double> entry : sortedPrices.entrySet()) {
            Material material = entry.getKey();
            double pricePerOne = entry.getValue();
            double pricePerStack = pricePerOne * material.getMaxStackSize();

            ItemStack item = new ItemStack(material);
            ItemMeta meta = item.getItemMeta();

            if (meta != null) {
                meta.setDisplayName(ChatColor.YELLOW + formatMaterialName(material));
                List<String> lore = new ArrayList<>();
                lore.add(ChatColor.GRAY + "--------------------");
                lore.add(ChatColor.GREEN + "Price (1): " + ChatColor.WHITE + "$" + formatter.format(pricePerOne));
                lore.add(ChatColor.GREEN + "Price (" + material.getMaxStackSize() + "): " + ChatColor.WHITE + "$" + formatter.format(pricePerStack));
                lore.add(ChatColor.GRAY + "--------------------");
                meta.setLore(lore);
                item.setItemMeta(meta);
            }
            gui.addItem(item);
        }

        player.openInventory(gui);
    }

    private String formatMaterialName(Material material) {
        String name = material.name().replace('_', ' ');
        String[] words = name.toLowerCase().split(" ");
        StringBuilder formattedName = new StringBuilder();
        for (String word : words) {
            formattedName.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1)).append(" ");
        }
        return formattedName.toString().trim();
    }
}