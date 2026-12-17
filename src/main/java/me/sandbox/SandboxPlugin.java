package me.sandbox;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import org.bukkit.Bukkit;
import org.bukkit.Difficulty;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.attribute.Attribute;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

public class SandboxPlugin extends JavaPlugin implements Listener {
   private static final String WORLD = "sandbox";
   private World world;
   private PlayerStore store;
   private final Set<String> blocked = new HashSet<>();
   private int half;
   private int interval;
   private int secondsLeft;
   private boolean resetting;

   public void onEnable() {
      this.saveDefaultConfig();
      this.store = new PlayerStore(this.getDataFolder());
      this.half = Math.max(32, this.getConfig().getInt("arena-size", 160)) / 2;
      this.interval = Math.max(30, this.getConfig().getInt("reset-seconds", 300));

      for (String name : this.getConfig().getStringList("blocked-commands")) {
         this.blocked.add(name.toLowerCase(Locale.ROOT));
      }

      this.world = new WorldCreator("sandbox").generator(new Terrain()).generateStructures(false).createWorld();
      this.world.setDifficulty(Difficulty.NORMAL);
      this.world.setPVP(true);
      this.world.setSpawnLocation(0, Terrain.height(0, 0) + 1, 0);
      this.world.getWorldBorder().setCenter(0.0, 0.0);
      this.world.getWorldBorder().setSize(this.half * 2);

      for (int[] c : this.chunks()) {
         this.world.addPluginChunkTicket(c[0], c[1], this);
      }

      this.getServer().getPluginManager().registerEvents(this, this);
      this.reset();
      (new BukkitRunnable() {
            {
               Objects.requireNonNull(SandboxPlugin.this);
            }

            public void run() {
               SandboxPlugin.this.world.setTime(6000L);
               SandboxPlugin.this.world.setStorm(false);
               if (!SandboxPlugin.this.resetting) {
                  SandboxPlugin.this.secondsLeft--;
                  if (SandboxPlugin.this.secondsLeft == 60
                     || SandboxPlugin.this.secondsLeft == 30
                     || SandboxPlugin.this.secondsLeft == 10
                     || SandboxPlugin.this.secondsLeft <= 3 && SandboxPlugin.this.secondsLeft > 0) {
                     SandboxPlugin.this.announce(
                        "§eThe arena resets in " + SandboxPlugin.this.secondsLeft + (SandboxPlugin.this.secondsLeft == 1 ? " second" : " seconds")
                     );
                  }

                  if (SandboxPlugin.this.secondsLeft <= 0) {
                     SandboxPlugin.this.reset();
                  }
               }
            }
         })
         .runTaskTimer(this, 20L, 20L);
   }

   public void onDisable() {
      for (Player p : Bukkit.getOnlinePlayers()) {
         if (this.inSandbox(p)) {
            this.kickOut(p);
         }
      }
   }

   private List<int[]> chunks() {
      int min = Math.floorDiv(-this.half, 16) - 1;
      int max = Math.floorDiv(this.half - 1, 16) + 1;
      List<int[]> list = new ArrayList<>();

      for (int x = min; x <= max; x++) {
         for (int z = min; z <= max; z++) {
            list.add(new int[]{x, z});
         }
      }

      return list;
   }

   private void reset() {
      if (!this.resetting) {
         this.resetting = true;
         final Deque<int[]> queue = new ArrayDeque<>(this.chunks());
         (new BukkitRunnable() {
            {
               Objects.requireNonNull(SandboxPlugin.this);
            }

            public void run() {
               for (int i = 0; i < 4 && !queue.isEmpty(); i++) {
                  SandboxPlugin.this.restoreChunk(queue.poll());
               }

               if (queue.isEmpty()) {
                  this.cancel();

                  for (Entity entity : SandboxPlugin.this.world.getEntities()) {
                     if (!(entity instanceof Player)) {
                        entity.remove();
                     }
                  }

                  for (Player p : SandboxPlugin.this.world.getPlayers()) {
                     p.teleport(SandboxPlugin.this.spawn());
                  }

                  SandboxPlugin.this.secondsLeft = SandboxPlugin.this.interval;
                  SandboxPlugin.this.resetting = false;
                  SandboxPlugin.this.announce("§aThe arena has been reset!");
               }
            }
         }).runTaskTimer(this, 1L, 1L);
      }
   }

   private void restoreChunk(int[] c) {
      for (int x = c[0] * 16; x < c[0] * 16 + 16; x++) {
         for (int z = c[1] * 16; z < c[1] * 16 + 16; z++) {
            for (int y = 40; y <= 120; y++) {
               Block block = this.world.getBlockAt(x, y, z);
               Material wanted = Terrain.blockAt(x, y, z);
               if (block.getType() != wanted) {
                  block.setBlockData(wanted.createBlockData(), false);
               }
            }
         }
      }
   }

   private Location spawn() {
      return new Location(this.world, 0.5, Terrain.height(0, 0) + 1, 0.5);
   }

   private boolean inSandbox(Entity e) {
      return e.getWorld().equals(this.world);
   }

   private void announce(String message) {
      for (Player p : this.world.getPlayers()) {
         p.sendMessage(message);
      }
   }

