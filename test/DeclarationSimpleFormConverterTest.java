package cn.gt.pte.download.controller.test;

import cn.gt.pte.download.domain.vo.*;
import cn.gt.pte.download.utils.word.DeclarationSimpleFormConverter;
import cn.gt.pte.download.utils.word.WordTemplateUtils;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * DeclarationSimpleFormConverter 的简单测试类
 */
public class DeclarationSimpleFormConverterTest {

    public static void main(String[] args) {
        System.out.println("========== 开始测试 DeclarationSimpleFormConverter ==========");

        try {
            // 1. 创建测试数据
            DeclarationSimpleFormVO testData = createTestData();

            // 2. 调用转换方法
            Map<String, Object> result = DeclarationSimpleFormConverter.convert(testData);

            // 3. 打印转换结果
            printResult(result);

            // 4. 可选：生成Word文档测试
             testGenerateWord(result);

            System.out.println("========== 测试完成 ==========");

        } catch (Exception e) {
            System.err.println("测试失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 创建测试数据
     */
    private static DeclarationSimpleFormVO createTestData() {
        DeclarationSimpleFormVO vo = new DeclarationSimpleFormVO();

        // 设置基础信息
        DeclareBaseInfo baseInfo = new DeclareBaseInfo();
        baseInfo.setName("张三");

        // 设置性别
        DeclarationDict gender = new DeclarationDict();
        gender.setName("男");
        baseInfo.setGender(gender);

        // 设置民族
        DeclarationDict ethnicity = new DeclarationDict();
        ethnicity.setName("汉族");
        baseInfo.setEthnicity(ethnicity);

        baseInfo.setBirthDate("1970-01-01");
        baseInfo.setWorkStartDate("1995-07-01");
        baseInfo.setTransferToGroupDate("2000-06-01");
        vo.setBaseInfo(baseInfo);

        // 设置主要信息
        DeclarationMainInfo mainInfo = new DeclarationMainInfo();
        DeclarationDict declarationDict = new DeclarationDict();
        declarationDict.setName("正高级工程师");
        mainInfo.setDeclareProfessionalTitle(declarationDict);
        mainInfo.setDeclareCountForThisTitle(1);

        DeclarationFile file = new DeclarationFile();
        file.setOssUrl("https://hellorfimg.zcool.cn/provider_image/large/hi2246794331.jpg?x-image-process=image/format,webp");
        mainInfo.setPhoto((Lists.newArrayList(file)));
        vo.setMainInfo(mainInfo);

        // 设置政治面貌
        DeclarationPoliticalAffiliation political = new DeclarationPoliticalAffiliation();
        political.setPoliticalStatusName("中共党员");
        vo.setPoliticalAffiliation(political);

        // 设置单位名称
        vo.setReportCompanyName("测试科技有限公司");

        // 设置答辩分数
        vo.setDefenseScore("85.5");

        // 设置全日制学历
        List<DeclarationEducational> fullTimeEduList = new ArrayList<>();
        DeclarationEducational fullTimeEdu = new DeclarationEducational();
        fullTimeEdu.setGraduationDate("1995-07");
        fullTimeEdu.setSchoolMajor("清华大学 计算机科学与技术");

        DeclarationDict eduBg = new DeclarationDict();
        eduBg.setName("本科");
        fullTimeEdu.setEducationBackground(eduBg);

        DeclarationDict degree = new DeclarationDict();
        degree.setName("学士");
        fullTimeEdu.setDegree(degree);

        fullTimeEdu.setEducationalSystem("四年");
        fullTimeEduList.add(fullTimeEdu);
        vo.setFullTimeEducationalInfos(fullTimeEduList);

        // 设置工作经历
        List<DeclarationWorkExperience> workList = new ArrayList<>();
        DeclarationWorkExperience work = new DeclarationWorkExperience();
        work.setDateSplice("1995-08至2005-07");
        work.setWorkUnit("测试公司技术部");
        work.setProfessionalTechnicalWork("软件开发");
        work.setJobTitle("工程师");
        workList.add(work);

        DeclarationWorkExperience work2 = new DeclarationWorkExperience();
        work2.setDateSplice("2005-08至2015-07");
        work2.setWorkUnit("测试公司研发中心");
        work2.setProfessionalTechnicalWork("系统架构");
        work2.setJobTitle("高级工程师");
        workList.add(work2);
        vo.setWorkExperiences(workList);

        // 设置现任职务
        List<DeclarationCurrentPosition> positionList = new ArrayList<>();
        DeclarationCurrentPosition position = new DeclarationCurrentPosition();
        position.setCurrentPositionSplice("技术总监");
        position.setCurrentProfessionalTechnicalWork("技术管理");
        position.setCurrentPositionQualificationSimpleForm("具备高级工程师资格，主持过3个重大项目");
        positionList.add(position);

        DeclarationCurrentPosition position2 = new DeclarationCurrentPosition();
        position2.setCurrentPositionSplice("项目负责人");
        position2.setCurrentProfessionalTechnicalWork("项目管理");
        position2.setCurrentPositionQualificationSimpleForm("PMP认证，管理过5个千万级项目");
        positionList.add(position2);
        vo.setCurrentPositions(positionList);

        // 设置报告/理论水平审核表
        List<DeclarationReportRegistration> reportList = new ArrayList<>();
        DeclarationReportRegistration report = new DeclarationReportRegistration();
        report.setDate("2023-05");
        report.setReportName("基于大数据的智能系统研究");
        report.setPublisherOrNewspaperName("计算机学报");
        report.setPublicationSupervisor("中国科学院");
        report.setPublicationSponsor("中国计算机学会");

        DeclarationDict role = new DeclarationDict();
        role.setName("第一作者");
        report.setRoleInPublication(role);

        report.setIsOriginalReviewedOrExplanation("是");
        report.setMeetRequirements("符合要求");
        report.setReviewer("李教授");
        reportList.add(report);
        vo.setReportRegistrations(reportList);

        // 设置业绩水平审核表
        List<DeclarationPostAppointmentAchievement> achievementList = new ArrayList<>();
        DeclarationPostAppointmentAchievement achievement = new DeclarationPostAppointmentAchievement();
        achievement.setDateSplice("2022-01至2022-12");
        achievement.setProfessionalWorkName("智慧城市平台建设");
        achievement.setWorkContentAndRole("项目负责人，负责总体设计");
        achievement.setCompletionAndEffect("已上线运行，获得用户好评");
        achievement.setMeetWhichRequirement("满足业绩要求第2条");
        achievement.setReviewer("王评审");
        achievementList.add(achievement);
        vo.setPostAppointmentAchievements(achievementList);

        // 设置考核结果
        List<DeclarationPeriodicAssessmentResult> assessmentList = new ArrayList<>();
        DeclarationPeriodicAssessmentResult assess1 = new DeclarationPeriodicAssessmentResult();
        assess1.setAssessmentDate("2023");
        assess1.setAssessmentResult("优秀");
        assess1.setUnitAssessmentGradeSetting("A级");
        assessmentList.add(assess1);

        DeclarationPeriodicAssessmentResult assess2 = new DeclarationPeriodicAssessmentResult();
        assess2.setAssessmentDate("2022");
        assess2.setAssessmentResult("优秀");
        assessmentList.add(assess2);

        DeclarationPeriodicAssessmentResult assess3 = new DeclarationPeriodicAssessmentResult();
        assess3.setAssessmentDate("2021");
        assess3.setAssessmentResult("良好");
        assessmentList.add(assess3);
        vo.setPeriodicAssessmentResults(assessmentList);

        return vo;
    }

    /**
     * 打印转换结果
     */
    private static void printResult(Map<String, Object> result) {
        System.out.println("\n--- 转换结果 ---");

        for (Map.Entry<String, Object> entry : result.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();

            System.out.println("\n[" + key + "]");

            if (value instanceof List) {
                List<?> list = (List<?>) value;
                System.out.println("  List类型，大小: " + list.size());

                for (int i = 0; i < list.size(); i++) {
                    Object item = list.get(i);
                    System.out.println("  第 " + (i + 1) + " 项: " + item);

                    if (item instanceof Map) {
                        Map<?, ?> itemMap = (Map<?, ?>) item;
                        for (Map.Entry<?, ?> itemEntry : itemMap.entrySet()) {
                            System.out.println("    " + itemEntry.getKey() + " = " + itemEntry.getValue());
                        }
                    }
                }
            } else {
                System.out.println("  " + value);
            }
        }

        // 特别打印考核结果
        System.out.println("\n--- 最近5年考核结果 ---");
        Object assessments = result.get("recentAssessments");
        if (assessments instanceof List) {
            List<?> list = (List<?>) assessments;
            for (int i = 0; i < list.size(); i++) {
                Object item = list.get(i);
                if (item instanceof Map) {
                    Map<?, ?> map = (Map<?, ?>) item;
                    System.out.println("  第" + (i + 1) + "年: " +
                            map.get("assessmentDate") + " - " +
                            map.get("assessmentResult"));
                }
            }
        }

        // 打印现任职务资格拼接
        System.out.println("\n--- 现任职务资格拼接 ---");
        System.out.println("  " + result.get("currentPosition.currentPositionQualificationSplice"));
    }

    /**
     * 测试生成Word文档（可选）
     */
    private static void testGenerateWord(Map<String, Object> data) {
        try {
            String outputPath = "D://test//test_output.docx";
            System.out.println("\n--- 尝试生成Word文档: " + outputPath + " ---");

            // 注意：这里假设模板文件存在
            WordTemplateUtils.generateWord("reviewbench/declarationSimpleForm.docx", outputPath, data);

            System.out.println("Word文档生成成功！");
        } catch (Exception e) {
            System.out.println("Word文档生成失败（可忽略）: " + e.getMessage());
            e.printStackTrace();
        }
    }
}