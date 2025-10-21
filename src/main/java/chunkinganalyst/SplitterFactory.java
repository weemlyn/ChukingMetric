package chunkinganalyst;

import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.splitter.DocumentByParagraphSplitter;
import dev.langchain4j.data.document.splitter.DocumentBySentenceSplitter;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.segment.TextSegment;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SplitterFactory {

    /**
     * 创建递归字符分割器策略
     */
    public static List<SplitterConfig> createRecursiveSplitters() {
        List<SplitterConfig> splitters = new ArrayList<>();

        // 不同配置的递归分割器
        splitters.add(new SplitterConfig("RecursiveSplitter(500, 50)", DocumentSplitters.recursive(500, 50)));
        splitters.add(new SplitterConfig("RecursiveSplitter(1000, 100)", DocumentSplitters.recursive(1000, 100)));
        splitters.add(new SplitterConfig("RecursiveSplitter(200, 20)", DocumentSplitters.recursive(200, 20)));
        splitters.add(new SplitterConfig("RecursiveSplitter(500, 50)", DocumentSplitters.recursive(500, 50)));

        return splitters;
    }

    /**
     * 创建按段落分割器策略
     */
    public static List<SplitterConfig> createParagraphSplitters() {
        List<SplitterConfig> splitters = new ArrayList<>();

        splitters.add(new SplitterConfig("ParagraphSplitter(300, 30)", new DocumentByParagraphSplitter(300, 30)));
        splitters.add(new SplitterConfig("ParagraphSplitter(500, 50)", new DocumentByParagraphSplitter(500, 50)));
        splitters.add(new SplitterConfig("ParagraphSplitter(800, 80)", new DocumentByParagraphSplitter(800, 80)));

        return splitters;
    }

    /**
     * 创建按句子分割器策略
     */
    public static List<SplitterConfig> createSentenceSplitters() {
        List<SplitterConfig> splitters = new ArrayList<>();

        splitters.add(new SplitterConfig("SentenceSplitter(100, 10)", new DocumentBySentenceSplitter(100, 10)));
        splitters.add(new SplitterConfig("SentenceSplitter(200, 20)", new DocumentBySentenceSplitter(200, 20)));
        splitters.add(new SplitterConfig("SentenceSplitter(300, 30)", new DocumentBySentenceSplitter(300, 30)));

        return splitters;
    }


    /**
     * 定长字符切分（带重叠）
     */
    private static List<SplitterConfig> createFixedLengthSplitters() {
        List<SplitterConfig> splitters = new ArrayList<>();
        splitters.add(new SplitterConfig("FixedLength(256, 32)", fixedLengthSplitter(256, 32)));
        splitters.add(new SplitterConfig("FixedLength(512, 64)", fixedLengthSplitter(512, 64)));
        splitters.add(new SplitterConfig("FixedLength(1024, 128)", fixedLengthSplitter(1024, 128)));
        return splitters;
    }

    private static DocumentSplitter fixedLengthSplitter(int maxSize, int overlap) {
        return new DocumentSplitter() {
            @Override
            public List<TextSegment> split(Document document) {
                String text = document.text();
                List<TextSegment> segments = new ArrayList<>();
                if (text == null || text.isEmpty() || maxSize <= 0) {
                    return segments;
                }
                int step = Math.max(1, maxSize - Math.max(0, overlap));
                for (int start = 0; start < text.length(); start += step) {
                    int end = Math.min(text.length(), start + maxSize);
                    String piece = text.substring(start, end);
                    segments.add(TextSegment.from(piece));
                    if (end == text.length()) break;
                }
                return segments;
            }
        };
    }

    /**
     * 按行聚合切分（带重叠，按字符长度控制上限）
     */
    private static List<SplitterConfig> createLineBasedSplitters() {
        List<SplitterConfig> splitters = new ArrayList<>();
        splitters.add(new SplitterConfig("LineBased(400, 40)", lineBasedSplitter(400, 40)));
        splitters.add(new SplitterConfig("LineBased(800, 80)", lineBasedSplitter(800, 80)));
        return splitters;
    }

    private static DocumentSplitter lineBasedSplitter(int maxSize, int overlap) {
        return new DocumentSplitter() {
            @Override
            public List<TextSegment> split(Document document) {
                String text = document.text();
                List<TextSegment> segments = new ArrayList<>();
                if (text == null || text.isEmpty() || maxSize <= 0) {
                    return segments;
                }
                String[] lines = text.split("\n", -1);
                StringBuilder current = new StringBuilder();
                for (String line : lines) {
                    if (current.length() + line.length() + 1 > maxSize && current.length() > 0) {
                        String chunk = current.toString();
                        segments.add(TextSegment.from(chunk));
                        // 重叠：保留尾部 overlap 个字符
                        if (overlap > 0 && chunk.length() > 0) {
                            int from = Math.max(0, chunk.length() - overlap);
                            current.setLength(0);
                            current.append(chunk.substring(from));
                        } else {
                            current.setLength(0);
                        }
                    }
                    if (current.length() > 0) current.append('\n');
                    current.append(line);
                }
                if (current.length() > 0) {
                    segments.add(TextSegment.from(current.toString()));
                }
                return segments;
            }
        };
    }

    /**
     * 基于正则的句子切分（按中英文句末符），再聚合到上限并支持重叠
     */
    private static List<SplitterConfig> createRegexSentenceSplitters() {
        List<SplitterConfig> splitters = new ArrayList<>();
        splitters.add(new SplitterConfig("RegexSentence(300, 30)", regexSentenceSplitter(300, 30)));
        splitters.add(new SplitterConfig("RegexSentence(600, 60)", regexSentenceSplitter(600, 60)));
        return splitters;
    }

    private static DocumentSplitter regexSentenceSplitter(int maxSize, int overlap) {
        // 以中英文句末符号作为边界，并尽量保留分隔符
        final Pattern sentenceEnd = Pattern.compile("[^。！？.!?\n]+[。！？.!?]?\n?", Pattern.MULTILINE);
        return new DocumentSplitter() {
            @Override
            public List<TextSegment> split(Document document) {
                String text = document.text();
                List<TextSegment> segments = new ArrayList<>();
                if (text == null || text.isEmpty() || maxSize <= 0) {
                    return segments;
                }
                List<String> sentences = new ArrayList<>();
                Matcher m = sentenceEnd.matcher(text);
                while (m.find()) {
                    sentences.add(m.group());
                }
                // 聚合到 maxSize，支持重叠
                StringBuilder current = new StringBuilder();
                for (String sent : sentences) {
                    if (current.length() + sent.length() > maxSize && current.length() > 0) {
                        String chunk = current.toString();
                        segments.add(TextSegment.from(chunk));
                        if (overlap > 0 && chunk.length() > 0) {
                            int from = Math.max(0, chunk.length() - overlap);
                            current.setLength(0);
                            current.append(chunk.substring(from));
                        } else {
                            current.setLength(0);
                        }
                    }
                    current.append(sent);
                }
                if (current.length() > 0) {
                    segments.add(TextSegment.from(current.toString()));
                }
                return segments;
            }
        };
    }

    /**
     * 创建所有分块策略
     */
    public static List<SplitterConfig> getAllSplitters() {
        List<SplitterConfig> allSplitters = new ArrayList<>();

        // 递归分割器
        allSplitters.addAll(createRecursiveSplitters());

        // 段落分割器
        allSplitters.addAll(createParagraphSplitters());

        // 句子分割器
        allSplitters.addAll(createSentenceSplitters());

        // 自定义分割器：定长字符切分
        allSplitters.addAll(createFixedLengthSplitters());

        // 自定义分割器：按行聚合切分
        allSplitters.addAll(createLineBasedSplitters());

        // 自定义分割器：正则句子切分（中英文终止符）
        allSplitters.addAll(createRegexSentenceSplitters());

        return allSplitters;
    }

    /**
     * 分块器配置包装类
     */
    public static class SplitterConfig {
        private final String name;
        private final DocumentSplitter splitter;

        public SplitterConfig(String name, DocumentSplitter splitter) {
            this.name = name;
            this.splitter = splitter;
        }

        public String getName() { return name; }
        public DocumentSplitter getSplitter() { return splitter; }
    }


}
