package chunkinganalyst;

import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.segment.TextSegment;

import java.time.Duration;
import java.util.List;

public class ChunkingResult {

    private final String strategyName;      // 策略名称标识
    private final DocumentSplitter splitter; // 使用的分块器实例
    private final List<TextSegment> chunks;    // 分块后的文档列表
    private final Duration processingTime;  // 处理耗时
    private final ChunkingMetrics metrics;  // 计算好的指标

    // 构造函数在创建时自动计算指标
    public ChunkingResult(String strategyName, DocumentSplitter splitter,
                          List<TextSegment> chunks, Duration processingTime) {  // 改为 TextSegment
        this.strategyName = strategyName;
        this.splitter = splitter;
        this.chunks = chunks;
        this.processingTime = processingTime;
        this.metrics = new ChunkingMetrics(chunks);//自动计算指标！
    }
    //设计模式：这里使用了组合模式，将分块结果和其指标组合在一起，确保数据一致性。

    // Getters
    public String getStrategyName() { return strategyName; }
    public DocumentSplitter getSplitter() { return splitter; }
    public List<TextSegment> getChunks() { return chunks; }  // 改为 TextSegment
    public Duration getProcessingTime() { return processingTime; }
    public ChunkingMetrics getMetrics() { return metrics; }

    @Override
    public String toString() {
        return String.format("ChunkingResult{strategy='%s', chunks=%d, time=%dms, avgSize=%.1f}",
                strategyName, chunks.size(), processingTime.toMillis(),
                metrics.getAverageChunkSize());
    }
}
