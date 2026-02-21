package cn.gt.pte.download.controller.test;

import cn.gt.pte.download.domain.vo.CommitteeStatResultVO;
import cn.gt.pte.download.utils.excel.converter.CommitteeStatConverter;
import cn.gt.pte.download.utils.excel.dynamic.DynamicSheet;
import cn.gt.pte.download.utils.excel.dynamic.MultiLevelExcelExport;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.*;

/**
 * 委员会投票统计测试类 - 使用动态表头方式
 * 生成文件：委员会投票统计表_动态列.xlsx
 */
public class CommitteeStatTest {

    private static final String OUTPUT_DIR = "D:\\test\\";
    private static final String OUTPUT_FILE_NAME = "委员会投票统计表_动态列.xlsx";

    public static void main(String[] args) {
        System.out.println("开始生成委员会投票统计表（动态列方式）...");

        // 创建输出目录
        createOutputDir();

        // 1. 准备测试数据
        CommitteeStatResultVO resultVO = prepareCommitteeStatData();
        System.out.println("汇总数据条数: " + (resultVO.getSummaryList() != null ? resultVO.getSummaryList().size() : 0));
        System.out.println("明细数据条数: " + (resultVO.getDetailList() != null ? resultVO.getDetailList().size() : 0));
        System.out.println("投票选项: " + resultVO.getVoteHeaderList());
        System.out.println("专家名称: " + resultVO.getExpertHeaderList());

        // 2. 构建动态Sheet列表
        List<DynamicSheet> sheets = CommitteeStatConverter.buildSheets(resultVO, "第一组");

        // 3. 导出Excel
        try {
            FileOutputStream fos = new FileOutputStream(OUTPUT_DIR + OUTPUT_FILE_NAME);
            MultiLevelExcelExport.exportToStream(fos, sheets);
            fos.close();

            System.out.println("Excel导出成功！");
            System.out.println("文件路径: " + OUTPUT_DIR + OUTPUT_FILE_NAME);

            // 打印文件信息
            File file = new File(OUTPUT_DIR + OUTPUT_FILE_NAME);
            System.out.println("文件大小: " + file.length() + " 字节");

            // 打印数据预览
            printDataPreview(sheets);

        } catch (IOException e) {
            System.err.println("导出失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 准备委员会投票统计数据
     */
    private static CommitteeStatResultVO prepareCommitteeStatData() {
        CommitteeStatResultVO resultVO = new CommitteeStatResultVO();

        // 1. 设置基础信息
        CommitteeStatResultVO.Base base = new CommitteeStatResultVO.Base();
        base.setTitle("委员会投票统计表");
        base.setJudges("张三、李四、王五");
        base.setScrutineers("赵六、钱七");
        base.setDate("2024-03-20");
        resultVO.setBase(base);

        // 2. 设置投票选项标题（动态列）
        List<String> voteHeaderList = Arrays.asList("同意", "反对", "弃权");
        resultVO.setVoteHeaderList(voteHeaderList);

        // 3. 设置专家标题（动态列）
        List<String> expertHeaderList = Arrays.asList("张专家", "李专家", "王专家", "赵专家");
        resultVO.setExpertHeaderList(expertHeaderList);

        // 4. 准备汇总数据
        List<CommitteeStatResultVO.Summer> summaryList = prepareSummaryData();
        resultVO.setSummaryList(summaryList);

        // 5. 准备投票选项数据（与汇总数据行对应）
        List<Map<String, Object>> voteDataList = prepareVoteData(summaryList.size(), voteHeaderList);
        resultVO.setVoteDataList(voteDataList);

        // 6. 准备明细数据
        List<CommitteeStatResultVO.Detail> detailList = prepareDetailData();
        resultVO.setDetailList(detailList);

        // 7. 准备专家投票数据（与明细数据行对应）
        List<Map<String, Object>> expertDataList = prepareExpertVoteData(detailList.size(), expertHeaderList);
        resultVO.setExpertDataList(expertDataList);

        return resultVO;
    }

    /**
     * 准备汇总数据
     */
    private static List<CommitteeStatResultVO.Summer> prepareSummaryData() {
        List<CommitteeStatResultVO.Summer> list = new ArrayList<>();

        String[] results = {"通过", "通过", "不通过", "不通过", "通过"};
        String[] passRates = {"95%", "95%", "45%", "45%", "88%"};
        int[] groupNumbers = {1, 1, 2, 2, 3};
        String[] groupNames = {"第1组", "第1组", "第2组", "第2组", "第3组"};

        for (int i = 0; i < 5; i++) {
            CommitteeStatResultVO.Summer summer = new CommitteeStatResultVO.Summer();
            summer.setGroupNumber(groupNumbers[i]);
            summer.setGroupName(groupNames[i]);
            summer.setRanking(i + 1);
            summer.setName("候选人" + (i + 1));
            summer.setUnit("单位" + (i + 1));
            summer.setResult(results[i]);
            summer.setPassRate(passRates[i]);
            list.add(summer);
        }

        return list;
    }

    /**
     * 准备投票选项数据（与汇总数据行对应）
     */
    private static List<Map<String, Object>> prepareVoteData(int size, List<String> voteHeaderList) {
        List<Map<String, Object>> voteDataList = new ArrayList<>();

        String[][] voteValues = {
                {"同意", "反对", "弃权"},
                {"反对", "反对", "反对"},
                {"同意", "同意", "弃权"},
                {"同意", "同意", "同意"},
                {"反对", "弃权", "反对"}
        };

        for (int i = 0; i < size; i++) {
            Map<String, Object> voteMap = new LinkedHashMap<>();
            for (int j = 0; j < voteHeaderList.size(); j++) {
                voteMap.put(voteHeaderList.get(j), voteValues[i][j]);
            }
            voteDataList.add(voteMap);
        }

        return voteDataList;
    }

    /**
     * 准备明细数据
     */
    private static List<CommitteeStatResultVO.Detail> prepareDetailData() {
        List<CommitteeStatResultVO.Detail> list = new ArrayList<>();

        String[] groupNames = {"第1组", "第1组", "第1组", "第2组", "第2组", "第2组", "第3组", "第3组"};

        for (int i = 0; i < 8; i++) {
            CommitteeStatResultVO.Detail detail = new CommitteeStatResultVO.Detail();
            detail.setGroupName(groupNames[i]);
            detail.setNumber(100 + i);
            detail.setName("候选人" + (i + 1));
            detail.setUnit("单位" + (i + 1));
            detail.setRanking((i % 5) + 1);
            list.add(detail);
        }

        return list;
    }

    /**
     * 准备专家投票数据（与明细数据行对应）
     */
    private static List<Map<String, Object>> prepareExpertVoteData(int size, List<String> expertHeaderList) {
        List<Map<String, Object>> expertDataList = new ArrayList<>();

        String[][] expertVoteValues = {
                {"同意", "同意", "反对", "同意"},
                {"反对", "反对", "同意", "弃权"},
                {"同意", "弃权", "同意", "同意"},
                {"同意", "同意", "同意", "反对"},
                {"反对", "反对", "反对", "反对"},
                {"同意", "同意", "弃权", "同意"},
                {"弃权", "同意", "同意", "同意"},
                {"同意", "反对", "反对", "同意"}
        };

        for (int i = 0; i < size; i++) {
            Map<String, Object> expertMap = new LinkedHashMap<>();
            for (int j = 0; j < expertHeaderList.size(); j++) {
                expertMap.put(expertHeaderList.get(j), expertVoteValues[i][j]);
            }
            expertDataList.add(expertMap);
        }

        return expertDataList;
    }

    /**
     * 打印数据预览
     */
    private static void printDataPreview(List<DynamicSheet> sheets) {
        System.out.println("\n=== Excel数据预览 ===");

        for (DynamicSheet sheet : sheets) {
            System.out.println("\nSheet: " + sheet.getSheetName());
            System.out.println("总列数: " + sheet.getTotalColumns());
            System.out.println("数据行数: " + sheet.getDataRows().size());
            System.out.println("尾部行数: " + sheet.getFooterRows().size());

            // 打印前3行数据预览
            if (!sheet.getDataRows().isEmpty()) {
                System.out.println("\n数据预览（前3行）:");
                int previewRows = Math.min(3, sheet.getDataRows().size());
                for (int i = 0; i < previewRows; i++) {
                    List<Object> row = sheet.getDataRows().get(i);
                    System.out.print("第" + (i + 1) + "行: ");
                    for (Object cell : row) {
                        System.out.print(cell + "\t");
                    }
                    System.out.println();
                }
            }

            // 打印签字栏
            if (!sheet.getFooterRows().isEmpty()) {
                System.out.println("\n签字栏:");
                for (List<Object> footerRow : sheet.getFooterRows()) {
                    for (Object cell : footerRow) {
                        System.out.print(cell + "\t");
                    }
                    System.out.println();
                }
            }
            System.out.println("----------------------------------------");
        }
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
}