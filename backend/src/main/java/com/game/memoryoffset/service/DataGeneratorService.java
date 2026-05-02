package com.game.memoryoffset.service;

import com.game.memoryoffset.entity.GameItem;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

@Service
public class DataGeneratorService {

    private static final Random RANDOM = new Random();

    public enum Theme {
        DAILY_LIFE("日常生活"),
        ANIMALS("动物"),
        NUMBER_PATTERNS("数字规律"),
        ITEM_LIST("物品清单");

        private final String displayName;

        Theme(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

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

    private static final List<String> DAILY_LIFE_ITEMS = Arrays.asList(
            "早上7点起床",
            "早餐吃面包和牛奶",
            "8点30分出门上班",
            "中午12点吃午餐",
            "下午3点喝咖啡休息",
            "晚上6点下班回家",
            "7点看新闻联播",
            "9点洗漱准备睡觉",
            "周末去公园散步",
            "每周一打扫房间",
            "每天喝8杯水",
            "睡前阅读30分钟",
            "每周运动3次",
            "每月理发一次",
            "周末看一场电影"
    );

    private static final List<String> ANIMAL_ITEMS = Arrays.asList(
            "大熊猫是中国的国宝",
            "狮子是草原之王",
            "大象是陆地上最大的动物",
            "蓝鲸是世界上最大的哺乳动物",
            "猎豹是奔跑最快的动物",
            "猫头鹰夜间活动",
            "海豚是聪明的海洋生物",
            "企鹅生活在南极",
            "长颈鹿脖子最长",
            "考拉每天睡18小时",
            "变色龙会变色",
            "蜜蜂可以酿造蜂蜜",
            "蜘蛛会织网",
            "蚂蚁是社会性昆虫",
            "蝙蝠用超声波定位"
    );

    private static final List<String> NUMBER_PATTERN_ITEMS = Arrays.asList(
            "圆周率π约等于3.14159",
            "光速约为每秒300000公里",
            "地球到月球距离约384400公里",
            "一年有365天",
            "一天有24小时",
            "一小时有60分钟",
            "一分钟有60秒",
            "水的沸点是100摄氏度",
            "正常体温约36.5度",
            "黄金分割比例约1:0.618",
            "三角形内角和180度",
            "圆的周长是2πr",
            "直角三角形勾股定理",
            "质数只有1和本身两个因数",
            "偶数都能被2整除"
    );

    private static final List<String> ITEM_LIST_ITEMS = Arrays.asList(
            "购物清单：牛奶、面包、鸡蛋",
            "旅行必备：护照、身份证、机票",
            "厨房用具：锅、碗、瓢、盆",
            "办公用品：笔、纸、文件夹",
            "电子设备：手机、电脑、耳机",
            "运动装备：跑鞋、运动服、毛巾",
            "洗漱用品：牙刷、牙膏、毛巾",
            "化妆用品：口红、粉底、眉笔",
            "书房家具：书桌、椅子、书架",
            "客厅家具：沙发、茶几、电视柜",
            "卧室家具：床、衣柜、床头柜",
            "餐厅家具：餐桌、椅子、餐边柜",
            "浴室设施：马桶、浴缸、洗手台",
            "园艺工具：铲子、剪刀、水壶",
            "维修工具：螺丝刀、扳手、锤子"
    );

    public Theme getRandomTheme() {
        Theme[] themes = Theme.values();
        return themes[RANDOM.nextInt(themes.length)];
    }

    public List<GameItem> generateItems(int count) {
        return generateItems(count, null);
    }

    public List<GameItem> generateItems(int count, Theme theme) {
        List<GameItem> items = new ArrayList<>();

        if (theme == null) {
            List<String> usedFacts = new ArrayList<>();
            List<String> usedTexts = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                String itemType = getRandomItemType();
                String content = generateContent(itemType, usedFacts, usedTexts);
                GameItem item = new GameItem(i, content, itemType);
                items.add(item);
            }
        } else {
            List<String> usedContents = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                String content = generateThemedContent(theme, usedContents);
                String itemType = getItemTypeForTheme(theme);
                GameItem item = new GameItem(i, content, itemType);
                items.add(item);
            }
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

    private String getItemTypeForTheme(Theme theme) {
        return switch (theme) {
            case NUMBER_PATTERNS -> "number";
            case DAILY_LIFE -> "text";
            case ANIMALS -> "fact";
            case ITEM_LIST -> "text";
        };
    }

    private String generateThemedContent(Theme theme, List<String> usedContents) {
        List<String> pool = switch (theme) {
            case DAILY_LIFE -> DAILY_LIFE_ITEMS;
            case ANIMALS -> ANIMAL_ITEMS;
            case NUMBER_PATTERNS -> NUMBER_PATTERN_ITEMS;
            case ITEM_LIST -> ITEM_LIST_ITEMS;
        };

        List<String> available = new ArrayList<>(pool);
        available.removeAll(usedContents);

        if (available.isEmpty()) {
            available = new ArrayList<>(pool);
            usedContents.clear();
        }

        String content = available.get(RANDOM.nextInt(available.size()));
        usedContents.add(content);
        return content;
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
