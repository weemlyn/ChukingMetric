package chunkinganalyst;

import dev.langchain4j.data.segment.TextSegment;

import java.util.List;

/**
 * 分析指标类
 *
 * 关键统计概念：
 *
 * 平均值：了解典型的块大小
 *
 * 标准差：衡量块大小的波动程度（越小越稳定）
 *
 * 极值：识别异常大小的块
 */
public class ChunkingMetrics {
    // 基础统计指标
    private final int totalChunks;        // 总块数
    private final double averageChunkSize; // 平均大小（字符）
    private final double chunkSizeStdDev;  // 大小标准差
    private final int totalCharacters;     // 总字符数

    // 极值统计
    private final int minChunkSize;        // 最小块大小
    private final int maxChunkSize;        // 最大块大小

    public ChunkingMetrics(List<TextSegment> chunks) {
        this.totalChunks = chunks.size();

        // 计算切片长度大小统计
        double[] sizes = chunks.stream()
                .mapToDouble(chunk -> chunk.text().length())
                .toArray();// 提取每个文档的长度

        this.averageChunkSize = calculateMean(sizes);// 计算平均值
        this.chunkSizeStdDev = calculateStdDev(sizes);// 计算标准差
        this.totalCharacters = (int) calculateSum(sizes);// 计算总和
        this.minChunkSize = (int) calculateMin(sizes);// 最小值
        this.maxChunkSize = (int) calculateMax(sizes);// 最大值
    }

    // 统计计算方法保持不变...
    private double calculateMean(double[] values) {
        if (values.length == 0) return 0;
        double sum = 0;
        for (double value : values) {
            sum += value;
        }
        return sum / values.length;
    }

    private double calculateStdDev(double[] values) {
        if (values.length == 0) return 0;
        double mean = calculateMean(values);
        double sumSquaredDiff = 0;
        for (double value : values) {
            double diff = value - mean;
            sumSquaredDiff += diff * diff;
        }
        return Math.sqrt(sumSquaredDiff / values.length);
    }

    private double calculateSum(double[] values) {
        double sum = 0;
        for (double value : values) {
            sum += value;
        }
        return sum;
    }

    private double calculateMin(double[] values) {
        if (values.length == 0) return 0;
        double min = values[0];
        for (double value : values) {
            if (value < min) min = value;
        }
        return min;
    }

    private double calculateMax(double[] values) {
        if (values.length == 0) return 0;
        double max = values[0];
        for (double value : values) {
            if (value > max) max = value;
        }
        return max;
    }

    // Getters
    public int getTotalChunks() { return totalChunks; }
    public double getAverageChunkSize() { return averageChunkSize; }
    public double getChunkSizeStdDev() { return chunkSizeStdDev; }
    public int getTotalCharacters() { return totalCharacters; }
    public int getMinChunkSize() { return minChunkSize; }
    public int getMaxChunkSize() { return maxChunkSize; }
}