   private void prepare(Player p) {
      p.setGameMode(GameMode.SURVIVAL);
      PlayerStore.clearEffects(p);
      Kit.give(p);
      p.setHealth(p.getAttribute(Attribute.MAX_HEALTH).getValue());
      p.setFoodLevel(20);
      p.setSaturation(20.0F);
      p.setLevel(0);
      p.setExp(0.0F);
      p.setFireTicks(0);
      p.saveData();
   }

   private void kickOut(Player p) {
      Location back = this.store.has(p) ? this.store.location(p) : null;
      if (back == null || back.getWorld() == null || back.getWorld().equals(this.world)) {
         back = ((World)Bukkit.getWorlds().get(0)).getSpawnLocation();
      }

      this.store.restore(p);
      p.teleport(back);
   }

   public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
      if (args.length > 0 && args[0].equalsIgnoreCase("reset")) {
         if (sender.hasPermission("sandbox.admin")) {
            this.reset();
         }

         return true;
      } else if (sender instanceof Player p) {
         if (args.length > 0 && args[0].equalsIgnoreCase("leave")) {
            if (this.inSandbox(p)) {
               this.kickOut(p);
            }

            return true;
         } else if (this.inSandbox(p)) {
            p.sendMessage("§cYou are already in the sandbox. Use /sandbox leave to exit.");
            return true;
         } else {
            p.leaveVehicle();
            p.teleport(this.spawn());
            return true;
         }
      } else {
         return true;
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onTeleport(PlayerTeleportEvent e) {
      if (e.getTo().getWorld().equals(this.world) && !e.getFrom().getWorld().equals(this.world)) {
         e.getPlayer().closeInventory();
         if (!this.store.save(e.getPlayer(), e.getFrom())) {
            e.setCancelled(true);
         }
      }
   }

   @EventHandler
   public void onWorldChange(PlayerChangedWorldEvent e) {
      Player p = e.getPlayer();
      if (this.inSandbox(p)) {
         this.prepare(p);
         p.sendMessage("§aWelcome to the sandbox! Use /sandbox leave to exit.");
      } else if (e.getFrom().equals(this.world)) {
         this.store.restore(p);
      }
   }

   @EventHandler
   public void onQuit(PlayerQuitEvent e) {
      if (this.inSandbox(e.getPlayer())) {
         this.kickOut(e.getPlayer());
      }
   }

   @EventHandler
   public void onJoin(PlayerJoinEvent e) {
      Player p = e.getPlayer();
      if (this.inSandbox(p) || this.store.has(p)) {
         this.kickOut(p);
      }
   }

   @EventHandler
   public void onDeath(PlayerDeathEvent e) {
      if (this.inSandbox(e.getEntity())) {
         e.setKeepInventory(true);
         e.getDrops().clear();
         e.setKeepLevel(true);
         e.setDroppedExp(0);
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST
   )
   public void onRespawn(PlayerRespawnEvent e) {
      Player p = e.getPlayer();
      if (this.inSandbox(p) && this.store.has(p)) {
         e.setRespawnLocation(this.spawn());
         Bukkit.getScheduler().runTask(this, () -> {
            if (this.inSandbox(p) && this.store.has(p)) {
               this.prepare(p);
            }
         });
      } else if (e.getRespawnLocation().getWorld().equals(this.world)) {
         e.setRespawnLocation(((World)Bukkit.getWorlds().get(0)).getSpawnLocation());
      }
   }

   @EventHandler(
      priority = EventPriority.LOWEST,
      ignoreCancelled = true
   )
   public void onCommandUse(PlayerCommandPreprocessEvent e) {
      Player p = e.getPlayer();
      if (this.inSandbox(p) && !p.hasPermission("sandbox.bypass")) {
         String label = e.getMessage().substring(1).trim().split("\\s+")[0].toLowerCase(Locale.ROOT);
         Set<String> names = new HashSet<>();
         names.add(label.substring(label.indexOf(58) + 1));
         Command command = Bukkit.getCommandMap().getCommand(label);
         if (command != null) {
            names.add(command.getName().toLowerCase(Locale.ROOT));

            for (String alias : command.getAliases()) {
               names.add(alias.toLowerCase(Locale.ROOT));
            }
         }

         if (!Collections.disjoint(names, this.blocked)) {
            e.setCancelled(true);
            p.sendMessage("§cThat command is disabled in the sandbox.");
         }
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onPlace(BlockPlaceEvent e) {
      Block block = e.getBlock();
      if (block.getWorld().equals(this.world) && (this.resetting || block.getY() > 120 || block.getType() == Material.ENDER_CHEST)) {
         e.setCancelled(true);
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onBreak(BlockBreakEvent e) {
      if (this.resetting && e.getBlock().getWorld().equals(this.world)) {
         e.setCancelled(true);
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onOpen(InventoryOpenEvent e) {
      if (this.inSandbox(e.getPlayer()) && e.getInventory().getType() == InventoryType.ENDER_CHEST) {
         e.setCancelled(true);
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onPortal(PlayerPortalEvent e) {
      if (this.inSandbox(e.getPlayer())) {
         e.setCancelled(true);
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onMobSpawn(CreatureSpawnEvent e) {
      if (e.getLocation().getWorld().equals(this.world) && e.getEntity() instanceof Mob) {
         SpawnReason reason = e.getSpawnReason();
         if (reason != SpawnReason.COMMAND && reason != SpawnReason.SPAWNER_EGG) {
            e.setCancelled(true);
         }
      }
   }
}
