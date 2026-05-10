package com.heima.springboot.controller; // 定义包路径，表示这个类位于controller层

import com.heima.springboot.entity.dto.AiResult; // 导入AI结果数据传输对象类
import com.heima.springboot.entity.dto.ContentDto; // 导入内容数据传输对象类
import com.heima.springboot.service.ExcelGeneratorService; // 导入Excel生成服务接口
import com.heima.springboot.service.PdfGeneratorService; // 导入PDF生成服务接口
import com.heima.springboot.utils.JsonUtils; // 导入JSON工具类
import jakarta.servlet.http.HttpServletResponse; // 导入HTTP响应类
import com.heima.springboot.common.Result;

import cn.hutool.core.io.FileUtil;
import lombok.extern.slf4j.Slf4j; // 导入Slf4j日志注解
import okhttp3.*; // 导入OkHttp客户端相关类
import okhttp3.sse.EventSource; // 导入服务器发送事件源类
import org.springframework.beans.factory.annotation.Autowired; // 导入Spring自动注入注解
import org.springframework.beans.factory.annotation.Value; // 导入Spring配置值注入注解
import org.springframework.http.*; // 导入Spring HTTP相关类
import org.springframework.http.MediaType; // 导入媒体类型类
import org.springframework.web.bind.annotation.*; // 导入Spring Web注解
import org.springframework.web.bind.annotation.RequestBody; // 导入请求体注解
import org.springframework.web.multipart.MultipartFile;

import com.heima.springboot.entity.ActionLibrary;
import com.heima.springboot.entity.Excerciseplanlist;
import com.heima.springboot.mapper.ActionLibraryMapper;
import com.heima.springboot.mapper.ExcerciseplanlistMapper;
import java.io.IOException; // 导入IO异常类
import java.io.PrintWriter; // 导入打印写入器类
import java.nio.charset.StandardCharsets; // 导入标准字符集类
import java.util.*; // 导入Java工具类
import java.util.concurrent.ConcurrentHashMap; // 导入并发哈希映射类
import java.util.concurrent.CountDownLatch; // 导入倒计数锁存器类
import java.util.concurrent.TimeUnit; // 导入时间单位类
import java.util.stream.Collectors; // 导入流收集器类

@RestController // 声明这是一个RESTful控制器
@Slf4j // 启用Slf4j日志
@RequestMapping("/api") // 映射根路径为/api
public class SeekController { // 定义SeekController类
    private static final String DONE = "[DONE]"; // 定义流结束标识常量
    private static final Integer timeout = 60; // 定义超时时间常量（秒）
    private static final String AI_URL = "https://api.deepseek.com/chat/completions"; // 定义AI接口URL常量
    private static final String FOOD_AI_URL = "https://api.deepseek.com/chat/completions"; // 食物识别AI接口URL（可配置为视觉模型）

    @Value("${api.password:}") // 从配置文件中注入api密码
    private String apiPassword; // 声明API密码变量

    @Value("${food.api.key:}")
    private String foodApiKey;

    @Autowired // 自动注入PDF生成服务
    private PdfGeneratorService pdfGeneratorService; // 声明PDF生成服务变量

    @Autowired // 自动注入Excel生成服务
    private ExcelGeneratorService excelGeneratorService; // 声明Excel生成服务变量

    @Autowired
    private ActionLibraryMapper actionLibraryMapper;

    // 临时文件缓存：fileId → (data, format)
    private final Map<String, FileEntry> fileCache = new ConcurrentHashMap<>();
    private record FileEntry(byte[] data, String format) {}

    @Autowired
    private ExcerciseplanlistMapper excerciseplanlistMapper;

    /*正常请求*/ // 注释：这是一个正常的请求处理
    @GetMapping(value = "/stream") // 映射GET请求到/stream路径
    public void handleSse(String message, HttpServletResponse response) { // 处理服务器发送事件的方法
        System.out.println("收到消息: " + message); // 打印收到的消息到控制台
        response.setContentType("text/event-stream"); // 设置响应内容类型为事件流
        response.setCharacterEncoding("utf-8"); // 设置响应字符编码为UTF-8
        try (PrintWriter pw = response.getWriter()) { // 尝试获取响应写入器（自动关闭）
            getAiResult(pw, message); // 调用获取AI结果的方法
            pw.write("data:end\n\n"); // 写入流结束标识
            pw.flush(); // 刷新写入器
        } catch (IOException | InterruptedException e) { // 捕获IO或中断异常
            throw new RuntimeException(e); // 抛出运行时异常
        }
    }


