package com.game.memoryoffset.service;

import com.game.memoryoffset.entity.GameItem;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class ContentModifierService {

    private static final Random RANDOM = new Random();

    private static final Map<String, String> WORD_REPLACEMENTS = new HashMap<>() {{
        put("很好", "晴朗");
        put("喜欢", "热爱");
        put("阅读", "观看");
        put("书籍", "电影");
        put("咖啡", "茶");
        put("饮品", "饮料");
        put("音乐", "绘画");
        put("快乐", "愉悦");
        put("运动", "健身");
        put("健康", "强壮");
        put("春天", "夏季");
        put("秋天", "冬季");
        put("夜晚", "黄昏");
        put("海洋", "陆地");
        put("森林", "草原");
        put("今天", "昨天");
        put("明天", "后天");
        put("我", "我们");
        put("是", "为");
        put("能", "会");
        put("带来", "给予");
        put("有益", "有助于");
        put("万物", "一切");
        put("复苏", "生长");
        put("果实", "庄稼");
        put("成熟", "丰收");
        put("星光", "月光");
        put("璀璨", "闪烁");
        put("辽阔", "广阔");
        put("无边", "无际");
        put("郁郁", "葱葱");
        put("葱葱", "勃勃");
    }};

    private static final List<String> FACT_MODIFICATIONS = Arrays.asList(
            "地球的半径约为6371公里", "地球的半径约为7361公里",
            "水的化学式是H2O", "水的化学式是CO2",
            "光速约为每秒30万公里", "光速约为每秒20万公里",
            "一年有365天", "一年有356天",
            "中国的首都是北京", "中国的首都是上海",
            "太阳是一颗恒星", "太阳是一颗行星",
            "月亮是地球的卫星", "月亮是火星的卫星",
            "人体有206块骨头", "人体有208块骨头",
            "DNA是脱氧核糖核酸的缩写", "DNA是核糖核酸的缩写",
            "长城是中国的世界文化遗产", "故宫是中国的世界文化遗产",
            "珠穆朗玛峰是世界最高峰", "乞力马扎罗是世界最高峰",
            "太平洋是世界最大的海洋", "大西洋是世界最大的海洋",
            "企鹅生活在南极", "企鹅生活在北极",
            "长颈鹿是世界最高的动物", "大象是世界最高的动物",
            "蜜蜂可以酿造蜂蜜", "蚂蚁可以酿造蜂蜜"
    );

    public void modifyItems(List<GameItem> items, double modifyPercentageMin, double modifyPercentageMax) {
        int totalCount = items.size();
        double modifyPercentage = modifyPercentageMin + RANDOM.nextDouble() * (modifyPercentageMax - modifyPercentageMin);
        int modifyCount = (int) Math.ceil(totalCount * modifyPercentage);
        
        if (modifyCount < 1 && totalCount > 1) {
            modifyCount = 1;
        }
        if (modifyCount >= totalCount && totalCount > 1) {
            modifyCount = totalCount - 1;
        }

        List<GameItem> shuffled = new ArrayList<>(items);
        Collections.shuffle(shuffled);

        for (int i = 0; i < modifyCount && i < shuffled.size(); i++) {
            GameItem item = shuffled.get(i);
            String modifiedContent = modifyContent(item.getOriginalContent(), item.getItemType());
            item.setModifiedContent(modifiedContent);
            item.setIsModified(true);
        }
    }

    private String modifyContent(String originalContent, String itemType) {
        return switch (itemType) {
            case "number" -> modifyNumberContent(originalContent);
            case "fact" -> modifyFactContent(originalContent);
            case "text" -> modifyTextContent(originalContent);
            default -> modifyTextContent(originalContent);
        };
    }

    private String modifyNumberContent(String original) {
        int modifyType = RANDOM.nextInt(3);
        
        return switch (modifyType) {
            case 0 -> modifyNumbers(original);
            case 1 -> modifyDate(original);
            case 2 -> modifyPhoneNumber(original);
            default -> modifyNumbers(original);
        };
    }

    private String modifyNumbers(String original) {
        Pattern pattern = Pattern.compile("\\d+");
        Matcher matcher = pattern.matcher(original);
        StringBuffer result = new StringBuffer();
        
        while (matcher.find()) {
            int number = Integer.parseInt(matcher.group());
            int delta = RANDOM.nextInt(100) - 50;
            if (delta == 0) {
                delta = RANDOM.nextBoolean() ? 1 : -1;
            }
            int newNumber = Math.max(0, number + delta);
            matcher.appendReplacement(result, String.valueOf(newNumber));
        }
        matcher.appendTail(result);
        
        String modified = result.toString();
        if (modified.equals(original)) {
            return original + " (修改)";
        }
        return modified;
    }

    private String modifyDate(String original) {
        if (!original.contains("年") || !original.contains("月") || !original.contains("日")) {
            return modifyNumbers(original);
        }
        
        Pattern pattern = Pattern.compile("(\\d+)年(\\d+)月(\\d+)日");
        Matcher matcher = pattern.matcher(original);
        
        if (matcher.find()) {
            int year = Integer.parseInt(matcher.group(1));
            int month = Integer.parseInt(matcher.group(2));
            int day = Integer.parseInt(matcher.group(3));
            
            int modifyType = RANDOM.nextInt(3);
            switch (modifyType) {
                case 0 -> year += RANDOM.nextInt(10) - 5;
                case 1 -> {
                    month += RANDOM.nextInt(6) - 3;
                    month = Math.max(1, Math.min(12, month));
                }
                case 2 -> {
                    day += RANDOM.nextInt(10) - 5;
                    day = Math.max(1, Math.min(28, day));
                }
            }
            
            return matcher.replaceFirst(String.format("%d年%d月%d日", year, month, day));
        }
        
        return modifyNumbers(original);
    }

    private String modifyPhoneNumber(String original) {
        if (!original.contains("电话")) {
            return modifyNumbers(original);
        }
        
        Pattern pattern = Pattern.compile("1[3-9]\\d{9}");
        Matcher matcher = pattern.matcher(original);
        
        if (matcher.find()) {
            String phone = matcher.group();
            StringBuilder newPhone = new StringBuilder(phone);
            int pos = RANDOM.nextInt(9) + 1;
            int oldDigit = Character.getNumericValue(newPhone.charAt(pos));
            int newDigit = (oldDigit + RANDOM.nextInt(9) + 1) % 10;
            newPhone.setCharAt(pos, Character.forDigit(newDigit, 10));
            return matcher.replaceFirst(newPhone.toString());
        }
        
        return modifyNumbers(original);
    }

    private String modifyFactContent(String original) {
        for (int i = 0; i < FACT_MODIFICATIONS.size(); i += 2) {
            if (original.equals(FACT_MODIFICATIONS.get(i))) {
                return FACT_MODIFICATIONS.get(i + 1);
            }
            if (original.equals(FACT_MODIFICATIONS.get(i + 1))) {
                return FACT_MODIFICATIONS.get(i);
            }
        }
        
        return modifyTextContent(original);
    }

    private String modifyTextContent(String original) {
        int modifyType = RANDOM.nextInt(4);
        
        return switch (modifyType) {
            case 0 -> replaceWords(original);
            case 1 -> addOrRemoveWord(original);
            case 2 -> shufflePartial(original);
            case 3 -> replaceNumbers(original);
            default -> replaceWords(original);
        };
    }

    private String replaceWords(String original) {
        String result = original;
        boolean replaced = false;
        
        List<Map.Entry<String, String>> entries = new ArrayList<>(WORD_REPLACEMENTS.entrySet());
        Collections.shuffle(entries);
        
        for (Map.Entry<String, String> entry : entries) {
            if (result.contains(entry.getKey())) {
                result = result.replace(entry.getKey(), entry.getValue());
                replaced = true;
                break;
            }
        }
        
        if (!replaced) {
            result = addOrRemoveWord(original);
        }
        
        return result;
    }

    private String addOrRemoveWord(String original) {
        String[] words = original.split("");
        if (words.length < 3) {
            return original + "…";
        }
        
        if (RANDOM.nextBoolean() && words.length > 5) {
            int removePos = RANDOM.nextInt(words.length - 2) + 1;
            StringBuilder result = new StringBuilder();
            for (int i = 0; i < words.length; i++) {
                if (i != removePos) {
                    result.append(words[i]);
                }
            }
            String modified = result.toString();
            return modified.equals(original) ? original + "（修改）" : modified;
        } else {
            String[] addWords = {"的", "了", "着", "啊", "呢", "吧"};
            int insertPos = RANDOM.nextInt(words.length - 1) + 1;
            StringBuilder result = new StringBuilder();
            for (int i = 0; i < words.length; i++) {
                result.append(words[i]);
                if (i == insertPos) {
                    result.append(addWords[RANDOM.nextInt(addWords.length)]);
                }
            }
            return result.toString();
        }
    }

    private String shufflePartial(String original) {
        if (original.length() < 6) {
            return addOrRemoveWord(original);
        }
        
        char[] chars = original.toCharArray();
        int start = RANDOM.nextInt(chars.length - 3);
        int end = Math.min(start + 2 + RANDOM.nextInt(3), chars.length - 1);
        
        List<Character> subList = new ArrayList<>();
        for (int i = start; i <= end; i++) {
            subList.add(chars[i]);
        }
        Collections.shuffle(subList);
        
        for (int i = start; i <= end; i++) {
            chars[i] = subList.get(i - start);
        }
        
        String modified = new String(chars);
        return modified.equals(original) ? addOrRemoveWord(original) : modified;
    }

    private String replaceNumbers(String original) {
        if (!original.matches(".*\\d.*")) {
            return replaceWords(original);
        }
        return modifyNumbers(original);
    }
}
