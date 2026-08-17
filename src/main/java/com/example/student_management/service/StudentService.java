package com.example.student_management.service;

import com.example.student_management.dto.StudentDto;
import com.example.student_management.entity.Student;
import com.example.student_management.exception.ResourceNotFoundException;
import com.example.student_management.mapper.StudentMapper;
import com.example.student_management.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@Service
public class StudentService {

    private static final Logger logger =
            LoggerFactory.getLogger(StudentService.class);

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    // POST - Create Student
    @Transactional(
            propagation = Propagation.REQUIRED,
            isolation = Isolation.READ_COMMITTED
    )
    public StudentDto createStudent(StudentDto studentDto) {

        logger.info(
                "Creating student with email: {}",
                studentDto.getEmail()
        );

        Student student = StudentMapper.mapToStudent(studentDto);

        Student savedStudent = studentRepository.save(student);

        logger.info(
                "Student created successfully with id: {}",
                savedStudent.getId()
        );

        return StudentMapper.mapToStudentDto(savedStudent);
    }

    // GET - Student by ID
    @Transactional(readOnly = true)
    public StudentDto getStudentById(Long id) {

        Student student = studentRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Student not found with id: " + id)
                );

        return StudentMapper.mapToStudentDto(student);
    }

    // GET - All Students
    @Transactional(readOnly = true)
    public List<StudentDto> getAllStudents() {

        return studentRepository.findAll()
                .stream()
                .map(StudentMapper::mapToStudentDto)
                .toList();
    }

    // GET - Student by email
    public StudentDto getStudentByEmail(String email) {

        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Student not found with email: " + email)
                );

        return StudentMapper.mapToStudentDto(student);
    }

    // PUT - Update Student
    @Transactional(
            propagation = Propagation.REQUIRED,
            isolation = Isolation.READ_COMMITTED
    )
    public StudentDto updateStudent(Long id, StudentDto studentDto) {

        Student student = studentRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Student not found with id: " + id)
                );

        student.setFirstName(studentDto.getFirstName());
        student.setLastName(studentDto.getLastName());
        student.setEmail(studentDto.getEmail());

        Student updatedStudent = studentRepository.save(student);

        return StudentMapper.mapToStudentDto(updatedStudent);
    }

    // Delete
    public void deleteStudent(Long id) {

        Student student = studentRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Student not found with id: " + id
                        )
                );

        studentRepository.delete(student);
    }
}
