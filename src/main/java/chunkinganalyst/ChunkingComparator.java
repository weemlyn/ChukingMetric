package chunkinganalyst;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.segment.TextSegment;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class ChunkingComparator {

    private final List<Document> testDocuments;
    private final List<SplitterFactory.SplitterConfig> splitterConfigs;
    private List<ChunkingResult> comparisonResults;

    public ChunkingComparator(List<Document> testDocuments) {
        this.testDocuments = testDocuments;
        this.splitterConfigs = SplitterFactory.getAllSplitters();
        this.comparisonResults = new ArrayList<>();
    }

    /**
     * 执行所有分块策略的对比
     */
    public List<ChunkingResult> runComparison() {
        System.out.println("🚀 开始 LangChain4j 1.0.0 分块策略对比");
        System.out.printf("📄 测试文档: %d 个\n", testDocuments.size());
        System.out.printf("🔧 对比策略: %d 种\n", splitterConfigs.size());
        System.out.println("=" .repeat(60));

        for (SplitterFactory.SplitterConfig config : splitterConfigs) {
            System.out.printf("正在测试: %s\n", config.getName());

            Instant start = Instant.now();
            List<TextSegment> allChunks = new ArrayList<>();

            try {
                // 对每个文档应用分块策略
                for (Document doc : testDocuments) {
                    List<TextSegment> chunks = config.getSplitter().split(doc);
                    allChunks.addAll(chunks);
                }

                Duration processingTime = Duration.between(start, Instant.now());

                ChunkingResult result = new ChunkingResult(
                        config.getName(),
                        config.getSplitter(),
                        allChunks,
                        processingTime
                );

                comparisonResults.add(result);

                System.out.printf("   ✅ 完成: %d 分块, 耗时: %dms\n",
                        allChunks.size(), processingTime.toMillis());

            } catch (Exception e) {
                System.out.printf("   ❌ 失败: %s\n", e.getMessage());
                e.printStackTrace();
            }
        }

        return comparisonResults;
    }



    /**
     * 生成对比报告
     */
    public void generateReport() {
        if (comparisonResults.isEmpty()) {
            runComparison();
        }

        // 按效率排序
        List<ChunkingResult> sortedResults = comparisonResults.stream()
                .sorted(Comparator.comparingDouble(this::calculateEfficiencyScore))
                .collect(Collectors.toList());

        System.out.println("\n" + "=".repeat(100));
        System.out.println("                      LangChain4j 1.0.0 分块策略对比报告");
        System.out.println("=".repeat(100));

        // 表头
        System.out.printf("%-35s %-8s %-12s %-10s %-8s %-8s %-12s%n",
                "策略", "分块数", "平均大小", "标准差", "最小", "最大", "耗时(ms)");
        System.out.println("-".repeat(100));

        // 数据行
        for (ChunkingResult result : sortedResults) {
            ChunkingMetrics metrics = result.getMetrics();
            System.out.printf("%-35s %-8d %-12.1f %-10.1f %-8d %-8d %-12d%n",
                    result.getStrategyName(),
                    metrics.getTotalChunks(),
                    metrics.getAverageChunkSize(),
                    metrics.getChunkSizeStdDev(),
                    metrics.getMinChunkSize(),
                    metrics.getMaxChunkSize(),
                    result.getProcessingTime().toMillis());
        }

        // 推荐最佳策略
        ChunkingResult bestResult = sortedResults.get(0);
        System.out.println("\n🎯 推荐最佳策略: " + bestResult.getStrategyName());
        System.out.printf("   理由: 综合效率最高 (分块数: %d, 平均大小: %.1f, 耗时: %dms)%n",
                bestResult.getMetrics().getTotalChunks(),
                bestResult.getMetrics().getAverageChunkSize(),
                bestResult.getProcessingTime().toMillis());
    }

    /**
     * 计算效率得分（越低越好）
     */
    public double calculateEfficiencyScore(ChunkingResult result) {
        ChunkingMetrics metrics = result.getMetrics();

        // 理想目标：分块数量适中(20-50)，大小均匀，处理时间短
        double chunkCountPenalty = Math.abs(metrics.getTotalChunks() - 35) / 35.0;
        double sizeStdPenalty = metrics.getChunkSizeStdDev() / 100.0;
        double timePenalty = result.getProcessingTime().toMillis() / 1000.0;

        return chunkCountPenalty * 0.5 + sizeStdPenalty * 0.3 + timePenalty * 0.2;
    }

    /**
     * 获取特定策略的结果详情
     */
    public void printStrategyDetails(String strategyName) {
        comparisonResults.stream()
                .filter(result -> result.getStrategyName().equals(strategyName))
                .findFirst()
                .ifPresent(this::printResultDetails);
    }

    private void printResultDetails(ChunkingResult result) {
        System.out.println("\n📋 策略详情: " + result.getStrategyName());
        System.out.println("分块数量: " + result.getMetrics().getTotalChunks());
        System.out.println("平均大小: " + result.getMetrics().getAverageChunkSize());
        System.out.println("大小标准差: " + result.getMetrics().getChunkSizeStdDev());
        System.out.println("最小分块: " + result.getMetrics().getMinChunkSize());
        System.out.println("最大分块: " + result.getMetrics().getMaxChunkSize());
        System.out.println("处理时间: " + result.getProcessingTime().toMillis() + "ms");

        // 显示前5个分块样本
        System.out.println("\n前5个分块样本:");
        result.getChunks().stream()
                .limit(5)
                .forEach(chunk -> {
                    String content = chunk.text();
                    String preview = content.length() > 100 ? content.substring(0, 100) + "..." : content;
                    System.out.printf("  [%d字符] %s%n", content.length(), preview);
                });
    }

    public List<ChunkingResult> getComparisonResults() {
        return comparisonResults;
    }
}