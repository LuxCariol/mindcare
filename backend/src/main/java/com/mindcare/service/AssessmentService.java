package com.mindcare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mindcare.entity.Assessment;
import com.mindcare.entity.AssessmentRecord;
import java.util.List;
import java.util.Map;

public interface AssessmentService extends IService<Assessment> {
    List<Assessment> getPublishedAssessments();
    AssessmentRecord submitAssessment(Long userId, Long assessmentId, List<Integer> answers);
    List<AssessmentRecord> getUserRecords(Long userId);
    Map<String, Object> getRecordDetail(Long recordId, Long userId);
}
