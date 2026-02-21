package cn.gt.pte.download.controller.test;

import cn.gt.pte.download.domain.vo.DeclarationMajorCountSummaryVO;
import cn.gt.pte.download.utils.excel.dynamic.DynamicExcelExport;
import cn.gt.pte.download.utils.excel.dynamic.DynamicHeadNode;
import cn.gt.pte.download.utils.excel.dynamic.DynamicSheet;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.*;

/**
 * 专业统计测试类 - 适配DynamicExcelExport导出
 * 所有单元格居中对齐
 */
public class MajorStatTest {

    private static final String OUTPUT_DIR = "D:\\test\\";
    private static final String OUTPUT_FILE_NAME = "专业统计表_动态列_最终版.xlsx";

    public static void main(String[] args) {
        System.out.println("开始测试专业统计动态列导出...");

        // 创建输出目录
        createOutputDir();

        // 1. 准备原始数据
        List<DeclarationMajorCountSummaryVO> originalData = prepareOriginalData();
        System.out.println("原始数据条数: " + originalData.size());

        // 2. 获取所有专业列表（动态列头）
        Set<String> professionSet = new LinkedHashSet<>();
        for (DeclarationMajorCountSummaryVO vo : originalData) {
            if (vo.getDeclarationMajorMap() != null) {
                professionSet.addAll(vo.getDeclarationMajorMap().keySet());
            }
        }
        List<String> professions = new ArrayList<>(professionSet);
        // 按期望顺序排序
        professions = sortProfessions(professions);
        System.out.println("专业列表: " + professions);

        // 3. 构建动态Sheet
        DynamicSheet sheet = buildDynamicSheet(originalData, professions);

        // 4. 导出Excel
        try {
            FileOutputStream fos = new FileOutputStream(OUTPUT_DIR + OUTPUT_FILE_NAME);
            DynamicExcelExport.exportToStream(fos, sheet);
            fos.close();

            System.out.println("Excel导出成功！");
            System.out.println("文件路径: " + OUTPUT_DIR + OUTPUT_FILE_NAME);

            // 打印文件信息
            File file = new File(OUTPUT_DIR + OUTPUT_FILE_NAME);
            System.out.println("文件大小: " + file.length() + " 字节");

        } catch (IOException e) {
            System.err.println("导出失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 对专业列表进行排序
     */
    private static List<String> sortProfessions(List<String> professions) {
        // 期望的顺序：质量、安全、环境、机械、电气
        List<String> expectedOrder = Arrays.asList("质量", "安全", "环境", "机械", "电气");
        List<String> sorted = new ArrayList<>();

        // 先添加期望顺序中存在的专业
        for (String expected : expectedOrder) {
            if (professions.contains(expected)) {
                sorted.add(expected);
            }
        }

        // 添加其他未在预期顺序中的专业
        for (String profession : professions) {
            if (!expectedOrder.contains(profession)) {
                sorted.add(profession);
            }
        }

        return sorted;
    }

    /**
     * 构建动态Sheet
     */
    private static DynamicSheet buildDynamicSheet(List<DeclarationMajorCountSummaryVO> originalData,
                                                  List<String> professions) {
        DynamicSheet sheet = new DynamicSheet("专业统计表");

        // 3.1 构建两级表头
        // 第一级：标题行（合并所有列）- 工程技术人员统计表（计数项：姓名）
        // 第二级：序号、单位、专业列、总计
        DynamicHeadNode root = buildHeadNode(professions);
        sheet.setHead(root);

        // 3.2 准备数据行
        prepareDataRows(sheet, originalData, professions);

        // 3.3 验证数据
        if (!sheet.validate()) {
            System.err.println("警告：数据验证失败！");
            System.out.println("总列数: " + sheet.getTotalColumns());
            System.out.println("数据行数: " + sheet.getDataRows().size());
        }

        // 3.4 设置列宽 - 使用自动列宽
        sheet.setAutoWidth(true);

        // 也可以设置固定列宽（如果需要）
        // sheet.setColumnWidth(0, 3000);  // 序号列
        // sheet.setColumnWidth(1, 6000);  // 单位列
        // sheet.setColumnWidth(sheet.getTotalColumns() - 1, 3000);  // 总计列

        return sheet;
    }

    /**
     * 构建两级表头节点
     * 第一级：标题行（合并所有列）- 工程技术人员统计表（计数项：姓名）
     * 第二级：序号 | 单位 | 专业1 | 专业2 | ... | 总计
     */
    private static DynamicHeadNode buildHeadNode(List<String> professions) {
        // 创建标题行节点（第一级表头）
        DynamicHeadNode titleNode = new DynamicHeadNode("工程技术人员统计表（计数项：姓名）");

        // 创建第二级表头的所有列节点
        List<DynamicHeadNode> secondLevelNodes = new ArrayList<>();

        // 添加序号列
        secondLevelNodes.add(new DynamicHeadNode("序号"));

        // 添加单位列
        secondLevelNodes.add(new DynamicHeadNode("单位"));

        // 添加所有专业列
        for (String profession : professions) {
            secondLevelNodes.add(new DynamicHeadNode(profession));
        }

        // 添加总计列
        secondLevelNodes.add(new DynamicHeadNode("总计"));

        // 将第二级所有节点作为标题节点的子节点
        // 这样标题节点会跨所有列，第二级节点会在下一行显示
        for (DynamicHeadNode node : secondLevelNodes) {
            titleNode.addChild(node);
        }

        return titleNode;
    }

    /**
     * 准备数据行
     */
    private static void prepareDataRows(DynamicSheet sheet,
                                        List<DeclarationMajorCountSummaryVO> originalData,
                                        List<String> professions) {
        // 添加各单位数据行
        int serialNumber = 1;
        for (DeclarationMajorCountSummaryVO vo : originalData) {
            List<Object> row = new ArrayList<>();

            // 序号 - 使用整数，不要小数
            row.add(serialNumber++);

            // 单位名称
            row.add(vo.getCompanyName());

            int companyTotal = 0;
            // 动态列数据（各专业计数）- 使用整数，不要小数
            for (String profession : professions) {
                Integer count = vo.getDeclarationMajorMap() != null ?
                        vo.getDeclarationMajorMap().get(profession) : 0;
                count = count != null ? count : 0;
                row.add(count);
                companyTotal += count;
            }

            // 单位合计（总计列）- 使用整数
            row.add(companyTotal);

            sheet.addDataRow(row.toArray());
        }

        // 打印数据预览
        printDataPreview(sheet, professions);
    }

    /**
     * 打印数据预览
     */
    private static void printDataPreview(DynamicSheet sheet, List<String> professions) {
        System.out.println("\n=== 数据预览 ===");

        // 打印表头信息
        System.out.println("表头层级: " + sheet.getHeadRoot().getDepth());
        System.out.println("总列数: " + sheet.getTotalColumns());

        // 打印表头结构
        System.out.println("\n表头结构:");
        System.out.println("第1行: 工程技术人员统计表（计数项：姓名）（合并所有列，居中）");
        System.out.print("第2行: ");
        List<String> headers = new ArrayList<>();
        headers.add("序号");
        headers.add("单位");
        headers.addAll(professions);
        headers.add("总计");
        for (String header : headers) {
            System.out.print(header + "\t");
        }
        System.out.println();
        System.out.println("------------------------------------------------");

        // 获取所有数据行
        List<List<Object>> dataRows = sheet.getDataRows();
        System.out.println("\n数据行 (" + dataRows.size() + " 行):");
        for (List<Object> row : dataRows) {
            for (Object cell : row) {
                System.out.print(cell + "\t");
            }
            System.out.println();
        }
        System.out.println("================\n");

        // 提示样式信息
        System.out.println("样式说明：");
        System.out.println("- 所有单元格都已设置为居中对齐");
        System.out.println("- 表头行有灰色背景和粗体字体");
        System.out.println("- 数据行有细边框");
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
        } else {
            System.out.println("输出目录已存在: " + OUTPUT_DIR);
        }
    }

    /**
     * 准备原始测试数据
     */
    private static List<DeclarationMajorCountSummaryVO> prepareOriginalData() {
        List<DeclarationMajorCountSummaryVO> list = new ArrayList<>();

        // 单位1
        DeclarationMajorCountSummaryVO vo1 = new DeclarationMajorCountSummaryVO();
        vo1.setCompanyName("第一研究院");
        Map<String, Integer> map1 = new LinkedHashMap<>();
        map1.put("质量", 5);
        map1.put("安全", 3);
        map1.put("环境", 4);
        map1.put("机械", 2);
        map1.put("电气", 1);
        vo1.setDeclarationMajorMap(map1);
        list.add(vo1);

        // 单位2
        DeclarationMajorCountSummaryVO vo2 = new DeclarationMajorCountSummaryVO();
        vo2.setCompanyName("第二研究院");
        Map<String, Integer> map2 = new LinkedHashMap<>();
        map2.put("质量", 3);
        map2.put("安全", 4);
        map2.put("环境", 2);
        map2.put("机械", 5);
        map2.put("电气", 2);
        vo2.setDeclarationMajorMap(map2);
        list.add(vo2);

        // 单位3
        DeclarationMajorCountSummaryVO vo3 = new DeclarationMajorCountSummaryVO();
        vo3.setCompanyName("第三研究院");
        Map<String, Integer> map3 = new LinkedHashMap<>();
        map3.put("质量", 2);
        map3.put("安全", 2);
        map3.put("环境", 3);
        map3.put("机械", 1);
        map3.put("电气", 4);
        vo3.setDeclarationMajorMap(map3);
        list.add(vo3);

        // 单位4
        DeclarationMajorCountSummaryVO vo4 = new DeclarationMajorCountSummaryVO();
        vo4.setCompanyName("第四研究院");
        Map<String, Integer> map4 = new LinkedHashMap<>();
        map4.put("质量", 4);
        map4.put("安全", 1);
        map4.put("环境", 5);
        map4.put("机械", 3);
        map4.put("电气", 2);
        vo4.setDeclarationMajorMap(map4);
        list.add(vo4);

        return list;
    }
}