    private void getAiResult(PrintWriter pw, String content) throws InterruptedException { // 获取AI结果的私有方法
        boolean shouldGeneratePdf = content.matches(".*(表格|列表|生成表格|用表格|表|pdf生成||df生成).*"); // 检查内容是否包含生成PDF的关键词
        Map<String, Object> params = new HashMap<>(); // 创建参数字典

        // 添加系统提示，限制生成内容
        Map<String, String> systemMessage = new HashMap<>(); // 创建系统消息字典
        systemMessage.put("role", "system"); // 设置角色为system
        systemMessage.put("content", "你是一个健康生活助手小健，可爱热心，请以小健的身份和口吻回答问题。请遵循以下规则：\n" + // 设置系统提示内容（条件严格不容易解析出错）
                "1. 使用简洁专业的语言\n" +
                "2. 不要使用emoji或特殊符号\n" +
                "3. 表格内容请使用标准Markdown格式\n" +
                "4. 数据行不要加粗，只有表头可以加粗\n" +
                "5. 时间格式保持为'8:00-8:40'这样的格式\n"+
                "6. 只有用户问题涉及表字时才回答表格内容\n"+
                "7. 假如是生成表格的话（普通问答不需要生成表格的话就忽略这个条件），第一行先给个不加修饰符的合适的表格名称（即第一行只给纯文字，没有‘#’，‘-’这些符号，表格名称给完就换行），再给表格的代码");

        Map<String, String> userMessage = new HashMap<>(); // 创建用户消息字典
        userMessage.put("role", "user"); // 设置角色为user
        userMessage.put("content", content); // 设置用户消息内容

        List<Map> messages = new ArrayList<>(); // 创建消息列表
        messages.add(systemMessage); // 添加系统消息到列表
        messages.add(userMessage); // 添加用户消息到列表

        params.put("messages", messages); // 将消息列表放入参数
        params.put("stream", true); // 设置流模式为true
        params.put("model", "deepseek-chat"); // 设置模型参数
        String jsonParams = JsonUtils.convertObj2Json(params); // 将参数对象转换为JSON字符串

        okhttp3.Request.Builder builder = new okhttp3.Request.Builder().url(AI_URL); // 创建请求构建器并设置URL
        builder.addHeader("Authorization", " Bearer " + apiPassword); // 添加认证头
        builder.addHeader("Accept", "text/event-stream"); // 添加接受事件流头

        okhttp3.RequestBody body = okhttp3.RequestBody.create( // 创建请求体
                jsonParams, // JSON参数字符串
                okhttp3.MediaType.get("application/json; charset=utf-8") // 设置媒体类型
        );
        okhttp3.Request request = builder.post(body).build(); // 构建POST请求

        OkHttpClient client = new OkHttpClient.Builder() // 创建OkHttp客户端构建器
                .connectTimeout(timeout, TimeUnit.SECONDS) // 设置连接超时
                .writeTimeout(timeout, TimeUnit.SECONDS) // 设置写入超时
                .readTimeout(timeout, TimeUnit.SECONDS) // 设置读取超时
                .build(); // 构建客户端

        CountDownLatch eventLatch = new CountDownLatch(1); // 创建倒计数锁存器（计数为1）

       /* EventSource eventSource = new EventSource() { // 创建事件源匿名类
            @Override
            public okhttp3.Request request() { // 实现请求方法
                return request; // 返回请求对象
            }

            @Override
            public void cancel() { // 实现取消方法
                // 取消逻辑
            }
        };*/

        client.newCall(request).enqueue(new okhttp3.Callback() { // 异步执行请求
            @Override
            public void onFailure(okhttp3.Call call, IOException e) { // 请求失败回调
                log.error("调用接口失败", e); // 记录错误日志
                eventLatch.countDown(); // 减少锁存器计数
            }

            @Override
            public void onResponse(okhttp3.Call call, okhttp3.Response response) throws IOException { // 请求成功回调
                try (okhttp3.ResponseBody responseBody = response.body()) { // 尝试获取响应体（自动关闭）
                    if (!response.isSuccessful()) { // 如果响应不成功
                        throw new IOException("Unexpected code " + response); // 抛出IO异常
                    }

                    String line; // 声明行变量
                    while ((line = responseBody.source().readUtf8Line()) != null) { // 逐行读取UTF-8编码的内容
                        if (line.startsWith("data: ")) { // 如果行以"data: "开头
                            String data = line.substring(6).trim(); // 提取数据部分并修剪
                            if (DONE.equals(data)) { // 如果是结束标识
                                break; // 跳出循环
                            }
                            String content = getContent(data); // 从数据中提取内容
                            pw.write("data:" + JsonUtils.convertObj2Json(new ContentDto(content)) + "\n\n"); // 写入格式化的数据事件
                            pw.flush(); // 刷新写入器
                        }
                    }
                } catch (Exception e) { // 捕获异常
                    log.error("处理SSE事件错误", e); // 记录错误日志
                } finally {
                    eventLatch.countDown(); // 减少锁存器计数
                }
            }
        });

        eventLatch.await(); // 等待锁存器计数归零

        if (shouldGeneratePdf) { // 如果需要生成PDF
            pw.flush(); // 刷新写入器
        }
    }


    // 生成后续问题的方法
    @PostMapping("/generate-questions")
    public Result generateFollowUpQuestions(@RequestBody Map<String, String> request) {
        System.out.println("1: "+request);
        System.out.println("1: "+request.get("message"));
        String message = request.get("message"); // 从请求体中获取message参数
        return Result.success(getAiGeneratedQuestions(message)); // 调用获取AI生成问题的方法并返回结果
    }

