package org.erling.elingcraft.item.arm;


import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;

import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.RegistryObject;

import java.util.*;

import static org.erling.elingcraft.ELingCraft.MODID;
import static org.erling.elingcraft.data.res.DeferredResource.ITEMS;

@Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class TestGlass {

    public static final RegistryObject<Item> GLASS_HELMET = ITEMS.register("glass_helmet",
            () -> new ArmorItem(
                    // 1. 盔甲材质：这里用玻璃材质（也可自定义，新手先用原版现成的）
                    ArmorMaterials.DIAMOND,
                    // 2. 关键！指定装备类型为【头盔】，固定写 EquipmentSlot.HEAD
                    Type.HELMET,
                    // 3. 头盔的属性配置(保留了你原有的食物属性+盔甲基础属性，按需增删)
                    new Item.Properties()
                            .food(new FoodProperties.Builder()
                                    .alwaysEat() // 随时可以吃（和原版金苹果一样）
                                    .nutrition(1) // 饱食度+1
                                    .saturationMod(2.0F) // 饱和度2.0
                                    .build()
                            )
            )
    );

    public static List<Entity> getEntitiesInPlayerSight(Player player, double scanRange, float sightAngle) {
        return player.level().getEntities(player,
                player.getBoundingBox().inflate(scanRange),
                entity -> {
                    boolean inRange = entity.distanceTo(player) <= scanRange; // 范围内
                    boolean isMonster = entity instanceof Monster; // 是怪物
                    boolean inSight = player.hasLineOfSight(entity); // 视野内(无遮挡)
                    boolean notSelf = entity != player; // 排除自己
                    return inRange && inSight && notSelf && isMonster;
                });
    }



    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
    private static class GlassHelmet {

            @SubscribeEvent
            public static void onTick(TickEvent.PlayerTickEvent event) {


                Player player = event.player;
//                System.out.println(player.getUUID());
                ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);

                List<Entity> entitiesInSight;
                if (!helmet.is(GLASS_HELMET.get())){
                    entitiesInSight = getEntitiesInPlayerSight(player, 16D, 45);
                    entitiesInSight.forEach(
                            entity -> {
                                entity.setGlowingTag(false);
                            }
                    );
                    return;
                };
                entitiesInSight = getEntitiesInPlayerSight(player, 16D, 45);
                entitiesInSight.forEach(
                        entity -> {
//                            if(entity instanceof Monster monster){
////                                monster.hurt(player.damageSources().playerAttack(player),9999);
//                            }
                            entity.setGlowingTag(true);
                        }
                );
            }

//        static Map<Player, Boolean> isPlayerWearingGlassHelmet = new HashMap<>();
//        @SubscribeEvent
//        public static void onTick(TickEvent.PlayerTickEvent event){
//              Player player = event.player;
//              ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
//              if (!helmet.is(GLASS_HELMET.get())) {
//                    isPlayerWearingGlassHelmet.put(player, false);
//                    return;
//              }
//              isPlayerWearingGlassHelmet.put(player, true);
//
//        }

//        @SubscribeEvent
//        public static void onRenderGameOverlay(RenderGuiEvent.Post event) {
//            ;
//            // 1. 过滤条件：只在【渲染结束阶段】绘制+佩戴头盔才执行，防止重复绘制
//             isPlayerWearingGlassHelmet.forEach(
//                      (player, isWearing) -> {
//                          if (isWearing) {
//                              Minecraft minecraft = Minecraft.getInstance();
//                              if (minecraft.player == null) return;
//
//                              // 获取 GuiGraphics
//                              GuiGraphics guiGraphics = event.getGuiGraphics();
//
//                              // 获取屏幕尺寸
//                              int screenWidth = guiGraphics.guiWidth();
//                              int screenHeight = guiGraphics.guiHeight();
//
//                              // 绘制示例：红色矩形
//                              List<Entity> entitiesInSight = getEntitiesInPlayerSight(player, 16D, 45);
//                              entitiesInSight.forEach(
//                                      entity -> {
//
//                                          int x = (int) (entity.getX() * screenWidth);
//                                          int y = (int) (entity.getY() * screenHeight);
//                                          int width = 10;
//                                          int height = 10;
//                                          // 颜色值和你原代码一致：半透明红色 0x80FF0000
//                                          int markColor = 0x80FF0000;
//
//                                          // ========== 核心：绘制空心矩形框-四条边 ==========
//                                          // 1. 绘制【上边】 水平1像素线：x→x+width，y固定，高1像素
//                                          guiGraphics.fill(x, y, x + width, y + 1, markColor);
//                                          // 2. 绘制【下边】 水平1像素线：x→x+width，y+height固定，高1像素
//                                          guiGraphics.fill(x, y + height, x + width, y + height + 1, markColor);
//                                          // 3. 绘制【左边】 垂直1像素线：x固定，y→y+height，宽1像素
//                                          guiGraphics.fill(x, y, x + 1, y + height, markColor);
//                                          // 4. 绘制【右边】 垂直1像素线：x+width固定，y→y+height，宽1像素
//                                          guiGraphics.fill(x + width, y, x + width + 1, y + height, markColor);
//                                      }
//                              );
////                              int x = 10;
////                              int y = 10;
////                              int width = 100;
////                              int height = 20;
//
////                              guiGraphics.fill(x, y, x + width, y + height, 0x80FF0000);
//
//                              // 绘制边框
////                              guiGraphics.fill(x, y, x + width, y + 1, 0xFFFFFFFF);
////                              guiGraphics.fill(x, y + height - 1, x + width, y + height, 0xFFFFFFFF);
////                              guiGraphics.fill(x, y, x + 1, y + height, 0xFFFFFFFF);
////                              guiGraphics.fill(x + width - 1, y, x + width, y + height, 0xFFFFFFFF);
//
//
//
//                          }
//                      }
//             );
//        }

    }


}
