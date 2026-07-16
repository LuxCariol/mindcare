package com.mindcare.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mindcare.entity.ExerciseRecord;
import com.mindcare.entity.RelaxationExercise;
import com.mindcare.mapper.ExerciseRecordMapper;
import com.mindcare.mapper.RelaxationExerciseMapper;
import com.mindcare.service.RelaxationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RelaxationServiceImpl extends ServiceImpl<RelaxationExerciseMapper, RelaxationExercise> implements RelaxationService {
    private final RelaxationExerciseMapper exerciseMapper;
    private final ExerciseRecordMapper recordMapper;
    @Override public List<RelaxationExercise> getPublished() { return exerciseMapper.findPublished(); }
    @Override @Transactional
    public ExerciseRecord startExercise(Long userId, Long exerciseId, Integer moodBefore) {
        ExerciseRecord r = new ExerciseRecord(); r.setUserId(userId); r.setExerciseId(exerciseId);
        r.setMoodBefore(moodBefore); r.setCompleted(0); recordMapper.insert(r); return r;
    }
    @Override @Transactional
    public ExerciseRecord completeExercise(Long recordId, Long userId, Integer moodAfter) {
        ExerciseRecord r = recordMapper.selectById(recordId);
        if (r != null && r.getUserId().equals(userId)) { r.setCompleted(1); r.setMoodAfter(moodAfter); recordMapper.updateById(r); }
        return r;
    }
    @Override public List<ExerciseRecord> getUserRecords(Long userId) { return recordMapper.findByUserId(userId); }
}
