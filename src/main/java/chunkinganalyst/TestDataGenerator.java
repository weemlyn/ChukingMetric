package chunkinganalyst;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.Metadata;

import java.util.Arrays;
import java.util.List;

public class TestDataGenerator {

    /**
     * 创建多样化的测试文档
     */
    public static List<Document> createTestDocuments() {
        return Arrays.asList(
                createTechnicalDocument(),
                createNewsArticle(),
                createAcademicPaper(),
                createCodeDocument(),
                createMixedContentDocument()
        );
    }

    private static Document createTechnicalDocument() {
        String content = """
            在微服务架构中，服务发现是一个核心概念。它允许服务实例在启动时向注册中心注册自己的网络位置，
            其他服务可以通过查询注册中心来发现需要调用的服务实例。这种机制解决了在动态环境中服务实例
            网络地址变化的问题。常见的服务发现模式包括客户端发现和服务端发现。

            Spring Cloud提供了多种服务发现实现，如Eureka、Consul和Zookeeper。Eureka是Netflix开源的服务发现组件，
            它采用了AP设计，保证了高可用性。每个Eureka客户端都会定期向Eureka服务器发送心跳来维持注册状态。
            如果Eureka服务器在特定时间内没有收到某个实例的心跳，就会将该实例从注册表中删除。

            除了服务发现，微服务架构还需要考虑配置管理、熔断器、API网关等组件。这些组件共同构成了
            一个完整的微服务生态系统，帮助企业构建弹性、可扩展的分布式系统。
            """;

        Metadata metadata = Metadata.metadata("type", "technical")
                .put("topic", "microservices");

        return Document.from(content, metadata);
    }

    private static Document createNewsArticle() {
        String content = """
            人工智能在医疗领域的应用正以前所未有的速度发展。最近，一项发表在《自然医学》杂志上的研究显示，
            深度学习算法在早期癌症检测方面的准确率已经超过了人类专家。这项研究分析了超过10万张医学影像，
            结果表明AI系统能够识别出人类医生难以察觉的微小病变。

            研究人员表示，这项技术有望在未来几年内投入临床使用。它可以帮助医生进行更早期的诊断，
            从而提高治疗成功率。特别是在医疗资源匮乏的地区，AI辅助诊断可以大幅提升医疗服务的可及性。

            然而，专家们也警告说，AI技术在医疗领域的应用需要严格的监管和验证。确保算法的安全性、
            可靠性和公平性是目前面临的主要挑战。各国监管机构正在制定相应的指导原则，
            以确保AI医疗技术的健康发展。
            """;

        Metadata metadata = Metadata.metadata("type", "news")
                .put("topic", "AI_healthcare");

        return Document.from(content, metadata);
    }

    private static Document createAcademicPaper() {
        String content = """
            摘要：本研究探讨了基于Transformer的大语言模型在文本分类任务中的表现。我们比较了BERT、RoBERTa和DeBERTa
            三种模型在多个基准数据集上的性能。实验结果表明，在相同的训练数据下，DeBERTa在大多数任务上取得了最优结果。
            
            引言：近年来，预训练语言模型在自然语言处理领域取得了显著进展。这些模型通过在大规模文本语料上进行预训练，
            学习到了丰富的语言表示。其中，基于Transformer架构的模型表现尤为突出。
            
            方法：我们的实验使用了GLUE基准测试中的8个数据集，包括情感分析、自然语言推理、语义相似度等任务。
            所有模型都使用相同的超参数设置进行微调，以确保比较的公平性。
            
            结果：在MRPC数据集上，DeBERTa达到了92.1%的准确率，比BERT高出2.3个百分点。在SST-2情感分析任务中，
            DeBERTa的准确率为96.4%，同样优于其他模型。这些结果证明了模型架构改进的有效性。
            """;

        Metadata metadata = Metadata.metadata("type", "academic")
                .put("topic", "NLP_research");

        return Document.from(content, metadata);
    }

    private static Document createCodeDocument() {
        String content = """
            public class UserService {
                private final UserRepository userRepository;
                private final EmailService emailService;
                
                public UserService(UserRepository userRepository, EmailService emailService) {
                    this.userRepository = userRepository;
                    this.emailService = emailService;
                }
                
                /**
                 * 创建新用户并发送欢迎邮件
                 */
                public User createUser(String username, String email, String password) {
                    // 验证输入参数
                    if (username == null || username.trim().isEmpty()) {
                        throw new IllegalArgumentException("用户名不能为空");
                    }
                    
                    // 检查用户是否已存在
                    if (userRepository.findByUsername(username).isPresent()) {
                        throw new UserAlreadyExistsException("用户已存在: " + username);
                    }
                    
                    // 创建用户实体
                    User user = new User(username, email, passwordEncoder.encode(password));
                    User savedUser = userRepository.save(user);
                    
                    // 发送欢迎邮件
                    emailService.sendWelcomeEmail(email, username);
                    
                    return savedUser;
                }
                
                /**
                 * 根据ID查找用户
                 */
                public Optional<User> findById(Long id) {
                    return userRepository.findById(id);
                }
            }
            """;

        Metadata metadata = Metadata.metadata("type", "code")
                .put("language", "java");

        return Document.from(content, metadata);
    }

    private static Document createMixedContentDocument() {
        String content = """
            项目进度报告
            ===========
            
            项目名称: 智能客服系统开发
            报告周期: 2024年第一季度
            
            1. 已完成工作
            -----------
            - 用户认证模块开发完成
            - 对话管理核心功能实现
            - 知识库检索功能初步完成
            
            2. 当前问题
            ---------
            - 检索性能需要优化，目前响应时间超过500ms
            - 多轮对话上下文管理存在内存泄漏风险
            - 测试覆盖率目前只有65%，需要提升到80%
            
            3. 下一步计划
            -----------
            - 优化向量检索算法，目标响应时间<200ms
            - 实现对话上下文压缩机制
            - 增加集成测试用例，目标覆盖率85%
            
            技术决策记录:
            * 选择使用LangChain4j 1.0.0作为LLM集成框架
            * 采用PostgreSQL作为主要数据存储
            * 使用Redis缓存热点数据和会话状态
            """;

        Metadata metadata = Metadata.metadata("type", "mixed")
                .put("format", "markdown");

        return Document.from(content, metadata);
    }
}
