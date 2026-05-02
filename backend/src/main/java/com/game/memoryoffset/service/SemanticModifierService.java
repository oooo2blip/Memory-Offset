package com.game.memoryoffset.service;

import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class SemanticModifierService {

    private static final Random RANDOM = new Random();

    public static final String MODIFY_TYPE_SYNONYM = "synonym";
    public static final String MODIFY_TYPE_SLIGHT_NUMBER = "slight_number";
    public static final String MODIFY_TYPE_UNIT = "unit";
    public static final String MODIFY_TYPE_WORD_ORDER = "word_order";
    public static final String MODIFY_TYPE_FACT = "fact";
    public static final String MODIFY_TYPE_OBVIOUS = "obvious";

    private static final Map<String, List<String>> SYNONYM_MAP = new HashMap<>() {{
        put("红色", Arrays.asList("深红", "鲜红", "赤色", "红色系", "暖红色"));
        put("蓝色", Arrays.asList("深蓝", "天蓝", "湛蓝", "蓝色系", "蔚蓝色"));
        put("绿色", Arrays.asList("深绿", "草绿", "翠绿", "绿色系", "碧绿色"));
        put("很好", Arrays.asList("不错", "很棒", "挺好", "相当好", "非常好"));
        put("喜欢", Arrays.asList("喜爱", "钟爱", "喜欢", "挺喜欢", "很喜欢"));
        put("阅读", Arrays.asList("看", "浏览", "翻阅", "读", "阅读"));
        put("书籍", Arrays.asList("书", "图书", "读物", "书本", "书籍"));
        put("咖啡", Arrays.asList("拿铁", "美式", "卡布奇诺", "咖啡饮品", "浓咖啡"));
        put("饮品", Arrays.asList("饮料", "喝的", "饮品", "饮料类", "液体食物"));
        put("音乐", Arrays.asList("歌曲", "乐曲", "音乐作品", "曲调", "旋律"));
        put("快乐", Arrays.asList("高兴", "开心", "愉悦", "欢乐", "愉快"));
        put("运动", Arrays.asList("锻炼", "健身", "活动", "体育运动", "体能训练"));
        put("健康", Arrays.asList("健壮", "强健", "健康", "身体好", "状态好"));
        put("春天", Arrays.asList("春季", "春日", "春天时节", "阳春", "春"));
        put("秋天", Arrays.asList("秋季", "秋日", "秋天时节", "金秋", "秋"));
        put("夜晚", Arrays.asList("晚上", "夜里", "晚间", "深夜", "夜晚时分"));
        put("海洋", Arrays.asList("大海", "海域", "海洋", "海面", "深海"));
        put("森林", Arrays.asList("树林", "林区", "森林地带", "林木", "丛林"));
        put("今天", Arrays.asList("今日", "今天", "这天", "当天"));
        put("明天", Arrays.asList("明日", "明天", "隔天", "次日"));
        put("万物", Arrays.asList("一切", "所有事物", "万物", "一切事物"));
        put("复苏", Arrays.asList("苏醒", "恢复", "复苏", "恢复生机"));
        put("果实", Arrays.asList("果子", "水果", "果实", "收获物"));
        put("成熟", Arrays.asList("长成", "熟透", "成熟", "发育成熟"));
        put("星光", Arrays.asList("星星", "星辰", "星光", "星光照耀"));
        put("璀璨", Arrays.asList("闪耀", "明亮", "璀璨", "光彩夺目"));
        put("辽阔", Arrays.asList("广阔", "宽广", "辽阔", "无边无际"));
        put("无边", Arrays.asList("无际", "无尽", "无边", "没有边界"));
        put("郁郁", Arrays.asList("葱葱", "茂盛", "郁郁", "繁茂"));
        put("葱葱", Arrays.asList("郁郁", "翠绿", "葱葱", "绿油油"));
    }};

    private static final Map<String, String> UNIT_CONVERSIONS = new HashMap<>() {{
        put("kg", "公斤");
        put("公斤", "kg");
        put("g", "克");
        put("克", "g");
        put("m", "米");
        put("米", "m");
        put("km", "公里");
        put("公里", "km");
        put("cm", "厘米");
        put("厘米", "cm");
        put("℃", "摄氏度");
        put("摄氏度", "℃");
        put("元", "块");
        put("块", "元");
    }};

    private static final List<String> UNIT_PATTERNS = Arrays.asList(
            "kg", "公斤", "g", "克", "m", "米", "km", "公里", "cm", "厘米",
            "℃", "摄氏度", "元", "块"
    );

    public ModificationResult modifyContentSemantically(String originalContent, String itemType, int difficultyLevel) {
        int strategyCount = getStrategyCountByDifficulty(difficultyLevel);
        List<String> usedStrategies = new ArrayList<>();
        
        String currentContent = originalContent;
        String finalModifyType = "";
        
        for (int i = 0; i < strategyCount; i++) {
            ModificationResult result = applyRandomStrategy(currentContent, itemType, usedStrategies);
            if (result != null && !result.getModifiedContent().equals(currentContent)) {
                currentContent = result.getModifiedContent();
                finalModifyType = result.getModifyType();
                usedStrategies.add(result.getModifyType());
            }
        }
        
        if (currentContent.equals(originalContent)) {
            ModificationResult fallback = applyObviousModification(originalContent, itemType);
            return new ModificationResult(fallback.getModifiedContent(), fallback.getModifyType());
        }
        
        return new ModificationResult(currentContent, finalModifyType);
    }

    private int getStrategyCountByDifficulty(int difficultyLevel) {
        return switch (difficultyLevel) {
            case 1, 2 -> 1;
            case 3, 4 -> 2;
            case 5 -> RANDOM.nextBoolean() ? 2 : 3;
            default -> 1;
        };
    }

    private ModificationResult applyRandomStrategy(String content, String itemType, List<String> usedStrategies) {
        List<String> availableStrategies = new ArrayList<>(Arrays.asList(
                MODIFY_TYPE_SYNONYM,
                MODIFY_TYPE_SLIGHT_NUMBER,
                MODIFY_TYPE_UNIT,
                MODIFY_TYPE_WORD_ORDER
        ));
        
        availableStrategies.removeAll(usedStrategies);
        if (availableStrategies.isEmpty()) {
            return null;
        }
        
        Collections.shuffle(availableStrategies);
        
        for (String strategy : availableStrategies) {
            ModificationResult result = applyStrategy(content, itemType, strategy);
            if (result != null && !result.getModifiedContent().equals(content)) {
                return result;
            }
        }
        
        return null;
    }

    private ModificationResult applyStrategy(String content, String itemType, String strategy) {
        return switch (strategy) {
            case MODIFY_TYPE_SYNONYM -> applySynonymReplacement(content);
            case MODIFY_TYPE_SLIGHT_NUMBER -> applySlightNumberPerturbation(content);
            case MODIFY_TYPE_UNIT -> applyUnitChange(content);
            case MODIFY_TYPE_WORD_ORDER -> applyWordOrderChange(content);
            default -> null;
        };
    }

    private ModificationResult applySynonymReplacement(String content) {
        List<Map.Entry<String, List<String>>> entries = new ArrayList<>(SYNONYM_MAP.entrySet());
        Collections.shuffle(entries);
        
        for (Map.Entry<String, List<String>> entry : entries) {
            String keyword = entry.getKey();
            if (content.contains(keyword)) {
                List<String> synonyms = entry.getValue();
                String synonym = synonyms.get(RANDOM.nextInt(synonyms.size()));
                if (!synonym.equals(keyword)) {
                    String modified = content.replaceFirst(Pattern.quote(keyword), synonym);
                    if (!modified.equals(content)) {
                        return new ModificationResult(modified, MODIFY_TYPE_SYNONYM);
                    }
                }
            }
        }
        
        return null;
    }

    private ModificationResult applySlightNumberPerturbation(String content) {
        Pattern numberPattern = Pattern.compile("(\\d+\\.?\\d*)");
        Matcher matcher = numberPattern.matcher(content);
        
        List<int[]> numberPositions = new ArrayList<>();
        while (matcher.find()) {
            numberPositions.add(new int[]{matcher.start(), matcher.end()});
        }
        
        if (numberPositions.isEmpty()) {
            return null;
        }
        
        int[] selectedPos = numberPositions.get(RANDOM.nextInt(numberPositions.size()));
        String numberStr = content.substring(selectedPos[0], selectedPos[1]);
        
        try {
            double number = Double.parseDouble(numberStr);
            double delta;
            
            if (number >= 100) {
                delta = RANDOM.nextBoolean() ? 1 : -1;
            } else if (number >= 10) {
                delta = RANDOM.nextBoolean() ? 1 : -1;
            } else if (number >= 1) {
                delta = (RANDOM.nextBoolean() ? 0.5 : -0.5);
            } else {
                delta = RANDOM.nextBoolean() ? 0.1 : -0.1;
            }
            
            double newNumber = number + delta;
            if (newNumber < 0) newNumber = number - delta;
            
            String newNumberStr;
            if (numberStr.contains(".")) {
                newNumberStr = String.format("%.1f", newNumber);
            } else {
                newNumberStr = String.valueOf((int) Math.round(newNumber));
            }
            
            String modified = content.substring(0, selectedPos[0]) + newNumberStr + content.substring(selectedPos[1]);
            if (!modified.equals(content)) {
                return new ModificationResult(modified, MODIFY_TYPE_SLIGHT_NUMBER);
            }
        } catch (NumberFormatException ignored) {
        }
        
        return null;
    }

    private ModificationResult applyUnitChange(String content) {
        List<Map.Entry<String, String>> units = new ArrayList<>(UNIT_CONVERSIONS.entrySet());
        Collections.shuffle(units);
        
        for (Map.Entry<String, String> entry : units) {
            String originalUnit = entry.getKey();
            String targetUnit = entry.getValue();
            
            Pattern pattern = Pattern.compile("(\\d+\\.?\\d*)\\s*" + Pattern.quote(originalUnit));
            Matcher matcher = pattern.matcher(content);
            
            if (matcher.find()) {
                String numberStr = matcher.group(1);
                try {
                    double number = Double.parseDouble(numberStr);
                    double newNumber = number;
                    
                    if (originalUnit.equals("kg") && targetUnit.equals("公斤")) {
                        newNumber = number;
                    } else if (originalUnit.equals("公斤") && targetUnit.equals("kg")) {
                        newNumber = number;
                    } else if (originalUnit.equals("g") && targetUnit.equals("克")) {
                        newNumber = number;
                    } else if (originalUnit.equals("克") && targetUnit.equals("g")) {
                        newNumber = number;
                    } else {
                        if (RANDOM.nextBoolean()) {
                            newNumber = number * (1 + (RANDOM.nextDouble() * 0.1 - 0.05));
                        }
                    }
                    
                    String newNumberStr;
                    if (numberStr.contains(".")) {
                        newNumberStr = String.format("%.1f", newNumber);
                    } else {
                        newNumberStr = String.valueOf((int) Math.round(newNumber));
                    }
                    
                    String replacement = newNumberStr + targetUnit;
                    String modified = matcher.replaceFirst(replacement);
                    
                    if (!modified.equals(content)) {
                        return new ModificationResult(modified, MODIFY_TYPE_UNIT);
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        
        return null;
    }

    private ModificationResult applyWordOrderChange(String content) {
        if (content.length() < 8) {
            return null;
        }
        
        List<String> separators = Arrays.asList("，", "。", "！", "？", "；", " ");
        
        for (String separator : separators) {
            if (content.contains(separator)) {
                String[] parts = content.split(Pattern.quote(separator), -1);
                if (parts.length >= 2) {
                    List<String> partList = new ArrayList<>(Arrays.asList(parts));
                    
                    int swapStart = RANDOM.nextInt(Math.max(1, partList.size() - 1));
                    if (swapStart + 1 < partList.size()) {
                        Collections.swap(partList, swapStart, swapStart + 1);
                    }
                    
                    String modified = String.join(separator, partList);
                    if (!modified.equals(content) && !modified.isEmpty()) {
                        return new ModificationResult(modified, MODIFY_TYPE_WORD_ORDER);
                    }
                }
            }
        }
        
        if (content.length() > 10) {
            char[] chars = content.toCharArray();
            int start = RANDOM.nextInt(chars.length - 4);
            int end = Math.min(start + 3 + RANDOM.nextInt(2), chars.length - 1);
            
            List<Character> subList = new ArrayList<>();
            for (int i = start; i <= end; i++) {
                subList.add(chars[i]);
            }
            
            if (subList.size() >= 3) {
                Collections.shuffle(subList);
                for (int i = start; i <= end; i++) {
                    chars[i] = subList.get(i - start);
                }
                
                String modified = new String(chars);
                if (!modified.equals(content)) {
                    return new ModificationResult(modified, MODIFY_TYPE_WORD_ORDER);
                }
            }
        }
        
        return null;
    }

    private ModificationResult applyObviousModification(String content, String itemType) {
        Pattern numberPattern = Pattern.compile("(\\d+)");
        Matcher matcher = numberPattern.matcher(content);
        
        if (matcher.find()) {
            int start = matcher.start();
            int end = matcher.end();
            String numberStr = content.substring(start, end);
            
            try {
                int number = Integer.parseInt(numberStr);
                int delta = RANDOM.nextInt(100) - 50;
                if (delta == 0) delta = 10;
                int newNumber = Math.max(0, number + delta);
                
                String modified = content.substring(0, start) + newNumber + content.substring(end);
                return new ModificationResult(modified, MODIFY_TYPE_OBVIOUS);
            } catch (NumberFormatException ignored) {
            }
        }
        
        String[] addWords = {"非常", "很", "挺", "真的", "实在"};
        String modified = addWords[RANDOM.nextInt(addWords.length)] + content;
        return new ModificationResult(modified, MODIFY_TYPE_OBVIOUS);
    }

    public static class ModificationResult {
        private final String modifiedContent;
        private final String modifyType;

        public ModificationResult(String modifiedContent, String modifyType) {
            this.modifiedContent = modifiedContent;
            this.modifyType = modifyType;
        }

        public String getModifiedContent() {
            return modifiedContent;
        }

        public String getModifyType() {
            return modifyType;
        }
    }
}
