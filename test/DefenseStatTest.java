package cn.gt.pte.download.controller.test;

import cn.gt.pte.download.domain.vo.DefenseStatResultVO;
import cn.gt.pte.download.utils.excel.EasyExcelUtil;
import cn.gt.pte.download.utils.excel.SheetFillData;
import cn.gt.pte.download.utils.excel.converter.DefenseResultConverter;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 答辩统计测试类
 * 生成文件：答辩统计表_时间戳.xlsx
 * 使用模板填充方式，调用方无感知
 */
public class DefenseStatTest {

    private static final String OUTPUT_DIR = "D:\\test\\";
    private static final String TEMPLATE_NAME = "reviewbench/defenseStatTemplate.xlsx";

    public static void main(String[] args) {
        System.out.println("开始生成答辩统计表...");

        // 创建输出目录
        createOutputDir();

        // 生成Excel文件
        generateExcel();

        System.out.println("答辩统计表生成完成！");
    }

    /**
     * 创建输出目录
     */
    private static void createOutputDir() {
        File dir = new File(OUTPUT_DIR);
        if (!dir.exists()) {
            boolean created = dir.mkdirs();
            if (created) {
                System.out.println("创建输出目录: " + OUTPUT_DIR);
            }
        }
    }

    /**
     * 生成Excel文件 - 使用模板填充和转换器
     */
    private static void generateExcel() {
        try {
            // 1. 准备基础信息VO
            DefenseStatResultVO.Base base = new DefenseStatResultVO.Base();
            base.setJudges("张三, 李四, 王五");
            base.setScrutineers("赵六, 钱七");
            base.setDate("2024-03-20");

            // 2. 准备评分数据VO
            List<DefenseStatResultVO.Score> scoreVOList = prepareScoreVOData();

            // 3. 准备评价数据VO
            List<DefenseStatResultVO.Evaluate> evaluateVOList = prepareEvaluateVOData();

            // 4. 使用转换器一键构建填充数据（调用方无感知）
            Map<String, SheetFillData> fillDataMap = DefenseResultConverter.buildFillDataMap(
                    base, "答辩统计表", scoreVOList, evaluateVOList);

            // 5. 生成文件名
            String fileName = "答辩统计表_" + ".xlsx";
            File outputFile = new File(OUTPUT_DIR + fileName);

            // 6. 填充模板到文件
            EasyExcelUtil.fillExcelToFile(outputFile, TEMPLATE_NAME, fillDataMap);

            System.out.println("生成成功: " + fileName);
            System.out.println("文件路径: " + outputFile.getAbsolutePath());

        } catch (Exception e) {
            System.err.println("生成失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 准备评分数据VO
     */
    private static List<DefenseStatResultVO.Score> prepareScoreVOData() {
        List<DefenseStatResultVO.Score> list = new ArrayList<>();

        String[] scores = {"95.5", "87.0", "92.5", "78.5", "88.0", "91.5"};
        Integer[] rankings = {1, 4, 2, 6, 3, 5};

        for (int i = 0; i < 6; i++) {
            DefenseStatResultVO.Score vo = new DefenseStatResultVO.Score();
            vo.setGroupName("第" + ((i % 2) + 1) + "组");
            vo.setNumber(i + 1);
            vo.setName("答辩人" + (i + 1));
            vo.setScore(scores[i]);
            vo.setRanking(rankings[i]);
            list.add(vo);
        }

        return list;
    }

    /**
     * 准备评价数据VO
     */
    private static List<DefenseStatResultVO.Evaluate> prepareEvaluateVOData() {
        List<DefenseStatResultVO.Evaluate> list = new ArrayList<>();

        String[] situations = {
                "准备充分，表达清晰，回答问题准确",
                "内容完整，但表达稍显紧张",
                "思路清晰，创新性强，回答问题有条理",
                "内容充实，时间控制合理",
                "重点突出，逻辑性强"
        };

        String[] opinions = {
                "建议通过，具备相应能力",
                "建议修改后通过，需加强理论基础",
                "一致同意通过，表现优秀",
                "建议通过，工作基础扎实",
                "建议通过，研究思路清晰"
        };

        for (int i = 0; i < 5; i++) {
            DefenseStatResultVO.Evaluate vo = new DefenseStatResultVO.Evaluate();
            vo.setGroupName("第" + ((i % 2) + 1) + "组");
            vo.setNumber(i + 1);
            vo.setName("答辩人" + (i + 1));
            vo.setDefenseSituation(situations[i]);
            vo.setExpertOpinion(opinions[i]);
            list.add(vo);
        }

        return list;
    }
}