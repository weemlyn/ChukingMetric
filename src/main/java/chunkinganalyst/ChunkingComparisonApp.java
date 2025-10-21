package chunkinganalyst;

import dev.langchain4j.data.document.Document;

import java.util.List;

public class ChunkingComparisonApp {

    public static void main(String[] args) {
        System.out.println("🚀 LangChain4j 1.0.0 分块策略对比工具");
        System.out.println("==========================================\n");

        try {
            // 1. 准备测试数据
            List<Document> testDocuments = TestDataGenerator.createTestDocuments();
            System.out.println("✅ 测试数据准备完成");

            // 2. 初始化对比器
            ChunkingComparator comparator = new ChunkingComparator(testDocuments);

            // 3. 执行对比分析
            comparator.runComparison();

            // 4. 生成详细报告
            comparator.generateReport();

            // 5. 显示最佳策略的详细信息
            System.out.println("\n" + "=".repeat(60));
            System.out.println("最佳策略详细分析");
            System.out.println("=".repeat(60));

            // 使用 ChunkingComparator 内部的方法获取最佳策略
            List<ChunkingResult> results = comparator.getComparisonResults();
            if (!results.isEmpty()) {
                // 使用流操作找到最佳策略
                results.stream()
                        .min((r1, r2) -> Double.compare(
                                comparator.calculateEfficiencyScore(r1),
                                comparator.calculateEfficiencyScore(r2)
                        ))
                        .ifPresent(bestResult ->
                                comparator.printStrategyDetails(bestResult.getStrategyName()));
            }

            System.out.println("\n🎉 对比分析完成！");

        } catch (Exception e) {
            System.err.println("❌ 程序执行失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
