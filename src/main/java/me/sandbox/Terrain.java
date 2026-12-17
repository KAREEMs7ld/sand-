package me.sandbox;

import java.util.List;
import java.util.Objects;
import java.util.Random;
import org.bukkit.Material;
import org.bukkit.block.Biome;
import org.bukkit.generator.BiomeProvider;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.WorldInfo;
import org.bukkit.generator.ChunkGenerator.ChunkData;

public class Terrain extends ChunkGenerator {
   public static final int BOTTOM = 40;
   public static final int TOP = 120;

   public static int height(int x, int z) {
      return 64 + (int)Math.round(2.5 * Math.sin(x / 23.0) + 2.0 * Math.cos(z / 17.0) + 1.2 * Math.sin((x + z) / 11.0));
   }

   public static Material blockAt(int x, int y, int z) {
      if (y < 40) {
         return Material.AIR;
      } else if (y == 40) {
         return Material.BEDROCK;
      } else {
         int h = height(x, z);
         if (y < h - 6) {
            return Material.STONE;
         } else if (y < h - 3) {
            return Material.SANDSTONE;
         } else {
            return y <= h ? Material.SAND : decoration(x, y, z, h);
         }
      }
   }

   private static Material decoration(int x, int y, int z, int h) {
      if (y <= h + 2 && Math.floorMod(x, 3) == 0 && Math.floorMod(z, 3) == 0) {
         if (Math.abs(x) < 8 && Math.abs(z) < 8) {
            return Material.AIR;
         } else {
            int roll = Math.floorMod(x * 73428767 ^ z * 912931, 1000);
            boolean clear = height(x + 1, z) <= h && height(x - 1, z) <= h && height(x, z + 1) <= h && height(x, z - 1) <= h;
            if (roll < 12 && clear) {
               return Material.CACTUS;
            } else {
               return roll >= 12 && roll < 30 && y == h + 1 ? Material.DEAD_BUSH : Material.AIR;
            }
         }
      } else {
         return Material.AIR;
      }
   }

   public void generateNoise(WorldInfo world, Random random, int chunkX, int chunkZ, ChunkData data) {
      for (int x = 0; x < 16; x++) {
         for (int z = 0; z < 16; z++) {
            for (int y = 40; y <= height(chunkX * 16 + x, chunkZ * 16 + z) + 2; y++) {
               data.setBlock(x, y, z, blockAt(chunkX * 16 + x, y, chunkZ * 16 + z));
            }
         }
      }
   }

   public BiomeProvider getDefaultBiomeProvider(WorldInfo world) {
      return new BiomeProvider() {
         {
            Objects.requireNonNull(Terrain.this);
         }

         public Biome getBiome(WorldInfo info, int x, int y, int z) {
            return Biome.DESERT;
         }

         public List<Biome> getBiomes(WorldInfo info) {
            return List.of(Biome.DESERT);
         }
      };
   }
}
