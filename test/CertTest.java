package cn.gt.pte.download.controller.test;

import cn.gt.pte.download.utils.word.TextBoxUtil;

import java.util.HashMap;
import java.util.Map;

public class CertTest {
    public static void main(String[] args) {
        TextBoxUtil textBoxUtil = new TextBoxUtil();

        // 准备测试数据
        Map<String, String> data = new HashMap<>();
        data.put("applicantName", "张三");
        data.put("sex", "男");
        data.put("birthDate", "1990-01-01");
        data.put("major", "计算机科学与技术");
        data.put("professionalTitle", "高级工程师");
        data.put("certificateTime", "2024-03-21");
        data.put("certificateCode", "NO.2024001");

        String templateName = "reviewbench/certificate.docx";

        testFile(textBoxUtil, templateName, data);
    }

    /**
     * 测试文本框替换功能
     * @param textBoxUtil
     * @param templateName
     * @param data
     */
    private static void testFile(TextBoxUtil textBoxUtil, String templateName, Map<String, String> data) {
        System.out.println("\n--- 测试1: 输出到文件 ---");
        try {
            String outputPath = "D://test//certificate_output.docx";
            textBoxUtil.replaceVariables(templateName, data, outputPath);
            System.out.println("✓ 文件已生成: " + outputPath);
        } catch (Exception e) {
            System.out.println("✗ 文件输出失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
