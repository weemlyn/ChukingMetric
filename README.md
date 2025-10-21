# LangChain4j 1.0.0 分块对比

## 使用到的主要参数

- 分块策略类型:
  - 递归字符分块: `DocumentSplitters.recursive(maxSize, overlap)`
  - 按段落分块: `new DocumentByParagraphSplitter(maxSize, overlap)`
  - 按句子分块: `new DocumentBySentenceSplitter(maxSize, overlap)`
  - 定长字符分块: 自定义 `fixedLengthSplitter(maxSize, overlap)`
  - 按行聚合分块: 自定义 `lineBasedSplitter(maxSize, overlap)`
  - 正则句子分块: 自定义 `regexSentenceSplitter(maxSize, overlap)`

- 分块窗口与重叠配置:
  - 递归字符分块: `(200, 20)`, `(500, 50)`, `(1000, 100)`
  - 段落分块: `(300, 30)`, `(500, 50)`, `(800, 80)`
  - 句子分块: `(100, 10)`, `(200, 20)`, `(300, 30)`
  - 定长字符分块: `(256, 32)`, `(512, 64)`, `(1024, 128)`
  - 按行聚合分块: `(400, 40)`, `(800, 80)`
  - 正则句子分块: `(300, 30)`, `(600, 60)`

- 测试数据类型:
  - 技术文档、新闻文章、学术论文、代码文档、混合内容文档

- 运行记录参数:
  - 处理时间: 每种策略对全部测试文档分块的总耗时（毫秒）

## 程序计算并输出的数据

- 基础统计指标:
  - 总分块数 `totalChunks`
  - 平均分块大小（字符）`averageChunkSize`
  - 分块大小标准差 `chunkSizeStdDev`
  - 最小分块大小 `minChunkSize`
  - 最大分块大小 `maxChunkSize`
  - 总字符数 `totalCharacters`

- 性能与排序:
  - 处理时间（毫秒）`processingTime`
  - 效率得分（值越低越好）: 基于分块数偏离程度、大小标准差、处理时间的加权结果

## 统计指标的计算方式

设所有分块的字符长度为 `sizes = {s1, s2, ..., sN}`，`N = totalChunks`。

- 平均值 `averageChunkSize`:
  - `mean = (Σ si) / N`

- 标准差（总体标准差）`chunkSizeStdDev`:
  - `std = sqrt( (Σ (si - mean)^2) / N )`

- 极值与总和:
  - `minChunkSize = min(sizes)`
  - `maxChunkSize = max(sizes)`
  - `totalCharacters = Σ si`

- 效率得分（越低越好）:
  - `chunkCountPenalty = |totalChunks - 35| / 35.0`
  - `sizeStdPenalty = chunkSizeStdDev / 100.0`
  - `timePenalty = processingTimeMillis / 1000.0`
  - `score = 0.5 * chunkCountPenalty + 0.3 * sizeStdPenalty + 0.2 * timePenalty`
  
注：理想目标分块数量适中(20-50)，大小均匀，处理时间短

## 实际测试结果

- 测试规模:
  - 测试文档: 5个（技术文档、新闻文章、学术论文、代码文档、混合内容文档）
  - 对比策略: 17种（包含3种LangChain4j原生策略 + 3种自定义策略）

- 典型结果示例:
  - 分块数范围: 6-29个分块
  - 平均分块大小: 80-453字符
  - 处理时间: 0-7毫秒
  - 标准差范围: 17-262字符

- 最佳策略推荐:
  - 策略: `SentenceSplitter(100, 10)`
  - 分块数: 29个
  - 平均大小: 80.7字符
  - 标准差: 17.4字符
  - 处理时间: 4毫秒

- 完整对比结果表:
```
策略                                  分块数      平均大小         标准差        最小       最大       耗时(ms)      
----------------------------------------------------------------------------------------------------
SentenceSplitter(100, 10)           29       80.7         17.4       40       99       4           
RecursiveSplitter(200, 20)          18       137.1        39.2       48       200      4           
SentenceSplitter(200, 20)           14       168.2        41.5       45       200      4           
FixedLength(256, 32)                13       219.1        54.8       88       256      0           
ParagraphSplitter(500, 50)          7        362.7        43.2       294      419      1           
RecursiveSplitter(500, 50)          7        362.7        43.2       294      419      2           
RecursiveSplitter(500, 50)          7        362.7        43.2       294      419      7           
ParagraphSplitter(300, 30)          13       194.4        85.1       77       300      2           
RegexSentence(300, 30)               13       216.4        102.1      46       299      0           
LineBased(400, 40)                  9        305.8        100.7      87       391      0           
SentenceSplitter(300, 30)           12       196.4        116.4      15       299      4           
FixedLength(512, 64)                7        388.6        95.2       227      512      0           
RegexSentence(600, 60)              6        438.8        109.5      310      596      0           
ParagraphSplitter(800, 80)          6        423.5        133.6      311      715      1           
LineBased(800, 80)                  6        445.3        142.8      312      750      0           
RecursiveSplitter(1000, 100)        6        423.5        253.5      125      951      2           
FixedLength(1024, 128)              6        453.3        261.9      227      1024     0           
```