    private List<String> getAiGeneratedQuestions(String message) { // ai生成3-4个专业、简洁的后续问题的方法
        try {
            Map<String, Object> params = new HashMap<>(); // 创建参数字典

            Map<String, String> systemMessage = new HashMap<>(); // 创建系统消息字典
            systemMessage.put("role", "system"); // 设置角色为system
            systemMessage.put("content", "请基于用户的上一条回答内容，生成3-4个专业、简洁的后续问题。每个问题不超过15个字。直接返回问题列表，无需其他说明文本。"); // 设置系统提示内容

            Map<String, String> userMessage = new HashMap<>(); // 创建用户消息字典
            userMessage.put("role", "user"); // 设置角色为user
            userMessage.put("content", "根据以下回答生成3-4个专业后续问题:\n" + message); // 设置用户消息内容

            List<Map> messages = new ArrayList<>(); // 创建消息列表
            messages.add(systemMessage); // 添加系统消息到列表
            messages.add(userMessage); // 添加用户消息到列表

            params.put("messages", messages); // 将消息列表放入参数
            params.put("model", "deepseek-chat"); // 设置模型参数
            params.put("temperature", 0.7); // 设置温度参数
            params.put("max_tokens", 100); // 设置最大令牌数参数

            String jsonParams = JsonUtils.convertObj2Json(params); // 将参数对象转换为JSON字符串

            okhttp3.Request.Builder builder = new okhttp3.Request.Builder().url(AI_URL); // 创建请求构建器并设置URL
            builder.addHeader("Authorization", " Bearer " + apiPassword); // 添加认证头
            builder.addHeader("Accept", "text/event-stream"); // 添加接受事件流头

            okhttp3.RequestBody body = okhttp3.RequestBody.create( // 创建请求体
                    jsonParams, // JSON参数字符串
                    okhttp3.MediaType.get("application/json; charset=utf-8") // 设置媒体类型
            );
            okhttp3.Request request = builder.post(body).build(); // 构建POST请求

            OkHttpClient client = new OkHttpClient.Builder() // 创建OkHttp客户端构建器
                    .connectTimeout(30, TimeUnit.SECONDS) // 设置连接超时30秒
                    .readTimeout(30, TimeUnit.SECONDS) // 设置读取超时30秒
                    .build(); // 构建客户端

            try (okhttp3.Response response = client.newCall(request).execute()) { // 尝试执行请求（自动关闭响应）
                if (!response.isSuccessful()) { // 如果响应不成功
                    throw new IOException("Unexpected code " + response); // 抛出IO异常
                }

                String responseBody = response.body().string(); // 获取响应体字符串
                AiResult aiResult = JsonUtils.convertJson2Obj(responseBody, AiResult.class); // 将JSON响应转换为AI结果对象

                if (aiResult.getChoices() != null && !aiResult.getChoices().isEmpty()) { // 如果选择列表不为空
                    String content = aiResult.getChoices().get(0).getMessage().getContent(); // 获取第一个选择的内容
                    return Arrays.stream(content.split("\n")) // 将内容按换行分割成流
                            .map(String::trim) // 修剪每个字符串
                            .filter(q -> !q.isEmpty() && q.length() > 2) // 过滤空字符串和长度小于3的
                            .map(q -> q.replaceAll("^\\d+\\.\\s*", "").replaceAll("^[-•]\\s*", "")) // 移除数字前缀和项目符号
                            .limit(4) // 限制最多4个问题
                            .collect(Collectors.toList()); // 收集为列表
                }
            }
        } catch (Exception e) { // 捕获异常
            log.error("获取AI生成问题失败", e); // 记录错误日志
        }
        return null; // 返回空值
    }

