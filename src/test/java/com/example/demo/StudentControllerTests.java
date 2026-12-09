package com.example.demo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class StudentControllerTests {

    @Autowired
    private StudentController controller;

    @Autowired
    private StudentRepository repository;

    @BeforeEach
    void cleanUp() {
        repository.deleteAll();
    }

    @Test
    void crudLifecycleWorksEndToEnd() {
        ResponseEntity<Student> missingId = controller.createStudent(new Student(null, "No Id"));
        assertEquals(HttpStatus.BAD_REQUEST, missingId.getStatusCode());

        ResponseEntity<Student> created = controller.createStudent(new Student(122516739L, "M.N.T.Mohamed"));
        assertEquals(HttpStatus.CREATED, created.getStatusCode());
        assertNotNull(created.getBody());
        assertEquals(122516739L, created.getBody().getId());
        assertEquals("M.N.T.Mohamed", created.getBody().getName());

        ResponseEntity<Student> duplicate = controller.createStudent(new Student(122516739L, "Duplicate"));
        assertEquals(HttpStatus.CONFLICT, duplicate.getStatusCode());

        ResponseEntity<Student> fetched = controller.getStudent(122516739L);
        assertEquals(HttpStatus.OK, fetched.getStatusCode());
        assertNotNull(fetched.getBody());
        assertEquals("M.N.T.Mohamed", fetched.getBody().getName());

        ResponseEntity<Student> updated = controller.updateStudent(122516739L, new Student(null, "Mohamed Updated"));
        assertEquals(HttpStatus.OK, updated.getStatusCode());
        assertNotNull(updated.getBody());
        assertEquals("Mohamed Updated", updated.getBody().getName());

        ResponseEntity<Void> deleted = controller.deleteStudent(122516739L);
        assertEquals(HttpStatus.NO_CONTENT, deleted.getStatusCode());

        ResponseEntity<Student> afterDelete = controller.getStudent(122516739L);
        assertEquals(HttpStatus.NOT_FOUND, afterDelete.getStatusCode());

        ResponseEntity<Void> deleteMissing = controller.deleteStudent(122516739L);
        assertEquals(HttpStatus.NOT_FOUND, deleteMissing.getStatusCode());

        ResponseEntity<Student> updateMissing = controller.updateStudent(999999L, new Student(null, "Missing"));
        assertEquals(HttpStatus.NOT_FOUND, updateMissing.getStatusCode());
    }
}
