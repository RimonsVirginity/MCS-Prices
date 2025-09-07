package rimon.MCSPrices;

import rimon.MCSPrices.commands.Prices;
import rimon.MCSPrices.commands.Sell;
import rimon.MCSPrices.commands.SellAll;
import rimon.MCSPrices.listeners.PricesGUIListener;
import rimon.MCSPrices.listeners.SellGUIListener;

import net.milkbowl.vault.economy.Economy;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

public class MCSPrices extends JavaPlugin {

    private static MCSPrices instance;
    private static final Logger log = Logger.getLogger("Minecraft");
    private Economy econ = null;
    private final Map<Material, Double> prices = new HashMap<>();

    @Override
    public void onEnable() {
        instance = this;

        if (!setupEconomy()) {
            log.severe(String.format("[%s] - Disabled due to no Vault dependency found!", getDescription().getName()));
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        saveDefaultConfig();
        loadPrices();

        this.getCommand("prices").setExecutor(new Prices(this));
        this.getCommand("sell").setExecutor(new Sell(this));
        this.getCommand("sellall").setExecutor(new SellAll(this));

        getServer().getPluginManager().registerEvents(new PricesGUIListener(), this);
        getServer().getPluginManager().registerEvents(new SellGUIListener(this), this);

        log.info(String.format("[%s] Enabled Version %s", getDescription().getName(), getDescription().getVersion()));
    }

    @Override
    public void onDisable() {
        log.info(String.format("[%s] Disabled Version %s", getDescription().getName(), getDescription().getVersion()));
    }

    private boolean setupEconomy() {
        if (getServer().getPluginManager().getPlugin("Vault") == null) {
            return false;
        }
        RegisteredServiceProvider<Economy> rsp = getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            return false;
        }
        econ = rsp.getProvider();
        return econ != null;
    }

    private void loadPrices() {
        prices.clear();
        ConfigurationSection pricesSection = getConfig().getConfigurationSection("sell-prices");

        // --- NEW DEBUGGING CODE ---
        if (pricesSection == null) {
            log.warning("Could not find the 'sell-prices' section in config.yml! Make sure it exists and is formatted correctly.");
        } else {
            log.info("Found 'sell-prices' section. Loading items...");
            // --- END OF DEBUGGING CODE ---
            for (String key : pricesSection.getKeys(false)) {
                try {
                    Material material = Material.valueOf(key.toUpperCase());
                    double price = pricesSection.getDouble(key);
                    if (price > 0) {
                        prices.put(material, price);
                    } else {
                        getLogger().warning("Invalid price for " + key + ": " + price);
                    }
                } catch (IllegalArgumentException e) {
                    getLogger().warning("Invalid material in config.yml: " + key);
                }
            }
        }
        log.info(String.format("[%s] Loaded %d item prices from config.yml.", getDescription().getName(), prices.size()));
    }

    public Economy getEconomy() {
        return econ;
    }

    public Map<Material, Double> getPrices() {
        return prices;
    }

    public static MCSPrices getInstance() {
        return instance;
    }
}