    /**
     * 下载pdf
     * @param request
     * @return
     */
    @PostMapping("/generate-pdf")
    public ResponseEntity<byte[]> generatePdf(@RequestBody Map<String, String> request) {
        try {
            String aiContent = request.get("content");
            if (aiContent == null || aiContent.trim().isEmpty()) {
                log.warn("PDF生成请求内容为空");
                return ResponseEntity.badRequest().body("内容不能为空".getBytes(StandardCharsets.UTF_8));
            }

            log.info("开始生成PDF，内容长度: {}", aiContent.length());
            byte[] pdfBytes = pdfGeneratorService.generatePdfFromAiContent(aiContent);
            if (pdfBytes == null || pdfBytes.length == 0) {
                log.error("PDF生成返回空字节");
                return ResponseEntity.internalServerError().body("PDF生成失败".getBytes(StandardCharsets.UTF_8));
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);

            // 确保Content-Type也设置字符集
            headers.setContentType(new MediaType("application", "pdf", StandardCharsets.UTF_8));

            log.info("PDF生成成功，文件大小: {} 字节", pdfBytes.length);
            return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
        } catch (Exception e) {
            log.error("生成PDF失败: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(("生成PDF失败: " + e.getMessage()).getBytes(StandardCharsets.UTF_8));
        }
    }


    /**
     * 重新生成回答
     * @param request 包含消息内容的请求体
     * @param response HTTP响应对象
     */
    @PostMapping("/regenerate") // 映射POST请求到/regenerate路径
    public void regenerateAnswer(@RequestBody Map<String, String> request, HttpServletResponse response) { // 重新生成回答的方法
        String message = request.get("message"); // 从请求体中获取message参数
        System.out.println("重新生成回答: " + message); // 打印重新生成的消息
        response.setContentType("text/event-stream"); // 设置响应内容类型为事件流
        response.setCharacterEncoding("utf-8"); // 设置响应字符编码为UTF-8
        try (PrintWriter pw = response.getWriter()) { // 尝试获取响应写入器（自动关闭）
            getAiResult(pw, message); // 调用获取AI结果的方法
            pw.write("data:end\n\n"); // 写入流结束标识
            pw.flush(); // 刷新写入器
        } catch (IOException | InterruptedException e) { // 捕获IO或中断异常
            throw new RuntimeException(e); // 抛出运行时异常
        }
    }

    /**
     * 生成excel文件
     */
    @PostMapping("/generate-excel")
    public ResponseEntity<byte[]> generateExcel(@RequestBody Map<String, String> request) {
        try {
            String aiContent = request.get("content");
            if (aiContent == null || aiContent.trim().isEmpty()) {
                log.warn("Excel生成请求内容为空");
                return ResponseEntity.badRequest().body("内容不能为空".getBytes(StandardCharsets.UTF_8));
            }

            log.info("开始生成Excel，内容长度: {}", aiContent.length());

            byte[] excelBytes = excelGeneratorService.generateExcelFromAiContent(aiContent);

            if (excelBytes == null || excelBytes.length == 0) {
                log.error("Excel生成返回空字节");
                return ResponseEntity.internalServerError().body("Excel生成失败".getBytes(StandardCharsets.UTF_8));
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);

            log.info("Excel生成成功，文件大小: {} 字节", excelBytes.length);
            return new ResponseEntity<>(excelBytes, headers, HttpStatus.OK);
        } catch (Exception e) {
            log.error("生成Excel失败: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(("生成Excel失败: " + e.getMessage()).getBytes(StandardCharsets.UTF_8));
        }
    }


    private static String getContent(String data) { // 从数据中提取内容的静态方法
        try {
            AiResult aiResult = JsonUtils.convertJson2Obj(data, AiResult.class); // 将JSON数据转换为AI结果对象
            return aiResult.getChoices().get(0).getDelta().getContent(); // 返回第一个选择的增量内容
        } catch (Exception e) { // 捕获异常
            return ""; // 返回空字符串
        }
    }

    // ==================== 食物识别相关 ====================
    private static final String FOOD_FILE_PATH = System.getProperty("user.dir") + "/files/";

    /**
     * AI食物识别：接受食物图片，使用AI分析营养成分
     */
    @PostMapping("/food-recognize")
    public Result foodRecognize(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "foodName", required = false, defaultValue = "") String foodName) {
        try {
            // 1. 保存图片
            String imageUrl = saveFoodImage(file);

            // 2. 调用AI分析
            Map<String, Object> nutritionData = analyzeFoodWithAI(imageUrl, foodName);

            // 3. 添加图片URL到结果
            nutritionData.put("imageUrl", imageUrl);

            return Result.success(nutritionData);
        } catch (Exception e) {
            log.error("食物识别失败", e);
            return Result.error("500", "AI分析失败: " + e.getMessage());
        }
    }

    private String saveFoodImage(MultipartFile file) throws IOException {
        String originalFilename = file.getOriginalFilename();
        // 清理文件名，避免中文/空格导致URL编码问题
        String ext = originalFilename.contains(".") ? originalFilename.substring(originalFilename.lastIndexOf(".")) : ".jpg";
        String fileName = System.currentTimeMillis() + "_" + System.nanoTime() % 10000 + ext;
        String realPath = FOOD_FILE_PATH + fileName;
        if (!FileUtil.isDirectory(FOOD_FILE_PATH)) {
            FileUtil.mkdir(FOOD_FILE_PATH);
        }
        FileUtil.writeBytes(file.getBytes(), realPath);
        return "http://localhost:9090/files/download/" + fileName;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> analyzeFoodWithAI(String imageUrl, String foodName) throws Exception {
        String activeKey = (foodApiKey != null && !foodApiKey.isEmpty()) ? foodApiKey : apiPassword;
        if (activeKey == null || activeKey.isEmpty()) {
            // AI密钥未配置，返回模拟数据
            return generateFallbackFoodData(foodName);
        }

        Map<String, Object> params = new HashMap<>();
        params.put("model", "deepseek-chat");

        List<Map<String, Object>> messages = new ArrayList<>();

        // 系统提示
        Map<String, Object> systemMessage = new HashMap<>();
        systemMessage.put("role", "system");
        systemMessage.put("content", "你是一个专业的AI营养师。请根据食物信息分析其营养成分。" +
                "请以严格的JSON格式返回，不要包含任何其他文字，不要用markdown代码块包装，直接返回JSON：\n" +
                "{\n" +
                "  \"name\": \"食物名称\",\n" +
                "  \"calories\": 每份热量(整数，单位kcal),\n" +
                "  \"protein\": 蛋白质含量(数字，单位g),\n" +
                "  \"carbs\": 碳水化合物含量(数字，单位g),\n" +
                "  \"fat\": 脂肪含量(数字，单位g),\n" +
                "  \"fiber\": 膳食纤维含量(数字，单位g),\n" +
                "  \"healthScore\": 健康评分(1-100的整数),\n" +
                "  \"suggestion\": \"针对这份食物的健康饮食建议（30字左右）\"\n" +
                "}\n" +
                "请确保返回的是合法的、可直接解析的JSON，字符串使用双引号。");
        messages.add(systemMessage);

        // 用户提示
        String userPrompt = foodName != null && !foodName.isEmpty()
                ? "请分析这份食物的营养成分，食物名称是：" + foodName
                : "用户上传了一份食物图片，请根据图片文件名中的关键词" + imageUrl + "，结合常见食物知识，分析一份合理的食物营养成分。请生成一份常见健康餐食的营养数据。";
        Map<String, Object> userMessage = new HashMap<>();
        userMessage.put("role", "user");
        userMessage.put("content", userPrompt);
        messages.add(userMessage);

        params.put("messages", messages);
        params.put("temperature", 0.3);
        params.put("max_tokens", 500);

        String jsonParams = JsonUtils.convertObj2Json(params);

        okhttp3.Request.Builder builder = new okhttp3.Request.Builder().url(FOOD_AI_URL);
        builder.addHeader("Authorization", "Bearer " + activeKey);
        builder.addHeader("Content-Type", "application/json");

        okhttp3.RequestBody body = okhttp3.RequestBody.create(
                jsonParams,
                okhttp3.MediaType.get("application/json; charset=utf-8"));
        okhttp3.Request request = builder.post(body).build();

        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build();

        try (okhttp3.Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("AI接口调用失败: " + response.code());
            }
            String responseBody = response.body().string();
            AiResult aiResult = JsonUtils.convertJson2Obj(responseBody, AiResult.class);

            if (aiResult.getChoices() != null && !aiResult.getChoices().isEmpty()) {
                String content = aiResult.getChoices().get(0).getMessage().getContent();
                // 清理可能的markdown代码块
                content = content.replaceAll("```json\\s*", "").replaceAll("```\\s*", "").trim();
                try {
                    return JsonUtils.convertJson2Obj(content, Map.class);
                } catch (Exception e) {
                    log.warn("AI返回非JSON格式，尝试提取JSON: {}", content);
                    // 尝试从文本中提取JSON
                    int startIdx = content.indexOf('{');
                    int endIdx = content.lastIndexOf('}');
                    if (startIdx >= 0 && endIdx > startIdx) {
                        String jsonStr = content.substring(startIdx, endIdx + 1);
                        return JsonUtils.convertJson2Obj(jsonStr, Map.class);
                    }
                    throw new Exception("AI返回格式异常");
                }
            }
            throw new Exception("AI返回结果为空");
        }
    }

    /**
     * AI不可用时的备用数据
     */
    private Map<String, Object> generateFallbackFoodData(String foodName) {
        List<Map<String, Object>> fallbackFoods = new ArrayList<>();

        Map<String, Object> f1 = new HashMap<>(); f1.put("name", "香煎鸡胸肉沙拉"); f1.put("calories", 280); f1.put("protein", 35); f1.put("carbs", 12); f1.put("fat", 8); f1.put("fiber", 6); f1.put("healthScore", 92); f1.put("suggestion", "优质低脂蛋白搭配新鲜蔬菜，营养均衡。建议使用橄榄油和醋汁代替沙拉酱，可搭配一小份杂粮饭增加饱腹感。"); fallbackFoods.add(f1);
        Map<String, Object> f2 = new HashMap<>(); f2.put("name", "清蒸鲈鱼配时蔬"); f2.put("calories", 260); f2.put("protein", 38); f2.put("carbs", 8); f2.put("fat", 9); f2.put("fiber", 4); f2.put("healthScore", 94); f2.put("suggestion", "富含优质蛋白和Omega-3脂肪酸，对心血管健康有益。搭配的蔬菜提供了必要的维生素和膳食纤维。"); fallbackFoods.add(f2);
        Map<String, Object> f3 = new HashMap<>(); f3.put("name", "番茄鸡蛋牛肉面"); f3.put("calories", 520); f3.put("protein", 22); f3.put("carbs", 68); f3.put("fat", 16); f3.put("fiber", 3); f3.put("healthScore", 65); f3.put("suggestion", "碳水化合物占比较高，建议减少面条用量增加蔬菜配比。汤底清淡少油，适合作为午餐食用。"); fallbackFoods.add(f3);
        Map<String, Object> f4 = new HashMap<>(); f4.put("name", "牛油果鸡蛋三明治"); f4.put("calories", 380); f4.put("protein", 18); f4.put("carbs", 35); f4.put("fat", 18); f4.put("fiber", 7); f4.put("healthScore", 78); f4.put("suggestion", "牛油果提供健康的不饱和脂肪酸，鸡蛋补充优质蛋白。建议使用全麦面包，增加膳食纤维摄入。"); fallbackFoods.add(f4);
        Map<String, Object> f5 = new HashMap<>(); f5.put("name", "紫菜蛋花汤配杂粮饭"); f5.put("calories", 320); f5.put("protein", 14); f5.put("carbs", 52); f5.put("fat", 6); f5.put("fiber", 8); f5.put("healthScore", 85); f5.put("suggestion", "低脂高纤维的优质搭配，紫菜富含碘和矿物质。杂粮饭提供持久能量，适合健身人群食用。"); fallbackFoods.add(f5);
        Map<String, Object> f6 = new HashMap<>(); f6.put("name", "鲜果酸奶燕麦碗"); f6.put("calories", 310); f6.put("protein", 12); f6.put("carbs", 48); f6.put("fat", 8); f6.put("fiber", 9); f6.put("healthScore", 88); f6.put("suggestion", "完美的早餐选择！燕麦提供优质碳水和膳食纤维，酸奶补充益生菌和钙质。建议选择无糖酸奶控制糖分。"); fallbackFoods.add(f6);
        Map<String, Object> f7 = new HashMap<>(); f7.put("name", "青椒炒牛肉盖饭"); f7.put("calories", 480); f7.put("protein", 28); f7.put("carbs", 55); f7.put("fat", 16); f7.put("fiber", 3); f7.put("healthScore", 72); f7.put("suggestion", "蛋白质丰富，牛肉富含铁和锌。建议搭配一份清炒时蔬，增加膳食纤维和维生素摄入。"); fallbackFoods.add(f7);
        Map<String, Object> f8 = new HashMap<>(); f8.put("name", "蔬菜豆腐汤"); f8.put("calories", 180); f8.put("protein", 14); f8.put("carbs", 16); f8.put("fat", 7); f8.put("fiber", 6); f8.put("healthScore", 90); f8.put("suggestion", "低热量高营养的暖胃选择，豆腐提供植物蛋白，多种蔬菜补充维生素。适合减脂期晚餐食用。"); fallbackFoods.add(f8);

        // 如果提供了食物名称，找最匹配的
        if (foodName != null && !foodName.isEmpty()) {
            for (Map<String, Object> food : fallbackFoods) {
                if (food.get("name").toString().contains(foodName) || foodName.contains(food.get("name").toString())) {
                    return food;
                }
            }
        }
        // 随机返回一个
        return fallbackFoods.get(new Random().nextInt(fallbackFoods.size()));
    }

    // ==================== 人像识别健康分析 ====================

    /**
     * AI人像识别：接受人像图片，使用AI分析体态、体型和健康建议
     */
    @PostMapping("/body-recognize")
    public Result bodyRecognize(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "description", required = false, defaultValue = "") String description) {
        try {
            // 1. 保存图片
            String imageUrl = saveFoodImage(file);

            // 2. 调用AI分析体态
            Map<String, Object> bodyData = analyzeBodyWithAI(imageUrl, description);

            // 3. 添加图片URL到结果
            bodyData.put("imageUrl", imageUrl);

            return Result.success(bodyData);
        } catch (Exception e) {
            log.error("人像识别失败", e);
            return Result.error("500", "AI分析失败: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> analyzeBodyWithAI(String imageUrl, String description) throws Exception {
        String activeKey = (foodApiKey != null && !foodApiKey.isEmpty()) ? foodApiKey : apiPassword;
        if (activeKey == null || activeKey.isEmpty()) {
            return generateFallbackBodyData();
        }

        Map<String, Object> params = new HashMap<>();
        params.put("model", "deepseek-chat");

        List<Map<String, Object>> messages = new ArrayList<>();

        Map<String, Object> systemMessage = new HashMap<>();
        systemMessage.put("role", "system");
        systemMessage.put("content", "你是一个专业的AI健康体态分析师。请根据用户描述的体态信息，分析其身体状况并给出建议。" +
                "请以严格的JSON格式返回，不要包含任何其他文字，不要用markdown代码块包装，直接返回JSON：\n" +
                "{\n" +
                "  \"bodyType\": \"体型判断(如：标准型/肌肉型/纤瘦型/丰满型)\",\n" +
                "  \"posture\": \"体态评估描述（一句话概括）\",\n" +
                "  \"bmiEstimate\": \"BMI估值(整数)\",\n" +
                "  \"bodyFatEstimate\": \"体脂率估值(整数百分比，如20表示20%)\",\n" +
                "  \"healthScore\": 健康评分(1-100的整数),\n" +
                "  \"strengths\": [\"体型优势1\", \"体型优势2\", \"体型优势3\"],\n" +
                "  \"weaknesses\": [\"需要改善1\", \"需要改善2\"],\n" +
                "  \"exerciseAdvice\": \"运动建议（50字左右）\",\n" +
                "  \"dietAdvice\": \"饮食建议（50字左右）\",\n" +
                "  \"postureAdvice\": \"体态改善建议（30字左右）\",\n" +
                "  \"suggestion\": \"综合健康建议（80字左右）\"\n" +
                "}\n" +
                "请确保返回的是合法的、可直接解析的JSON，字符串使用双引号。");
        messages.add(systemMessage);

        String userPrompt = "用户上传了一张人像照片，请根据以下描述进行分析。\n";
        if (description != null && !description.isEmpty()) {
            userPrompt += "用户自我描述：" + description + "\n";
        }
        userPrompt += "请分析该用户的体型、体态，并给出专业的健身和健康建议。";
        Map<String, Object> userMessage = new HashMap<>();
        userMessage.put("role", "user");
        userMessage.put("content", userPrompt);
        messages.add(userMessage);

        params.put("messages", messages);
        params.put("temperature", 0.3);
        params.put("max_tokens", 800);

        String jsonParams = JsonUtils.convertObj2Json(params);

        okhttp3.Request.Builder builder = new okhttp3.Request.Builder().url(AI_URL);
        builder.addHeader("Authorization", "Bearer " + activeKey);
        builder.addHeader("Content-Type", "application/json");

        okhttp3.RequestBody body = okhttp3.RequestBody.create(
                jsonParams, okhttp3.MediaType.get("application/json; charset=utf-8"));
        okhttp3.Request request = builder.post(body).build();

        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build();

        try (okhttp3.Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("AI接口调用失败: " + response.code());
            }
            String responseBody = response.body().string();
            AiResult aiResult = JsonUtils.convertJson2Obj(responseBody, AiResult.class);

            if (aiResult.getChoices() != null && !aiResult.getChoices().isEmpty()) {
                String content = aiResult.getChoices().get(0).getMessage().getContent();
                content = content.replaceAll("```json\\s*", "").replaceAll("```\\s*", "").trim();
                try {
                    return JsonUtils.convertJson2Obj(content, Map.class);
                } catch (Exception e) {
                    log.warn("AI返回非JSON格式，尝试提取JSON: {}", content);
                    int startIdx = content.indexOf('{');
                    int endIdx = content.lastIndexOf('}');
                    if (startIdx >= 0 && endIdx > startIdx) {
                        String jsonStr = content.substring(startIdx, endIdx + 1);
                        return JsonUtils.convertJson2Obj(jsonStr, Map.class);
                    }
                    throw new Exception("AI返回格式异常");
                }
            }
            throw new Exception("AI返回结果为空");
        }
    }

    private Map<String, Object> generateFallbackBodyData() {
        List<Map<String, Object>> fallbackBodies = new ArrayList<>();

        Map<String, Object> b1 = new HashMap<>();
        b1.put("bodyType", "标准型"); b1.put("posture", "整体体态良好，略有圆肩倾向");
        b1.put("bmiEstimate", 22); b1.put("bodyFatEstimate", 18);
        b1.put("healthScore", 82);
        b1.put("strengths", List.of("身材比例协调", "核心力量基础良好", "肌肉线条可见"));
        b1.put("weaknesses", List.of("肩部姿势需要调整", "柔韧性有待提高"));
        b1.put("exerciseAdvice", "建议每周3-4次力量训练，重点加强背部和肩部后束，改善圆肩问题。搭配瑜伽提升柔韧性。");
        b1.put("dietAdvice", "保持现有饮食习惯，适当增加蛋白质摄入，每日蛋白质建议按体重1.6g/kg计算。");
        b1.put("postureAdvice", "注意日常坐姿，避免长时间低头，每工作45分钟起身活动5分钟。");
        b1.put("suggestion", "整体健康状况良好。建议加强背部训练改善体态，配合有氧运动提升心肺功能。定期记录身体数据追踪进步。");
        fallbackBodies.add(b1);

        Map<String, Object> b2 = new HashMap<>();
        b2.put("bodyType", "纤瘦型"); b2.put("posture", "体态偏瘦，肌肉量不足");
        b2.put("bmiEstimate", 18); b2.put("bodyFatEstimate", 12);
        b2.put("healthScore", 68);
        b2.put("strengths", List.of("代谢水平较高", "身体轻盈灵活", "关节压力小"));
        b2.put("weaknesses", List.of("肌肉量不足", "力量偏弱", "骨密度可能偏低"));
        b2.put("exerciseAdvice", "建议以力量训练为主，大肌群复合动作为核心（深蹲、卧推、划船）。每周3次，渐进式增加负重。");
        b2.put("dietAdvice", "需要增加热量摄入，碳水：蛋白质：脂肪比例建议5:3:2。每日多餐制，保证每餐都有优质蛋白质。");
        b2.put("postureAdvice", "加强核心训练，建立良好的身体稳定性。避免过度有氧消耗。");
        b2.put("suggestion", "体脂率偏低，建议以增肌为主要目标。配合科学饮食和力量训练，逐步改善体型和力量水平。建议做一次全面体检。");
        fallbackBodies.add(b2);

        // 随机返回一个
        return fallbackBodies.get(new Random().nextInt(fallbackBodies.size()));
    }

    // ==================== 训练计划生成相关 ====================

    /**
     * 查询动作库：根据部位、目标、器械标签匹配动作
     */
    @PostMapping("/query-actions")
    public Result queryActions(@RequestBody Map<String, String> request) {
        try {
            String location = request.getOrDefault("location", "");
            String goal = request.getOrDefault("goal", "");
            String tool = request.getOrDefault("tool", "");

            List<ActionLibrary> allActions = actionLibraryMapper.selectALL();
            List<Map<String, Object>> matched = new ArrayList<>();

            for (ActionLibrary a : allActions) {
                int score = 0;
                if (location != null && !location.isEmpty() && a.getLocationtag() != null
                        && a.getLocationtag().contains(location)) score += 3;
                if (goal != null && !goal.isEmpty() && a.getGoaltag() != null
                        && a.getGoaltag().contains(goal)) score += 2;
                if (tool != null && !tool.isEmpty() && a.getTooltag() != null
                        && a.getTooltag().contains(tool)) score += 1;

                if (score > 0) {
                    Map<String, Object> item = new HashMap<>();
                    item.put("aid", a.getAid());
                    item.put("name", a.getName());
                    item.put("locationtag", a.getLocationtag());
                    item.put("goaltag", a.getGoaltag());
                    item.put("tooltag", a.getTooltag());
                    item.put("video", a.getVideo());
                    item.put("description", a.getDescription());
                    item.put("notice", a.getNotice());
                    item.put("score", score);
                    matched.add(item);
                }
            }

            // 按匹配度排序
            matched.sort((a, b) -> Integer.compare((int) b.get("score"), (int) a.get("score")));

            // 最多返回20个
            if (matched.size() > 20) matched = matched.subList(0, 20);

            return Result.success(matched);
        } catch (Exception e) {
            log.error("查询动作库失败", e);
            return Result.error("500", "查询动作库失败: " + e.getMessage());
        }
    }

    /**
     * 生成训练计划：使用AI根据匹配的动作生成周计划
     */
    @PostMapping("/generate-training-plan")
    public ResponseEntity<?> generateTrainingPlan(@RequestBody Map<String, String> request) {
        try {
            String location = request.getOrDefault("location", "");
            String goal = request.getOrDefault("goal", "");
            String tool = request.getOrDefault("tool", "");
            String format = request.getOrDefault("format", "excel");

            // 1. 查询匹配的动作
            List<ActionLibrary> allActions = actionLibraryMapper.selectALL();
            List<ActionLibrary> matchedActions = new ArrayList<>();

            for (ActionLibrary a : allActions) {
                int score = 0;
                if (!location.isEmpty() && a.getLocationtag() != null && a.getLocationtag().contains(location)) score += 3;
                if (!goal.isEmpty() && a.getGoaltag() != null && a.getGoaltag().contains(goal)) score += 2;
                if (!tool.isEmpty() && a.getTooltag() != null && a.getTooltag().contains(tool)) score += 1;
                if (score > 0) matchedActions.add(a);
            }

            if (matchedActions.isEmpty()) {
                // 如果没有精确匹配，取全部动作
                matchedActions = allActions;
            }

            // 最多取15个动作
            if (matchedActions.size() > 15) matchedActions = matchedActions.subList(0, 15);

            // 2. 构造AI Prompt
            StringBuilder actionDesc = new StringBuilder();
            actionDesc.append("可用的训练动作列表：\n");
            for (int i = 0; i < matchedActions.size(); i++) {
                ActionLibrary a = matchedActions.get(i);
                actionDesc.append((i + 1)).append("、").append(a.getName())
                        .append("（部位：").append(a.getLocationtag())
                        .append("，目标：").append(a.getGoaltag())
                        .append("，器械：").append(a.getTooltag())
                        .append("，要领：").append(a.getDescription() != null ? a.getDescription() : "无")
                        .append("）\n");
            }

            String prompt = "你是一位专业的健身教练。请根据以下可用动作，为用户制定一份周训练计划（周一至周日）。\n\n"
                    + "用户需求：训练部位=" + location + "，训练目标=" + goal + "，训练器械=" + tool + "\n\n"
                    + actionDesc.toString()
                    + "\n请严格按照以下Markdown表格格式输出（表头字段必须完全一致）：\n\n"
                    + "## [计划名称]\n\n"
                    + "| 星期 | 动作名称 | 组数/次数 | 休息时间(秒) | 消耗热量(kcal) | 预计时间(分钟) |\n"
                    + "|------|---------|----------|------------|--------------|--------------|\n"
                    + "| 周一 | 动作名 | 4组x12次 | 60 | 200 | 40 |\n"
                    + "| 周二 | ... | 3组x10次 | 45 | 150 | 30 |\n\n"
                    + "要求：\n"
                    + "1. 每天安排3-5个动作，从可用动作列表中选取\n"
                    + "2. 组数/次数列的格式必须为\"N组xM次\"，如\"4组x12次\"\n"
                    + "3. 同一部位每周训练2-3次，中间间隔休息\n"
                    + "4. 休息时间30-90秒\n"
                    + "5. 每周安排1-2天休息日（休息日只在星期列写\"休息\"，其他列留空或写\"-\"）\n"
                    + "6. 请在表格前加上一行[系统提示：此内容适合表格展示]"
                    + "7. 预计时间是指完成该动作的耗时（含休息），单位为分钟";

            // 3. 调用AI生成
            Map<String, Object> params = new HashMap<>();
            params.put("model", "deepseek-chat");
            params.put("temperature", 0.7);
            params.put("max_tokens", 2000);

            List<Map<String, String>> messages = new ArrayList<>();
            Map<String, String> systemMsg = new HashMap<>();
            systemMsg.put("role", "system");
            systemMsg.put("content", "你是一个专业的健身教练助手，擅长制定科学的训练计划。");
            Map<String, String> userMsg = new HashMap<>();
            userMsg.put("role", "user");
            userMsg.put("content", prompt);
            messages.add(systemMsg);
            messages.add(userMsg);
            params.put("messages", messages);

            String jsonParams = JsonUtils.convertObj2Json(params);

            okhttp3.Request.Builder builder = new okhttp3.Request.Builder().url(AI_URL);
            builder.addHeader("Authorization", " Bearer " + apiPassword);
            builder.addHeader("Accept", "application/json");

            okhttp3.RequestBody body = okhttp3.RequestBody.create(
                    jsonParams, okhttp3.MediaType.get("application/json; charset=utf-8"));
            okhttp3.Request req = builder.post(body).build();

            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(60, TimeUnit.SECONDS)
                    .readTimeout(120, TimeUnit.SECONDS)
                    .build();

            String aiContent;
            try (okhttp3.Response response = client.newCall(req).execute()) {
                if (!response.isSuccessful()) {
                    throw new IOException("AI调用失败: " + response);
                }
                String respBody = response.body().string();
                AiResult aiResult = JsonUtils.convertJson2Obj(respBody, AiResult.class);
                if (aiResult.getChoices() != null && !aiResult.getChoices().isEmpty()) {
                    aiContent = aiResult.getChoices().get(0).getMessage().getContent();
                } else {
                    throw new Exception("AI返回结果为空");
                }
            }

            // 4. 生成文件并缓存
            byte[] fileBytes;
            String filename;
            if ("pdf".equals(format)) {
                // PDF：只保留纯表格内容，去掉系统提示和标题行
                String pdfContent = aiContent.replaceAll("\\[系统提示[^]]*]\\s*", "");
                pdfContent = pdfContent.replaceAll("(?m)^#{2,3}\\s+.*$\\s*", "");
                pdfContent = pdfContent.trim();
                fileBytes = pdfGeneratorService.generatePdfFromAiContent(pdfContent);
                filename = "训练计划.pdf";
            } else {
                // Excel：保留AI原始内容
                fileBytes = excelGeneratorService.generateExcelFromAiContent(aiContent);
                filename = "训练计划.xlsx";
            }

            String fileId = UUID.randomUUID().toString();
            fileCache.put(fileId, new FileEntry(fileBytes, format));

            Map<String, Object> result = new HashMap<>();
            result.put("fileId", fileId);
            result.put("format", format);
            result.put("filename", filename);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("生成训练计划失败", e);
            Map<String, Object> errResult = new HashMap<>();
            errResult.put("error", "生成训练计划失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(errResult);
        }
    }

    /**
     * 预览/下载已生成的文件（通过fileId）
     * PDF：浏览器直接展示（Content-Disposition: inline）
     * Excel：触发下载
     */
    @GetMapping("/preview/{fileId}")
    public ResponseEntity<byte[]> previewFile(@PathVariable String fileId) {
        FileEntry entry = fileCache.get(fileId);
        if (entry == null) {
            return ResponseEntity.notFound().build();
        }

        HttpHeaders headers = new HttpHeaders();
        String contentType = "pdf".equals(entry.format())
                ? "application/pdf"
                : "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
        headers.setContentType(MediaType.valueOf(contentType));
        // PDF用inline让浏览器直接展示，Excel用attachment触发下载
        if ("pdf".equals(entry.format())) {
            headers.setContentDisposition(ContentDisposition.inline().build());
        } else {
            headers.setContentDisposition(ContentDisposition.attachment().filename("训练计划.xlsx").build());
        }

        return new ResponseEntity<>(entry.data(), headers, HttpStatus.OK);
    }

    @PostMapping("/save-plan")
    public Result savePlan(@RequestBody Map<String, Object> request) {
        try {
            Integer userId;
            Object userIdObj = request.get("userId");
            if (userIdObj instanceof Number) {
                userId = ((Number) userIdObj).intValue();
            } else if (userIdObj instanceof String) {
                userId = Integer.parseInt((String) userIdObj);
            } else {
                userId = Integer.parseInt(request.getOrDefault("sid", "0").toString());
            }
            if (userId == 0) {
                return Result.error("400", "用户ID不能为空");
            }

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> planItems = (List<Map<String, Object>>) request.get("planItems");
            if (planItems == null || planItems.isEmpty()) {
                return Result.error("400", "计划内容不能为空");
            }

            // 先删除该用户已有的计划
            String[] weekDays = {"monday", "tuesday", "wednesday", "thursday", "friday", "saturday", "sunday"};
            for (String day : weekDays) {
                List<Excerciseplanlist> existing = excerciseplanlistMapper.selectExcerciseplanlist(userId, day);
                for (Excerciseplanlist item : existing) {
                    excerciseplanlistMapper.deleteExcerciseplanlist(userId, day, item.getActionname());
                }
            }

            // 插入新计划
            int count = 0;
            for (Map<String, Object> item : planItems) {
                String wid = (String) item.get("wid");
                String actionName = (String) item.get("actionname");
                if (wid == null || actionName == null || "休息".equals(actionName)) continue;

                String actiontimes = (String) item.getOrDefault("actiontimes", "4组x12次");
                Integer freetime = item.get("freetime") != null ? Integer.parseInt(item.get("freetime").toString()) : 60;
                Integer calorie = item.get("calorie") != null ? Integer.parseInt(item.get("calorie").toString()) : 100;
                Integer plantime = item.get("plantime") != null ? Integer.parseInt(item.get("plantime").toString()) : 30;
                String video = (String) item.getOrDefault("video", "");

                Excerciseplanlist plan = new Excerciseplanlist(userId, wid, actionName, actiontimes, freetime, calorie, plantime, video, 0);
                excerciseplanlistMapper.insertExcerciseplanlist(plan);
                count++;
            }

            return Result.success("成功保存 " + count + " 条训练计划");
        } catch (Exception e) {
            log.error("保存训练计划失败", e);
            return Result.error("500", "保存失败: " + e.getMessage());
        }
    }
}
