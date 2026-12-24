package dev.papergame;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public int winRate = 95;
    public String sideA = "minecraft:diamond";
    public String sideB = "minecraft:emerald";

    private static final Gson GSON = new Gson();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("papergame.json");
    public static Config data = new Config();

    public static void load() {
        try {
            if (Files.exists(FILE)) data = GSON.fromJson(Files.readString(FILE), Config.class);
        } catch (IOException | RuntimeException e) {
            System.err.println("[PaperGame] Could not read config: " + e.getMessage());
        }
        if (data == null) data = new Config();
        data.winRate = Math.max(0, Math.min(100, data.winRate));
        if (!isValid(data.sideA)) data.sideA = "minecraft:diamond";
        if (!isValid(data.sideB)) data.sideB = "minecraft:emerald";
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(data));
        } catch (IOException e) {
            System.err.println("[PaperGame] Could not save config: " + e.getMessage());
        }
    }

    public static boolean isValid(String id) {
        Identifier parsed = id == null ? null : Identifier.tryParse(id);
        return parsed != null && Registries.ITEM.containsId(parsed)
                && Registries.ITEM.get(parsed) != Items.AIR;
    }

    public static ItemStack stack(String id) {
        Item item = Registries.ITEM.get(Identifier.of(id));
        return item.getDefaultStack();
    }
}
