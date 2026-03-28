package com.example.lms.course.repository;

import com.example.lms.core.repository.BaseRepository;
import com.example.lms.course.entity.Course;
import org.springframework.stereotype.Repository;

@Repository
public interface CourseRepository extends BaseRepository<Course> {
}
