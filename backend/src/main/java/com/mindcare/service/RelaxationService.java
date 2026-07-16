package com.mindcare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mindcare.entity.RelaxationExercise;
import com.mindcare.entity.ExerciseRecord;
import java.util.List;

public interface RelaxationService extends IService<RelaxationExercise> {
    List<RelaxationExercise> getPublished();
    ExerciseRecord startExercise(Long userId, Long exerciseId, Integer moodBefore);
    ExerciseRecord completeExercise(Long recordId, Long userId, Integer moodAfter);
    List<ExerciseRecord> getUserRecords(Long userId);
}
