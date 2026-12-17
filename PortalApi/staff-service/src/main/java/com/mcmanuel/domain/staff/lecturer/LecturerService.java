package com.mcmanuel.domain.staff.lecturer;

import com.mcmanuel.domain.staff.StaffService;
import com.mcmanuel.pojo.Grade;
import com.mcmanuel.pojo.RegisterRequest;
import org.springframework.messaging.MessagingException;

import java.util.List;
import java.util.Map;

public interface LecturerService extends StaffService<LecturerDto> {

    @Override
    LecturerDto registerStaff(String email, RegisterRequest request);

    @Override
    LecturerDto findStaffByStaffId(String staffId);

    @Override
    LecturerDto findStaffByEmail(String email);

    @Override
    List<LecturerDto> getAllStaffs(int pageNo, int pageSize);

    @Override
    LecturerDto updateBio(String staffId,String email,String phoneNumber);

    @Override
    boolean deleteStaff(String staffId);

    @Override
    void sendUserEmail(String email) throws MessagingException, jakarta.mail.MessagingException;

    @Override
    boolean verifyOtp(String email,String otp);

    @Override
    List<String> getStaffList(String department);

<<<<<<< HEAD
    void updateLecturerCourse(String staffId,String courseCode, boolean assign);

=======
>>>>>>> b7bc713b220e64ff7364ce93602269a728dc7eeb
    //Course operation

    List<String> getCourseStudents(String courseCode, int pageNo, int pageSize);
    String sendNotification(String courseCode,String message);
    String sendGrade(String courseCode, Grade grade);
    String gradeStudents(String courseCode, Map<String,Double> grades);
}

