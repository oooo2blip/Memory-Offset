package com.game.memoryoffset.service;

import com.game.memoryoffset.entity.GameItem;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class FakeGeneratorService {

    private static final Random RANDOM = new Random();

    private static final List<String> FAKE_FACTS = Arrays.asList(
            "火星的半径约为3390公里",
            "木星是太阳系最大的行星",
            "水星离太阳最近",
            "土星有美丽的光环",
            "金星是最热的行星",
            "天王星是侧躺着自转的",
            "海王星是最远的行星",
            "冥王星曾经是第九大行星",
            "银河系包含数千亿颗恒星",
            "仙女座是最近的大型星系",
            "黑洞连光都无法逃脱",
            "中子星密度极大",
            "白矮星是恒星的残骸",
            "红巨星是恒星的晚期",
            "超新星爆发非常明亮"
    );

    private static final List<String> FAKE_TEXTS = Arrays.asList(
            "今天心情很愉快",
            "我喜欢听音乐",
            "红茶是一种饮品",
            "绘画能带来平静",
            "散步有益身心",
            "夏天万物繁茂",
            "冬天银装素裹",
            "清晨阳光明媚",
            "天空广阔无垠",
            "花园繁花似锦",
            "夜晚月色朦胧",
            "山川雄伟壮丽",
            "河流蜿蜒流淌",
            "湖水清澈见底",
            "草原一望无际"
    );

    private static final List<String> ADDITIONAL_FACTS = Arrays.asList(
            "地球的卫星是月亮",
            "一年有四个季节",
            "一周有七天时间",
            "一天有二十四小时",
            "一小时有六十分钟",
            "一分钟有六十秒",
            "熊猫是中国国宝",
            "老虎是森林之王",
            "狮子生活在草原",
            "大象是陆地最大动物",
            "鲸鱼是海洋哺乳动物",
            "海豚非常聪明",
            "蝙蝠会用超声波",
            "蛇是冷血动物",
            "鸟类可以飞翔"
    );

    private static final List<String> ADDITIONAL_TEXTS = Arrays.asList(
            "阅读使人充实",
            "思考使人深刻",
            "交流使人敏捷",
            "写作使人准确",
            "历史使人明智",
            "诗歌使人灵秀",
            "数学使人周密",
            "科学使人深刻",
            "伦理使人庄重",
            "逻辑修辞使人善辩",
            "知识就是力量",
            "时间就是金钱",
            "健康就是财富",
            "友谊天长地久",
            "亲情温暖人心"
    );

    @Autowired
    private DataGeneratorService dataGeneratorService;

    public List<GameItem> generateFakeItems(int count, List<String> existingContents, int difficultyLevel) {
        List<GameItem> fakeItems = new ArrayList<>();
        Set<String> usedContent = new HashSet<>(existingContents);
        
        for (int i = 0; i < count; i++) {
            String itemType = getRandomItemType();
            String content = generateUniqueFakeContent(itemType, usedContent, difficultyLevel);
            
            if (content != null) {
                GameItem fakeItem = new GameItem(0, content, itemType);
                fakeItem.setIsFake(true);
                fakeItem.setModifiedContent(content);
                fakeItems.add(fakeItem);
                usedContent.add(content);
            }
        }
        
        return fakeItems;
    }

    private String getRandomItemType() {
        List<String> types = Arrays.asList("number", "fact", "text");
        return types.get(RANDOM.nextInt(types.size()));
    }

    private String generateUniqueFakeContent(String itemType, Set<String> usedContent, int difficultyLevel) {
        int attempts = 0;
        while (attempts < 10) {
            String content = generateFakeContent(itemType, difficultyLevel);
            if (content != null && !usedContent.contains(content)) {
                return content;
            }
            attempts++;
        }
        
        String baseContent = generateFakeContent(itemType, difficultyLevel);
        if (baseContent != null) {
            String modified = baseContent + "（特别版）";
            if (!usedContent.contains(modified)) {
                return modified;
            }
        }
        
        return null;
    }

    private String generateFakeContent(String itemType, int difficultyLevel) {
        return switch (itemType) {
            case "number" -> generateFakeNumberContent(difficultyLevel);
            case "fact" -> generateFakeFactContent();
            case "text" -> generateFakeTextContent();
            default -> generateFakeTextContent();
        };
    }

    private String generateFakeNumberContent(int difficultyLevel) {
        int contentStyle = RANDOM.nextInt(5);
        return switch (contentStyle) {
            case 0 -> "随机数值: " + (1000 + RANDOM.nextInt(9000));
            case 1 -> "价格: ¥" + (1000 + RANDOM.nextInt(9000)) + "." + String.format("%02d", RANDOM.nextInt(100));
            case 2 -> "日期: " + generateUniqueDate();
            case 3 -> "电话号码: 1" + (RANDOM.nextInt(9) + 3) + String.format("%09d", RANDOM.nextInt(1000000000));
            case 4 -> "测量值: " + generateMeasurement(difficultyLevel);
            default -> "数值: " + (100 + RANDOM.nextInt(900));
        };
    }

    private String generateUniqueDate() {
        int year = 1950 + RANDOM.nextInt(50);
        int month = RANDOM.nextInt(12) + 1;
        int day = RANDOM.nextInt(28) + 1;
        return String.format("%d年%d月%d日", year, month, day);
    }

    private String generateMeasurement(int difficultyLevel) {
        List<String> units = Arrays.asList("kg", "g", "m", "km", "cm", "℃");
        String unit = units.get(RANDOM.nextInt(units.size()));
        int baseValue = RANDOM.nextInt(100) + 10;
        
        if (difficultyLevel >= 3) {
            double decimal = baseValue + RANDOM.nextDouble() * 10;
            return String.format("重量: %.1f%s", decimal, unit);
        }
        
        return String.format("数值: %d%s", baseValue, unit);
    }

    private String generateFakeFactContent() {
        List<String> allFakes = new ArrayList<>();
        allFakes.addAll(FAKE_FACTS);
        allFakes.addAll(ADDITIONAL_FACTS);
        return allFakes.get(RANDOM.nextInt(allFakes.size()));
    }

    private String generateFakeTextContent() {
        List<String> allTexts = new ArrayList<>();
        allTexts.addAll(FAKE_TEXTS);
        allTexts.addAll(ADDITIONAL_TEXTS);
        return allTexts.get(RANDOM.nextInt(allTexts.size()));
    }

    public void mixFakeItemsWithReal(List<GameItem> realItems, List<GameItem> fakeItems) {
        List<GameItem> allItems = new ArrayList<>(realItems);
        allItems.addAll(fakeItems);
        
        Collections.shuffle(allItems);
        
        for (int i = 0; i < allItems.size(); i++) {
            allItems.get(i).setItemIndex(i);
        }
        
        realItems.clear();
        realItems.addAll(allItems);
    }

    public int calculateFakeItemCount(int difficultyLevel, int realItemCount) {
        int minFake = 1;
        int maxFake = 3;
        
        if (difficultyLevel >= 4) {
            minFake = 2;
            maxFake = 4;
        } else if (difficultyLevel >= 2) {
            maxFake = 3;
        }
        
        int maxPossible = Math.min(maxFake, Math.max(1, realItemCount / 2));
        int fakeCount = minFake + RANDOM.nextInt(Math.max(1, maxPossible - minFake + 1));
        
        return Math.min(fakeCount, maxPossible);
    }
}
