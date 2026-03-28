package com.example.lms.lesson.repository;

import com.example.lms.core.repository.BaseRepository;
import com.example.lms.lesson.entity.Lesson;
import org.springframework.stereotype.Repository;

@Repository
public interface LessonRepository extends BaseRepository<Lesson> {
}
