package com.game.memoryoffset.service;

import com.game.memoryoffset.entity.GameItem;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Month;
import java.util.*;

@Service
public class DataGeneratorService {

    private static final Random RANDOM = new Random();

    private static final List<String> FACTS = Arrays.asList(
            "地球的半径约为6371公里",
            "水的化学式是H2O",
            "光速约为每秒30万公里",
            "一年有365天",
            "中国的首都是北京",
            "太阳是一颗恒星",
            "月亮是地球的卫星",
            "人体有206块骨头",
            "DNA是脱氧核糖核酸的缩写",
            "长城是中国的世界文化遗产",
            "珠穆朗玛峰是世界最高峰",
            "太平洋是世界最大的海洋",
            "企鹅生活在南极",
            "长颈鹿是世界最高的动物",
            "蜜蜂可以酿造蜂蜜"
    );

    private static final List<String> TEXT_TEMPLATES = Arrays.asList(
            "今天天气很好",
            "我喜欢阅读书籍",
            "咖啡是一种饮品",
            "音乐能带来快乐",
            "运动有益健康",
            "春天万物复苏",
            "秋天果实成熟",
            "夜晚星光璀璨",
            "海洋辽阔无边",
            "森林郁郁葱葱"
    );

    public List<GameItem> generateItems(int count) {
        List<GameItem> items = new ArrayList<>();
        List<String> usedFacts = new ArrayList<>();
        List<String> usedTexts = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            String itemType = getRandomItemType();
            String content = generateContent(itemType, usedFacts, usedTexts);
            GameItem item = new GameItem(i, content, itemType);
            items.add(item);
        }

        Collections.shuffle(items);
        for (int i = 0; i < items.size(); i++) {
            items.get(i).setItemIndex(i);
        }

        return items;
    }

    private String getRandomItemType() {
        List<String> types = Arrays.asList("number", "fact", "text");
        return types.get(RANDOM.nextInt(types.size()));
    }

    private String generateContent(String type, List<String> usedFacts, List<String> usedTexts) {
        return switch (type) {
            case "number" -> generateNumberContent();
            case "fact" -> generateFactContent(usedFacts);
            case "text" -> generateTextContent(usedTexts);
            default -> generateTextContent(usedTexts);
        };
    }

    private String generateNumberContent() {
        int contentStyle = RANDOM.nextInt(4);
        return switch (contentStyle) {
            case 0 -> "随机数字: " + RANDOM.nextInt(1000);
            case 1 -> "价格: ¥" + (RANDOM.nextInt(900) + 100) + "." + String.format("%02d", RANDOM.nextInt(100));
            case 2 -> "日期: " + generateRandomDate();
            case 3 -> "电话号码: 1" + (RANDOM.nextInt(9) + 3) + String.format("%09d", RANDOM.nextInt(1000000000));
            default -> "数字: " + RANDOM.nextInt(100);
        };
    }

    private String generateRandomDate() {
        int year = RANDOM.nextInt(30) + 1995;
        int month = RANDOM.nextInt(12) + 1;
        int day = RANDOM.nextInt(28) + 1;
        return String.format("%d年%d月%d日", year, month, day);
    }

    private String generateFactContent(List<String> usedFacts) {
        List<String> availableFacts = new ArrayList<>(FACTS);
        availableFacts.removeAll(usedFacts);
        if (availableFacts.isEmpty()) {
            availableFacts = new ArrayList<>(FACTS);
            usedFacts.clear();
        }
        String fact = availableFacts.get(RANDOM.nextInt(availableFacts.size()));
        usedFacts.add(fact);
        return fact;
    }

    private String generateTextContent(List<String> usedTexts) {
        List<String> availableTexts = new ArrayList<>(TEXT_TEMPLATES);
        availableTexts.removeAll(usedTexts);
        if (availableTexts.isEmpty()) {
            availableTexts = new ArrayList<>(TEXT_TEMPLATES);
            usedTexts.clear();
        }
        String text = availableTexts.get(RANDOM.nextInt(availableTexts.size()));
        usedTexts.add(text);
        return text;
    }
}
