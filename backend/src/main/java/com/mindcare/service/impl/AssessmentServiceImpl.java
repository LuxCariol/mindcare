package com.mindcare.service.impl;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mindcare.common.AppException;
import com.mindcare.common.AppStatusCode;
import com.mindcare.entity.Assessment;
import com.mindcare.entity.AssessmentRecord;
import com.mindcare.mapper.AssessmentMapper;
import com.mindcare.mapper.AssessmentRecordMapper;
import com.mindcare.service.AssessmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class AssessmentServiceImpl extends ServiceImpl<AssessmentMapper, Assessment> implements AssessmentService {

    private final AssessmentMapper assessmentMapper;
    private final AssessmentRecordMapper recordMapper;

    @Override
    public List<Assessment> getPublishedAssessments() {
        return lambdaQuery().eq(Assessment::getStatus, "published").list();
    }

    @Override
    public AssessmentRecord submitAssessment(Long userId, Long assessmentId, List<Integer> answers) {
        Assessment assessment = assessmentMapper.selectById(assessmentId);
        if (assessment == null) {
            throw new AppException(AppStatusCode.ASSESSMENT_NOT_FOUND);
        }

        // 计算原始分
        int rawScore = answers.stream().mapToInt(Integer::intValue).sum();

        // 根据量表类型计算标准分和等级
        String type = assessment.getType();
        int standardScore = rawScore;
        String level;
        String interpretation;

        switch (type) {
            case "SDS" -> {
                // SDS抑郁自评量表：标准分 = 原始分 × 1.25
                standardScore = calcStandardScore(assessment, rawScore);
                if (standardScore < 53) {
                    level = "normal";
                    interpretation = "你的抑郁指数在正常范围内，请继续保持良好的心态和生活习惯。";
                } else if (standardScore < 62) {
                    level = "mild";
                    interpretation = "你有轻度抑郁倾向，建议多与人沟通交流，适当进行运动放松。";
                } else if (standardScore < 72) {
                    level = "moderate";
                    interpretation = "你有中度抑郁倾向，建议预约专业的心理咨询师进行进一步评估。";
                } else {
                    level = "severe";
                    interpretation = "你有重度抑郁倾向，强烈建议尽快寻求专业心理医生或精神科医生的帮助。";
                }
            }
            case "SAS" -> {
                // SAS焦虑自评量表：标准分 = 原始分 × 1.25
                standardScore = calcStandardScore(assessment, rawScore);
                if (standardScore < 50) {
                    level = "normal";
                    interpretation = "你的焦虑指数在正常范围内，请继续保持。";
                } else if (standardScore < 60) {
                    level = "mild";
                    interpretation = "你有轻度焦虑，建议进行深呼吸、冥想等放松训练。";
                } else if (standardScore < 70) {
                    level = "moderate";
                    interpretation = "你有中度焦虑，建议寻求专业心理咨询帮助。";
                } else {
                    level = "severe";
                    interpretation = "你有重度焦虑倾向，强烈建议尽快寻求专业帮助。";
                }
            }
            default -> {
                level = "normal";
                interpretation = "测试完成，如有疑问请咨询专业人士。";
            }
        }

        // 保存记录
        AssessmentRecord record = new AssessmentRecord();
        record.setUserId(userId);
        record.setAssessmentId(assessmentId);
        record.setAssessmentType(type);
        record.setAnswers(JSONUtil.toJsonStr(answers));
        record.setRawScore(rawScore);
        record.setStandardScore(standardScore);
        record.setLevel(level);
        record.setInterpretation(interpretation);
        recordMapper.insert(record);

        return record;
    }

    private int calcStandardScore(Assessment assessment, int rawScore) {
        // 标准分统一换算到 0-100 分制（SDS/SAS 为 20 题 × 每题 1-4 分，即原始分 × 1.25）
        int questionCount = 0;
        if (assessment.getQuestions() != null && !assessment.getQuestions().isEmpty()) {
            try {
                questionCount = JSONUtil.parseArray(assessment.getQuestions()).size();
            } catch (Exception ignored) {
            }
        }
        int maxPossible = questionCount * 4;
        if (maxPossible > 0) {
            return (int) Math.round(rawScore * 100.0 / maxPossible);
        }
        return (int) Math.round(rawScore * 1.25);
    }

    @Override
    public List<AssessmentRecord> getUserRecords(Long userId) {
        return recordMapper.findByUserId(userId);
    }

    @Override
    public Map<String, Object> getRecordDetail(Long recordId, Long userId) {
        AssessmentRecord record = recordMapper.selectById(recordId);
        if (record == null || !record.getUserId().equals(userId)) {
            throw new AppException(AppStatusCode.ASSESSMENT_NOT_FOUND);
        }

        Assessment assessment = assessmentMapper.selectById(record.getAssessmentId());

        Map<String, Object> detail = new HashMap<>();
        detail.put("record", record);
        detail.put("assessmentName", assessment != null ? assessment.getName() : "未知量表");
        return detail;
    }
}
