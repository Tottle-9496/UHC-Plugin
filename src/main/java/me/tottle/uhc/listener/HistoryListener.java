package me.tottle.uhc.listener;

import me.tottle.uhc.UHCPlugin;
import me.tottle.uhc.data.PlayerData;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataType;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class HistoryListener implements Listener {

    private final UHCPlugin plugin;
    private final NamespacedKey playerKey;

    private final DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private static final int PLAYERS_PER_PAGE = 45;

    public HistoryListener(UHCPlugin plugin) {
        this.plugin = plugin;

        playerKey = new NamespacedKey(
                plugin,
                "history_player_uuid"
        );
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onInventoryClick(InventoryClickEvent event) {

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        String title = event.getView().getTitle();

        String historyTitle = ChatColor.translateAlternateColorCodes(
                '&',
                plugin.getConfig().getString(
                        "history.title",
                        "&8Player History"
                )
        );

        /*
         * HISTORY GUI
         */
        if (title.startsWith(historyTitle)) {

            event.setCancelled(true);

            ItemStack clicked = event.getCurrentItem();

            if (clicked == null) {
                return;
            }

            // Close
            if (clicked.getType() == Material.BARRIER) {
                player.closeInventory();
                return;
            }

            // Previous / Next
            if (clicked.getType() == Material.ARROW) {

                ItemMeta meta = clicked.getItemMeta();

                if (meta == null) {
                    return;
                }

                String name = ChatColor.stripColor(
                        meta.getDisplayName()
                );

                int currentPage = getPageFromTitle(title);

                if (name.equals("Previous Page")) {

                    if (currentPage > 0) {
                        openHistory(
                                player,
                                currentPage - 1
                        );
                    }

                    return;
                }

                if (name.equals("Next Page")) {

                    int totalPages = getTotalPages();

                    if (currentPage + 1 < totalPages) {
                        openHistory(
                                player,
                                currentPage + 1
                        );
                    }

                    return;
                }
            }

            // Player head
            if (clicked.getType() != Material.PLAYER_HEAD) {
                return;
            }

            ItemMeta meta = clicked.getItemMeta();

            if (meta == null) {
                return;
            }

            String uuidString =
                    meta.getPersistentDataContainer().get(
                            playerKey,
                            PersistentDataType.STRING
                    );

            if (uuidString == null) {
                return;
            }

            UUID uuid;

            try {
                uuid = UUID.fromString(uuidString);
            } catch (IllegalArgumentException e) {
                return;
            }

            PlayerData data =
                    plugin.getPlayerHistoryManager()
                            .getPlayer(uuid);

            if (data == null) {
                return;
            }

            openPlayerDetails(player, data);

            return;
        }

        /*
         * PLAYER DETAILS GUI
         */
        if (title.endsWith(" History")) {

            event.setCancelled(true);

            ItemStack clicked = event.getCurrentItem();

            if (clicked == null) {
                return;
            }

            // Back button
            if (clicked.getType() == Material.ARROW) {

                openHistory(player, 0);
            }

            return;
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onInventoryDrag(InventoryDragEvent event) {

        String title = event.getView().getTitle();

        String historyTitle = ChatColor.translateAlternateColorCodes(
                '&',
                plugin.getConfig().getString(
                        "history.title",
                        "&8Player History"
                )
        );

        if (title.startsWith(historyTitle)
                || title.endsWith(" History")) {

            event.setCancelled(true);
        }
    }

    public void openHistory(Player player, int page) {

        List<PlayerData> players =
                new ArrayList<>(
                        plugin.getPlayerHistoryManager()
                                .getPlayers()
                );

        int totalPages = getTotalPages();

        if (page < 0) {
            page = 0;
        }

        if (page >= totalPages) {
            page = totalPages - 1;
        }

        String baseTitle =
                ChatColor.translateAlternateColorCodes(
                        '&',
                        plugin.getConfig().getString(
                                "history.title",
                                "&8Player History"
                        )
                );

        String title =
                baseTitle
                        + ChatColor.GRAY
                        + " (" + (page + 1)
                        + "/" + totalPages + ")";

        Inventory inventory =
                Bukkit.createInventory(
                        null,
                        54,
                        title
                );

        int start =
                page * PLAYERS_PER_PAGE;

        int end =
                Math.min(
                        start + PLAYERS_PER_PAGE,
                        players.size()
                );

        for (int i = start; i < end; i++) {

            PlayerData data = players.get(i);

            ItemStack head =
                    new ItemStack(Material.PLAYER_HEAD);

            SkullMeta meta =
                    (SkullMeta) head.getItemMeta();

            if (meta == null) {
                continue;
            }

            meta.setOwningPlayer(
                    Bukkit.getOfflinePlayer(
                            data.getUuid()
                    )
            );

            meta.setDisplayName(
                    ChatColor.YELLOW
                            + data.getName()
            );

            meta.setLore(List.of(
                    ChatColor.GRAY
                            + "Join Number: "
                            + ChatColor.WHITE
                            + data.getJoinNumber(),

                    ChatColor.GRAY
                            + "Joined: "
                            + ChatColor.WHITE
                            + data.getJoinDate()
                            .format(formatter),

                    ChatColor.GRAY
                            + "Death: "
                            + ChatColor.WHITE
                            + (
                            data.getDeathDate() == null
                                    ? "Alive"
                                    : data.getDeathDate()
                                    .format(formatter)
                    )
            ));

            // Store UUID on the GUI item
            meta.getPersistentDataContainer().set(
                    playerKey,
                    PersistentDataType.STRING,
                    data.getUuid().toString()
            );

            head.setItemMeta(meta);

            inventory.setItem(
                    i - start,
                    head
            );
        }

        // Previous
        if (page > 0) {

            ItemStack previous =
                    new ItemStack(Material.ARROW);

            ItemMeta meta =
                    previous.getItemMeta();

            if (meta != null) {

                meta.setDisplayName(
                        ChatColor.YELLOW
                                + "Previous Page"
                );

                previous.setItemMeta(meta);
            }

            inventory.setItem(48, previous);
        }

        // Page indicator
        ItemStack pageItem =
                new ItemStack(Material.PAPER);

        ItemMeta pageMeta =
                pageItem.getItemMeta();

        if (pageMeta != null) {

            pageMeta.setDisplayName(
                    ChatColor.GOLD
                            + "Page "
                            + (page + 1)
                            + "/" + totalPages
            );

            pageItem.setItemMeta(pageMeta);
        }

        inventory.setItem(49, pageItem);

        // Next
        if (page + 1 < totalPages) {

            ItemStack next =
                    new ItemStack(Material.ARROW);

            ItemMeta meta =
                    next.getItemMeta();

            if (meta != null) {

                meta.setDisplayName(
                        ChatColor.YELLOW
                                + "Next Page"
                );

                next.setItemMeta(meta);
            }

            inventory.setItem(50, next);
        }

        // Close
        ItemStack close =
                new ItemStack(Material.BARRIER);

        ItemMeta closeMeta =
                close.getItemMeta();

        if (closeMeta != null) {

            closeMeta.setDisplayName(
                    ChatColor.RED + "Close"
            );

            close.setItemMeta(closeMeta);
        }

        inventory.setItem(53, close);

        player.openInventory(inventory);
    }

    private void openPlayerDetails(
            Player player,
            PlayerData data
    ) {

        String title =
                ChatColor.YELLOW
                        + data.getName()
                        + " History";

        Inventory inventory =
                Bukkit.createInventory(
                        null,
                        27,
                        title
                );

        // Head
        ItemStack head =
                new ItemStack(Material.PLAYER_HEAD);

        SkullMeta headMeta =
                (SkullMeta) head.getItemMeta();

        if (headMeta != null) {

            headMeta.setOwningPlayer(
                    Bukkit.getOfflinePlayer(
                            data.getUuid()
                    )
            );

            headMeta.setDisplayName(
                    ChatColor.YELLOW
                            + data.getName()
            );

            head.setItemMeta(headMeta);
        }

        inventory.setItem(13, head);

        // Information
        ItemStack info =
                new ItemStack(Material.BOOK);

        ItemMeta infoMeta =
                info.getItemMeta();

        if (infoMeta != null) {

            infoMeta.setDisplayName(
                    ChatColor.GOLD
                            + "Player Information"
            );

            infoMeta.setLore(List.of(
                    ChatColor.GRAY
                            + "Join Number: "
                            + ChatColor.WHITE
                            + data.getJoinNumber(),

                    ChatColor.GRAY
                            + "Joined: "
                            + ChatColor.WHITE
                            + data.getJoinDate()
                            .format(formatter),

                    ChatColor.GRAY
                            + "Death: "
                            + ChatColor.WHITE
                            + (
                            data.getDeathDate() == null
                                    ? "Alive"
                                    : data.getDeathDate()
                                    .format(formatter)
                    )
            ));

            info.setItemMeta(infoMeta);
        }

        inventory.setItem(11, info);

        // Back
        ItemStack back =
                new ItemStack(Material.ARROW);

        ItemMeta backMeta =
                back.getItemMeta();

        if (backMeta != null) {

            backMeta.setDisplayName(
                    ChatColor.RED + "Back"
            );

            back.setItemMeta(backMeta);
        }

        inventory.setItem(22, back);

        player.openInventory(inventory);
    }

    private int getPageFromTitle(String title) {

        int open = title.lastIndexOf("(");
        int slash = title.lastIndexOf("/");

        if (open == -1 || slash == -1) {
            return 0;
        }

        try {

            String page =
                    title.substring(
                            open + 1,
                            slash
                    );

            return Integer.parseInt(page) - 1;

        } catch (NumberFormatException e) {

            return 0;
        }
    }

    private int getTotalPages() {

        int size =
                plugin.getPlayerHistoryManager()
                        .getPlayers()
                        .size();

        return Math.max(
                1,
                (int) Math.ceil(
                        (double) size
                                / PLAYERS_PER_PAGE
                )
        );
    }
}