package com.nuist.dungeon;

/*
* 2. 游戏设计思路
2.1 整体流程
启动后随机生成一个地牢地图（用 # 表示墙壁，. 表示地板）。
玩家用 @ 表示，出生在某个空地上。
敌人用 ABCDE 表示，随机散布在地图上。
输入 w / a / s / d 移动玩家，一步一个回合。
当玩家试图移动到敌人所在的格子时，触发战斗。
战斗是自动回合制：你一刀我一刀，一方 HP 归零后结束。
击败敌人获得经验，经验够了升级，提升攻击和生命。
目标是消灭所有敌人（或自己倒下）。
2.2 类职责
类	职责
Main	程序入口
Game	游戏主循环，处理输入和回合推进
World	保存二维地图，提供移动、碰撞检测
WorldBuilder	随机生成房间和走廊，放置实体
Entity	抽象基类：坐标、HP、攻击力、名字、符号
Player	继承 Entity，增加经验值和等级
Enemy	继承 Entity，有固定的名字和属性
2.3 地图生成算法（简单）
创建一个全为 '#' 的二维数组。
* '█'在cmd里太tm的晃眼睛了
* 没招了
*
随机生成 几个 个不重叠的矩形房间（取决于Stage和level，将其内部填充为 .。
将所有房间两两用“L形走廊”连接：先水平走一半，再垂直走一半，并将路径上的墙挖成 .。
选第一个房间中心作为玩家出生点。
在其他房间（或随机空地）放置敌人。
这个算法不要求最优，但能生成看起来像地牢的迷宫。*/

import java.util.Scanner;


public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("请输入你的名字：");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            name = "Unknown_Player";
        }else if(name.length()>10){
            name = name.substring(0,10);
        }else if(name.equals("dev")){
            DevConfig.devMode = true;
            System.out.println("===================你已经进入开发者模式======================");

        }
        Game game = new Game(name);
        game.run();
    }
}